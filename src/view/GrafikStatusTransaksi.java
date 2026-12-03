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
import java.awt.geom.Arc2D;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JPanel;
import model.status_transaksi;

/**
 * Pie chart: sebaran status transaksi (PENDING, PROCESSING, SUCCESS, FAILED, CANCELLED).
 * Digambar sendiri dengan Graphics2D, tanpa library tambahan.
 * Panel ini transparan agar gambar latar (6.png) tetap terlihat.
 */
public class GrafikStatusTransaksi extends JPanel{
    // Satu warna tetap per status, supaya artinya konsisten setiap kali digambar ulang
    private static final Map<String, Color> WARNA_STATUS = new LinkedHashMap<>(); static {
        WARNA_STATUS.put("SUCCESS", new Color(0, 200, 130));
        WARNA_STATUS.put("PENDING", new Color(255, 200, 0));
        WARNA_STATUS.put("PROCESSING", new Color(0, 180, 255));
        WARNA_STATUS.put("FAILED", new Color(230, 60, 60));
        WARNA_STATUS.put("CANCELLED", new Color(140, 140, 150));
    }
    private static final Color WARNA_LAIN = new Color(170, 170, 180); // jaga-jaga status baru
    private static final Color WARNA_TEKS = new Color(220, 230, 245);
    
    private List<status_transaksi> data = new ArrayList<>();
    
    public GrafikStatusTransaksi() {
        setOpaque(false);
    }
    
    /** Mengganti data grafik lalu menggambar ulang. */
    public void setData(List<status_transaksi> dataBaru) {
        this.data = new ArrayList<>(dataBaru);
        repaint();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
 
        long total = 0;
        for (status_transaksi d : data) {
            total += d.getJumlah();
        }
        if (total <= 0) {
            return;   // tidak ada data sama sekali, tidak digambar apa-apa
        }
        
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            gambarGrafik(g2, total);
        } finally {
            g2.dispose();
        }
    }
    
    private void gambarGrafik(Graphics2D g2, long total) {
        int tinggi = getHeight();
        int lebar = getWidth();
        
        // Ukuran huruf mengikuti tinggi panel, dengan batas supaya tidak membesar berlebihan
        int ukuranHuruf = Math.max(9, Math.min(13, tinggi / 11));
        g2.setFont(new Font("SansSerif", Font.PLAIN, ukuranHuruf));
        FontMetrics fm = g2.getFontMetrics();
        int kotak = Math.max(9, ukuranHuruf - 2);
        
        // Lebar teks legenda terpanjang (nama status + persentase), dihitung DULU,
        // supaya lingkaran tidak digambar sampai mendesak tulisan ini keluar panel.
        int lebarLegendaMaks = 0;
        for (status_transaksi d : data) {
            String contoh = d.getStatus() + " (100%)"; // perkiraan teks terpanjang
            lebarLegendaMaks = Math.max(lebarLegendaMaks, fm.stringWidth(contoh));
        }
        int lebarLegenda = kotak + 6 + lebarLegendaMaks;
        
        
        
        // Diameter lingkaran: dibatasi tinggi panel ATAU sisa lebar setelah dikurangi jarak kiri-kanan dan ruang legenda, mana yang lebih kecil
        int sisaUntukPie = lebar - 10 - 24 - lebarLegenda;
        int diameter = Math.max(20, Math.min(tinggi - 16, sisaUntukPie));
        int radius = diameter / 2;
        int pieX = 10;
        int pieY = (tinggi - diameter) / 2;
        
        // Gambar irisan pie searah jarum jam, mulai dari jam 12 (90 derajat)
        double sudutMulai = 90;
        g2.setStroke(new BasicStroke(1.2f));
        for (status_transaksi d : data) {
            double sudutIrisan = 360.0 * d.getJumlah() / total;
            
            g2.setColor(warnaUntuk(d.getStatus()));
            Arc2D.Double irisan = new Arc2D.Double(pieX, pieY, diameter, diameter, sudutMulai, -sudutIrisan, Arc2D.PIE);
            g2.fill(irisan);
            
            g2.setColor(new Color(10, 20, 40)); // garis pemisah antar irisan
            g2.draw(irisan);
            
            sudutMulai -= sudutIrisan;
        }
        // Legenda di sebelah kanan lingkaran: kotak warna + nama status + persentase
        int legendX = pieX + diameter + 24;
        int tinggiBaris = Math.max(fm.getHeight() + 4,16);
        int tinggiLegenda = data.size() * tinggiBaris;
        int legendY = Math.max(4, (tinggi - tinggiLegenda) / 2);
        
        for (int i = 0; i < data.size(); i++) {
            status_transaksi d = data.get(i);
            int y = legendY + i * tinggiBaris;
            
            g2.setColor(warnaUntuk(d.getStatus()));
            g2.fillRoundRect(legendX, y, kotak, kotak, 3, 3);
            
            double persen = 100.0 * d.getJumlah() / total;
            String teks = String.format("%s (%.0f%%)", d.getStatus(), persen);
            
            g2.setColor(WARNA_TEKS);
            g2.drawString(teks, legendX + kotak + 6, y + kotak - 1);
        }
    }
    
    private Color warnaUntuk(String status) {
        Color warna = WARNA_STATUS.get(status);
        return (warna != null) ? warna : WARNA_LAIN;
    }
}