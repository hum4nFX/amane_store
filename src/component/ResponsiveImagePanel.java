/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package component;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.JPanel;

/**
 * Panel yang menggambar satu gambar latar, lalu menata ulang posisi dan
 * ukuran setiap komponen anak secara PROPORSIONAL terhadap ukuran gambar
 * aslinya -- bukan posisi piksel tetap seperti AbsoluteConstraints biasa.
 *
 * Dengan begini, tampilan tetap utuh (tidak terpotong) di layar dengan
 * resolusi berapa pun, karena semuanya dihitung ulang berdasarkan rasio,
 * bukan angka piksel yang dipatok ke satu resolusi tertentu.
 */
public class ResponsiveImagePanel extends JPanel {
    private BufferedImage backgroundImage;
    private final int lebarAsli;
    private final int tinggiAsli;
    
    // Menyimpan posisi ASLI (dalam piksel gambar sumber) setiap komponen,
    // supaya bisa dihitung ulang setiap kali panel berubah ukuran.
    private final Map<Component, Rectangle> posisiAsli = new HashMap<>();
    
    public ResponsiveImagePanel(String resourcePath) {
        backgroundImage = muatGambar(resourcePath);
        lebarAsli = backgroundImage.getWidth();
        tinggiAsli = backgroundImage.getHeight();
 
        setLayout(new ResponsiveLayout());
        setPreferredSize(new Dimension(lebarAsli, tinggiAsli));
        setOpaque(true);
    }
    
    
    
    /**
     * Menambahkan komponen dengan posisi & ukuran ASLI (dalam piksel gambar
     * sumber, sama seperti angka yang dulu dipakai AbsoluteConstraints).
     * Posisi sesungguhnya di layar dihitung ulang otomatis oleh ResponsiveLayout.
     */
    public void addResponsive(Component komponen, int x, int y, int lebar, int tinggi) {
        posisiAsli.put(komponen, new Rectangle(x, y, lebar, tinggi));
        add(komponen);
    }
    private static BufferedImage muatGambar(String resourcePath) {
        URL url = ResponsiveImagePanel.class.getResource(resourcePath);
        if (url == null) {
            throw new IllegalArgumentException("Resource gambar tidak ditemukan: " + resourcePath);
        }
        try {
            BufferedImage gambar = ImageIO.read(url);
            if (gambar == null) {
                throw new IllegalStateException("Format gambar tidak didukung: " + resourcePath);
            }
            return gambar;
        } catch (java.io.IOException ex) {
            throw new IllegalStateException("Gagal membaca gambar: " + resourcePath, ex);
        }
    }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), null);
        g2.dispose();
    }
    
    
    
    /**
     * LayoutManager yang menghitung posisi & ukuran tiap komponen anak
     * sebagai PROPORSI dari ukuran panel saat ini, dibandingkan ukuran
     * gambar aslinya. Inilah inti dari sifat "responsif"-nya.
     */
    private class ResponsiveLayout implements LayoutManager {
        @Override public void addLayoutComponent(String name, Component comp) {}
        @Override public void removeLayoutComponent(Component comp) {}
        @Override
        public Dimension preferredLayoutSize(Container parent) {
            return new Dimension(lebarAsli, tinggiAsli);
        }
        @Override
        public Dimension minimumLayoutSize(Container parent) {
            return new Dimension(200, 150);
        }
        @Override
        public void layoutContainer(Container parent) {
            double skalaX = parent.getWidth() / (double) lebarAsli;
            double skalaY = parent.getHeight() / (double) tinggiAsli;
            for (Map.Entry<Component, Rectangle> entri : posisiAsli.entrySet()) {
                Component c = entri.getKey();
                Rectangle asli = entri.getValue();
                
                int x = (int) Math.round(asli.x * skalaX);
                int y = (int) Math.round(asli.y * skalaY);
                int lebar = (int) Math.round(asli.width * skalaX);
                int tinggi = (int) Math.round(asli.height * skalaY);
 
                c.setBounds(x, y, lebar, tinggi);
            }
        }
    }
}