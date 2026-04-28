package com.app.controller;

import com.app.model.Employee;
import com.app.model.EmployeeDAO;
import com.app.model.EmployeeDAOImpl;
import com.app.model.Factory;
import com.app.model.FactoryDAO;
import com.app.model.FactoryDAOImpl;
import com.google.gson.Gson;
import java.io.IOException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/employee")
public class EmployeeServlet extends HttpServlet {
    private EmployeeDAO dao = new EmployeeDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        String action = req.getParameter("action");
        String ajax = req.getParameter("ajax");

        try {
            if ("ajax".equals(ajax)) {
                listDataAjax(req, resp);
                return;
            }
            if (action == null) action = "list";
            switch (action) {
                case "new": showForm(req, resp); break;
                case "edit": showEditForm(req, resp); break;
                case "delete": deleteData(req, resp); break;
                default: listData(req, resp); break;
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        String action = req.getParameter("action");
        try {
            if ("insert".equals(action)) {
                insertData(req, resp);
            } else if ("update".equals(action)) {
                updateData(req, resp);
            } else {
                listData(req, resp);
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private void listData(HttpServletRequest req, HttpServletResponse resp) 
            throws Exception {
        // Ambil daftar factory code unik dari employee
        List<String> factoryCodeList = dao.findDistinctFactoryCodes();
        req.setAttribute("factoryCodeList", factoryCodeList);

        // Ambil semua factory untuk dropdown di modal
        FactoryDAO factoryDAO = new FactoryDAOImpl();
        List<Factory> factoryListAll = factoryDAO.findAll();
        req.setAttribute("factoryListAll", factoryListAll);

        req.setAttribute("pageContent", "/view/employee_list.jsp");
        req.getRequestDispatcher("/layout/layout.jsp").forward(req, resp);
    }

    private void showForm(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        req.setAttribute("employee", new Employee());
        req.setAttribute("pageContent", "/view/employee_form.jsp");
        req.getRequestDispatcher("/layout/layout.jsp").forward(req, resp);
    }

    private void showEditForm(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        long id = Long.parseLong(req.getParameter("id"));
        Employee employee = dao.findById(id);
        req.setAttribute("employee", employee);
        req.setAttribute("pageContent", "/view/employee_form.jsp");
        req.getRequestDispatcher("/layout/layout.jsp").forward(req, resp);
    }

    private void insertData(HttpServletRequest req, HttpServletResponse resp) 
            throws Exception {
        Employee employee = new Employee();
        employee.setEmployeeNo(req.getParameter("employee_no"));
        employee.setName(req.getParameter("name"));
        employee.setDeptCode(req.getParameter("dept_code"));
        employee.setGroupName(req.getParameter("group_name"));
        Timestamp now = new Timestamp(System.currentTimeMillis());
        employee.setCreatedAt(now);
        employee.setUpdatedAt(now);
        dao.insert(employee);
        resp.sendRedirect(req.getContextPath() + "/employee");
    }

    private void updateData(HttpServletRequest req, HttpServletResponse resp) 
            throws Exception {
        long id = Long.parseLong(req.getParameter("id"));
        Employee employee = dao.findById(id);
        employee.setEmployeeNo(req.getParameter("employee_no"));
        employee.setName(req.getParameter("name"));
        employee.setDeptCode(req.getParameter("dept_code"));
        employee.setGroupName(req.getParameter("group_name"));
        employee.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        dao.update(employee);
        resp.sendRedirect(req.getContextPath() + "/employee");
    }

    private void deleteData(HttpServletRequest req, HttpServletResponse resp) 
            throws Exception {
        long id = Long.parseLong(req.getParameter("id"));
        dao.delete(id);
        resp.sendRedirect(req.getContextPath() + "/employee");
    }

    private void listDataAjax(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String draw = req.getParameter("draw");
        int start = Integer.parseInt(req.getParameter("start"));
        int length = Integer.parseInt(req.getParameter("length"));
        String searchValue = req.getParameter("search[value]");
        String orderColumn = req.getParameter("order[0][column]");
        String orderDir = req.getParameter("order[0][dir]");
        String filterFactory = req.getParameter("filterFactory");   // ✅ tambahkan ini

        List<Employee> list = dao.findPaginated(start, length, searchValue, orderColumn, orderDir, filterFactory);
        long totalRecords = dao.countTotal(searchValue, filterFactory);

        Map<String, Object> response = new HashMap<>();
        response.put("draw", Integer.parseInt(draw));
        response.put("recordsTotal", totalRecords);
        response.put("recordsFiltered", totalRecords);

        List<Map<String, Object>> data = new ArrayList<>();
        for (Employee emp : list) {
            Map<String, Object> row = new HashMap<>();
            row.put("id", emp.getId());
            row.put("employeeNo", emp.getEmployeeNo());
            row.put("name", emp.getName());
            row.put("deptCode", emp.getDeptCode());
            row.put("groupName", emp.getGroupName());
            row.put("factoryCode", emp.getFactoryCode());
            row.put("actions", "<a href='employee?action=edit&id=" + emp.getId() + "' class='btn btn-warning btn-sm'>Edit</a> "
                    + "<a href='employee?action=delete&id=" + emp.getId() + "' class='btn btn-danger btn-sm' onclick=\"return confirm('Yakin hapus?')\">Hapus</a>");
            data.add(row);
        }
        response.put("data", data);

        resp.setContentType("application/json");
        Gson gson = new Gson();
        resp.getWriter().write(gson.toJson(response));
    }
}