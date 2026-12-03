package library;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Kelas utilitas untuk mengelola koneksi ke basis data PostgreSQL.
 * Setiap pemanggilan getConnection() menghasilkan koneksi baru.
 */
public class KoneksiDB {

    private static final String URL = "jdbc:postgresql://localhost:5432/amane_store_v4(v3)";
    private static final String USER = "postgres";
    private static final String PASSWORD = "mboh maneh iki";

    private KoneksiDB() {
        // mencegah pembuatan objek, kelas ini hanya berisi metode static
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void tutupKoneksi(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("Gagal menutup koneksi: " + e.getMessage());
            }
        }
    }

    public static boolean testKoneksi() {
        try (Connection conn = getConnection()) {
            System.out.println("Koneksi berhasil! Database: "
                    + conn.getMetaData().getDatabaseProductName() + " "
                    + conn.getMetaData().getDatabaseProductVersion());
            return true;
        } catch (SQLException e) {
            System.err.println("Koneksi GAGAL: " + e.getMessage());
            return false;
        }
    }
}