package com.app;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class TestConnection {
    public static void main(String[] args) {
        String url = "jdbc:oracle:thin:@localhost:1521:XE";
        String user = "SYSTEM";
        String password = "system2026"; // ganti dengan password asli

        try {
            // Load driver secara eksplisit (penting untuk Oracle 10g)
            Class.forName("oracle.jdbc.OracleDriver");
            
            try (Connection conn = DriverManager.getConnection(url, user, password)) {
                System.out.println("✅ Koneksi BERHASIL!");
                System.out.println("Database version: " + conn.getMetaData().getDatabaseProductVersion());
            }
        } catch (ClassNotFoundException e) {
            System.err.println("❌ Driver JDBC Oracle tidak ditemukan!");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("❌ Koneksi GAGAL!");
            e.printStackTrace();
        }
    }
}