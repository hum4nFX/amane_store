package skema.barang;

import Utils.KoneksiDatabase;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Barang;

/** DAO untuk tabel public.barang dan public."detailBarang". Tidak mengatur tampilan Swing. */
public class BarangDAO {

    public List<Barang> getAll() throws SQLException {
        String sql = "SELECT b.id_barang, b.id_game, g.nama_game, b.nama_barang, b.nominal, b.harga, b.sts_aktif, "
                + "COALESCE(db.sku,''), COALESCE(db.provider_sku,''), COALESCE(db.delivery_mode,'MANUAL') "
                + "FROM public.barang b JOIN public.game g ON g.id_game=b.id_game "
                + "LEFT JOIN public.\"detailBarang\" db ON db.id_barang=b.id_barang ORDER BY b.id_barang";
        List<Barang> hasil = new ArrayList<>();
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(mapRow(rs));
            }
        }
        return hasil;
    }

    /**
     * Menyimpan barang. idBarang == 0 berarti data baru (INSERT), selain itu
     * UPDATE. Barang dan detailBarang disimpan dalam satu transaksi.
     */
    public void simpan(Barang barang) throws SQLException {
        String sqlInsert = "INSERT INTO public.barang (id_game,nama_barang,nominal,harga,sts_aktif) VALUES (?,?,?,?,?) RETURNING id_barang";
        String sqlUpdate = "UPDATE public.barang SET id_game=?,nama_barang=?,nominal=?,harga=?,sts_aktif=?,tgl_updated=CURRENT_TIMESTAMP WHERE id_barang=?";
        String sqlDetail = "INSERT INTO public.\"detailBarang\" (id_barang,sku,provider_sku,delivery_mode) VALUES (?,?,?,?) "
                + "ON CONFLICT (id_barang) DO UPDATE SET sku=EXCLUDED.sku, provider_sku=EXCLUDED.provider_sku, delivery_mode=EXCLUDED.delivery_mode";
        try (Connection con = KoneksiDatabase.getConnection()) {
            con.setAutoCommit(false);
            try {
                long id;
                if (barang.getIdBarang() == 0) {
                    try (PreparedStatement ps = con.prepareStatement(sqlInsert)) {
                        isiParameter(ps, barang);
                        try (ResultSet rs = ps.executeQuery()) {
                            rs.next();
                            id = rs.getLong(1);
                        }
                    }
                } else {
                    id = barang.getIdBarang();
                    try (PreparedStatement ps = con.prepareStatement(sqlUpdate)) {
                        isiParameter(ps, barang);
                        ps.setLong(6, id);
                        ps.executeUpdate();
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(sqlDetail)) {
                    ps.setLong(1, id);
                    ps.setString(2, kosongJadiNull(barang.getSku()));
                    ps.setString(3, kosongJadiNull(barang.getProviderSku()));
                    ps.setString(4, barang.getDelivery());
                    ps.executeUpdate();
                }
                con.commit();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public void hapus(long idBarang) throws SQLException {
        String sql = "DELETE FROM public.barang WHERE id_barang=?";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idBarang);
            ps.executeUpdate();
        }
    }

    private void isiParameter(PreparedStatement ps, Barang b) throws SQLException {
        ps.setLong(1, b.getIdGame());
        ps.setString(2, b.getNamaBarang());
        ps.setInt(3, b.getNominal());
        ps.setBigDecimal(4, b.getHarga());
        ps.setString(5, b.getStatus());
    }

    private String kosongJadiNull(String s) {
        return s.isEmpty() ? null : s;
    }

    private Barang mapRow(ResultSet rs) throws SQLException {
        return new Barang(rs.getLong("id_barang"), rs.getLong("id_game"), rs.getString("nama_game"),
                rs.getString("nama_barang"), rs.getInt("nominal"), rs.getBigDecimal("harga"),
                rs.getString("sts_aktif"), rs.getString(8), rs.getString(9), rs.getString(10));
    }
}
