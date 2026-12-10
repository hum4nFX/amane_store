package skema.transaksi;

import Utils.KoneksiDatabase;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DashboardDAO {

    public long getTotalTransaksi() throws SQLException {
        String sql = "SELECT COUNT(*) FROM transaksi";

        try (Connection conn = KoneksiDatabase.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getLong(1) : 0L;
        }
    }

    public BigDecimal getTotalPendapatan() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total), 0) "
                + "FROM transaksi WHERE UPPER(status) = 'SUCCESS'";

        try (Connection conn = KoneksiDatabase.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
        }
    }

    public long getTotalCustomer() throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE UPPER(role) = 'CUSTOMER'";

        try (Connection conn = KoneksiDatabase.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getLong(1) : 0L;
        }
    }

    public List<TransaksiDashboard> getTransaksiTerbaru() throws SQLException {
        List<TransaksiDashboard> daftar = new ArrayList<>();

        String sql
                = "SELECT t.id_transaksi, t.kode_transaksi, "
                + "u.nama AS nama_customer, "
                + "COALESCE(STRING_AGG(DISTINCT dt.nama_item, ', '), '-') AS nama_item, "
                + "t.total, t.status "
                + "FROM transaksi t "
                + "JOIN users u ON t.id_user = u.user_id "
                + "LEFT JOIN \"detailTransaksi\" dt "
                + "ON t.id_transaksi = dt.id_transaksi "
                + "GROUP BY t.id_transaksi, t.kode_transaksi, u.nama, "
                + "t.total, t.status, t.tanggal "
                + "ORDER BY t.tanggal DESC "
                + "LIMIT 5";

        try (Connection conn = KoneksiDatabase.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                daftar.add(new TransaksiDashboard(
                        rs.getLong("id_transaksi"),
                        rs.getString("kode_transaksi"),
                        rs.getString("nama_customer"),
                        rs.getString("nama_item"),
                        rs.getBigDecimal("total"),
                        rs.getString("status")
                ));
            }
        }

        return daftar;
    }

    public List<PendapatanBulanan> getPendapatanBulanan() throws SQLException {
        List<PendapatanBulanan> daftar = new ArrayList<>();

        String sql
                = "SELECT TO_CHAR(b.bulan, 'Mon') AS nama_bulan, "
                + "COALESCE(SUM(t.total), 0) AS pendapatan "
                + "FROM GENERATE_SERIES("
                + "DATE_TRUNC('month', CURRENT_DATE) - INTERVAL '5 months', "
                + "DATE_TRUNC('month', CURRENT_DATE), INTERVAL '1 month'"
                + ") AS b(bulan) "
                + "LEFT JOIN transaksi t "
                + "ON DATE_TRUNC('month', t.tanggal) = b.bulan "
                + "AND UPPER(t.status) = 'SUCCESS' "
                + "GROUP BY b.bulan ORDER BY b.bulan ASC";

        try (Connection conn = KoneksiDatabase.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                daftar.add(new PendapatanBulanan(
                        rs.getString("nama_bulan"),
                        rs.getBigDecimal("pendapatan")
                ));
            }
        }

        return daftar;
    }

    public static class TransaksiDashboard {

        public final long idTransaksi;
        public final String kodeTransaksi;
        public final String customer;
        public final String namaItem;
        public final BigDecimal total;
        public final String status;

        public TransaksiDashboard(long idTransaksi, String kodeTransaksi,
                String customer, String namaItem, BigDecimal total, String status) {
            this.idTransaksi = idTransaksi;
            this.kodeTransaksi = kodeTransaksi;
            this.customer = customer;
            this.namaItem = namaItem;
            this.total = total;
            this.status = status;
        }
    }

    public static class PendapatanBulanan {

        public final String bulan;
        public final BigDecimal pendapatan;

        public PendapatanBulanan(String bulan, BigDecimal pendapatan) {
            this.bulan = bulan;
            this.pendapatan = pendapatan;
        }
    }
}
