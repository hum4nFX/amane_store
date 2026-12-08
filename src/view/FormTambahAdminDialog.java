/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import java.awt.BorderLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Dialog form untuk menambah akun admin baru. Dipanggil lewat
 * FormTambahAdminDialog.tampilkan(parent). Mengembalikan array
 * {nama, email, password}, atau null kalau pengguna menekan Batal.
 *
 * Validasi di sini hanya memeriksa hal yang bisa dicek tanpa database
 * (field kosong, konfirmasi password cocok). Pengecekan "apakah
 * username/email sudah dipakai" tetap dilakukan di database lewat
 * tambah_admin(), sama seperti pola pendaftaran pelanggan biasa.
 */
public class FormTambahAdminDialog extends JDialog {
    private final JTextField fieldNama = new JTextField(20);
    private final JTextField fieldEmail = new JTextField(20);
    private final JPasswordField fieldPassword = new JPasswordField(20);
    private final JPasswordField fieldKonfirmasi = new JPasswordField(20);

    private String[] hasil;   // null kalau dibatalkan
    
    
    
    private FormTambahAdminDialog(Frame parent) {
        super(parent, "Tambah Admin Baru", true);   // true = modal

        setLayout(new BorderLayout(10, 10));
        add(buatPanelForm(), BorderLayout.CENTER);
        add(buatPanelTombol(), BorderLayout.SOUTH);
        
        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }
    
    
    
    private JPanel buatPanelForm() {
        JPanel panel = new JPanel(new GridLayout(4, 1, 4, 10));
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 0, 16));

        panel.add(baris("Username", fieldNama));
        panel.add(baris("Email", fieldEmail));
        panel.add(baris("Password", fieldPassword));
        panel.add(baris("Konfirmasi Password", fieldKonfirmasi));

        return panel;
    }
    
    
    
    private JPanel baris(String label, java.awt.Component komponen) {
        JPanel panel = new JPanel(new BorderLayout(4, 2));
        panel.add(new JLabel(label), BorderLayout.NORTH);
        panel.add(komponen, BorderLayout.CENTER);
        return panel;
    }
    
    
    
    private JPanel buatPanelTombol() {
        JPanel panel = new JPanel();

        JButton btnSimpan = new JButton("Simpan");
        btnSimpan.addActionListener(e -> {
            if (validasi()) {
                hasil =
                        new String[]{
                            fieldNama.getText().trim(),
                            fieldEmail.getText().trim(),
                            new String(fieldPassword.getPassword())
                };
                dispose();
            }
        });

        JButton btnBatal = new JButton("Batal");
        btnBatal.addActionListener(e -> {
            hasil = null;
            dispose();
        });

        panel.add(btnSimpan);
        panel.add(btnBatal);
        return panel;
    }
    
    
    
    private boolean validasi() {
        String nama = fieldNama.getText().trim();
        String email = fieldEmail.getText().trim();
        String password = new String(fieldPassword.getPassword());
        String konfirmasi = new String(fieldKonfirmasi.getPassword());

        if (nama.isEmpty() || email.isEmpty() || password.isEmpty() || konfirmasi.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua kolom wajib diisi.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (nama.length() < 3) {
            JOptionPane.showMessageDialog(this, "Username minimal 3 karakter.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            JOptionPane.showMessageDialog(this, "Format email tidak valid.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (!password.equals(konfirmasi)) {
            JOptionPane.showMessageDialog(this, "Konfirmasi password tidak cocok.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this, "Password minimal 6 karakter.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }
    
    
    
    /**
     * Membuka dialog dan menunggu sampai ditutup (modal).
     * Mengembalikan {nama, email, password}, atau null kalau dibatalkan.
     */
    public static String[] tampilkan(Frame parent) {
        FormTambahAdminDialog dialog = new FormTambahAdminDialog(parent);
        dialog.setVisible(true);
        return dialog.hasil;
    }
}