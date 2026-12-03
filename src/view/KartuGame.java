/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.CompoundBorder;
import model.game;

/**
 * Satu kartu untuk menampilkan ringkasan satu game di grid "Kelola Game".
 * Hanya menampilkan data (gambar, nama, jumlah paket, status) untuk
 * tahap awal ini; tombol edit/lihat/hapus menyusul di tahap berikutnya.
 */
public class KartuGame extends JPanel {
    private static final int LEBAR_GAMBAR = 230;
    private static final int TINGGI_GAMBAR = 230;
    
    
    
    private static final Color WARNA_LATAR = new Color(10, 25, 55);
    private static final Color WARNA_GARIS = new Color(0, 160, 230);
    private static final Color WARNA_AKTIF = new Color(0, 200, 130);
    private static final Color WARNA_NONAKTIF = new Color(230, 60, 60);
    
    
    
    public KartuGame(game data) {
        setLayout(new BorderLayout(0, 8));
        setOpaque(true);
        setBackground(WARNA_LATAR);
        setBorder(new CompoundBorder(
                BorderFactory.createLineBorder(WARNA_GARIS, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        add(buatLabelGambar(data), BorderLayout.NORTH);
        add(buatPanelInfo(data), BorderLayout.CENTER);
    }
    private JLabel buatLabelGambar(game data) {
        JLabel lblGambar = new JLabel();
        lblGambar.setHorizontalAlignment(SwingConstants.CENTER);
        lblGambar.setPreferredSize((new Dimension(LEBAR_GAMBAR, TINGGI_GAMBAR)));
        lblGambar.setOpaque(true);
        lblGambar.setBackground(new Color(25, 35, 60));
        
        ImageIcon icon = muatGambar(data.getGambarUrl());
        if (icon != null) {
            lblGambar.setIcon(icon);
        } else {
            // Gambar tidak ditemukan: tampilkan placeholder teks, bukan dibiarkan kosong tanpa penjelasan atau melempar error.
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
        lblNama.setToolTipText(data.getNamaGame()); // untuk nama yang terlalu panjang
        
        JLabel lblPaket = new JLabel(data.getJumlahPaket() + "PAKET TERSEDIA!");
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
    
    
    
    /**
     * Memuat gambar game dari /image/game/, lalu mengubah ukurannya
     * supaya seragam di semua kartu. Mengembalikan null (bukan melempar
     * error) kalau file tidak ditemukan, supaya satu game dengan gambar
     * bermasalah tidak menggagalkan seluruh grid.
     */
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
            Image diperkecil = asli.getScaledInstance(LEBAR_GAMBAR, TINGGI_GAMBAR, Image.SCALE_SMOOTH);
            return new ImageIcon(diperkecil);
        } catch (IOException ex) {
            return null;
        }
    }
}