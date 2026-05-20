package com.example.yemekplani.dao;

import com.example.yemekplani.database.DBConnection;
import java.sql.*;
import java.util.HashSet;
import java.util.Set;

public class EngellenenYemekDAO {

    public Set<Integer> findByTercih(int tercihId) {
        Set<Integer> ids = new HashSet<>();
        String sql = "SELECT yemek_id FROM EngellenenYemek WHERE tercih_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, tercihId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) ids.add(rs.getInt("yemek_id"));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ids;
    }

    public void insert(int tercihId, int yemekId) {
        String sql = "INSERT INTO EngellenenYemek (tercih_id, yemek_id) VALUES (?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, tercihId);
            ps.setInt(2, yemekId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void batchInsert(int tercihId, Set<Integer> yemekIds) {
        String sql = "INSERT INTO EngellenenYemek (tercih_id, yemek_id) VALUES (?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int id : yemekIds) {
                ps.setInt(1, tercihId);
                ps.setInt(2, id);
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void delete(int tercihId, int yemekId) {
        String sql = "DELETE FROM EngellenenYemek WHERE tercih_id=? AND yemek_id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, tercihId);
            ps.setInt(2, yemekId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

