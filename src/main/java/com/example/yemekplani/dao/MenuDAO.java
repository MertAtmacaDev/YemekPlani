package com.example.yemekplani.dao;

import com.example.yemekplani.database.DBConnection;
import com.example.yemekplani.model.Menu;
import com.example.yemekplani.model.Yemek;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MenuDAO {

    public void batchInsert(List<Menu> plan) {
        String sql = "INSERT INTO Menu (tarih, ana_yemek_id, corba_id, yan_yemek_id, tatli_id, tatil_mi) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Menu m : plan) {
                ps.setDate(1, Date.valueOf(m.getTarih()));
                if (m.isTatilMi()) {
                    ps.setNull(2, Types.INTEGER);
                    ps.setNull(3, Types.INTEGER);
                    ps.setNull(4, Types.INTEGER);
                    ps.setNull(5, Types.INTEGER);
                    ps.setBoolean(6, true);
                } else {
                    if (m.getAnaYemek() != null) {
                        ps.setInt(2, m.getAnaYemek().getYemekID());
                    } else {
                        ps.setNull(2, Types.INTEGER);
                    }

                    if (m.getCorba() != null) {
                        ps.setInt(3, m.getCorba().getYemekID());
                    } else {
                        ps.setNull(3, Types.INTEGER);
                    }

                    if (m.getYanYemek() != null) {
                        ps.setInt(4, m.getYanYemek().getYemekID());
                    } else {
                        ps.setNull(4, Types.INTEGER);
                    }

                    if (m.getTatli() != null) {
                        ps.setInt(5, m.getTatli().getYemekID());
                    } else {
                        ps.setNull(5, Types.INTEGER);
                    }

                    ps.setBoolean(6, false);
                }
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Menüler kaydedilirken hata oluştu", e);
        }
    }


    public List<Menu> findAll() {
        List<Menu> liste = new ArrayList<>();
        String sql = "SELECT m.menu_id, m.tarih, m.ana_yemek_id, m.corba_id, m.yan_yemek_id, m.tatli_id, m.tatil_mi, " +
                "y1.yemek_id as ay_id, y1.ad as ay_ad, y1.kategori as ay_kategori, y1.kalori as ay_kalori, y1.tarif as ay_tarif, " +
                "y2.yemek_id as c_id, y2.ad as c_ad, y2.kategori as c_kategori, y2.kalori as c_kalori, y2.tarif as c_tarif, " +
                "y3.yemek_id as yy_id, y3.ad as yy_ad, y3.kategori as yy_kategori, y3.kalori as yy_kalori, y3.tarif as yy_tarif, " +
                "y4.yemek_id as t_id, y4.ad as t_ad, y4.kategori as t_kategori, y4.kalori as t_kalori, y4.tarif as t_tarif " +
                "FROM Menu m " +
                "LEFT JOIN Yemekler y1 ON m.ana_yemek_id = y1.yemek_id " +
                "LEFT JOIN Yemekler y2 ON m.corba_id = y2.yemek_id " +
                "LEFT JOIN Yemekler y3 ON m.yan_yemek_id = y3.yemek_id " +
                "LEFT JOIN Yemekler y4 ON m.tatli_id = y4.yemek_id " +
                "ORDER BY m.tarih";

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Menu m = new Menu();
                m.setMenuId(rs.getInt("menu_id"));
                m.setTarih(rs.getDate("tarih").toLocalDate());
                m.setTatilMi(rs.getBoolean("tatil_mi"));

                if (!m.isTatilMi()) {
                    if (rs.getInt("ana_yemek_id") != 0) {
                        Yemek anaYemek = new Yemek();
                        anaYemek.setYemekID(rs.getInt("ay_id"));
                        anaYemek.setAd(rs.getString("ay_ad"));
                        anaYemek.setKategori(rs.getString("ay_kategori"));
                        anaYemek.setKalori(rs.getInt("ay_kalori"));
                        anaYemek.setTarif(rs.getString("ay_tarif"));
                        m.setAnaYemek(anaYemek);
                    }

                    int corbaId = rs.getInt("corba_id");
                    if (!rs.wasNull()) {
                        Yemek corba = new Yemek();
                        corba.setYemekID(rs.getInt("c_id"));
                        corba.setAd(rs.getString("c_ad"));
                        corba.setKategori(rs.getString("c_kategori"));
                        corba.setKalori(rs.getInt("c_kalori"));
                        corba.setTarif(rs.getString("c_tarif"));
                        m.setCorba(corba);
                    }

                    int yanYemekId = rs.getInt("yan_yemek_id");
                    if (!rs.wasNull()) {
                        Yemek yanYemek = new Yemek();
                        yanYemek.setYemekID(rs.getInt("yy_id"));
                        yanYemek.setAd(rs.getString("yy_ad"));
                        yanYemek.setKategori(rs.getString("yy_kategori"));
                        yanYemek.setKalori(rs.getInt("yy_kalori"));
                        yanYemek.setTarif(rs.getString("yy_tarif"));
                        m.setYanYemek(yanYemek);
                    }

                    int tatliId = rs.getInt("tatli_id");
                    if (!rs.wasNull()) {
                        Yemek tatli = new Yemek();
                        tatli.setYemekID(rs.getInt("t_id"));
                        tatli.setAd(rs.getString("t_ad"));
                        tatli.setKategori(rs.getString("t_kategori"));
                        tatli.setKalori(rs.getInt("t_kalori"));
                        tatli.setTarif(rs.getString("t_tarif"));
                        m.setTatli(tatli);
                    }
                }
                liste.add(m);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return liste;
    }

    public Menu findById(int menuId) {
        String sql = "SELECT m.menu_id, m.tarih, m.ana_yemek_id, m.corba_id, m.yan_yemek_id, m.tatli_id, m.tatil_mi, " +
                "y1.yemek_id as ay_id, y1.ad as ay_ad, y1.kategori as ay_kategori, y1.kalori as ay_kalori, y1.tarif as ay_tarif, " +
                "y2.yemek_id as c_id, y2.ad as c_ad, y2.kategori as c_kategori, y2.kalori as c_kalori, y2.tarif as c_tarif, " +
                "y3.yemek_id as yy_id, y3.ad as yy_ad, y3.kategori as yy_kategori, y3.kalori as yy_kalori, y3.tarif as yy_tarif, " +
                "y4.yemek_id as t_id, y4.ad as t_ad, y4.kategori as t_kategori, y4.kalori as t_kalori, y4.tarif as t_tarif " +
                "FROM Menu m " +
                "LEFT JOIN Yemekler y1 ON m.ana_yemek_id = y1.yemek_id " +
                "LEFT JOIN Yemekler y2 ON m.corba_id = y2.yemek_id " +
                "LEFT JOIN Yemekler y3 ON m.yan_yemek_id = y3.yemek_id " +
                "LEFT JOIN Yemekler y4 ON m.tatli_id = y4.yemek_id " +
                "WHERE m.menu_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, menuId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Menu m = new Menu();
                    m.setMenuId(rs.getInt("menu_id"));
                    m.setTarih(rs.getDate("tarih").toLocalDate());
                    m.setTatilMi(rs.getBoolean("tatil_mi"));

                    if (!m.isTatilMi()) {
                        if (rs.getInt("ana_yemek_id") != 0) {
                            Yemek anaYemek = new Yemek();
                            anaYemek.setYemekID(rs.getInt("ay_id"));
                            anaYemek.setAd(rs.getString("ay_ad"));
                            anaYemek.setKategori(rs.getString("ay_kategori"));
                            anaYemek.setKalori(rs.getInt("ay_kalori"));
                            anaYemek.setTarif(rs.getString("ay_tarif"));
                            m.setAnaYemek(anaYemek);
                        }

                        int corbaId = rs.getInt("corba_id");
                        if (!rs.wasNull()) {
                            Yemek corba = new Yemek();
                            corba.setYemekID(rs.getInt("c_id"));
                            corba.setAd(rs.getString("c_ad"));
                            corba.setKategori(rs.getString("c_kategori"));
                            corba.setKalori(rs.getInt("c_kalori"));
                            corba.setTarif(rs.getString("c_tarif"));
                            m.setCorba(corba);
                        }

                        int yanYemekId = rs.getInt("yan_yemek_id");
                        if (!rs.wasNull()) {
                            Yemek yanYemek = new Yemek();
                            yanYemek.setYemekID(rs.getInt("yy_id"));
                            yanYemek.setAd(rs.getString("yy_ad"));
                            yanYemek.setKategori(rs.getString("yy_kategori"));
                            yanYemek.setKalori(rs.getInt("yy_kalori"));
                            yanYemek.setTarif(rs.getString("yy_tarif"));
                            m.setYanYemek(yanYemek);
                        }

                        int tatliId = rs.getInt("tatli_id");
                        if (!rs.wasNull()) {
                            Yemek tatli = new Yemek();
                            tatli.setYemekID(rs.getInt("t_id"));
                            tatli.setAd(rs.getString("t_ad"));
                            tatli.setKategori(rs.getString("t_kategori"));
                            tatli.setKalori(rs.getInt("t_kalori"));
                            tatli.setTarif(rs.getString("t_tarif"));
                            m.setTatli(tatli);
                        }
                    }
                    return m;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void updateTatilDurumu(int menuId, boolean tatilMi) {
        String sql = "UPDATE Menu SET tatil_mi = ? WHERE menu_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, tatilMi);
            ps.setInt(2, menuId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean update(Menu menu) {
        String sql = "UPDATE Menu SET tarih = ?, ana_yemek_id = ?, corba_id = ?, yan_yemek_id = ?, tatli_id = ?, tatil_mi = ? WHERE menu_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(menu.getTarih()));

            if (menu.isTatilMi()) {
                ps.setNull(2, Types.INTEGER);
                ps.setNull(3, Types.INTEGER);
                ps.setNull(4, Types.INTEGER);
                ps.setNull(5, Types.INTEGER);
                ps.setBoolean(6, true);
            } else {
                ps.setInt(2, menu.getAnaYemekId());

                if (menu.getCorbaId() != -1) {
                    ps.setInt(3, menu.getCorbaId());
                } else {
                    ps.setNull(3, Types.INTEGER);
                }

                if (menu.getYanYemekId() != -1) {
                    ps.setInt(4, menu.getYanYemekId());
                } else {
                    ps.setNull(4, Types.INTEGER);
                }

                if (menu.getTatliId() != -1) {
                    ps.setInt(5, menu.getTatliId());
                } else {
                    ps.setNull(5, Types.INTEGER);
                }

                ps.setBoolean(6, false);
            }

            ps.setInt(7, menu.getMenuId());
            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Menu> findByDateRange(LocalDate startDate, LocalDate endDate) {
        List<Menu> liste = new ArrayList<>();
        String sql = "SELECT m.menu_id, m.tarih, m.ana_yemek_id, m.corba_id, m.yan_yemek_id, m.tatli_id, m.tatil_mi, " +
                "y1.yemek_id as ay_id, y1.ad as ay_ad, y1.kategori as ay_kategori, y1.kalori as ay_kalori, y1.tarif as ay_tarif, " +
                "y2.yemek_id as c_id, y2.ad as c_ad, y2.kategori as c_kategori, y2.kalori as c_kalori, y2.tarif as c_tarif, " +
                "y3.yemek_id as yy_id, y3.ad as yy_ad, y3.kategori as yy_kategori, y3.kalori as yy_kalori, y3.tarif as yy_tarif, " +
                "y4.yemek_id as t_id, y4.ad as t_ad, y4.kategori as t_kategori, y4.kalori as t_kalori, y4.tarif as t_tarif " +
                "FROM Menu m " +
                "LEFT JOIN Yemekler y1 ON m.ana_yemek_id = y1.yemek_id " +
                "LEFT JOIN Yemekler y2 ON m.corba_id = y2.yemek_id " +
                "LEFT JOIN Yemekler y3 ON m.yan_yemek_id = y3.yemek_id " +
                "LEFT JOIN Yemekler y4 ON m.tatli_id = y4.yemek_id " +
                "WHERE m.tarih BETWEEN ? AND ? " +
                "ORDER BY m.tarih";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(startDate));
            ps.setDate(2, Date.valueOf(endDate));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Menu m = new Menu();
                    m.setMenuId(rs.getInt("menu_id"));
                    m.setTarih(rs.getDate("tarih").toLocalDate());
                    m.setTatilMi(rs.getBoolean("tatil_mi"));

                    if (!m.isTatilMi()) {
                        if (rs.getInt("ana_yemek_id") != 0) {
                            Yemek anaYemek = new Yemek();
                            anaYemek.setYemekID(rs.getInt("ay_id"));
                            anaYemek.setAd(rs.getString("ay_ad"));
                            anaYemek.setKategori(rs.getString("ay_kategori"));
                            anaYemek.setKalori(rs.getInt("ay_kalori"));
                            anaYemek.setTarif(rs.getString("ay_tarif"));
                            m.setAnaYemek(anaYemek);
                        }

                        int corbaId = rs.getInt("corba_id");
                        if (!rs.wasNull()) {
                            Yemek corba = new Yemek();
                            corba.setYemekID(rs.getInt("c_id"));
                            corba.setAd(rs.getString("c_ad"));
                            corba.setKategori(rs.getString("c_kategori"));
                            corba.setKalori(rs.getInt("c_kalori"));
                            corba.setTarif(rs.getString("c_tarif"));
                            m.setCorba(corba);
                        }

                        int yanYemekId = rs.getInt("yan_yemek_id");
                        if (!rs.wasNull()) {
                            Yemek yanYemek = new Yemek();
                            yanYemek.setYemekID(rs.getInt("yy_id"));
                            yanYemek.setAd(rs.getString("yy_ad"));
                            yanYemek.setKategori(rs.getString("yy_kategori"));
                            yanYemek.setKalori(rs.getInt("yy_kalori"));
                            yanYemek.setTarif(rs.getString("yy_tarif"));
                            m.setYanYemek(yanYemek);
                        }

                        int tatliId = rs.getInt("tatli_id");
                        if (!rs.wasNull()) {
                            Yemek tatli = new Yemek();
                            tatli.setYemekID(rs.getInt("t_id"));
                            tatli.setAd(rs.getString("t_ad"));
                            tatli.setKategori(rs.getString("t_kategori"));
                            tatli.setKalori(rs.getInt("t_kalori"));
                            tatli.setTarif(rs.getString("t_tarif"));
                            m.setTatli(tatli);
                        }
                    }
                    liste.add(m);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return liste;
    }

    public boolean delete(int menuId) {
        String sql = "DELETE FROM Menu WHERE menu_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, menuId);
            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Menu findByDate(LocalDate date) {
        String sql = "SELECT m.menu_id, m.tarih, m.ana_yemek_id, m.corba_id, m.yan_yemek_id, m.tatli_id, m.tatil_mi, " +
                "y1.yemek_id as ay_id, y1.ad as ay_ad, y1.kategori as ay_kategori, y1.kalori as ay_kalori, y1.tarif as ay_tarif, " +
                "y2.yemek_id as c_id, y2.ad as c_ad, y2.kategori as c_kategori, y2.kalori as c_kalori, y2.tarif as c_tarif, " +
                "y3.yemek_id as yy_id, y3.ad as yy_ad, y3.kategori as yy_kategori, y3.kalori as yy_kalori, y3.tarif as yy_tarif, " +
                "y4.yemek_id as t_id, y4.ad as t_ad, y4.kategori as t_kategori, y4.kalori as t_kalori, y4.tarif as t_tarif " +
                "FROM Menu m " +
                "LEFT JOIN Yemekler y1 ON m.ana_yemek_id = y1.yemek_id " +
                "LEFT JOIN Yemekler y2 ON m.corba_id = y2.yemek_id " +
                "LEFT JOIN Yemekler y3 ON m.yan_yemek_id = y3.yemek_id " +
                "LEFT JOIN Yemekler y4 ON m.tatli_id = y4.yemek_id " +
                "WHERE m.tarih = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Menu m = new Menu();
                    m.setMenuId(rs.getInt("menu_id"));
                    m.setTarih(rs.getDate("tarih").toLocalDate());
                    m.setTatilMi(rs.getBoolean("tatil_mi"));

                    if (!m.isTatilMi()) {
                        if (rs.getInt("ana_yemek_id") != 0) {
                            Yemek anaYemek = new Yemek();
                            anaYemek.setYemekID(rs.getInt("ay_id"));
                            anaYemek.setAd(rs.getString("ay_ad"));
                            anaYemek.setKategori(rs.getString("ay_kategori"));
                            anaYemek.setKalori(rs.getInt("ay_kalori"));
                            anaYemek.setTarif(rs.getString("ay_tarif"));
                            m.setAnaYemek(anaYemek);
                        }

                        int corbaId = rs.getInt("corba_id");
                        if (!rs.wasNull()) {
                            Yemek corba = new Yemek();
                            corba.setYemekID(rs.getInt("c_id"));
                            corba.setAd(rs.getString("c_ad"));
                            corba.setKategori(rs.getString("c_kategori"));
                            corba.setKalori(rs.getInt("c_kalori"));
                            corba.setTarif(rs.getString("c_tarif"));
                            m.setCorba(corba);
                        }

                        int yanYemekId = rs.getInt("yan_yemek_id");
                        if (!rs.wasNull()) {
                            Yemek yanYemek = new Yemek();
                            yanYemek.setYemekID(rs.getInt("yy_id"));
                            yanYemek.setAd(rs.getString("yy_ad"));
                            yanYemek.setKategori(rs.getString("yy_kategori"));
                            yanYemek.setKalori(rs.getInt("yy_kalori"));
                            yanYemek.setTarif(rs.getString("yy_tarif"));
                            m.setYanYemek(yanYemek);
                        }

                        int tatliId = rs.getInt("tatli_id");
                        if (!rs.wasNull()) {
                            Yemek tatli = new Yemek();
                            tatli.setYemekID(rs.getInt("t_id"));
                            tatli.setAd(rs.getString("t_ad"));
                            tatli.setKategori(rs.getString("t_kategori"));
                            tatli.setKalori(rs.getInt("t_kalori"));
                            tatli.setTarif(rs.getString("t_tarif"));
                            m.setTatli(tatli);
                        }
                    }
                    return m;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}

