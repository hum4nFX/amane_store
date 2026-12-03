/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.JPanel;

import model.penjualan_harian;

/**
 * Grafik batang pendapatan harian.
 * Menampilkan data penjualan selama 7 hari terakhir.
 */
public class GrafikPenjualanHarian extends JPanel {
    private List<penjualan_harian> data = new ArrayList<penjualan_harian>();
    private final Color warnaBatang = new Color(0, 205, 255);
    private final Color warnaGrid = new Color(50, 115, 160, 110);
    private final Color warnaTeks = new Color(230, 240, 255);
    private final Color warnaHighlight = new Color(255, 210, 35);
    private final DateTimeFormatter formatTanggal = DateTimeFormatter.ofPattern("dd MMM", new Locale("id", "ID"));
    
    public GrafikPenjualanHarian() {
         setOpaque(false);
         setToolTipText("STATISTIK PENDAPATAN SELAMA 7 HARI TERAKHIR");
    }
    /**
     * Memasukkan data penjualan ke grafik.
     */
    public void setData(List<penjualan_harian> dataBaru) {
        if (dataBaru == null) {
            this.data = new ArrayList<penjualan_harian>();
        } else {
            this.data = new ArrayList<penjualan_harian>(dataBaru);
        }
        repaint();
    }
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            gambarGrafik(g2);
        } finally {
            g2.dispose();
        }
    }
    /**
     * Menggambar grafik batang penjualan.
     */
    private void gambarGrafik(Graphics2D g2) {
        int lebar = getWidth();
        int tinggi = getHeight();
        if (data.isEmpty()) {
            g2.setColor(warnaTeks);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
            g2.drawString("BELUM ADA DATA PENJUALAN", 40, tinggi / 2);
            return;
        }
        // ===========
        // AREA GRAFIK
        // ===========
        int kiri = 85;
        int kanan = 18;
        int atas = 28;
        int bawah = 45;
        int lebarGrafik = lebar - kiri - kanan;
        int tinggiGrafik = tinggi - atas - bawah;
        if (lebarGrafik <= 0 || tinggiGrafik <= 0) {
            return;
        }
        // ============================
        // MENCARI PENDAPATAN TERTINGGI
        // ============================
        double maksimum = 0;
        for (penjualan_harian item : data) {
            double nilai = item.getTotalPenjualan().doubleValue();
            maksimum = Math.max(maksimum, nilai);
        }
        // ========================
        // MENENTUKAN SKALA SUMBU Y
        // ========================
        if (maksimum <= 0) {
            maksimum = 1;
        }
        double interval = cariInterval(maksimum / 4.0);
        double batasAtas = interval * 4;
        
        // ===========================
        // MENGGAMBAR GRID DAN SUMBU Y
        // ===========================
        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        g2.setStroke(new BasicStroke(1f));
        for (int i = 0; i <= 4; i++) {
            double nilai = batasAtas - (i * interval);
            int y = atas + (i * tinggiGrafik / 4);
            
            // garis horizontal
            g2.setColor(warnaGrid);
            g2.drawLine(kiri, y, lebar - kanan, y);
            
            // label nominal rupiah
            String label = formatSingkat(nilai);
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(warnaTeks);
            g2.drawString(label, kiri - fm.stringWidth(label) - 10, y + 4);
        }
        // ========================
        // MENGGAMBAR BATANG GRAFIK
        // ========================
        int jumlahData = data.size();
        double lebarJarak = (double) lebarGrafik / jumlahData;
        int lebarBatang = (int) Math.min(45, lebarJarak * 0.50);
        lebarBatang = Math.max(8, lebarBatang);
        for (int i = 0; i < jumlahData; i++) {
            penjualan_harian item = data.get(i);
            double nilai = item.getTotalPenjualan().doubleValue();
            
            // posisi tengah batang
            int tengahX = kiri + (int) Math.round((i + 0.5) * lebarJarak);
            
            // tinggi batang berdasarkan pendapatan
            int tinggiBatang = (int) Math.round(nilai / batasAtas * tinggiGrafik);
            int x = tengahX - lebarBatang / 2;
            int y = atas + tinggiGrafik - tinggiBatang;
            
            // menggambar batang
            if (nilai > 0) {
                g2.setColor(warnaBatang);
                g2.fill(new RoundRectangle2D.Double(x, y, lebarBatang, Math.max(tinggiBatang, 4), 9, 9));
            }
            // ===================
            // NILAI DIATAS BATANG
            // ===================
            String nominal = formatSingkat(nilai);
            g2.setFont(new Font("SansSerif", Font.BOLD, 10));
            FontMetrics fm = g2.getFontMetrics();
            int lebarTeks = fm.stringWidth(nominal);
            int posisiTeksX = tengahX - lebarTeks / 2;
            int posisiteksY = Math.max(12, y - 9);
            g2.setColor(warnaHighlight);
            g2.drawString(nominal, posisiTeksX, posisiteksY);
            
            // =============
            // LABEL TANGGAL
            // =============
            String tanggal = item.getTanggal().format(formatTanggal);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
            FontMetrics fmTanggal = g2.getFontMetrics();
            int lebarTanggal = fmTanggal.stringWidth(tanggal);
            g2.setColor(warnaTeks);
            g2.drawString(tanggal, tengahX - lebarTanggal / 2, tinggi - 10);
        }
    }
    /**
     * Mencari interval sumbu Y agar grafik lebih mudah dibaca.
     */
    private double cariInterval(double nilai) {
        if (nilai <= 0) {
            return 1;
        }
        double pangkat = Math.pow(10, Math.floor(Math.log10(nilai)));
        double normal = nilai / pangkat;
        if (normal <= 1) {
            return pangkat;
        }
        if (normal <= 2) {
            return 2 * pangkat;
        }
        if (normal <= 5) {
            return 5 * pangkat;
        }
        return 10 * pangkat;
    }
    /**
     * Menyingkat nominal Rupiah agar label tidak terlalu panjang.
     */
    private String formatSingkat(double nilai) {
        DecimalFormat format = new DecimalFormat("0.#");
        if (nilai >= 1_000_000_000) {
            return "Rp" + format.format(nilai / 1_000_000_000) + " M";
        } else if (nilai >= 1_000_000) {
            return "Rp" + format.format(nilai / 1_000_000) + " Jt";
        } else if (nilai >= 1_000) {
            return "Rp" + format.format(nilai / 1_000) + " Rb";
        }
        return "Rp" + format.format(nilai);
    }
}