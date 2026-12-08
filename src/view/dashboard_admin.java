/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package view;

import java.awt.Color;
import javax.swing.JFrame;
import javax.swing.JButton;

import java.awt.Dimension;
import java.awt.Font;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import model.transaksi;
import javax.swing.JComboBox;

import model.transaksi_harian;
import model.pendapatan_game;
import model.status_transaksi;
import model.penjualan_harian;

import javax.swing.JPanel;
import java.awt.GridLayout;
import model.game;
import view.KartuGame;
import view.AksiKartuGame;

/**
 *
 * @author user7
 */
public class dashboard_admin extends javax.swing.JFrame {
    /**
     * Creates new form dashboard_admin
     */
    public dashboard_admin() {
        initComponents();
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);  // tambahkan ini
        
        // Membuat panel gambar responsif.
        background = new ResponsiveImagePanel("/image/3.png");

        // Mengganti content pane JFrame.
        setContentPane(background);
        
        // Ukuran minimum jendela.
        setMinimumSize(new java.awt.Dimension(800, 550));
        
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        
        background.addResponsive(dashboard, 45, 135, 200, 50);   // baru
        background.addResponsive(kelola_game, 45, 215, 200, 50);
        background.addResponsive(transaksi, 45, 290, 200, 50);
        background.addResponsive(laporan, 45, 370, 160, 50);
        background.addResponsive(pengaturan, 45, 450, 200, 50);
        background.addResponsive(logout, 55, 910, 150, 50);
        background.addResponsive(grafikStatus, 1210, 485, 670, 190);
        
        
        
        // =================================
        // VISIBILITAS AWAL KOMPONEN HALAMAN
        // =================================
        
        // komponen dashboard
        lblJudulTransaksiTerbaru.setVisible(false);
        scrollTransaksiTerbaru.setVisible(false);
        lblJudulStatistikPenjualan.setVisible(false);
        grafikPenjualanHarian.setVisible(false);
        
        // komponen transaksi
        scrollTransaksi.setVisible(false);
        fieldCariTransaksi.setVisible(false);
        
        // komponen laporan
        grafikStatus.setVisible(false);
        grafikTransaksiHarian.setVisible(false);
        grafikPendapatanGame.setVisible(false);
        lblTotalTransaksi.setVisible(false);
        lblTotalPendapatan.setVisible(false);
        lblTotalPelanggan.setVisible(false);
        
        
        
        // =======================
        // PANEL TRANSAKSI TERBARU
        // =======================
        
        // konfigurasi tabel
        aturTabelTransaksiTerbaru();
        
        // posisi judul panel
        background.addResponsive(lblJudulTransaksiTerbaru, 395, 490, 650, 35);
        
        // posisi tabel pada panel kiri dashboard
        background.addResponsive(scrollTransaksiTerbaru, 370, 545, 725, 385);
        // ==================================================================
        
        
        
        // Pengaturan tabel transaksi
        aturTabelTransaksi();
        
        // Posisi tabel pada background transaksi
        background.addResponsive(scrollTransaksi, 365, 335, 1497, 600);
        
        // posisi grafik pada panel Transaksi Per Hari
        background.addResponsive(grafikTransaksiHarian, 1240, 785, 610, 145);
        background.addResponsive(grafikPendapatanGame, 365, 460, 785, 495);
        
        // grafik disembunyikan pada awal dashboard
        grafikTransaksiHarian.setVisible(false);
        fieldCariTransaksi.setVisible(false);
        
        for (JButton tombol : new JButton[]{dashboard, kelola_game, transaksi, laporan, logout}) {
            jadikan_transparan(tombol);
        }
        
        
        
        background.addResponsive(lblTotalTransaksi, 500, 265, 265, 55);
        background.addResponsive(lblTotalPendapatan, 990, 265, 320, 55);
        background.addResponsive(lblTotalPelanggan, 1530, 265, 265, 55);
        for (JLabel judul : new JLabel[]{lblJudulTotalTransaksi, lblJudulTotalPendapatan, lblJudulTotalPelanggan}) {
            judul.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
            judul.setForeground(new java.awt.Color(190, 210, 235));
            judul.setVisible(false); // disembunyikan dulu, sama seperti value-nya
        }
        
