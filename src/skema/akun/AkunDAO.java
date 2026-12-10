package skema.akun;

import Utils.AutentikasiException;
import Utils.KoneksiDatabase;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.Akun;

public class AkunDAO {

    // =========================================
    // LOGIN
    // =========================================
    public Akun login(String nama, String password)
            throws AutentikasiException {

        String sql = "SELECT * FROM public.login_user(?, ?)";

        try (Connection conn = KoneksiDatabase.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nama);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    boolean success = rs.getBoolean("success");

                    if (!success) {
                        throw new AutentikasiException(
                                rs.getString("message")
                        );
                    }

                    Long idPengguna = rs.getLong("user_id");
                    String namaPengguna = rs.getString("nama");
                    String role = rs.getString("role");

                    return new Akun(
                            idPengguna,
                            namaPengguna,
                            role
                    );
                }

                throw new AutentikasiException("Login gagal.");
            }

        } catch (SQLException e) {
            e.printStackTrace();

            throw new AutentikasiException(
                    "Kesalahan koneksi database.", e
            );
        }
    }

    // =========================================
    // REGISTER CUSTOMER
    // =========================================
    public void registerAccount(
            String nama,
            String email,
            String password
    ) throws AutentikasiException {

        String cekSql
                = "SELECT "
                + "EXISTS (SELECT 1 FROM public.users WHERE LOWER(nama) = LOWER(?)) AS nama_ada, "
                + "EXISTS (SELECT 1 FROM public.users WHERE LOWER(email) = LOWER(?)) AS email_ada";

        String insertSql
                = "INSERT INTO public.users "
                + "(nama, email, password_hash, role, sts_aktif) "
                + "VALUES (?, ?, crypt(?, gen_salt('bf')), 'CUSTOMER', 'ACTIVE')";

        try (Connection conn = KoneksiDatabase.getConnection()) {

            conn.setAutoCommit(false);

            try {

                // CEK NAMA DAN EMAIL
                try (PreparedStatement ps = conn.prepareStatement(cekSql)) {

                    ps.setString(1, nama);
                    ps.setString(2, email);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {

                            if (rs.getBoolean("nama_ada")) {
                                throw new AutentikasiException(
                                        "Username sudah digunakan."
                                );
                            }

                            if (rs.getBoolean("email_ada")) {
                                throw new AutentikasiException(
                                        "Email sudah terdaftar."
                                );
                            }
                        }
                    }
                }

                // SIMPAN CUSTOMER
                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {

                    ps.setString(1, nama);
                    ps.setString(2, email);
                    ps.setString(3, password);

                    ps.executeUpdate();
                }

                conn.commit();

            } catch (SQLException | AutentikasiException e) {

                conn.rollback();

                if (e instanceof SQLException) {
                    SQLException sqlEx = (SQLException) e;

                    if ("23505".equals(sqlEx.getSQLState())) {
                        throw new AutentikasiException(
                                "Email atau username sudah digunakan."
                        );
                    }
                }

                throw e;
            }

        } catch (SQLException e) {
            e.printStackTrace();

            throw new AutentikasiException(
                    "Registrasi gagal karena kesalahan database.", e
            );
        }
    }
}
