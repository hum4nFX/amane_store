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
import model.transaksi;
/**
 *
 * @author user7
 * DAO untuk membaca data transaksi dari PostgreSQL.
 */
public class transaksi_dao {
    private static final String SQL_SEMUA_TRANSAKSI =
            "SELECT t.kode_transaksi, t.tanggal, "
            + "COALESCE(u.nama, '-') AS nama_pelanggan, "
            + "COALESCE(t.id_player, '-') AS id_player, "
            + "COALESCE(t.id_server, '-') AS id_server, "
            + "COALESCE(mp.nama_metode, '-') AS nama_metode, "
            + "t.status, t.payment_status, t.total "
            + "FROM public.transaksi t "
            + "LEFT JOIN public.users u ON u.user_id = t.id_user "
            + "LEFT JOIN public.metodepembayaran mp "
            + "ON mp.id_metode = t.id_metode "
            + "ORDER BY t.tanggal DESC, t.id_transaksi DESC";
    
    public List<transaksi> ambilSemuaTransaksi()
            throws SQLException {
        List<transaksi> daftarTransaksi = new ArrayList<transaksi>();
        
        try (
                Connection conn = KoneksiDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQL_SEMUA_TRANSAKSI);
                ResultSet rs = ps.executeQuery()
                ) {
            while (rs.next()) {
                transaksi data = new transaksi(
                    rs.getString("kode_transaksi"),
                    rs.getTimestamp("tanggal"),
                    rs.getString("nama_pelanggan"),
                    rs.getString("id_player"),
                    rs.getString("id_server"),
                    rs.getString("nama_metode"),
                    rs.getString("status"),
                    rs.getString("payment_status"),
                    rs.getBigDecimal("total")
                );
                
                daftarTransaksi.add(data);
            }
        }
        return daftarTransaksi;
    }
    
    
    
    private static final String SQL_CARI_TRANSAKSI =
            "SELECT t.kode_transaksi, t.tanggal, "
            + "COALESCE(u.nama, '-') AS nama_pelanggan, "
            + "COALESCE(t.id_player, '-') AS id_player, "
            + "COALESCE(t.id_server, '-') AS id_server, "
            + "COALESCE(mp.nama_metode, '-') AS nama_metode, "
            + "t.status, t.payment_status, t.total "
            + "FROM public.transaksi t "
            + "LEFT JOIN public.users u ON u.user_id = t.id_user "
            + "LEFT JOIN public.metodepembayaran mp "
            + "ON mp.id_metode = t.id_metode "
            + "WHERE t.kode_transaksi ILIKE ? "
            + "ORDER BY t.tanggal DESC, t.id_transaksi DESC";
    
    public List<transaksi> cariTransaksi(String kode, String tanggalTeks, String status, String jenisItem) throws SQLException {
        boolean adaKode = kode != null && !kode.isBlank();
        boolean adaTanggal = tanggalTeks != null && !tanggalTeks.isBlank();
        boolean adaStatus = status != null && !status.isBlank() && !"Semua Status".equals(status);
        boolean adaJenis = jenisItem != null && !jenisItem.isBlank() && !"Semua Jenis".equals(jenisItem);
        if (!adaKode && !adaTanggal && !adaStatus && !adaJenis) {
            return ambilSemuaTransaksi();
        }
        java.sql.Date tanggal = null;
        if (adaTanggal) {
            try {
                java.time.LocalDate hari = java.time.LocalDate.parse(
                        tanggalTeks.trim(),
                        java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy")
                );
                tanggal = java.sql.Date.valueOf(hari);
            } catch (java.time.format.DateTimeParseException ex) {
                throw new IllegalArgumentException("TANGGAL HARUS BERFORMAT dd-MM-yyyy, CONTOH: 18-10-2026");
            }
        }
        // "Barang" di tampilan -> 'BARANG' di database, karena kolom jenis_item berisi huruf besar semua
        String jenisDb = adaJenis ? jenisItem.trim().toUpperCase() : null;
        
        String sql =
                "SELECT t.kode_transaksi, t.tanggal, "
                + "COALESCE(u.nama, '-') AS nama_pelanggan, "
                + "COALESCE(t.id_player, '-') AS id_player, "
                + "COALESCE(t.id_server, '-') AS id_server, "
                + "COALESCE(mp.nama_metode, '-') AS nama_metode, "
                + "t.status, t.payment_status, t.total "
                + "FROM public.transaksi t "
                + "LEFT JOIN public.users u ON u.user_id = t.id_user "
                + "LEFT JOIN public.metodepembayaran mp ON mp.id_metode = t.id_metode "
                + "WHERE 1 = 1 ";
        if (adaKode) {
            sql += "AND t.kode_transaksi ILIKE ? ";
        }
        if (adaTanggal) {
            sql += "AND t.tanggal::date = ? ";
        }
        if (adaStatus) {
            sql += "AND t.status = ? ";
        }
        if (adaJenis) {
            // EXISTS dipakai karena jenis_item ada di tabel detail (anak), bukan di transaksi (induk).
            // Satu transaksi bisa punya banyak baris detail dengan jenis campuran,
            // jadi dicek: "apakah transaksi ini PUNYA SETIDAKNYA SATU item dengan jenis yang dicari?"
            sql += "AND EXISTS (SELECT 1 FROM public.\"detailTransaksi\" dt "
                    + "WHERE dt.id_transaksi = t.id_transaksi AND dt.jenis_item = ?) ";
        }
        sql += "ORDER BY t.tanggal DESC, t.id_transaksi DESC";
        
        
        
        List<transaksi> daftarTransaksi = new ArrayList<>();
        try (Connection conn = KoneksiDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            // Urutan setString/setDate HARUS sama dengan urutan tanda ? di atas:
            // kode, tanggal, status, lalu jenis item.
            int idx = 1;
            if (adaKode) {
                ps.setString(idx++, "%" + kode.trim() + "%");
            }
            if (adaTanggal) {
                ps.setDate(idx++, tanggal);
            }
            if (adaStatus) {
                ps.setString(idx++, status);
            }
            if (adaJenis) {
                ps.setString(idx++, jenisDb);
            }
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    transaksi data = new transaksi(
                            rs.getString("kode_transaksi"),
                            rs.getTimestamp("tanggal"),
                            rs.getString("nama_pelanggan"),
                            rs.getString("id_player"),
                            rs.getString("id_server"),
                            rs.getString("nama_metode"),
                            rs.getString("status"),
                            rs.getString("payment_status"),
                            rs.getBigDecimal("total")
                    );
                    daftarTransaksi.add(data);
                }
            }
        }
        return daftarTransaksi;
    }
    
    
    
    // =================================
    // TRANSAKSI TERBARU UNTUK DASHBOARD
    // =================================
    private static final String SQL_TRANSAKSI_TERBARU =
            "SELECT t.kode_transaksi, "
            + "t.tanggal, "
            + "COALESCE(u.nama, '-') AS nama_pelanggan, "
            + "COALESCE(t.id_player, '-') AS id_player, "
            + "COALESCE(t.id_server, '-') AS id_server, "
            + "COALESCE(mp.nama_metode, '-') AS nama_metode, "
            + "t.status, "
            + "t.payment_status, "
            + "t.total "
            + "FROM public.transaksi t "
            + "LEFT JOIN public.users u "
            + "ON u.user_id = t.id_user "
            + "LEFT JOIN public.metodepembayaran mp "
            + "ON mp.id_metode = t.id_metode "
            + "ORDER BY t.tanggal DESC, "
            + "t.id_transaksi DESC "
            + "LIMIT 5";
    
    
    
    /**
     * Mengambil lima transaksi terbaru.
     */
    public List<transaksi> ambilTransaksiTerbaru() throws SQLException {
        List<transaksi> daftarTransaksi = new ArrayList<transaksi>();
        
        try (Connection conn = KoneksiDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQL_TRANSAKSI_TERBARU);
                ResultSet rs = ps.executeQuery()
                ) {
            while (rs.next()) {
                transaksi data = new transaksi(
                        rs.getString("kode_transaksi"),
                        rs.getTimestamp("tanggal"),
                        rs.getString("nama_pelanggan"),
                        rs.getString("id_player"),
                        rs.getString("id_server"),
                        rs.getString("nama_metode"),
                        rs.getString("status"),
                        rs.getString("payment_status"),
                        rs.getBigDecimal("total")
                );
                daftarTransaksi.add(data);
            }
        }
        return daftarTransaksi; 
    }
}