        background.addResponsive(fieldCariTransaksi, 440, 234, 550, 35);
        
        fieldCariTransaksi.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 16));
        
        for (JLabel lbl : new JLabel[]{lblTotalTransaksi, lblTotalPendapatan, lblTotalPelanggan}) {
            lbl.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 22));
            lbl.setForeground(java.awt.Color.WHITE);
            lbl.setVisible(false); // disembunyikan dulu, tampil saat menu Laporan dibuka
        }
        
        
        
        btn_search_transaksi.setFocusPainted(false);
        btn_search_transaksi.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        background.addResponsive(btn_search_transaksi, 1807, 230, 45, 45);
        btn_search_transaksi.setVisible(false);
        
        
        
        fieldCariTanggal.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 16));
        fieldCariTanggal.setToolTipText("Format tanggal:dd-MM-yyyy, contoh: 18-10-2026");
        background.addResponsive(fieldCariTanggal, 1650, 234, 125, 35);
        fieldCariTanggal.setVisible(false);
        
        
        
        background.addResponsive(comboStatus, 1355, 235, 200, 38);
        comboStatus.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        comboStatus.setVisible(false);
        
        background.addResponsive(comboJenisItem, 1080, 235, 185, 38);
        comboJenisItem.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        comboJenisItem.setVisible(false);
        
        
        
        // ===================================
        // PANEL STATISTIK PENJUALAN DASHBOARD
        // ===================================
        
        // pengaturan judul
        lblJudulStatistikPenjualan.setFont(new Font("SansSerif", Font.BOLD, 19));
        lblJudulStatistikPenjualan.setForeground(Color.WHITE);
        lblJudulStatistikPenjualan.setOpaque(false);
        
        // posisi judul panel
        background.addResponsive(lblJudulStatistikPenjualan, 1240, 500, 450, 40);
        
        // posisi grafik batang
        background.addResponsive(grafikPenjualanHarian, 1180, 560, 665, 340);
        
        // judul kecil di atas tiap angka, posisinya sejajar dengan value di bawahnya
        background.addResponsive(lblJudulTotalTransaksi, 500, 235, 265, 30);
        background.addResponsive(lblJudulTotalPendapatan, 990, 234, 320, 30);
        background.addResponsive(lblJudulTotalPelanggan, 1530, 234, 265, 30);
        
        
        
        // Posisi sama persis secara horizontal dengan kartu Laporan, hanya Y-nya berbeda
        background.addResponsive(lblTransaksiHariIni, 500, 347, 265, 55);
        background.addResponsive(lblPendapatanHariIni, 990, 347, 320, 55);
        background.addResponsive(lblPelangganHariIni, 1530, 347, 265, 55);

        background.addResponsive(lblJudulTransaksiHariIni, 500, 294, 265, 30);
        background.addResponsive(lblJudulPendapatanHariIni, 990, 294, 320, 30);
        background.addResponsive(lblJudulPelangganHariIni, 1530, 294, 265, 30);
        
        
        
        for (JLabel lbl : new JLabel[]{lblTransaksiHariIni, lblPendapatanHariIni, lblPelangganHariIni}) {
            lbl.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 22));
            lbl.setForeground(java.awt.Color.WHITE);
            lbl.setVisible(false);
        }
        for (JLabel judul : new JLabel[]{lblJudulTransaksiHariIni, lblJudulPendapatanHariIni, lblJudulPelangganHariIni}) {
            judul.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
            judul.setForeground(new java.awt.Color(190, 210, 235));
            judul.setVisible(false);
        }
        
        
        
        // Panel kosong dulu; diisi lewat tampilkanDaftarGame() dari controller
        panelGridGame.setOpaque(false);
        scrollKelolaGame.setOpaque(false);
        scrollKelolaGame.getViewport().setOpaque(false);
        scrollKelolaGame.setBorder(null);
        scrollKelolaGame.getVerticalScrollBar().setUnitIncrement(16);

        background.addResponsive(scrollKelolaGame, 330, 200, 1560, 770);
        scrollKelolaGame.setVisible(false);
        
        
        
        background.addResponsive(btnTambahGame, 1650, 125, 250, 35);
        btnTambahGame.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14));
        btnTambahGame.setFocusPainted(false);
        btnTambahGame.setVisible(false);
        
        
        
        background.addResponsive(btnUbahPassword, 350, 230, 220, 45);
        btnUbahPassword.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14));
        btnUbahPassword.setFocusPainted(false);
        btnUbahPassword.setVisible(false);
        
        
        
        background.addResponsive(btnTambahAdmin, 350, 290, 220, 45);
        btnTambahAdmin.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14));
        btnTambahAdmin.setFocusPainted(false);
        btnTambahAdmin.setVisible(false);
        
        
        
        background.addResponsive(btnKelolaAdmin, 350, 350, 220, 45);
        btnKelolaAdmin.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14));
        btnKelolaAdmin.setFocusPainted(false);
        btnKelolaAdmin.setVisible(false);
        
        
        
        background.addResponsive(btnKelolaPengguna, 350, 410, 220, 45);
        btnKelolaPengguna.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14));
        btnKelolaPengguna.setFocusPainted(false);
        btnKelolaPengguna.setVisible(false);
        
        
        
        // ======================
        // TAMPILKAN HALAMAN AWAL
        // ======================
        // SENGAJA ditaruh PALING AKHIR, setelah SEMUA komponen (termasuk
        // kartu "Hari Ini" di atas) selesai dibuat dan diberi status
        // tersembunyi. Supaya baris setVisible(true) untuk komponen
        // Dashboard di method ini adalah kata putus terakhir,
        // bukan malah ditimpa balik oleh kode yang ditambahkan belakangan.
        tampilkan_halaman(Halaman.DASHBOARD);
        background.revalidate();
        background.repaint();
    }
    
    
    
    private final JButton btnUbahPassword = new JButton("Ubah Password");
    
    private final JButton btnTambahAdmin = new JButton("Tambah Admin");
    
    private final JButton btnKelolaAdmin = new JButton("Kelola Admin");
    
    private final JButton btnKelolaPengguna = new JButton("Kelola Pengguna");
    
    
    
    public void tampilkanRingkasanLaporan(model.ringkasan_laporan data) {
        java.text.NumberFormat fmt = java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("id", "ID"));
        fmt.setMaximumFractionDigits(0);
        lblTotalTransaksi.setText(String.valueOf(data.getTotalTransaksi()));
        lblTotalPendapatan.setText(fmt.format(data.getTotalPendapatan()));
        lblTotalPelanggan.setText(String.valueOf(data.getTotalPelanggan()));
    }
    
    
    
    private void jadikan_transparan(JButton tombol) {
        tombol.setBorderPainted(false);
        tombol.setContentAreaFilled((false));
        tombol.setFocusPainted(false);
        tombol.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    }
    
    
    
    public JButton get_dashboard_btn() {
        return dashboard;
    }
    public JButton get_kelola_btn() {
        return kelola_game;
    }
    public JButton get_transaksi_btn() {
        return transaksi;
    }
    public JButton get_laporan_btn() {
        return laporan;
    }
    public JButton get_logout_btn() {
        return logout;
    }
    public Halaman getHalamanAktif() {
        return halamanAktif;
    }
    public JTextField getFieldCariTransaksi() {
        return fieldCariTransaksi;
    }
    public JButton getBtnCariTransaksi() {
        return btn_search_transaksi;
    }
    public JTextField getFieldCariTanggal() {
        return fieldCariTanggal;
    }
    public JComboBox<String> getComboStatus() {
        return comboStatus;
    }
    public JComboBox<String> getComboJenisItem() {
        return comboJenisItem;
    }
    public JButton get_pengaturan_btn() {
        return pengaturan;
    }
    public void setAksiKartuGame(AksiKartuGame aksi) {
        this.aksiKartuGame = aksi;
    }
    public JButton get_btn_tambah_game() {
        return btnTambahGame;
    }
    public JButton get_btn_ubah_password() {
        return btnUbahPassword;
    }
    public JButton get_btn_tambah_admin() {
        return btnTambahAdmin;
    }
    public JButton get_btn_kelola_pengguna() {
        return btnKelolaPengguna;
    }
    public JButton get_btn_kelola_admin() {
        return btnKelolaAdmin;
    }
    
    
    
    /**
     * Mengganti halaman dashboard.
     */
    public void tampilkan_halaman(Halaman halaman) {
        halamanAktif = halaman;
        
        // mengganti background sesuai halaman
        background.setBackgroundImage(halaman.getGambar());

        // Menentukan halaman aktif
        boolean tampilDashboard = (halaman == Halaman.DASHBOARD);
        boolean tampilTransaksi = (halaman == halaman.TRANSAKSI);
        boolean tampilLaporan = (halaman == Halaman.LAPORAN);
        
        
        
        // ==========================
        // KONTROL TAMPILAN DASHBOARD
        // ==========================
        lblJudulTransaksiTerbaru.setVisible(tampilDashboard);
        scrollTransaksiTerbaru.setVisible(tampilDashboard);
        lblJudulStatistikPenjualan.setVisible(tampilDashboard);
        grafikPenjualanHarian.setVisible(tampilDashboard);
        
        
        
        // ==================
        // KOMPONEN TRANSAKSI
        // ==================
        scrollTransaksi.setVisible(tampilTransaksi);
        fieldCariTransaksi.setVisible(tampilTransaksi);
        fieldCariTanggal.setVisible(tampilTransaksi);
        comboStatus.setVisible(tampilTransaksi);
        comboJenisItem.setVisible(tampilTransaksi);
        btn_search_transaksi.setVisible(tampilTransaksi);
        
        
        
        // ================
        // KOMPONEN LAPORAN
        // ================
        lblTotalTransaksi.setVisible(tampilLaporan);
        
        lblJudulTotalTransaksi.setVisible(tampilLaporan);
        lblJudulTotalPendapatan.setVisible(tampilLaporan);
        lblJudulTotalPelanggan.setVisible(tampilLaporan);
        
        lblTotalPendapatan.setVisible(tampilLaporan);
        lblTotalPelanggan.setVisible(tampilLaporan);
        grafikPendapatanGame.setVisible(tampilLaporan);
        grafikStatus.setVisible(tampilLaporan);
        grafikTransaksiHarian.setVisible(tampilLaporan);
        
        
        
        boolean tampilKelolaGame = (halaman == Halaman.KELOLA_GAME);
        scrollKelolaGame.setVisible(tampilKelolaGame);
        
        
        
        // ================
        // REFRESH TAMPILAN
        // ================
        background.revalidate();
        background.repaint();
        
        
        
        lblTransaksiHariIni.setVisible(tampilDashboard);
        lblPendapatanHariIni.setVisible(tampilDashboard);
        lblPelangganHariIni.setVisible(tampilDashboard);
        lblJudulTransaksiHariIni.setVisible(tampilDashboard);
        lblJudulPendapatanHariIni.setVisible(tampilDashboard);
        lblJudulPelangganHariIni.setVisible(tampilDashboard);
        
        
        
        btnTambahGame.setVisible(tampilKelolaGame);
        
        
        
        boolean tampilPengaturan = (halaman == Halaman.PENGATURAN);
        btnUbahPassword.setVisible(tampilPengaturan);
        
        btnTambahAdmin.setVisible(tampilPengaturan);
        
        btnKelolaAdmin.setVisible(tampilPengaturan);
        
        btnKelolaPengguna.setVisible(tampilPengaturan);
    }
    
    
    
    /**
     * Menampilkan grafik transaksi harian.
     */
    public void tampilkanGrafikTransaksiHarian(
    List<transaksi_harian> data) {
        grafikTransaksiHarian.setData(data);
        grafikTransaksiHarian.revalidate();
        grafikTransaksiHarian.repaint();
    }
    
    
    
    public enum Halaman {
        DASHBOARD("/image/3(2).png"),
        KELOLA_GAME("/image/4(2).png"),
        TRANSAKSI("/image/5(2).png"),
        LAPORAN("/image/6(2).png"),
        PENGATURAN("/image/7(2).png");
        
        private final String gambar;
        
        Halaman(String gambar) {
            this.gambar = gambar;
        }
        public String getGambar() {
            return gambar;
        }
    }
    
    
    
    private final JComboBox<String> comboStatus = new JComboBox<>(
            new String[]{"Semua Status", "PENDING", "PROCESSING", "SUCCESS", "FAILED", "CANCELLED"}
    );
    private final JComboBox<String> comboJenisItem = new JComboBox<>(
            new String[]{"Semua Jenis", "Barang", "Paket"}
    );
   
    
    
    private final JTable tabelTransaksi = new JTable();
    private final JScrollPane scrollTransaksi = new JScrollPane(tabelTransaksi);
    
    
    
    // =================================
    // TABEL TRANSAKSI TERBARU DASHBOARD
    // =================================
    private final JLabel lblJudulTransaksiTerbaru = new JLabel("TRANSAKSI TERBARU");
    private final JTable tabelTransaksiTerbaru = new JTable();
    private final JScrollPane scrollTransaksiTerbaru = new JScrollPane(tabelTransaksiTerbaru);
    private final JTextField fieldCariTanggal = new JTextField();
    
    // grafik transaksi per hari
    private final GrafikTransaksiHarian grafikTransaksiHarian = new GrafikTransaksiHarian();
    
    
    
    private ResponsiveImagePanel background; // dulu variabel lokal
    private Halaman halamanAktif = Halaman.DASHBOARD;
    private final JButton dashboard = new JButton(); //tombol menu dashboard
    private final GrafikPendapatanGame grafikPendapatanGame = new GrafikPendapatanGame();
    private final GrafikStatusTransaksi grafikStatus = new GrafikStatusTransaksi();
    private final JTextField fieldCariTransaksi = new JTextField();
    
    
    
    // grafik statistik penjualan dashboard
    private final GrafikPenjualanHarian grafikPenjualanHarian = new GrafikPenjualanHarian();
    
    // judul panel statistik penjualan
    private final JLabel lblJudulStatistikPenjualan = new JLabel("STATISTIK PENJUALAN");
    
    
    
    private final JLabel lblJudulTotalTransaksi = new JLabel("Total Transaksi", javax.swing.SwingConstants.CENTER);
    private final JLabel lblJudulTotalPendapatan = new JLabel("Total Pendapatan", javax.swing.SwingConstants.CENTER);
    private final JLabel lblJudulTotalPelanggan = new JLabel("Total Pelanggan", javax.swing.SwingConstants.CENTER);
    
    
    
    /**
     * Mengatur tampilan JTable transaksi.
     */
    private void aturTabelTransaksi() {
        tabelTransaksi.setModel(buatModelTransaksi());
        tabelTransaksi.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabelTransaksi.setForeground(Color.WHITE);
        tabelTransaksi.setBackground(new Color(4, 21, 48));
        tabelTransaksi.setGridColor(new Color(20, 92, 155));
        tabelTransaksi.setSelectionBackground(new Color(15, 91, 151));
        
        tabelTransaksi.setSelectionForeground(Color.WHITE);
        tabelTransaksi.setRowHeight(38);
        tabelTransaksi.setFillsViewportHeight(true);
        tabelTransaksi.setAutoCreateRowSorter(true);
        tabelTransaksi.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Header tabel
        JTableHeader header = tabelTransaksi.getTableHeader();
        header.setBackground(new Color(5, 44, 88));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("SansSerif", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(0, 58));
        header.setReorderingAllowed(false);
        
        // Scroll pane
        scrollTransaksi.setBorder(BorderFactory.createEmptyBorder());
        scrollTransaksi.setOpaque(false);
        scrollTransaksi.getViewport().setBackground(new Color(4, 21, 48));
        scrollTransaksi.getVerticalScrollBar().setUnitIncrement(16);
        
        background.revalidate();
        background.repaint();
    }
    
    
    
    private void aturTabelTransaksiTerbaru() {
        String[] kolom = {
            "KODE TRANSAKSI",
            "PELANGGAN",
            "TANGGAL",
            "TOTAL",
            "STATUS / BAYAR"
        };
        DefaultTableModel model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(
                    int row, int column) {
                return false;
            }
        };
        tabelTransaksiTerbaru.setModel(model);
        
        // Tampilan isi tabelTransaksiTerbaru
        tabelTransaksiTerbaru.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tabelTransaksiTerbaru.setForeground(Color.WHITE);
        tabelTransaksiTerbaru.setBackground(new Color(4, 21, 48));
        tabelTransaksiTerbaru.setGridColor(new Color(20, 92, 155));
        tabelTransaksiTerbaru.setSelectionBackground(new Color(15, 91, 151));
        tabelTransaksiTerbaru.setSelectionForeground(Color.WHITE);
        tabelTransaksiTerbaru.setRowHeight(48);
        tabelTransaksiTerbaru.setFillsViewportHeight(true);
        tabelTransaksiTerbaru.setAutoCreateRowSorter(false);
        tabelTransaksiTerbaru.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // tampilan Header
        JTableHeader header = tabelTransaksiTerbaru.getTableHeader();
        header.setOpaque(true);
        header.setBackground(new Color(5, 44, 88));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("SansSerif", Font.BOLD, 11));
        header.setPreferredSize(new Dimension(0, 40));
        header.setReorderingAllowed(false);
        
        // scroll pane
        scrollTransaksiTerbaru.setBorder(BorderFactory.createLineBorder(new Color(20, 120, 190), 1));        
        scrollTransaksiTerbaru.setOpaque(false);
        scrollTransaksiTerbaru.getViewport().setOpaque(false);
        scrollTransaksiTerbaru.getViewport().setBackground(new Color(4, 21, 48));
        scrollTransaksiTerbaru.getVerticalScrollBar().setUnitIncrement(16);
        
        // judul panel
        lblJudulTransaksiTerbaru.setForeground(Color.WHITE);
        lblJudulTransaksiTerbaru.setFont(new Font("SansSerif", Font.BOLD, 20));
    }
    
    
    
    private final JPanel panelGridGame = new JPanel(new GridLayout(0, 5, 16, 16));
    private final JScrollPane scrollKelolaGame = new JScrollPane(panelGridGame);
    
    private final JButton btnTambahGame = new JButton("(+) TAMBAH GAME");
    private AksiKartuGame aksiKartuGame; // diisi dari page.java lewat setter
    
    
    
    /**
     * Membuat model tabel.
     */
    private DefaultTableModel buatModelTransaksi() {
        String[] kolom = {
            "Kode Transaksi",
            "Tanggal",
            "Pelanggan",
            "ID Player / Server",
            "Metode Bayar",
            "Status",
            "Pembayaran",
            "Total"
        };
        return new DefaultTableModel(kolom, 0) {

            @Override
            public boolean isCellEditable(
                    int row, int column) {
                return false;
            }
        };
    }
    
    
    
    /**
     * Menampilkan data transaksi dari Controller.
     */
    public void tampilkanDataTransaksi(
            List<transaksi> daftarTransaksi) {
        DefaultTableModel model = buatModelTransaksi();
        SimpleDateFormat formatTanggal = new SimpleDateFormat("dd-MM-yyyy HH:mm");
        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID")
        );
        formatRupiah.setMaximumFractionDigits(2);
        
        for (transaksi data : daftarTransaksi) {
            // format tanggal
            String tanggal = data.getTanggal() == null ? "-": formatTanggal.format(data.getTanggal());
            
            // Format ID Player dan Server
            String idPlayerServer = data.getIdPlayer() == null ? "-": data.getIdPlayer();
            if (data.getIdPlayer() != null && data.getIdServer() != null && !data.getIdServer().trim().isEmpty() && !"-".equals(data.getIdServer())) {
                idPlayerServer += " / " + data.getIdServer();
            }
            
            // format total transaksi
            String total = data.getTotal() == null ? "-" : formatRupiah.format(data.getTotal());
            
            // menambahkan data ke JTable
            model.addRow(new Object[]{
                data.getKodeTransaksi(),
                tanggal,
                data.getNamaPelanggan(),
                idPlayerServer,
                data.getNamaMetode(),
                data.getStatus(),
                data.getStatusPembayaran(),
                total
            });
        }
        
        // mengganti model tabel dengan data baru
        tabelTransaksi.setModel(model);
        
        // mengaktifkan sorting
        tabelTransaksi.setAutoCreateRowSorter((true));
        
        // mengatur lebar kolom
        int[] lebarKolom = {150, 145, 175, 155, 105, 125, 145, 130};
        for (int i = 0; i < lebarKolom.length; i++) {
            tabelTransaksi.getColumnModel().getColumn(i).setPreferredWidth(lebarKolom[i]);
        }
    }
    
    
    
    /**
     * Menampilkan lima transaksi terbaru pada Dashboard Admin.
     */
    public void tampilkanDataTransaksiTerbaru(List<transaksi> daftarTransaksi) {
        DefaultTableModel model = (DefaultTableModel) tabelTransaksiTerbaru.getModel();
        
        // membersihkan data sebelumnya
        model.setRowCount(0);
        SimpleDateFormat formatTanggal = new SimpleDateFormat("dd-MM HH:mm");
        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        formatRupiah.setMaximumFractionDigits(0);
        
        // jika belum ada transaksi
        if (daftarTransaksi == null || daftarTransaksi.isEmpty()) {
            model.addRow(new Object[] {
                "Belum ada transaksi",
            "-",
            "-",
            "-",
            "-"
            });
            return;
        }
        // memasukkan data transaksi
        for (transaksi data : daftarTransaksi) {
            // Kode Transaksi
            String kode = data.getKodeTransaksi() == null ? "-" : data.getKodeTransaksi();
            
            // Nama Pelanggan
            String pelanggan = data.getNamaPelanggan() == null ? "-" : data.getNamaPelanggan();
            
            // Tanggal
            String tanggal = data.getTanggal() == null ? "-" : formatTanggal.format(data.getTanggal());
            
            // Total Pembayaran
            String total = data.getTotal() == null ? "-" : formatRupiah.format(data.getTotal());
            
            // menggabungkan status transaksi dengan status pembayaran
            String status = (data.getStatus() == null ? "-" : data.getStatus()) + " / " + (data.getStatusPembayaran() == null ? "-" : data.getStatusPembayaran());
            
            // memasukkan satu baris ke JTable
            model.addRow(new Object[]{kode, pelanggan, tanggal, total, status});
        }
        // mengatur lebar setiap kolom
        int[] lebarKolom = {130, 125, 105, 110, 150};
        for (int i = 0; i < lebarKolom.length; i++) {
            tabelTransaksiTerbaru.getColumnModel().getColumn(i).setPreferredWidth(lebarKolom[i]);
        }
    }
    
    
    
    public void tampilkanPendapatangame(List<pendapatan_game> data) {
        grafikPendapatanGame.setData(data);
    }
    
    
    
    public void tampilkanStatusTransaksi(List<status_transaksi> data) {
        grafikStatus.setData(data);
    }
    
    
    
    /**
     * Menampilkan grafik Statistik Penjualan.
     */
    public void tampilkanGrafikPenjualanHarian(List<penjualan_harian> data) {
        grafikPenjualanHarian.setData(data);
        grafikPenjualanHarian.revalidate();
        grafikPenjualanHarian.repaint();
    }
    
    
    
    public void tampilkanRingkasanHariIni(model.ringkasan_laporan data) {
        java.text.NumberFormat fmt = java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("id", "ID"));
        fmt.setMaximumFractionDigits(0);
        
        lblTransaksiHariIni.setText(String.valueOf(data.getTotalTransaksi()));
        lblPendapatanHariIni.setText(fmt.format(data.getTotalPendapatan()));
        lblPelangganHariIni.setText(String.valueOf(data.getTotalPelanggan()));
    }
    
    
    
    public void tampilkanDaftarGame(java.util.List<game> daftarGame) {
        panelGridGame.removeAll(); // bersihkan kartu lama sebelum diisi ulang
        for (game satu : daftarGame) {
            panelGridGame.add(new KartuGame(satu, aksiKartuGame));
        }
        panelGridGame.revalidate();
        panelGridGame.repaint();
    }
    
    
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        kelola_game = new javax.swing.JButton();
        transaksi = new javax.swing.JButton();
        laporan = new javax.swing.JButton();
        pengaturan = new javax.swing.JButton();
        logout = new javax.swing.JButton();
        searchbar_kodeTransaksi = new javax.swing.JTextField();
        btn_search_transaksi = new javax.swing.JButton();
        searchbar_tanggal = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        kelola_game.setContentAreaFilled(false);
        getContentPane().add(kelola_game, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 160, 140, 20));

        transaksi.setContentAreaFilled(false);
        transaksi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                transaksiActionPerformed(evt);
            }
        });
        getContentPane().add(transaksi, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 240, 110, 20));

        laporan.setContentAreaFilled(false);
        getContentPane().add(laporan, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 320, 90, 20));

        pengaturan.setBorderPainted(false);
        pengaturan.setContentAreaFilled(false);
        pengaturan.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        getContentPane().add(pengaturan, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 400, -1, 20));

        logout.setContentAreaFilled(false);
        logout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                logoutActionPerformed(evt);
            }
        });
        getContentPane().add(logout, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 850, 140, 30));

        searchbar_kodeTransaksi.setToolTipText("cari berdasarkan kode transaksi");
        searchbar_kodeTransaksi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                searchbar_kodeTransaksiActionPerformed(evt);
            }
        });
        getContentPane().add(searchbar_kodeTransaksi, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 160, 520, -1));

        btn_search_transaksi.setContentAreaFilled(false);
        getContentPane().add(btn_search_transaksi, new org.netbeans.lib.awtextra.AbsoluteConstraints(1470, 140, -1, 40));
        getContentPane().add(searchbar_tanggal, new org.netbeans.lib.awtextra.AbsoluteConstraints(1390, 150, -1, -1));

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/3(2).png"))); // NOI18N
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1560, 880));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void logoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_logoutActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_logoutActionPerformed

    private void transaksiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_transaksiActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_transaksiActionPerformed

    private void searchbar_kodeTransaksiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchbar_kodeTransaksiActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_searchbar_kodeTransaksiActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(dashboard_admin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(dashboard_admin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(dashboard_admin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(dashboard_admin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new dashboard_admin().setVisible(true);
            }
        });
    }
    
    
    
    private final JLabel lblTotalTransaksi = new JLabel("0", javax.swing.SwingConstants.CENTER);
    private final JLabel lblTotalPendapatan = new JLabel("Rp 0", javax.swing.SwingConstants.CENTER);
    private final JLabel lblTotalPelanggan = new JLabel("Rp 0", javax.swing.SwingConstants.CENTER);
    
    private final JLabel lblTransaksiHariIni = new JLabel("0", javax.swing.SwingConstants.CENTER);
    private final JLabel lblPendapatanHariIni = new JLabel("Rp 0", javax.swing.SwingConstants.CENTER);
    private final JLabel lblPelangganHariIni = new JLabel("0", javax.swing.SwingConstants.CENTER);

    private final JLabel lblJudulTransaksiHariIni = new JLabel("Transaksi Hari Ini", javax.swing.SwingConstants.CENTER);
    private final JLabel lblJudulPendapatanHariIni = new JLabel("Pendapatan Hari Ini", javax.swing.SwingConstants.CENTER);
    private final JLabel lblJudulPelangganHariIni = new JLabel("Transaksi Pelanggan Hari Ini", javax.swing.SwingConstants.CENTER);
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_search_transaksi;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JButton kelola_game;
    private javax.swing.JButton laporan;
    private javax.swing.JButton logout;
    private javax.swing.JButton pengaturan;
    private javax.swing.JTextField searchbar_kodeTransaksi;
    private javax.swing.JTextField searchbar_tanggal;
    private javax.swing.JButton transaksi;
    // End of variables declaration//GEN-END:variables
}