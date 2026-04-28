package com.app.model;

import com.app.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class EmployeeDAOImpl implements EmployeeDAO {

   @Override
    public void insert(Employee data) throws Exception {
        String sql = "INSERT INTO EMPLOYEE (EMPLOYEE_NO, NAME, DEPT_CODE, GROUP_NAME, FACTORY_CODE, CREATEDAT, UPDATEDAT) VALUES (?,?,?,?,?,?,?)";
            
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, data.getEmployeeNo());
            ps.setString(2, data.getName());
            ps.setString(3, data.getDeptCode());
            ps.setString(4, data.getGroupName());
            ps.setString(5, data.getFactoryCode());
            ps.setTimestamp(6, data.getCreatedAt());
            ps.setTimestamp(7, data.getUpdatedAt());
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Employee data) throws Exception {
        String sql = "UPDATE EMPLOYEE SET EMPLOYEE_NO=?, NAME=?, DEPT_CODE=?, GROUP_NAME=?, FACTORY_CODE=?, UPDATEDAT=? WHERE ID=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, data.getEmployeeNo());
            ps.setString(2, data.getName());
            ps.setString(3, data.getDeptCode());
            ps.setString(4, data.getGroupName());
            ps.setString(5, data.getFactoryCode());
            ps.setTimestamp(6, data.getUpdatedAt());
            ps.setLong(7, data.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(long id) throws Exception {
        String sql = "DELETE FROM EMPLOYEE WHERE ID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Employee findById(long id) throws Exception {
        String sql = "SELECT * FROM EMPLOYEE WHERE ID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSet(rs);
            }
        }
        return null;
    }

    // Di EmployeeDAOImpl
    @Override
    public List<Employee> findAll(String factoryCode) throws Exception {
        List<Employee> list = new ArrayList<>();
        String sql = "SELECT * FROM EMPLOYEE";
        if (factoryCode != null && !factoryCode.isEmpty()) {
            sql += " WHERE FACTORY_CODE = ? ORDER BY ID";
        } else {
            sql += " ORDER BY ID";
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (factoryCode != null && !factoryCode.isEmpty()) ps.setString(1, factoryCode);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapResultSet(rs));
        }
        return list;
    }
    
    @Override
    public List<Employee> findAll() throws Exception {
        return findAll(null);
    }

    private Employee mapResultSet(ResultSet rs) throws SQLException {
        Employee md = new Employee();
        md.setId(rs.getLong("ID"));
        md.setEmployeeNo(rs.getString("EMPLOYEE_NO"));
        md.setName(rs.getString("NAME"));
        md.setDeptCode(rs.getString("DEPT_CODE"));
        md.setGroupName(rs.getString("GROUP_NAME"));
        md.setCreatedAt(rs.getTimestamp("CREATEDAT"));
        md.setUpdatedAt(rs.getTimestamp("UPDATEDAT"));
        md.setFactoryCode(rs.getString("FACTORY_CODE"));
        return md;
    }
    
    @Override
    public List<Employee> findPaginated(int start, int length, String search, String orderColumn, String orderDir) throws Exception {
        List<Employee> list = new ArrayList<>();

        // Mapping kolom yang bisa di-order (sesuai dengan indeks di DataTables)
        String[] columnNames = {"ID", "EMPLOYEE_NO", "NAME", "DEPT_CODE", "GROUP_NAME", "FACTORY_CODE"};
        String orderBy = columnNames[Integer.parseInt(orderColumn)];
        String order = "ASC".equalsIgnoreCase(orderDir) ? "ASC" : "DESC";

        // Query dengan pagination Oracle (menggunakan ROWNUM atau OFFSET FETCH untuk Oracle 12c+)
        // Karena Oracle 10g, gunakan ROWNUM dengan subquery
        String sql = "SELECT * FROM (SELECT a.*, ROWNUM rnum FROM (SELECT * FROM EMPLOYEE";
        if (search != null && !search.trim().isEmpty()) {
            sql += " WHERE UPPER(EMPLOYEE_NO) LIKE UPPER(?) OR UPPER(NAME) LIKE UPPER(?)";
        }
        sql += " ORDER BY " + orderBy + " " + order + ") a WHERE ROWNUM <= ?) WHERE rnum > ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int paramIndex = 1;
            if (search != null && !search.trim().isEmpty()) {
                String searchPattern = "%" + search + "%";
                ps.setString(paramIndex++, searchPattern);
                ps.setString(paramIndex++, searchPattern);
            }
            ps.setInt(paramIndex++, start + length);
            ps.setInt(paramIndex++, start);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Employee emp = new Employee();
                emp.setId(rs.getLong("ID"));
                emp.setEmployeeNo(rs.getString("EMPLOYEE_NO"));
                emp.setName(rs.getString("NAME"));
                emp.setDeptCode(rs.getString("DEPT_CODE"));
                emp.setGroupName(rs.getString("GROUP_NAME"));
                emp.setFactoryCode(rs.getString("FACTORY_CODE"));
                emp.setCreatedAt(rs.getTimestamp("CREATEDAT"));
                emp.setUpdatedAt(rs.getTimestamp("UPDATEDAT"));
                list.add(emp);
            }
        }
        return list;
    }

    @Override
    public long countTotal(String search) throws Exception {
        String sql = "SELECT COUNT(*) FROM EMPLOYEE";
        if (search != null && !search.trim().isEmpty()) {
            sql += " WHERE UPPER(EMPLOYEE_NO) LIKE UPPER(?) OR UPPER(NAME) LIKE UPPER(?)";
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (search != null && !search.trim().isEmpty()) {
                String searchPattern = "%" + search + "%";
                ps.setString(1, searchPattern);
                ps.setString(2, searchPattern);
            }
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getLong(1);
        }
        return 0;
    }
    
    @Override
    public void updateFactoryCodeBatch(List<Long> ids, String factoryCode) throws Exception {
        String sql = "UPDATE EMPLOYEE SET FACTORY_CODE = ?, UPDATEDAT = ? WHERE ID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            conn.setAutoCommit(false);
            Timestamp now = new Timestamp(System.currentTimeMillis());
            for (Long id : ids) {
                ps.setString(1, factoryCode);
                ps.setTimestamp(2, now);
                ps.setLong(3, id);
                ps.addBatch();
            }
            ps.executeBatch();
            conn.commit();
        }
    }
    
    @Override
    public List<String> findDistinctFactoryCodes() throws Exception {
        List<String> list = new ArrayList<>();
        String sql = "SELECT DISTINCT FACTORY_CODE FROM EMPLOYEE WHERE FACTORY_CODE IS NOT NULL ORDER BY FACTORY_CODE";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(rs.getString("FACTORY_CODE"));
            }
        }
        return list;
    }
    
    @Override
    public List<Employee> findPaginated(int start, int length, String search, String orderColumn, String orderDir, String factoryCode) throws Exception {
        List<Employee> list = new ArrayList<>();
        String[] columnNames = {"ID", "EMPLOYEE_NO", "NAME", "DEPT_CODE", "GROUP_NAME", "FACTORY_CODE"};
        int colIndex = Integer.parseInt(orderColumn);
        String orderBy = colIndex >= 0 && colIndex < columnNames.length ? columnNames[colIndex] : "ID";
        String order = "ASC".equalsIgnoreCase(orderDir) ? "ASC" : "DESC";

        StringBuilder sql = new StringBuilder("SELECT * FROM (SELECT a.*, ROWNUM rnum FROM (SELECT * FROM EMPLOYEE");
        List<Object> params = new ArrayList<>();
        boolean hasWhere = false;

        // Search
        if (search != null && !search.trim().isEmpty()) {
            sql.append(" WHERE (UPPER(EMPLOYEE_NO) LIKE ? OR UPPER(NAME) LIKE ?)");
            params.add("%" + search.toUpperCase() + "%");
            params.add("%" + search.toUpperCase() + "%");
            hasWhere = true;
        }
        // Factory filter
        if (factoryCode != null && !factoryCode.trim().isEmpty()) {
            if (hasWhere) sql.append(" AND FACTORY_CODE = ?");
            else sql.append(" WHERE FACTORY_CODE = ?");
            params.add(factoryCode);
        }

        sql.append(" ORDER BY ").append(orderBy).append(" ").append(order).append(") a WHERE ROWNUM <= ?) WHERE rnum > ?");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            for (Object p : params) {
                if (p instanceof String) ps.setString(idx++, (String) p);
            }
            ps.setInt(idx++, start + length);
            ps.setInt(idx++, start);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        }
        return list;
    }

    @Override
    public long countTotal(String search, String factoryCode) throws Exception {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM EMPLOYEE");
        List<Object> params = new ArrayList<>();
        boolean hasWhere = false;
        if (search != null && !search.trim().isEmpty()) {
            sql.append(" WHERE (UPPER(EMPLOYEE_NO) LIKE ? OR UPPER(NAME) LIKE ?)");
            params.add("%" + search.toUpperCase() + "%");
            params.add("%" + search.toUpperCase() + "%");
            hasWhere = true;
        }
        if (factoryCode != null && !factoryCode.trim().isEmpty()) {
            if (hasWhere) sql.append(" AND FACTORY_CODE = ?");
            else sql.append(" WHERE FACTORY_CODE = ?");
            params.add(factoryCode);
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            for (Object p : params) {
                if (p instanceof String) ps.setString(idx++, (String) p);
            }
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getLong(1);
        }
        return 0;
    }
}