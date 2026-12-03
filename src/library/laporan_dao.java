/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package library;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.ringkasan_laporan;
import model.transaksi_harian;

import model.pendapatan_game;
import model.status_transaksi;
import model.penjualan_harian;

/**
 *
 * @author user7
 */
public class laporan_dao {
    private static final String SQL =
            "SELECT COUNT(*) AS total_transaksi,\n" +
            "COALESCE(SUM(total), 0) AS total_pendapatan,\n" +
            "COUNT(DISTINCT id_user) AS total_pelanggan\n" +
            "FROM public.transaksi\n" +
            "WHERE status = 'SUCCESS';";
    
    public ringkasan_laporan ambilRingkasan() throws SQLException {
        try (
                Connection conn = KoneksiDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQL);
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                 return new ringkasan_laporan(rs.getLong("total_transaksi"), rs.getBigDecimal("total_pendapatan"), rs.getLong("total_pelanggan")
                 );                
            }
            return new ringkasan_laporan(0, BigDecimal.ZERO, 0);
        }
    }
    
    
    
    private static final String SQL_TRANSAKSI_HARIAN =
            "select kalender.hari::date as tanggal,\n"
            + "coalesce(data.jumlah_transaksi, 0) as jumlah_transaksi\n"
            + "\n"
            + "from generate_series(current_date - interval '6 days', current_date, interval '1 day') as kalender(hari)\n"
            + "\n"
            + "left join (\n"
            + "\n"
            + "select t.tanggal::date as tanggal,\n"
            + "count(*) as jumlah_transaksi\n"
            + "\n"
            + "from public.transaksi t\n"
            + "\n"
            + "where t.status = 'SUCCESS'\n"
            + "and t.tanggal >= current_date - interval '6 days'\n"
            + "and t.tanggal < current_date + interval '1 day'\n"
            + "\n"
            + "group by t.tanggal::date\n"
            + "\n"
            + ") AS data\n"
            + "\n"
            + "on data.tanggal = kalender.hari::date\n"
            + "\n"
            + "order by kalender.hari::date";
    
    
    
    private static final String SQL_PENJUALAN_HARIAN =
            "select kalender.hari::date as tanggal,\n"
            + "coalesce(data.total_penjualan, 0)\n"
            + "as total_penjualan\n"
            + "from generate_series(\n"
            + "CURRENT_DATE - INTERVAL '6 days',\n"
            + "CURRENT_DATE,\n"
            + "INTERVAL '1 day'\n"
            + ") as kalender(hari)\n"
            + "left join(\n"
            + "select t.tanggal::date as tanggal,\n"
            + "sum(t.total) as total_penjualan\n"
            + "from public.transaksi t\n"
            + "where t.status = 'SUCCESS'\n"
            + "and t.tanggal >= CURRENT_DATE - INTERVAL '6 days'\n"
            + "and t.tanggal < CURRENT_DATE + INTERVAL '1 day'\n"
            + "group by t.tanggal::date\n"
            + ") as data\n"
            + "on data.tanggal = kalender.hari::date\n"
            + "order by kalender.hari::date";
    
    
    
    /**
     * Mengambil total pendapatan selama 7 hari terakhir.
     */
    public List<penjualan_harian> ambilPenjualanPerHari() throws SQLException {
        List<penjualan_harian> daftar = new ArrayList<penjualan_harian>();
        try (
            Connection conn = KoneksiDB.getConnection();
            PreparedStatement ps = conn.prepareStatement(SQL_PENJUALAN_HARIAN);
            ResultSet rs = ps.executeQuery()
                ) {
            while (rs.next()) {
                LocalDate tanggal = rs.getDate("tanggal").toLocalDate();
                BigDecimal total = rs.getBigDecimal("total_penjualan");
                penjualan_harian data = new penjualan_harian(tanggal, total);
                daftar.add(data);
            }
        }
        return daftar;
    }
    
    
    
    private static final String SQL_PENDAPATAN_PER_GAME =
            "select g.nama_game as nama_game,\n"
            + "       sum(item.subtotal) as total_pendapatan\n"
            + "from (\n"
            + "    -- Item berupa BARANG langsung\n"
            + "    select dt.subtotal, b.id_game\n"
            + "    from public.\"detailTransaksi\" dt\n"
            + "    join public.transaksi t on t.id_transaksi = dt.id_transaksi\n"
            + "    join public.barang b on b.id_barang = dt.id_barang\n"
            + "    where dt.jenis_item = 'BARANG' and t.status = 'SUCCESS'\n"
            + "\n"
            + "    union all\n"
            + "\n"
            + "    -- Item berupa PAKET, game diambil dari tabel paket\n"
            + "    select dt.subtotal, p.id_game\n"
            + "    from public.\"detailTransaksi\" dt\n"
            + "    join public.transaksi t on t.id_transaksi = dt.id_transaksi\n"
            + "    join public.paket p on p.id_paket = dt.id_paket\n"
            + "    where dt.jenis_item = 'PAKET' and t.status = 'SUCCESS'\n"
            + ") as item\n"
            + "join public.game g on g.id_game = item.id_game\n"
            + "group by g.nama_game\n"
            + "order by total_pendapatan desc\n";
    
    
    
    private static final String SQL_STATUS_TRANSAKSI = "select status, count(*) as jumlah\n" +
            "from public.transaksi\n" +
            "group by status\n" +
            "order by jumlah desc";
    public List<status_transaksi> ambilStatusTransaksi() throws SQLException {
        List<status_transaksi> daftar = new ArrayList<status_transaksi>();
        try (Connection conn = KoneksiDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQL_STATUS_TRANSAKSI);
                ResultSet rs = ps.executeQuery()
                ) {
            while (rs.next()) {
                daftar.add(new status_transaksi(rs.getString("status"), rs.getLong("jumlah")));
            }
        }
        return daftar;
    }
    
    
    
    public List<pendapatan_game> ambilPendapatanPerGame() throws SQLException {
        List<pendapatan_game> daftar = new ArrayList<pendapatan_game>();
        
        try (Connection conn = KoneksiDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQL_PENDAPATAN_PER_GAME);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new pendapatan_game (
                rs.getString("nama_game"),
                        rs.getBigDecimal("total_pendapatan")));
            }
        }
        return daftar;
    }
    
    
    
    public List<transaksi_harian> ambilTransaksiPerHari() throws SQLException {
        List<transaksi_harian> daftar = new ArrayList<transaksi_harian>();
        try (
            Connection conn = KoneksiDB.getConnection();
            PreparedStatement ps = conn.prepareStatement(SQL_TRANSAKSI_HARIAN);
            ResultSet rs = ps.executeQuery()
                ) {
            while (rs.next()) {
                LocalDate tanggal = rs.getDate("tanggal").toLocalDate();
                long jumlah = rs.getLong("jumlah_transaksi");
                transaksi_harian data = new transaksi_harian(tanggal, jumlah);
                daftar.add(data);
            }
        }
        return daftar;
    }
    
    
    
    private static final String SQL_RINGKASAN_HARI_INI =
            "SELECT COUNT(*) AS total_transaksi,\n"
            + "COALESCE(SUM(total), 0) AS total_pendapatan,\n"
            + "COUNT(DISTINCT id_user) AS total_pelanggan\n"
            + "FROM public.transaksi\n"
            + "WHERE status = 'SUCCESS'\n"
            + "AND tanggal::date = CURRENT_DATE;";
    public ringkasan_laporan ambilRingkasanHariIni() throws SQLException {
        try (Connection conn = KoneksiDB.getConnection();
                PreparedStatement ps = conn.prepareCall(SQL_RINGKASAN_HARI_INI);
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new ringkasan_laporan(
                        rs.getLong("total_transaksi"),
                        rs.getBigDecimal("total_pendapatan"),
                        rs.getLong("total_pelanggan")
                );
            }
            return new ringkasan_laporan(0, BigDecimal.ZERO, 0);
        }
    }
}