package skema.game;

import Utils.KoneksiDatabase;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Game;

/** DAO untuk tabel public.game. Tidak mengatur tampilan Swing. */
public class GameDAO {

    public List<Game> getAll() throws SQLException {
        String sql = "SELECT id_game, nama_game FROM public.game ORDER BY nama_game";
        List<Game> hasil = new ArrayList<>();
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new Game(rs.getLong(1), rs.getString(2)));
            }
        }
        return hasil;
    }
}
