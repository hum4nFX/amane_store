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

/**
 * Dialog form untuk mengubah password admin yang sedang login.
 * Dipanggil lewat FormUbahPasswordDialog.tampilkan(parent).
 * Mengembalikan array {passwordLama, passwordBaru}, atau null
 * kalau pengguna menekan Batal.
 *
 * Validasi di sini HANYA memeriksa hal yang bisa dicek tanpa database
 * (field kosong, konfirmasi tidak cocok). Pengecekan "apakah password
 * lama benar" tetap dilakukan di database lewat change_password(),
 * karena di situlah hash password yang sebenarnya tersimpan.
 */
public class FormUbahPasswordDialog extends JDialog {
    private final JPasswordField fieldLama = new JPasswordField(20);
    private final JPasswordField fieldBaru = new JPasswordField(20);
    private final JPasswordField fieldKonfirmasi = new JPasswordField(20);

    private String[] hasil;   // null kalau dibatalkan
 
    private FormUbahPasswordDialog(Frame parent) {
        super(parent, "Ubah Password", true);   // true = modal

        setLayout(new BorderLayout(10, 10));
        add(buatPanelForm(), BorderLayout.CENTER);
        add(buatPanelTombol(), BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }
    
    
    
    private JPanel buatPanelForm() {
        JPanel panel = new JPanel(new GridLayout(3, 1, 4, 10));
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 0, 16));
 
        panel.add(baris("Password Lama", fieldLama));
        panel.add(baris("Password Baru", fieldBaru));
        panel.add(baris("Konfirmasi Password Baru", fieldKonfirmasi));
 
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
                hasil = new String[]{
                    new String(fieldLama.getPassword()),
                    new String(fieldBaru.getPassword())};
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
        String lama = new String(fieldLama.getPassword());
        String baru = new String(fieldBaru.getPassword());
        String konfirmasi = new String(fieldKonfirmasi.getPassword());
 
        if (lama.isEmpty() || baru.isEmpty() || konfirmasi.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua kolom wajib diisi.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (!baru.equals(konfirmasi)) {
            JOptionPane.showMessageDialog(this, "Konfirmasi password baru tidak cocok.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (baru.length() < 6) {
            JOptionPane.showMessageDialog(this, "Password baru minimal 6 karakter.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }
    
    
    
    /**
     * Membuka dialog dan menunggu sampai ditutup (modal).
     * Mengembalikan {passwordLama, passwordBaru}, atau null kalau dibatalkan.
     */
    public static String[] tampilkan(Frame parent) {
        FormUbahPasswordDialog dialog = new FormUbahPasswordDialog(parent);
        dialog.setVisible(true);
        return dialog.hasil;
    }
}