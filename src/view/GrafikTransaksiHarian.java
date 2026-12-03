/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.BasicStroke;

import java.awt.geom.Path2D;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.JPanel;

import model.transaksi_harian;

/**
 *
 * @author user7
 */
public class GrafikTransaksiHarian extends JPanel {
    private List<transaksi_harian> data = new ArrayList<transaksi_harian>();
    private final DateTimeFormatter formatTanggal = DateTimeFormatter.ofPattern("dd MMM", new Locale("id", "ID"));
    
    // warna grafik
    private final Color warnaGaris = new Color(0, 205, 255);
    private final Color warnaTitik = new Color(255, 210, 35);
    private final Color warnaGrid = new Color(50, 115, 160, 110);
    
    
    
    public GrafikTransaksiHarian() {
        setOpaque(false);
        setToolTipText("GRAFIK JUMLAH TRANSAKSI BERHASIL PER HARI!");
    }
    
    
    
    /**
     * Memasukkan data dari DAO ke grafik.
     */
    public void setData(List<transaksi_harian> dataBaru) {
        if (dataBaru == null) {
            this.data = new ArrayList<transaksi_harian>();
        } else {
            this.data = new ArrayList<transaksi_harian>(dataBaru);
        }
        repaint();
    }
    
    
    
    @Override
    protected void paintComponent(Graphics graphics) {

        super.paintComponent(graphics);

        Graphics2D g2 =
                (Graphics2D) graphics.create();

        try {

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON
            );

            gambarGrafik(g2);

        } finally {

            g2.dispose();
        }
    }
    
    
    
    /**
     * Menggambar grafik garis.
     */
    private void gambarGrafik(Graphics2D g2) {
        int lebar = getWidth();
        int tinggi = getHeight();
        if (data.isEmpty()) {
            g2.setColor(Color.white);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g2.drawString("BELUM ADA DATA TRANSAKSI!", 40, tinggi / 2);
            return;
        }
        
        
        
        int kiri = 45;
        int kanan = 15;
        int atas = 15;
        int bawah = 32;
        
        int lebarGrafik = lebar - kiri- kanan;
        int tinggiGrafik = tinggi - atas - bawah;
        if (lebarGrafik <= 0 || tinggiGrafik <= 0) {
            return;
        }
        
        
//        Mencari jumlah transaksi maksimum
        long maksimum = 0;
        
        for (transaksi_harian item : data) {
            maksimum = Math.max(maksimum, item.getJumlahTransaksi());
        }
        
        
//        Membuat skala sumbu Y
        long interval = Math.max(1, (long) Math.ceil(maksimum / 4.0));
        long batasAtas = interval * 4;
        
        
        
//        =================================
//           MENGGAMBAR GRID DAN SUMBU Y
//        =================================
        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        for (int i = 0; i <= 4; i++) {
            long nilai = batasAtas - (i * interval);
            int y = atas + (i * tinggiGrafik / 4);
            
            // garis horizontal
            g2.drawLine(kiri, y, lebar - kanan, y);
            
            // angka sumbu y
            g2.setColor(Color.WHITE);
            g2.drawString(String.valueOf(nilai), 5, y + 4);
        }
//        =================================
//            MENGGAMBAR TITIK DAN GARIS
//        =================================
        Path2D garis = new Path2D.Double();
        int jumlahData = data.size();
        int[] posisiX = new int[jumlahData];
        int[] posisiY = new  int[jumlahData];
        
        for (int i = 0; i < jumlahData; i++) {
            transaksi_harian item = data.get(i);
            int x;
            if (jumlahData == 1) {
                x = kiri + lebarGrafik / 2;
            } else {
                x = kiri + (int) Math.round(i * (double) lebarGrafik / (jumlahData - 1));
            }
            int y = atas + tinggiGrafik - (int) Math.round(item.getJumlahTransaksi() * (double) tinggiGrafik /  batasAtas);
            
            posisiX[i] = x;
            posisiY[i] = y;
            
            
            // membuat jalur grafik
            if (i == 0) {
                garis.moveTo(x, y);
            } else {
                garis.lineTo(x, y);
            }
        }
        
        
        // menggambar garis utama
        g2.setColor(warnaGaris);
        g2.setStroke(new BasicStroke(2.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        
        g2.draw(garis);
        
        
        // =====================
        // MENGGAMBAR TITIK DATA
        // =====================
        g2.setFont(new Font("SansSerif", Font.BOLD, 10));
        
        for (int i = 0; i < jumlahData; i++) {
            transaksi_harian item = data.get(i);
            int x = posisiX[i];
            int y = posisiY[i];
            
            
            
            // lingkaran titik
            g2.setColor(warnaTitik);
            g2.fillOval(x - 5, y - 5, 10, 10);
            g2.setColor(Color.WHITE);
            g2.drawOval(x - 5, y - 5, 10, 10);
            
            
            
            // angka jumlah transaksi di atas titik
            String nilai = String.valueOf(item.getJumlahTransaksi());
            int lebarTeks = g2.getFontMetrics().stringWidth(nilai);
            g2.drawString(nilai, x - lebarTeks / 2, Math.max(11, y - 11));
            
            
            
            // label tanggal pada sumbu x
            String tanggal = item.getTanggal().format(formatTanggal);
            int lebarTanggal = g2.getFontMetrics().stringWidth(tanggal);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
            g2.drawString(tanggal, x - lebarTanggal / 2, tinggi - 8);
            g2.setFont(new Font("SansSerif", Font.BOLD, 10));
        }
    }   
}