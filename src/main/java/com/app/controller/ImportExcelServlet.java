package com.app.controller;

import com.app.model.Employee;
import com.app.util.DBConnection;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.HashSet;
import java.util.Set;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;

@WebServlet("/import/excel")
@MultipartConfig(fileSizeThreshold = 1024 * 1024 * 2,
                 maxFileSize = 1024 * 1024 * 10,
                 maxRequestSize = 1024 * 1024 * 50)
public class ImportExcelServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        Part filePart = req.getPart("excelFile");
        if (filePart == null || filePart.getSize() == 0) {
            req.getSession().setAttribute("importMessage", "File tidak boleh kosong!");
            req.getSession().setAttribute("importMessageType", "danger");
            resp.sendRedirect(req.getContextPath() + "/employee");
            return;
        }

        String fileName = filePart.getSubmittedFileName();
        String fileExtension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();

        try (InputStream inputStream = filePart.getInputStream()) {
            Workbook workbook;
            if (fileExtension.equals("xlsx")) {
                workbook = new XSSFWorkbook(inputStream);
            } else if (fileExtension.equals("xls")) {
                workbook = new HSSFWorkbook(inputStream);
            } else {
                throw new IllegalArgumentException("Format file tidak didukung. Gunakan .xls atau .xlsx");
            }

            Sheet sheet = workbook.getSheetAt(0);
            int successCount = 0;
            int failCount = 0;
            StringBuilder errorLog = new StringBuilder();

            // 1. Ambil semua employee_no yang sudah ada di database (untuk cek duplikat)
            Set<String> existingNos = new HashSet<>();
            String fetchSql = "SELECT EMPLOYEE_NO FROM EMPLOYEE";
            try (Connection conn = DBConnection.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(fetchSql)) {
                while (rs.next()) {
                    existingNos.add(rs.getString("EMPLOYEE_NO"));
                }
            } catch (SQLException e) {
                req.getSession().setAttribute("importMessage", "Gagal mengambil data existing: " + e.getMessage());
                req.getSession().setAttribute("importMessageType", "danger");
                resp.sendRedirect(req.getContextPath() + "/employee");
                workbook.close();
                return;
            }

            // 2. Set untuk menampung employee_no yang sudah diproses dalam file ini (cegah duplikat internal)
            Set<String> processedInFile = new HashSet<>();

            // 3. Insert batch (satu koneksi)
            String sql = "INSERT INTO EMPLOYEE (EMPLOYEE_NO, NAME, DEPT_CODE, GROUP_NAME, FACTORY_CODE, CREATEDAT, UPDATEDAT) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                conn.setAutoCommit(false);
                int batchSize = 0;

                for (int rowIndex = 2; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                    Row row = sheet.getRow(rowIndex);
                    if (row == null) continue;

                    Cell cellEmployeeNo = row.getCell(0);
                    String employeeNo = getCellValueAsString(cellEmployeeNo);
                    if (employeeNo == null || employeeNo.trim().isEmpty()) continue;

                    // Cek duplikat dalam file yang sama
                    if (processedInFile.contains(employeeNo)) {
                        failCount++;
                        errorLog.append("Baris ").append(rowIndex + 1)
                               .append(" (Employee No: ").append(employeeNo).append("): Duplikat dalam file<br>");
                        continue;
                    }

                    // Cek duplikat dengan database (sudah ada)
                    if (existingNos.contains(employeeNo)) {
                        failCount++;
                        errorLog.append("Baris ").append(rowIndex + 1)
                               .append(" (Employee No: ").append(employeeNo).append("): Sudah ada di database<br>");
                        continue;
                    }

                    // Jika lolos, masukkan ke set agar tidak diproses lagi
                    processedInFile.add(employeeNo);

                    String name = getCellValueAsString(row.getCell(1));
                    String deptCode = getCellValueAsString(row.getCell(11));
                    String groupName = getCellValueAsString(row.getCell(12));
                    String factoryCode = "ALL DATA";
                    if (factoryCode.length() > 50) factoryCode = factoryCode.substring(0, 50);
                    Timestamp now = new Timestamp(System.currentTimeMillis());

                    try {
                        ps.setString(1, employeeNo.trim());
                        ps.setString(2, name != null ? name.trim() : "");
                        ps.setString(3, deptCode != null ? deptCode.trim() : "");
                        ps.setString(4, groupName != null ? groupName.trim() : "");
                        ps.setString(5, factoryCode);
                        ps.setTimestamp(6, now);
                        ps.setTimestamp(7, now);
                        ps.addBatch();
                        batchSize++;

                        if (batchSize % 1000 == 0) {
                            ps.executeBatch();
                            conn.commit();
                        }
                        successCount++;

                        // Setelah insert sukses, tambahkan ke existingNos agar baris berikutnya tidak double insert
                        existingNos.add(employeeNo);
                    } catch (SQLException e) {
                        failCount++;
                        errorLog.append("Baris ").append(rowIndex + 1)
                               .append(" (Employee No: ").append(employeeNo).append("): ")
                               .append(e.getMessage()).append("<br>");
                        // rollback tidak perlu karena kita hanya rollback per batch, di sini kita lewati saja
                    }
                }

                // Eksekusi sisa batch
                if (batchSize % 1000 != 0) {
                    ps.executeBatch();
                    conn.commit();
                }

                workbook.close();

                String message = "Import selesai. Berhasil: " + successCount + " baris, Gagal: " + failCount + " baris.";
                if (failCount > 0) {
                    message += "<br><strong>Detail error:</strong><br>" + errorLog.toString();
                }
                req.getSession().setAttribute("importMessage", message);
                req.getSession().setAttribute("importMessageType", failCount > 0 ? "warning" : "success");

            } catch (SQLException e) {
                workbook.close();
                req.getSession().setAttribute("importMessage", "Error database: " + e.getMessage());
                req.getSession().setAttribute("importMessageType", "danger");
            }

        } catch (Exception e) {
            req.getSession().setAttribute("importMessage", "Terjadi kesalahan: " + e.getMessage());
            req.getSession().setAttribute("importMessageType", "danger");
            e.printStackTrace();
        }

        // Redirect ke employee list
        resp.sendRedirect(req.getContextPath() + "/employee");
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) return null;
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    double numericValue = cell.getNumericCellValue();
                    if (numericValue == (long) numericValue) {
                        return String.valueOf((long) numericValue);
                    } else {
                        return String.valueOf(numericValue);
                    }
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return null;
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if ("form".equals(action)) {
            req.setAttribute("pageContent", "/view/upload_excel.jsp");
            req.getRequestDispatcher("/layout/layout.jsp").forward(req, resp);
        } else {
            resp.sendRedirect(req.getContextPath() + "/employee");
        }
    }
}