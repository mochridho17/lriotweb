package com.app.model;

import com.app.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DeviceDAOImpl implements DeviceDAO {

   @Override
    public void insert(Device data) throws Exception {
        String sql = "INSERT INTO DEVICE (NAME, IP, PORT, STATUS, CREATEDAT, UPDATEDAT) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, data.getName());
            ps.setString(2, data.getIp());
            ps.setInt(3, data.getPort());
            ps.setString(4, data.getStatus());
            ps.setTimestamp(5, data.getCreatedAt());
            ps.setTimestamp(6, data.getUpdatedAt());
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Device data) throws Exception {
        String sql = "UPDATE DEVICE SET NAME = ?, IP = ?, PORT = ?, STATUS = ?, UPDATEDAT = ? WHERE ID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, data.getName());
            ps.setString(2, data.getIp());
            ps.setInt(3, data.getPort());
            ps.setString(4, data.getStatus());
            ps.setTimestamp(5, data.getUpdatedAt());
            ps.setLong(6, data.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(long id) throws Exception {
        String sql = "DELETE FROM DEVICE WHERE ID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Device findById(long id) throws Exception {
        String sql = "SELECT * FROM DEVICE WHERE ID = ?";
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
    public List<Device> findAll() throws Exception {
        List<Device> list = new ArrayList<>();
        String sql = "SELECT * FROM DEVICE ORDER BY ID";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        }
        return list;
    }

    private Device mapResultSet(ResultSet rs) throws SQLException {
        Device md = new Device();
        md.setId(rs.getLong("ID"));
        md.setName(rs.getString("NAME"));
        md.setIp(rs.getString("IP"));
        md.setPort(rs.getInt("PORT"));
        md.setStatus(rs.getString("STATUS"));
        md.setCreatedAt(rs.getTimestamp("CREATEDAT"));
        md.setUpdatedAt(rs.getTimestamp("UPDATEDAT"));
        return md;
    }
}