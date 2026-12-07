/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.CompoundBorder;
import model.game;

/**
 * Satu kartu untuk menampilkan ringkasan satu game di grid "Kelola Game".
 * lengkap dengan tombol Edit dan Hapus. Kartu ini tidak mengakses
 * database sama sekali; ia hanya memanggil AksiKartuGame saat tombol
 * diklik, dan controller (page.java) yang menindaklanjuti.
 */
public class KartuGame extends JPanel {
    private static final int SISI_GAMBAR = 180; // persegi: lebar = tinggi
    
    
    
    private static final Color WARNA_LATAR = new Color(10, 25, 55);
    private static final Color WARNA_GARIS = new Color(0, 160, 230);
    private static final Color WARNA_AKTIF = new Color(0, 200, 130);
    private static final Color WARNA_NONAKTIF = new Color(230, 60, 60);
    
    
    
    public KartuGame(game data, AksiKartuGame aksi) {
        setLayout(new BorderLayout(0, 6));
        setOpaque(true);
        setBackground(WARNA_LATAR);
        setBorder(new CompoundBorder(
                BorderFactory.createLineBorder(WARNA_GARIS, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        add(buatLabelGambar(data), BorderLayout.NORTH);
        add(buatPanelInfo(data), BorderLayout.CENTER);
        add(buatPanelTombol(data, aksi), BorderLayout.SOUTH);
    }
    private JLabel buatLabelGambar(game data) {
        JLabel lblGambar = new JLabel();
        lblGambar.setHorizontalAlignment(SwingConstants.CENTER);
        lblGambar.setPreferredSize((new Dimension(SISI_GAMBAR, SISI_GAMBAR)));
        lblGambar.setOpaque(true);
        lblGambar.setBackground(new Color(25, 35, 60));
        
        ImageIcon icon = muatGambar(data.getGambarUrl());
        if (icon != null) {
            lblGambar.setIcon(icon);
        } else {
            lblGambar.setText("GAMBAR TIDAK DITEMUKAN!");
            lblGambar.setForeground(Color.LIGHT_GRAY);
            lblGambar.setFont(new Font("SansSerif", Font.ITALIC, 12));
        }
        return lblGambar;
    }
    private JPanel buatPanelInfo(game data) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new javax.swing.BoxLayout(panel, javax.swing.BoxLayout.Y_AXIS));
        
        JLabel lblNama = new JLabel(data.getNamaGame());
        lblNama.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblNama.setForeground(Color.WHITE);
        lblNama.setAlignmentX(CENTER_ALIGNMENT);
        lblNama.setToolTipText(data.getNamaGame());
        
        JLabel lblPaket = new JLabel(data.getJumlahPaket() + " PAKET TERSEDIA!");
        lblPaket.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblPaket.setForeground(new Color(190, 210, 235));
        lblPaket.setAlignmentX(CENTER_ALIGNMENT);
        
        JLabel lblStatus = new JLabel(data.isAktif() ? "● Aktif" : "● Nonaktif");
        lblStatus.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblStatus.setForeground(data.isAktif() ? WARNA_AKTIF : WARNA_NONAKTIF);
        lblStatus.setAlignmentX(CENTER_ALIGNMENT);
        
        panel.add(lblNama);
        panel.add(javax.swing.Box.createVerticalStrut(4));
        panel.add(lblPaket);
        panel.add(javax.swing.Box.createVerticalStrut(4));
        panel.add(lblStatus);
        
        return panel;
    }
    
    
    
    private JPanel buatPanelTombol(game data, AksiKartuGame aksi) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        panel.setOpaque(false);
        
        JButton btnEdit = new JButton("\u270F Edit");
        btnEdit.setFocusPainted(false);
        btnEdit.addActionListener(e -> {
            if (aksi != null) {
                aksi.onEdit(data);
            }
        });
        JButton btnHapus = new JButton("\uD83D\uDDD1 Hapus");
        btnHapus.setFocusPainted(false);
        btnHapus.addActionListener(e -> {
            if (aksi != null) {
                aksi.onHapus(data);
            }
        });
        panel.add(btnEdit);
        panel.add(btnHapus);
        return panel;
    }
    
    
    
    private ImageIcon muatGambar(String namaFile) {
        if (namaFile == null || namaFile.isBlank()) {
            return null;
        }
        URL url = getClass().getResource("/image/game/" + namaFile);
        if (url == null) {
            return null;
        }
        try {
            BufferedImage asli = ImageIO.read(url);
            if (asli == null) {
                return null;
            }
            BufferedImage persegi = potongJadiPersegi(asli);
            Image diperkecil = persegi.getScaledInstance(SISI_GAMBAR, SISI_GAMBAR, Image.SCALE_SMOOTH);
            return new ImageIcon(diperkecil);
        } catch (IOException ex) {
            return null;
        }
    }
    
    
    
    /**
     * Memotong bagian TENGAH gambar seluas sisi terpendeknya, supaya hasilnya persegi tanpa meregangkan proporsi aslinya.
     * Gambar yang sudah persegi akan dikembalikan apa adanya (sisinya sama, jadi tidak ada yang dipotong).
     */
    private BufferedImage potongJadiPersegi(BufferedImage asli) {
        int lebar = asli.getWidth();
        int tinggi = asli.getHeight();
        int sisi = Math.min(lebar, tinggi);
        
        int x = (lebar - sisi) / 2;
        int y = (tinggi - sisi) / 2;
        
        return asli.getSubimage(x, y, sisi, sisi);
    }
}