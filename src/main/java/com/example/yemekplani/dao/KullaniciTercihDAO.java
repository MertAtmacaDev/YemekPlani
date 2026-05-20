package com.example.yemekplani.dao;

import com.example.yemekplani.database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class KullaniciTercihDAO {
    public static int getOrCreateTercih() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT tercih_id FROM KullaniciTercihleri WHERE tercih_id = 1")) {
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("tercih_id");
            } else {
                try (PreparedStatement insertPs = conn.prepareStatement("INSERT INTO KullaniciTercihleri (tercih_id) VALUES (1)")) {
                    insertPs.executeUpdate();
                    return 1;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }
}

