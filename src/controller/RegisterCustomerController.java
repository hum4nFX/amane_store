
package controller;

import java.awt.Color;
import javax.swing.JOptionPane;

import view.register_customer;
import skema.akun.AkunDAO;
import Utils.AutentikasiException;

public class RegisterCustomerController {

    private final register_customer rc;
    private final AkunDAO akunDAO = new AkunDAO();

    private final Color warnaPlaceholder =
        new Color(130, 150, 180);

    public RegisterCustomerController(register_customer rc) {
        this.rc = rc;

        initListener();
    }

    private void initListener() {
        rc.getRegisterButton().addActionListener(
            e -> prosesRegister()
        );
    }

    private void prosesRegister() {

        String nama = rc.getField_username().getText().trim();

        String email = rc.getField_email().getText().trim();

        String password = new String(
            rc.getField_password().getPassword()
        );

        String confirmPassword = new String(
            rc.getField_confirm_password().getPassword()
        );

        // =================================
        // VALIDASI INPUT
        // =================================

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

        // =================================
        // VALIDASI USERNAME
        // =================================

        if (nama.length() < 3 || nama.length() > 100) {

            tampilkanPesan(
                "Username harus terdiri dari 3-100 karakter.",
                "Validasi",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // =================================
        // VALIDASI EMAIL
        // =================================

        String polaEmail =
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

        if (!email.matches(polaEmail) || email.length() > 150) {

            tampilkanPesan(
                "Format email tidak valid.",
                "Validasi",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // =================================
        // VALIDASI PASSWORD
        // =================================

        if (password.length() < 8) {

            tampilkanPesan(
                "Password minimal 8 karakter.",
                "Validasi",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // =================================
        // VALIDASI CONFIRM PASSWORD
        // =================================

        if (!password.equals(confirmPassword)) {

            tampilkanPesan(
                "Password dan Confirm Password tidak cocok.",
                "Validasi",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // =================================
        // SIMPAN KE DATABASE
        // =================================

        try {

            akunDAO.registerAccount(
                nama,
                email.toLowerCase(),
                password
            );

            tampilkanPesan(
                "Registrasi Customer berhasil!\n"
                + "Silakan login menggunakan akun kamu.",
                "Register Berhasil",
                JOptionPane.INFORMATION_MESSAGE
            );

            bersihkanForm();

            rc.setVisible(false);

        } catch (AutentikasiException e) {

            tampilkanPesan(
                e.getMessage(),
                "Register Gagal",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void bersihkanForm() {

        rc.getField_username().setText("Username");
        rc.getField_username().setForeground(warnaPlaceholder);

        rc.getField_email().setText("Email");
        rc.getField_email().setForeground(warnaPlaceholder);

        rc.getField_password().setEchoChar((char) 0);
        rc.getField_password().setText("Password");
        rc.getField_password().setForeground(warnaPlaceholder);

        rc.getField_confirm_password().setEchoChar((char) 0);
        rc.getField_confirm_password().setText("Confirm Password");
        rc.getField_confirm_password().setForeground(warnaPlaceholder);
    }

    private void tampilkanPesan(
        String pesan,
        String judul,
        int tipe
    ) {
        JOptionPane.showMessageDialog(
            rc,
            pesan,
            judul,
            tipe
        );
    }
}
