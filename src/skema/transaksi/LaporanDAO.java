/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package skema.transaksi;

import Utils.KoneksiDatabase;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author user7
 */
public class LaporanDAO {
    public List<PendapatanGame> getPendapatanPerGame() throws SQLException {
        String sql = "SELECT nama_game, pendapatan FROM public.get_pendapatan_per_game()";

        List<PendapatanGame> daftar = new ArrayList<>();
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new PendapatanGame(
                        rs.getString("nama_game"),
                        rs.getBigDecimal("pendapatan")));
            }
        }
        return daftar;
    }
    
    
    
    public static class PendapatanGame {
        public final String namaGame;
        public final BigDecimal pendapatan;

        public PendapatanGame(String namaGame, BigDecimal pendapatan) {
            this.namaGame = namaGame;
            this.pendapatan = pendapatan;
        }
    }
}