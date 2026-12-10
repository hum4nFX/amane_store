package controller;

import javax.swing.JOptionPane;
import view.register;
import view.login;
import view.frontpage;
import skema.akun.AkunDAO;
import Utils.AutentikasiException;

public class RegisterController {

    private final register rg;
    private final login lg;
    private final frontpage fp;

    private final AkunDAO akunDAO = new AkunDAO();

    public RegisterController(
            register rg,
            login lg,
            frontpage fp
    ) {
        this.rg = rg;
        this.lg = lg;
        this.fp = fp;

        initListener();
    }

    private void initListener() {

        rg.getRegisterButton().addActionListener(e -> {
            prosesRegister();
        });

        rg.getBackToFrontPageButton().addActionListener(e -> {
            rg.setVisible(false);
            lg.setVisible(false);
            fp.setVisible(true);
        });
    }

    private void prosesRegister() {

        String nama = rg.getField_username().getText().trim();
        String email = rg.getField_email().getText().trim();

        String password = new String(
                rg.getField_password().getPassword()
        );

        String confirmPassword = new String(
                rg.getField_confirm_password().getPassword()
        );

        // VALIDASI PLACEHOLDER DAN INPUT KOSONG
        if (nama.isEmpty() || nama.equals("Username")
                || email.isEmpty() || email.equals("Email")
                || password.isEmpty() || password.equals("Password")
                || confirmPassword.isEmpty()
                || confirmPassword.equals("Confirm Password")) {

            tampilkanPesan(
                    "Semua field wajib diisi.",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // VALIDASI PANJANG USERNAME
        if (nama.length() < 3 || nama.length() > 100) {
            tampilkanPesan(
                    "Username harus terdiri dari 3-100 karakter.",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // VALIDASI EMAIL
        String polaEmail
                = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

        if (!email.matches(polaEmail) || email.length() > 150) {
            tampilkanPesan(
                    "Format email tidak valid.",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // VALIDASI PASSWORD
        if (password.length() < 8) {
            tampilkanPesan(
                    "Password minimal 8 karakter.",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // VALIDASI CONFIRM PASSWORD
        if (!password.equals(confirmPassword)) {
            tampilkanPesan(
                    "Password dan Confirm Password tidak cocok.",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE
            );
            rg.getField_confirm_password().setText("");
            return;
        }

        try {

            akunDAO.registerAccount(
                    nama,
                    email.toLowerCase(),
                    password
            );

            tampilkanPesan(
                    "Registrasi berhasil!\nSilakan login menggunakan akun baru kamu.",
                    "Register Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );

            bersihkanForm();

            rg.setVisible(false);
            lg.setVisible(true);

        } catch (AutentikasiException e) {

            tampilkanPesan(
                    e.getMessage(),
                    "Register Gagal",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void bersihkanForm() {

        rg.getField_username().setText("");
        rg.getField_email().setText("");
        rg.getField_password().setText("");
        rg.getField_confirm_password().setText("");
    }

    private void tampilkanPesan(
            String pesan,
            String judul,
            int tipe
    ) {
        JOptionPane.showMessageDialog(
                rg,
                pesan,
                judul,
                tipe
        );
    }
}
