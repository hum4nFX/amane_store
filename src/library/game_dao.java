/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package library;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.game;

/**
 *
 * @author user7
 */
public class game_dao {
    // LEFT JOIN dipakai (bukan JOIN biasa), supaya game yang BELUM punya paket sama sekali tetap ikut tampil, dengan
    // jumlah_paket = 0, bukan malah hilang dari daftar.
    private static final String SQL_SEMUA_GAME =
            "SELECT g.id_game, g.nama_game, g.developer, g.deskripsi, "
            + "g.sts_aktif, g.gambar_url, COUNT(p.id_paket) AS jumlah_paket "
            + "FROM public.game g "
            + "LEFT JOIN public.paket p ON p.id_game = g.id_game "
            + "GROUP BY g.id_game, g.nama_game, g.developer, g.deskripsi, "
            + "g.sts_aktif, g.gambar_url "
            + "ORDER BY g.nama_game";
    public List<game> ambilSemuaGame() throws SQLException {
        List<game> daftarGame = new ArrayList<game>();
        try (
                Connection conn = KoneksiDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQL_SEMUA_GAME);
                ResultSet rs = ps.executeQuery()
                ) {
            while (rs.next()) {
                daftarGame.add(new game(
                        rs.getLong("id_game"),
                        rs.getString("nama_game"),
                        rs.getString("developer"),
                        rs.getString("deskripsi"),
                        rs.getString("sts_aktif"),
                        rs.getString("gambar_url"),
                        rs.getLong("jumlah_paket")
                ));
            }
        }
        return daftarGame;
    }
    
    
    
    // ============================================================
    // TAMBAHKAN POTONGAN DI BAWAH INI KE DALAM library/game_dao.java yang sudah ada. Jangan timpa seluruh file; SQL_SEMUA_GAME
    // dan ambilSemuaGame() yang sudah berjalan harus tetap ada.
    
    // Import tambahan yang dibutuhkan di atas: import java.sql.SQLException;  (kemungkinan sudah ada)
    // ============================================================
 
    // id_game BUKAN kolom auto-increment (bukan SERIAL/IDENTITY), jadi id barunya dihitung manual: cari id terbesar
    // yang ada, lalu tambah 1.
    // Catatan: cara ini cukup untuk aplikasi kecil/tugas kuliah, tapi secara teori bisa tabrakan kalau dua admin
    // menekan "Simpan" di waktu yang PERSIS bersamaan. Untuk aplikasi produksi sungguhan, id_game idealnya memakai
    // BIGSERIAL/IDENTITY di database.
    private long ambilGameBerikutnya(Connection conn) throws SQLException {
        String sql = "SELECT COALESCE(MAX(id_game), 0) + 1 AS id_berikutnya FROM public.game";
        try (
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
                ) {
            rs.next();
            return rs.getLong("id_berikutnya");
        }
    }
    
    
    
    // -----| CREATE |-----
    public long tambahGame(
            String namaGame,
            String developer,
            String deskripsi,
            String stsAktif,
            String gambarUrl
    ) throws SQLException {
        String sql =
                "INSERT INTO public.game"
                + "(id_game, nama_game, developer, deskripsi, sts_aktif, gambar_url) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = KoneksiDB.getConnection()) {
            long idBaru = ambilGameBerikutnya(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setLong(1, idBaru);
                ps.setString(2, namaGame.trim());
                ps.setString(3, developer == null ? null : developer.trim());
                ps.setString(4, deskripsi == null ? null : deskripsi.trim());
                ps.setString(5, stsAktif);
                ps.setString(6, gambarUrl == null ? null : gambarUrl.trim());
                ps.executeUpdate();
            }
            return idBaru;
        }
    }
    
    
    
    // -----| UPDATE |-----
    public void updateGame(
            long idGame,
            String namaGame,
            String developer,
            String deskripsi,
            String stsAktif,
            String gambarUrl
    ) throws SQLException {
        String sql =
                "UPDATE public.game SET "
                + "nama_game = ?, developer = ?, deskripsi = ?, "
                + "sts_aktif = ?, gambar_url = ? "
                + "WHERE id_game = ?";
        try (Connection conn = KoneksiDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
                ) {
            ps.setString(1, namaGame.trim());
            ps.setString(2, developer == null ? null : developer.trim());
            ps.setString(3, deskripsi == null ? null : deskripsi.trim());
            ps.setString(4, stsAktif);
            ps.setString(5, gambarUrl == null ? null : gambarUrl.trim());
            ps.setLong(6, idGame);
            
            int baris = ps.executeUpdate();
            if (baris == 0) {
                throw new SQLException("GAME DENGAN ID " + idGame + " TIDAK DITEMUKAN!\n" + "*mungkin sudah dihapus admin lain :/");
            }
        }
    }
    
    
    
    // -----| DELETE |-----
    public void hapusGame(long idGame) throws SQLException {
        String sql = "DELETE FROM public.game WHERE id_game = ?";
        try (
                Connection conn = KoneksiDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
                ) {
            ps.setLong(1, idGame);
            int baris = ps.executeUpdate();
            
            if (baris == 0) {
                throw new SQLException("GAME DENGAN ID " + idGame + " TIDAK DITEMUKAN!\n" + "*mungkin sudah dihapus admin lain");               
            }
        } catch (SQLException ex) {
            // ON DELETE RESTRICT (seperti pada paket_game_id_fkey) melempar
            // kode "23001" (restrict_violation), BUKAN "23503" (foreign_key_violation
            // biasa). Keduanya diperiksa sekalian untuk jaga-jaga.
            if ("23001".equals(ex.getSQLState()) || "23503".equals(ex.getSQLState())) {
                throw new SQLException(
                        "GAME INI TIDAK BISA DIHAPUS KARENA MASIH MEMILIKI PAKET TERDAFTAR!\n"
                        + "HAPUS ATAU PINDAHKAN DULU PAKET-PAKETNYA (ATAU NONAKTIFKAN GAME INI)!",
                        ex);
            }
            throw ex; // error lain, lempar apa adanya
        }
    }
}