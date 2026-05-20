package com.example.yemekplani.dao;

import com.example.yemekplani.database.DBConnection;
import com.example.yemekplani.model.Yemek;
import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class YemekDAO {

    public List<Yemek> findAll() {
        List<Yemek> liste = new ArrayList<>();
        String sql = "SELECT yemek_id, ad, kategori, kalori, tarif FROM Yemekler ORDER BY ad";

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                liste.add(mapResultSetToYemek(rs));
            }

        } catch (SQLException e) {
            System.err.println("findAll hatası: " + e.getMessage());
            e.printStackTrace();
        }

        return liste;
    }

    public Yemek findById(int id) {
        String sql = "SELECT yemek_id, ad, kategori, kalori, tarif FROM Yemekler WHERE yemek_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToYemek(rs);
                }
            }

        } catch (SQLException e) {
            System.err.println("findById hatası: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    public List<Yemek> findByKategori(String kategori) {
        List<Yemek> liste = new ArrayList<>();
        String sql = "SELECT yemek_id, ad, kategori, kalori, tarif FROM Yemekler WHERE kategori = ? ORDER BY ad";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kategori);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(mapResultSetToYemek(rs));
                }
            }

        } catch (SQLException e) {
            System.err.println("findByKategori hatası: " + e.getMessage());
            e.printStackTrace();
        }

        return liste;
    }

    public int insert(Yemek yemek) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            String sql = "INSERT INTO Yemekler (ad, kategori, kalori, tarif) VALUES (?, ?, ?, ?)";

            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, yemek.getAd());
                ps.setString(2, yemek.getKategori());
                ps.setInt(3, yemek.getKalori());
                ps.setString(4, yemek.getTarif());

                int affectedRows = ps.executeUpdate();

                if (affectedRows == 0) {
                    throw new SQLException("Yemek eklenemedi, hiçbir satır etkilenmedi.");
                }

                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int generatedId = generatedKeys.getInt(1);
                        yemek.setYemekID(generatedId);
                        conn.commit();
                        return generatedId;
                    } else {
                        throw new SQLException("Yemek eklendi ancak ID alınamadı.");
                    }
                }
            }

        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
                System.err.println("Rollback hatası: " + ex.getMessage());
            }
            System.err.println("insert hatası: " + e.getMessage());
            e.printStackTrace();
            return -1;
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                System.err.println("Connection kapatma hatası: " + e.getMessage());
            }
        }
    }

    public boolean update(Yemek yemek) {
        String sql = "UPDATE Yemekler SET ad = ?, kategori = ?, kalori = ?, tarif = ? WHERE yemek_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, yemek.getAd());
            ps.setString(2, yemek.getKategori());
            ps.setInt(3, yemek.getKalori());
            ps.setString(4, yemek.getTarif());
            ps.setInt(5, yemek.getYemekID());

            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            System.err.println("update hatası: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public void delete(Set<Integer> yemekIds) {
        if (yemekIds == null || yemekIds.isEmpty()) {
            return;
        }

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            updateMenuTable(conn, yemekIds);

            String sql = "DELETE FROM Yemekler WHERE yemek_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                for (Integer yemekId : yemekIds) {
                    ps.setInt(1, yemekId);
                    ps.addBatch();
                }

                int[] results = ps.executeBatch();

                for (int result : results) {
                    if (result == 0) {
                        throw new SQLException("Bazı yemekler silinemedi");
                    }
                }

                conn.commit();

            }

        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
                System.err.println("Rollback hatası: " + ex.getMessage());
            }
            System.err.println("delete hatası: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Yemek silinemedi", e);
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                System.err.println("Connection kapatma hatası: " + e.getMessage());
            }
        }
    }

    private void updateMenuTable(Connection conn, Set<Integer> yemekIds) throws SQLException {
        String deleteSql = "DELETE FROM Menu WHERE ana_yemek_id = ? OR corba_id = ? OR yan_yemek_id = ? OR tatli_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(deleteSql)) {
            for (Integer yemekId : yemekIds) {
                ps.setInt(1, yemekId);
                ps.setInt(2, yemekId);
                ps.setInt(3, yemekId);
                ps.setInt(4, yemekId);
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (SQLException e) {
            System.err.println("updateMenuTable hatası: " + e.getMessage());
            throw e;
        }
    }

    private Yemek mapResultSetToYemek(ResultSet rs) throws SQLException {
        Yemek y = new Yemek();
        y.setYemekID(rs.getInt("yemek_id"));
        y.setAd(rs.getString("ad"));
        y.setKategori(rs.getString("kategori"));
        y.setKalori(rs.getInt("kalori"));
        y.setTarif(rs.getString("tarif"));
        return y;
    }
}


