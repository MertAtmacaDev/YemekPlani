package com.example.yemekplani.dao;

import com.example.yemekplani.database.DBConnection;

import java.sql.*;
import java.time.DayOfWeek;
import java.util.*;

public class KullaniciGunKuraliDAO {

    public Map<String, Set<String>> findMapByTercih(int tercihId) {
        Map<String, Set<String>> map = new HashMap<>();
        String sql = "SELECT gun_adi, kategori FROM KullaniciGunKurali WHERE tercih_id = ?";
        try (var conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tercihId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String day      = rs.getString("gun_adi");
                String category = rs.getString("kategori");
                map.computeIfAbsent(day, k -> new HashSet<>()).add(category);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    public void insert(int tercihId, String day, String category) {
        String sql = "INSERT INTO KullaniciGunKurali (tercih_id, gun_adi, kategori) VALUES (?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, tercihId);
            ps.setString(2, day);
            ps.setString(3, category);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Kural eklenemedi: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void insertOrUpdate(int tercihId, String day, String category){
        delete(tercihId,day);

        insert(tercihId, day, category);
    }

    public void delete(int tercihId, String day){
        String sql ="DELETE FROM KullaniciGunKurali where tercih_id = ? AND gun_adi = ?";
        try(var conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setInt(1, tercihId);
            ps.setString(2, day);
            ps.executeUpdate();
        } catch (SQLException e){
            e.printStackTrace();
        }
    }

    public void deleteAll(int tercihId) {
        String sql = "DELETE FROM KullaniciGunKurali WHERE tercih_id = ?";
        try (var conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tercihId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

