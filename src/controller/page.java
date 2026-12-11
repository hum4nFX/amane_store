package controller;

import Utils.AutentikasiException;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

import model.Akun;
import skema.akun.AkunDAO;

import view.frontpage;
import view.login;

import view_admin.dashboard;
import view_admin.kelola_game;
import view_admin.transaksi;
import view_admin.laporan;

import view_admin.pengaturan;
import view.login_customer;

public class page {

    // ==========================================
    // MODEL / DAO
    // ==========================================
    private final AkunDAO akun = new AkunDAO();

    // ==========================================
    // VIEW
    // ==========================================
    private final frontpage fp = new frontpage();
    private final login lg = new login();

    private final dashboard da = new dashboard();
    private final kelola_game kg = new kelola_game();
    private final transaksi tr = new transaksi();
    
    
    
    private final login_customer lc = new login_customer();
    private final LoginCustomerController loginCustomerController = new LoginCustomerController(lc);
    
    
    
    // ==========================================
    // CONTROLLER
    // ==========================================
    private final BarangController barangController = new BarangController(kg.DSget_topup_panel());

    private final TransaksiController transaksiController = new TransaksiController(tr);
    
    
    
    private final laporan lp = new laporan();
    private final pengaturan pg = new pengaturan();
    
    
    
    // ==========================================
    // CONSTRUCTOR
    // ==========================================
    public page() {

        // Sembunyikan halaman selain frontpage
        lg.setVisible(false);
        da.setVisible(false);
        kg.setVisible(false);
        tr.setVisible(false);

        // Tampilkan halaman awal
        fp.setVisible(true);

        // ======================================
        // FRONT PAGE -> LOGIN
        // ======================================
        fp.get_btn_login().addActionListener(
                new login_btn_listener()
        );
        
        
        
        // ======================================
        // LOGIN -> FRONT PAGE
        // ======================================
        lg.getBackToFrontPageButton().addActionListener(e -> {
            tampilkanFrontpage();
        });
        
        
        
        // ======================================
        // FRONT PAGE -> LOGIN CUSTOMER
        // ======================================
        fp.get_btn_loginCustomer().addActionListener(e -> {
            fp.setVisible(false);
            lc.setVisible(true);
            lc.setExtendedState(JFrame.MAXIMIZED_BOTH);
        });
        
        
        
        // ======================================
        // LOGIN -> DASHBOARD
        // ======================================
        lg.get_login_btn().addActionListener(
                new login_klik_btn_listener()
        );

        // ======================================
        // DASHBOARD -> KELOLA GAME
        // ======================================
        da.KGget_topup_btn().addActionListener(e -> {
            tampilkanKelolaGame();
        });

        // ======================================
        // DASHBOARD -> TRANSAKSI
        // ======================================
        da.getTransaksiButton().addActionListener(e -> {
            tampilkanTransaksi();
        });

        // ======================================
        // KELOLA GAME -> DASHBOARD
        // ======================================
        kg.getDashboardButton().addActionListener(e -> {
            tampilkanDashboard();
        });

        // ======================================
        // KELOLA GAME -> TRANSAKSI
        // ======================================
        kg.getTransaksiButton().addActionListener(e -> {
            tampilkanTransaksi();
        });

        // ======================================
        // TRANSAKSI -> DASHBOARD
        // ======================================
        tr.getDashboardButton().addActionListener(e -> {
            tampilkanDashboard();
        });

        // ======================================
        // TRANSAKSI -> KELOLA GAME
        // ======================================
        tr.getKelolaGameButton().addActionListener(e -> {
            tampilkanKelolaGame();
        });

        // ======================================
        // LOGOUT
        // ======================================
        da.getLogoutButton().addActionListener(e -> {
            proses_logout();
        });

        kg.getLogoutButton().addActionListener(e -> {
            proses_logout();
        });

        tr.getLogoutButton().addActionListener(e -> {
            proses_logout();
        });
        
        
        
        lp.setVisible(false);
        
        da.getLaporanButton().addActionListener(e -> tampilkanLaporan());
        kg.getLaporanButton().addActionListener(e -> tampilkanLaporan());
        tr.getLaporanButton().addActionListener(e -> tampilkanLaporan());
        
        lp.getDashboardButton().addActionListener(e -> tampilkanDashboard());
        lp.KGget_topup_btn().addActionListener(e -> tampilkanKelolaGame());
        lp.getTransaksiButton().addActionListener(e -> tampilkanTransaksi());
        lp.getLogoutButton().addActionListener(e -> proses_logout());
        
        
        
        // ======================================
        // NAVIGASI KE/DARI PENGATURAN
        // ======================================
        // PENTING: baris-baris ini didaftarkan SEKALI di sini, di constructor.
        // Jangan dipindah ke dalam sembunyikanSemuaHalaman() atau method
        // navigasi lain yang dipanggil berulang -- addActionListener yang
        // dipanggil berkali-kali akan membuat listener dobel, bertumpuk
        // setiap kali method itu dipanggil.
        da.getPengaturanButton().addActionListener(e -> tampilkanPengaturan());
        kg.getPengaturanButton().addActionListener(e -> tampilkanPengaturan());
        tr.getPengaturanButton().addActionListener(e -> tampilkanPengaturan());
        lp.getPengaturanButton().addActionListener(e -> tampilkanPengaturan());
        pg.getDashboardButton().addActionListener(e -> tampilkanDashboard());
        pg.KGget_topup_btn().addActionListener(e -> tampilkanKelolaGame());
        pg.getTransaksiButton().addActionListener(e -> tampilkanTransaksi());
        pg.getLaporanButton().addActionListener(e -> tampilkanLaporan());
        pg.getLogoutButton().addActionListener(e -> proses_logout());
        
        
        
        lg.setVisible(false);
        da.setVisible(false);
        kg.setVisible(false);
        tr.setVisible(false);
        lc.setVisible(false);   // tambahkan ini
        
        
        
        // LOGIN CUSTOMER -> FRONT PAGE
        lc.getBackToFrontPageButton().addActionListener(e -> {
            tampilkanFrontpage();
        });
    }
    
    
    
