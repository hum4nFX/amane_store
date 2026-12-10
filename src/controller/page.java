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

    // ==========================================
    // CONTROLLER
    // ==========================================
    private final BarangController barangController
            = new BarangController(kg.DSget_topup_panel());

    private final TransaksiController transaksiController
            = new TransaksiController(tr);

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
    }

    // ==========================================
    // NAVIGATION
    // ==========================================
    private void sembunyikanSemuaHalaman() {

        fp.setVisible(false);
        lg.setVisible(false);

        da.setVisible(false);
        kg.setVisible(false);
        tr.setVisible(false);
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
}
