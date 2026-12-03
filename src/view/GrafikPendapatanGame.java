/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JPanel;
import model.pendapatan_game;

/**
 * Bar chart horizontal: pendapatan tertinggi per game (Top 5).
 * Digambar sendiri dengan Graphics2D, tanpa library tambahan.
 * Panel ini transparan agar gambar latar (6.png) tetap terlihat.
 */
public class GrafikPendapatanGame extends JPanel {
    private static final Color WARNA_BAR = new Color(0, 220, 255);
    private static final Color WARNA_TEKS = new Color(220, 230, 245);
    
    private static final int UKURAN_HURUF_MAKS = 15;
    private static final int TINGGI_BAR_MAKS = 15;
    private static final int JARAK_ANTAR_BARIS = 15;
    
    private List<pendapatan_game> data = new ArrayList<>();
    
    public GrafikPendapatanGame() {
        setOpaque(false);
    }
    
    
    
    /** Mengganti data grafik lalu menggambar ulang. */
    public void setData(List<pendapatan_game> dataBaru) {
        this.data = new ArrayList<>(dataBaru);
        repaint();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (data.isEmpty()) {
            return;
        }
        
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            gambarGrafik(g2);
        } finally {
            g2.dispose();
        }
    }
    
    private void gambarGrafik(Graphics2D g2) {
        int lebar = getWidth();
        int tinggi = getHeight();
        int n = data.size();
        
        NumberFormat fmt = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        fmt.setMaximumFractionDigits(0);
        
        
        
        // Tinggi ideal satu baris (bar + jarak) bila tidak dibatasi tinggi panel
        int tinggiBarIdeal = TINGGI_BAR_MAKS;
        int tinggiBarisIdeal = tinggiBarIdeal + JARAK_ANTAR_BARIS;
        
        // Kalau baris sebanyak ini tidak muat di panel, baru diperkecil mengikuti tinggi panel.
        // Jika muat (kasus 1-2 game), ukurannya tetap memakai batas maksimum di atas.
        int tinggiBaris = Math.min(tinggiBarisIdeal, Math.max(1, tinggi / n));
        int tinggiBar = (int) (tinggiBaris * 0.62);
        
        // Ukuran huruf mengikuti tinggi bar, tetap dengan batas maksimum
        int ukuranHuruf = Math.max(9, Math.min(UKURAN_HURUF_MAKS, tinggiBar - 6));
        g2.setFont(new Font("SansSerif", Font.PLAIN, ukuranHuruf));
        FontMetrics fm = g2.getFontMetrics();
        
        
        
        // Nilai tertinggi menentukan skala panjang bar (minimal 1 agar tidak membagi nol)
        java.math.BigDecimal maks = java.math.BigDecimal.ONE;
        for (pendapatan_game d : data) {
            if (d.getTotalPendapatan().compareTo(maks) > 0) {
                maks = d.getTotalPendapatan();   
            }
        }
        
        
        
        // Lebar label nama game di kiri: diambil dari nama terpanjang, dibatasi maksimum
        int lebarLabel = 0;
        for (pendapatan_game d : data) {
            lebarLabel = Math.max(lebarLabel, fm.stringWidth(d.getNamaGame()));
        }
        lebarLabel = Math.min(lebarLabel + 10, lebar / 3);
        
        // Lebar nominal rupiah terpanjang, supaya bar tidak menabrak teksnya
        int lebarNominal = 0;
        for (pendapatan_game d : data) {
            lebarNominal = Math.max(lebarNominal, fm.stringWidth(fmt.format(d.getTotalPendapatan())));
        }
        
        int plotKiri = lebarLabel + 10;
        int plotKanan = lebar - lebarNominal - 16;
        int plotLebar = plotKanan - plotKiri;
        if (plotLebar <= 10) {
            return; // panel terlalu sempit untuk digambar
        }
        
        
        
        // Seluruh grup bar diletakkan rata tengah secara vertikal di dalam panel
        int tinggiKonten = tinggiBaris * n;
        int yAwal = Math.max(0, (tinggi - tinggiKonten) / 2);
        
        for (int i = 0; i < n; i++) {
            pendapatan_game d = data.get(i);
            int yTengah = yAwal + i * tinggiBaris + tinggiBaris / 2;
            int yBar = yTengah - tinggiBar / 2;
            
            // Panjang bar proporsional terhadap nilai tertinggi
            double rasio = d.getTotalPendapatan().doubleValue() / maks.doubleValue();
            int panjangBar = (int) Math.round(plotLebar * rasio);
            
            g2.setColor(WARNA_BAR);
            g2.fillRoundRect(plotKiri, yBar, Math.max(panjangBar, 2), tinggiBar, 8, 8);
            
            // Nama game, rata kanan menempel ke bar
            String nama = potong(d.getNamaGame(), fm, lebarLabel - 6);
            g2.setColor(WARNA_TEKS);
            int geser = (fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(nama, plotKiri - 6 - fm.stringWidth(nama), yTengah + geser);
            
            // Nominal rupiah, ditulis setelah ujung bar
            String nominal = fmt.format(d.getTotalPendapatan());
            g2.drawString(nominal, plotKiri + panjangBar + 8, yTengah + geser);
        }
    }
    
    
    
    /** Memotong teks dan menambah "..." bila lebih panjang dari ruang yang tersedia. */
    private String potong(String teks, FontMetrics fm, int maksLebar) {
        if (fm.stringWidth(teks) <= maksLebar) {
            return teks;
        }
        String hasil = teks;
        while (hasil.length() > 1 && fm.stringWidth(hasil + "...") > maksLebar) {
            hasil = hasil.substring(0, hasil.length() - 1);
        }
        return hasil + "...";
    }
}