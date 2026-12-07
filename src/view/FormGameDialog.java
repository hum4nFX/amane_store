/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import java.awt.BorderLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption; 
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import model.game;

/**
 * Dialog form untuk Tambah Game (dibuka dengan dataAwal = null)
 * dan Ubah Game (dibuka dengan dataAwal berisi game yang mau diubah).
 * Dipanggil lewat FormGameDialog.tampilkan(parent, dataAwal),
 * hasilnya berupa game baru (sudah divalidasi) atau null kalau
 * pengguna menekan Batal / menutup dialog.
 */
public class FormGameDialog extends JDialog {
    private final JTextField fieldNama = new JTextField(25);
    private final JTextField fieldDeveloper = new JTextField(25);
    private final JTextArea fieldDeskripsi = new JTextArea(4, 25);
    private final JComboBox<String> comboStatus = new JComboBox<>(new String[]{"ACTIVE", "INACTIVE"});
    private final JTextField fieldGambar = new JTextField(25);
    private final JButton btnPilihGambar = new JButton("PILIH GAMBAR...");
    
    
    
    private game hasil; // null kalau dibatalkan
    
    
    
    private FormGameDialog(Frame parent, game dataAwal) {
        super(parent, dataAwal == null ? "Tambah Game" : "Ubah Game", true);  // true = modal
        if (dataAwal != null) {
            fieldNama.setText(dataAwal.getNamaGame());
            fieldDeveloper.setText(dataAwal.getDeveloper());
            fieldDeskripsi.setText(dataAwal.getDeskripsi());
            comboStatus.setSelectedItem(dataAwal.getStsAktif());
            fieldGambar.setText(dataAwal.getGambarUrl());
        }
        
        // Nama file TIDAK BOLEH diketik manual, supaya tidak ada typo yang membuat gambar tidak ditemukan nanti.
        // Hanya diisi lewat tombol "Pilih Gambar...", yang juga menyalin filenya.
        fieldGambar.setEditable(false);
        btnPilihGambar.addActionListener(e -> pilihGambar());
        
        setLayout(new BorderLayout(10, 10));
        add(buatPanelForm(), BorderLayout.CENTER);
        add(buatPanelTombol(dataAwal), BorderLayout.SOUTH);
        
        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }
    
    
    
    private JPanel buatPanelForm() {
        JPanel panel = new JPanel(new GridLayout(5, 1, 4, 8));
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 0, 16));
        
        panel.add(baris("NAMA GAME: ", fieldNama));
        panel.add(baris("DEVELOPER: ", fieldDeveloper));
        panel.add(baris("STATUS", comboStatus));
        JPanel panelGambar = new JPanel(new BorderLayout(6, 0));
        panelGambar.add(fieldGambar, BorderLayout.CENTER);
        panelGambar.add(btnPilihGambar, BorderLayout.EAST); 
        panel.add(baris("GAMBAR GAME: ", panelGambar));
        
        JPanel panelDeskripsi = new JPanel(new BorderLayout(4, 2));
        panelDeskripsi.add(new JLabel("Deskripsi"), BorderLayout.NORTH);
        fieldDeskripsi.setLineWrap(true);
        fieldDeskripsi.setWrapStyleWord(true);
        panelDeskripsi.add(new JScrollPane(fieldDeskripsi), BorderLayout.CENTER);
        panel.add(panelDeskripsi);

        return panel;
    }
    
    
    
    private JPanel baris(String label, java.awt.Component komponen) {
        JPanel panel = new JPanel(new BorderLayout(4, 2));
        panel.add(new JLabel(label), BorderLayout.NORTH);
        panel.add(komponen, BorderLayout.CENTER);
        return panel;
    }
    
    
    
    private JPanel buatPanelTombol(game dataAwal) {
        JPanel panel = new JPanel();

        JButton btnSimpan = new JButton("Simpan");
        btnSimpan.addActionListener(e -> {
            if (validasi()) {
                hasil = new game(
                        dataAwal == null ? 0 : dataAwal.getIdGame(),  // id diisi ulang oleh DAO kalau tambah baru
                        fieldNama.getText().trim(),
                        fieldDeveloper.getText().trim(),
                        fieldDeskripsi.getText().trim(),
                        (String) comboStatus.getSelectedItem(),
                        fieldGambar.getText().trim(),
                        dataAwal == null ? 0 : dataAwal.getJumlahPaket()
                );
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
    
    
    
    /**
     * Membuka jendela "File Upload" bawaan sistem (JFileChooser), lalu
     * menyalin gambar yang dipilih ke folder src/image/game/ milik project.
     * Juga disalin ke folder hasil kompilasi (build/classes/image/game/),
     * supaya gambarnya langsung terlihat tanpa harus Clean and Build dulu.
     */
    private void pilihGambar() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih Gambar Game");
        chooser.setFileFilter(new FileNameExtensionFilter("File Gambar (*.png, *.jpg, *.jpeg)", "png", "jpg", "jpeg"));
        int pilihan = chooser.showOpenDialog(this);
        if (pilihan != JFileChooser.APPROVE_OPTION) {
            return;   // pengguna menekan Cancel

        }
        File sumber = chooser.getSelectedFile();
        // Nama file dirapikan: huruf kecil, spasi jadi underscore,
        // supaya cocok dengan konvensi nama file gambar lain di project.
        String namaFile = sumber.getName().toLowerCase().replaceAll("\\s+", "_");
        try {
            Path tujuanSrc = Paths.get("src", "image", "game", namaFile);
            Files.createDirectories(tujuanSrc.getParent());
            Files.copy(sumber.toPath(), tujuanSrc, StandardCopyOption.REPLACE_EXISTING);
            // Salin juga ke folder hasil kompilasi, supaya KartuGame yang
            // membaca lewat getClass().getResource() langsung menemukannya
            // tanpa perlu Clean and Build dulu.
            Path tujuanBuild = Paths.get("build", "classes", "image", "game", namaFile);
            if (Files.exists(tujuanBuild.getParent() == null ? Paths.get(".") : tujuanBuild.getParent().getParent())) {
                Files.createDirectories(tujuanBuild.getParent());
                Files.copy(sumber.toPath(), tujuanBuild, StandardCopyOption.REPLACE_EXISTING);
            }
            fieldGambar.setText(namaFile);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menyalin gambar:\n" + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    
    
    /** Validasi sederhana di sisi form, sebelum data dikirim ke DAO. */
    private boolean validasi() {
        if (fieldNama.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama game wajib diisi.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        String gambar = fieldGambar.getText().trim();
        if (!gambar.isEmpty() && !gambar.matches("(?i).+\\.(png|jpg|jpeg)")) {
            JOptionPane.showMessageDialog(this,
                    "Nama file gambar harus berakhiran .png, .jpg, atau .jpeg.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }
    
    
    
    /**
     * Membuka dialog dan MENUNGGU sampai pengguna menutup form (dialog bersifat modal). dataAwal = null berarti mode Tambah,
     * selain itu berarti mode Ubah dengan field sudah terisi. Mengembalikan game hasil input, atau null kalau dibatalkan.
     */
    public static game tampilkan(Frame parent, game dataAwal) {
        FormGameDialog dialog = new FormGameDialog(parent, dataAwal);
        dialog.setVisible(true);   // baris ini blocking sampai dialog ditutup
        return dialog.hasil;
    }
}