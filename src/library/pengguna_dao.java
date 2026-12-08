package library;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.users;

import java.util.ArrayList;
import java.util.List;
import model.admin_info;

public class pengguna_dao {

    public users login(String nama, String password) throws autentikasi_exception {
        // Fungsi di database mengembalikan 1 baris:
        // success, message, user_id, nama, role
        String sql = "SELECT * FROM public.login_user(?, ?)";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nama);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new autentikasi_exception("Login gagal.");
                }

                // Gagal: tampilkan pesan dari database
                // ("Nama pengguna tidak ditemukan", "Password salah", "Akun tidak aktif")
                if (!rs.getBoolean("success")) {
                    throw new autentikasi_exception(rs.getString("message"));
                }

                return new users(
                        rs.getLong("user_id"),
                        rs.getString("nama"),
                        rs.getString("role"));
            }

        } catch (SQLException e) {
            e.printStackTrace(); // lihat penyebab asli di jendela Output NetBeans
            throw new autentikasi_exception("Kesalahan database: " + e.getMessage(), e);
        }
    }
    
    public void daftar(String nama, String email, String password) throws autentikasi_exception {
        String sql = "SELECT * FROM public.register_user(?, ?, ?)";
        
        try
        (Connection conn = KoneksiDB.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
        
        ps.setString(1, nama);
        ps.setString(2, email);
        ps.setString(3, password);
        
        try
            (ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) {
                throw new autentikasi_exception("Pendaftaran gagal.");
            }
            if (!rs.getBoolean("success")) {
                throw new autentikasi_exception(rs.getString("message"));
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
        throw new autentikasi_exception("Kesalahan database: " + e.getMessage(), e);
    }
    }
    
    
    
    // ============================================================
    // TAMBAHKAN POTONGAN DI BAWAH INI KE DALAM library/pengguna_dao.java
    // yang sudah ada. Jangan timpa seluruh file; login() yang sudah
    // berjalan harus tetap ada.
    // ============================================================
    public void ubahPassword(long idUser, String passwordLama, String passwordBaru) throws autentikasi_exception {
        String sql = "SELECT * FROM public.change_password(?, ?, ?)";
        try (
                Connection conn = KoneksiDB.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)
                ) {
            ps.setLong(1, idUser);
            ps.setString(2, passwordLama);
            ps.setString(3, passwordBaru);
            try (
                    ResultSet rs = ps.executeQuery()
                    ) {
                if (!rs.next()) {
                    throw new autentikasi_exception("GAGAL MENGUBAH PASSWORD!");
                }
                if (!rs.getBoolean("success")) {
                    throw new autentikasi_exception(rs.getString("message"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new autentikasi_exception("KESALAHAN DATABASE! " + e.getMessage(), e);
        }
    }
    
    
    
    // ============================================================
    // TAMBAHKAN POTONGAN DI BAWAH INI KE DALAM library/pengguna_dao.java
    // yang sudah ada. Jangan timpa seluruh file.
    // ============================================================
    public void tambahAdmin(String nama, String email, String password) throws autentikasi_exception {
        String sql = "SELECT * FROM public.tambah_admin(?, ?, ?)";

        try (Connection conn = KoneksiDB.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nama);
            ps.setString(2, email);
            ps.setString(3, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new autentikasi_exception("Gagal menambah admin.");
                }
                if (!rs.getBoolean("success")) {
                    throw new autentikasi_exception(rs.getString("message"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new autentikasi_exception("Kesalahan database: " + e.getMessage(), e);
        }
    }
    
    
    
    public List<admin_info> ambilSemuaAdmin() throws SQLException {
        String sql = "SELECT user_id, nama, email, sts_aktif FROM public.users "
                + "WHERE role = 'ADMIN' ORDER BY nama";

        List<admin_info> daftar = new ArrayList<admin_info>();

        try (Connection conn = KoneksiDB.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                daftar.add(new admin_info(
                        rs.getLong("user_id"),
                        rs.getString("nama"),
                        rs.getString("email"),
                        rs.getString("sts_aktif")
                ));
            }
        }
        return daftar;
    }
    
    
    
    public void ubahStatusAdmin(long userId, String statusBaru, long pelakuId) throws autentikasi_exception {
        String sql = "SELECT * FROM public.set_status_admin(?, ?, ?)";

        try (Connection conn = KoneksiDB.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);
            ps.setString(2, statusBaru);
            ps.setLong(3, pelakuId);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new autentikasi_exception("Gagal mengubah status admin.");
                }
                if (!rs.getBoolean("success")) {
                    throw new autentikasi_exception(rs.getString("message"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new autentikasi_exception("Kesalahan database: " + e.getMessage(), e);
        }
    }
}