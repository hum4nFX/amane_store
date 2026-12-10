package controller;

import javax.swing.JOptionPane;

import model.Akun;
import skema.akun.AkunDAO;
import Utils.AutentikasiException;
import view.login_customer;
import view.Home;

public class LoginCustomerController {

    private final login_customer lc;
    private final AkunDAO akunDAO = new AkunDAO();

    // HALAMAN HOME CUSTOMER
    private final Home home = new Home();

    public LoginCustomerController(login_customer lc) {
        this.lc = lc;

        initListener();
    }

    private void initListener() {
        lc.get_login_btn().addActionListener(e -> prosesLogin());
    }

    private void prosesLogin() {

        String nama = lc.getField_username().getText().trim();

        String password = new String(
                lc.getField_password().getPassword()
        );

        // ==========================================
        // VALIDASI INPUT
        // ==========================================
        if (nama.isEmpty() || nama.equals("Username")
                || password.isEmpty() || password.equals("Password")) {

            JOptionPane.showMessageDialog(
                    lc,
                    "Username dan password wajib diisi.",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {

            Akun pengguna = akunDAO.login(nama, password);

            // ==========================================
            // VALIDASI ROLE CUSTOMER
            // ==========================================
            if (!"CUSTOMER".equalsIgnoreCase(pengguna.getRole())) {

                JOptionPane.showMessageDialog(
                        lc,
                        "Akun ini bukan akun Customer.",
                        "Akses Ditolak",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            // ==========================================
            // LOGIN BERHASIL
            // ==========================================
            JOptionPane.showMessageDialog(
                    lc,
                    "Login Customer berhasil!\nSelamat datang, "
                    + pengguna.getNama(),
                    "Login Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );

            // BERSIHKAN PASSWORD
            lc.getField_password().setText("");

            // ==========================================
            // NAVIGASI KE HOME CUSTOMER
            // ==========================================
            lc.setVisible(false);
            home.setLocationRelativeTo(null);
            home.setVisible(true);

        } catch (AutentikasiException e) {

            JOptionPane.showMessageDialog(
                    lc,
                    e.getMessage(),
                    "Login Gagal",
                    JOptionPane.ERROR_MESSAGE
            );

            lc.getField_password().setText("");
        }
    }
}
