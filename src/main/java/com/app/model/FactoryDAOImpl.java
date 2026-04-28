package com.app.model;

import com.app.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FactoryDAOImpl implements FactoryDAO {

   @Override
    public void insert(Factory data) throws Exception {
        String sql = "INSERT INTO FACTORY (CODE, NAME, CREATEDAT, UPDATEDAT) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, data.getCode());
            ps.setString(2, data.getName());
            ps.setTimestamp(3, data.getCreatedAt());
            ps.setTimestamp(4, data.getUpdatedAt());
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Factory data) throws Exception {
        String sql = "UPDATE FACTORY SET CODE = ?, NAME = ?, UPDATEDAT = ? WHERE ID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, data.getCode());
            ps.setString(2, data.getName());
            ps.setTimestamp(3, data.getUpdatedAt());
            ps.setLong(4, data.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(long id) throws Exception {
        String sql = "DELETE FROM FACTORY WHERE ID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Factory findById(long id) throws Exception {
        String sql = "SELECT * FROM Factory WHERE ID = ?";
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

    @Override
    public List<Factory> findAll() throws Exception {
        List<Factory> list = new ArrayList<>();
        String sql = "SELECT * FROM Factory ORDER BY ID";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        }
        return list;
    }

    private Factory mapResultSet(ResultSet rs) throws SQLException {
        Factory md = new Factory();
        md.setId(rs.getLong("ID"));
        md.setCode(rs.getString("CODE"));
        md.setName(rs.getString("NAME"));
        md.setCreatedAt(rs.getTimestamp("CREATEDAT"));
        md.setUpdatedAt(rs.getTimestamp("UPDATEDAT"));
        return md;
    }
}