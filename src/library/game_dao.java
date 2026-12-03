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
        try (Connection conn = KoneksiDB.getConnection();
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
}