    // ==========================================
    // NAVIGATION
    // ==========================================
    private void sembunyikanSemuaHalaman() {

        fp.setVisible(false);
        lg.setVisible(false);
        lc.setVisible(false);

        da.setVisible(false);
        kg.setVisible(false);
        tr.setVisible(false);
        
        
        
        lp.setVisible(false);
        pg.setVisible(false);
    }
    private void tampilkanDashboard() {
        sembunyikanSemuaHalaman();

        // Ambil data terbaru setiap dashboard dibuka
        da.refreshDashboard();

        da.setVisible(true);
        da.setExtendedState(JFrame.MAXIMIZED_BOTH);
    }
    private void tampilkanKelolaGame() {
        sembunyikanSemuaHalaman();

        kg.setVisible(true);
        kg.setExtendedState(JFrame.MAXIMIZED_BOTH);
    }
    private void tampilkanFrontpage() {
        // Sembunyikan semua halaman
        sembunyikanSemuaHalaman();

        // Tampilkan kembali Frontpage
        fp.setVisible(true);
        fp.setExtendedState(JFrame.MAXIMIZED_BOTH);
        fp.toFront();
    }
    private void tampilkanTransaksi() {
        sembunyikanSemuaHalaman();

        tr.setVisible(true);
        tr.setExtendedState(JFrame.MAXIMIZED_BOTH);
    }
    
    
    
    // ==========================================
    // LOGIN
    // ==========================================
    private class login_btn_listener implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {

            fp.setVisible(false);
            lg.setVisible(true);

            lg.setExtendedState(JFrame.MAXIMIZED_BOTH);
        }
    }

    private class login_klik_btn_listener implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {

            proses_login();
        }
    }

    private void proses_login() {

        String username = lg.getField_username()
                .getText()
                .trim();

        String password = new String(
                lg.getField_password().getPassword()
        );

        if (username.isEmpty() || password.isEmpty()) {

            JOptionPane.showMessageDialog(
                    lg,
                    "Username dan password wajib diisi!",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        try {

            Akun pengguna = akun.login(username, password);

            if (pengguna == null) {

                JOptionPane.showMessageDialog(
                        lg,
                        "Login gagal. Periksa kembali akun Anda.",
                        "Login Gagal",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            // Batasi halaman admin hanya untuk ADMIN
            if (!pengguna.isAdmin()) {

                JOptionPane.showMessageDialog(
                        lg,
                        "Akun ini tidak memiliki akses administrator.",
                        "Akses Ditolak",
                        JOptionPane.WARNING_MESSAGE
                );

                lg.getField_password().setText("");
                return;
            }

            JOptionPane.showMessageDialog(
                    lg,
                    "Selamat datang, " + pengguna.getNama(),
                    "Login Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );

            lg.getField_password().setText("");

            tampilkanDashboard();

        } catch (AutentikasiException ex) {

            JOptionPane.showMessageDialog(
                    lg,
                    ex.getMessage(),
                    "Login Gagal",
                    JOptionPane.ERROR_MESSAGE
            );

            lg.getField_password().setText("");

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    lg,
                    "Terjadi kesalahan: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ==========================================
    // LOGOUT
    // ==========================================
    private void proses_logout() {

        int pilihan = JOptionPane.showConfirmDialog(
                da.isVisible() ? da : kg.isVisible() ? kg : tr,
                "Apakah Anda yakin ingin logout?",
                "Konfirmasi Logout",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        sembunyikanSemuaHalaman();

        // Bersihkan password
        lg.getField_password().setText("");

        // Kembali ke halaman login
        lg.setVisible(true);
        lg.setExtendedState(JFrame.MAXIMIZED_BOTH);
    }
    
    
    
    private void tampilkanLaporan() {
        sembunyikanSemuaHalaman();
        lp.muatPendapatanGame();
        lp.setVisible(true);
        lp.setExtendedState(JFrame.MAXIMIZED_BOTH);
    }
    
    
    
    private void tampilkanPengaturan() {
        sembunyikanSemuaHalaman();
        pg.setVisible(true);
        pg.setExtendedState(JFrame.MAXIMIZED_BOTH);
    }
}