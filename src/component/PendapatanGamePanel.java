/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package component;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import skema.transaksi.LaporanDAO;

/**
 *
 * @author user7
 */
public class PendapatanGamePanel extends JPanel {
    public PendapatanGamePanel() {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    }
    
    
    
    public void tampilkan(List<LaporanDAO.PendapatanGame> data) {
        removeAll();
        NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        if (data.isEmpty()) {
            add(baris("Belum ada data game", ""));
        }
        for (LaporanDAO.PendapatanGame item : data) {
            add(baris(item.namaGame, rupiah.format(item.pendapatan)));
            add(Box.createVerticalStrut(8));
        }
        revalidate();
        repaint();
    }
    
    
    
    private JPanel baris(String nama, String nominal) {
        JPanel baris = new JPanel(new BorderLayout());
        baris.setOpaque(false);
        baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        JLabel kiri = new JLabel(nama);
        kiri.setForeground(Color.WHITE);
        kiri.setFont(new Font("Segoe UI", Font.BOLD, 16));
        JLabel kanan = new JLabel(nominal);
        kanan.setForeground(new Color(250, 204, 21));
        kanan.setFont(new Font("Segoe UI", Font.BOLD, 16));
        baris.add(kiri, BorderLayout.WEST);
        baris.add(kanan, BorderLayout.EAST);
        baris.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        return baris;
    }
}