package com.example.yemekplani.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public final class DBConnection {
    private static final String URL = "jdbc:h2:./yemekplanlama;DB_CLOSE_DELAY=-1;AUTO_SERVER=TRUE";
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    static {
        try {
            initDatabase();
            System.out.println("Veritabanı başarıyla başlatıldı.");
        } catch (SQLException e) {
            System.err.println("Veritabanı başlatılırken hata oluştu: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private static void initDatabase() throws SQLException {
        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false); // Transaction başlat

            try {
                createTables(conn);

                if (isFirstInstallation(conn)) {
                    System.out.println("İlk kurulum tespit edildi, örnek veriler ekleniyor...");
                    insertSampleData(conn);
                    markInstallationCompleted(conn);
                    System.out.println("Örnek veriler başarıyla eklendi ve kurulum tamamlandı.");
                } else {
                    System.out.println("Uygulama daha önce kurulmuş, örnek veriler atlanıyor.");
                }

                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw new SQLException("Veritabanı başlatılamadı: " + e.getMessage(), e);
            }
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                try {
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("Connection kapatılırken hata: " + e.getMessage());
                }
            }
        }
    }

    private static void createTables(Connection conn) throws IOException, SQLException {
        String schema = new String(
                DBConnection.class.getResourceAsStream("/schema-h2.sql").readAllBytes(),
                StandardCharsets.UTF_8
        );

        String[] commands = schema.split(";");
        for (String command : commands) {
            if (command.trim().length() > 0) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute(command);
                } catch (SQLException e) {
                    if (!isTableExistsError(e) && !isConstraintError(e)) {
                        throw e;
                    }
                }
            }
        }
        System.out.println("Veritabanı tabloları başarıyla oluşturuldu.");
    }

    private static boolean isFirstInstallation(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM KurulumDurumu")) {
            if (!rs.next() || rs.getInt(1) == 0) {
                try (Statement stmt2 = conn.createStatement();
                     ResultSet rs2 = stmt2.executeQuery("SELECT COUNT(*) FROM KullaniciTercihleri")) {
                    return !rs2.next() || rs2.getInt(1) == 0;
                }
            }
            return false;
        }
    }

    private static void insertSampleData(Connection conn) throws IOException, SQLException {
        String sampleData = new String(
                DBConnection.class.getResourceAsStream("/sample-data.sql").readAllBytes(),
                StandardCharsets.UTF_8
        );

        String[] commands = sampleData.split(";");
        for (String command : commands) {
            if (command.trim().length() > 0) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute(command);
                } catch (SQLException e) {
                    // Primary key violation veya unique index violation hatalarını görmezden gel
                    if (!isPrimaryKeyViolation(e) && !isUniqueIndexViolation(e)) {
                        throw e;
                    }
                }
            }
        }
    }

    private static void markInstallationCompleted(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO KurulumDurumu (id) VALUES (1)");
        }
    }

    // Hata kontrol metodları
    private static boolean isTableExistsError(SQLException e) {
        return e.getMessage().contains("Table") && e.getMessage().contains("already exists");
    }

    private static boolean isConstraintError(SQLException e) {
        return e.getMessage().contains("Constraint") || e.getMessage().contains("already exists");
    }

    private static boolean isPrimaryKeyViolation(SQLException e) {
        return e.getMessage().contains("Primary key") || e.getMessage().contains("primary key violation");
    }

    private static boolean isUniqueIndexViolation(SQLException e) {
        return e.getMessage().contains("Unique index") || e.getMessage().contains("unique index violation");
    }

    public static void main(String[] args) throws SQLException {
        try (Connection c = getConnection()) {
            System.out.println("H2 Veritabanı bağlantısı başarılı!");
        }
    }
}


