/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import model.pelanggan_info;

/**
 *
 * @author user7
 */
public class BarisPelanggan extends JPanel {
    public BarisPelanggan(pelanggan_info data, AksiBarisPelanggan aksi) {
        setLayout(new BorderLayout(10, 0));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
 
        JLabel lblInfo = new JLabel("<html><b>" + data.getNama() + "</b> &nbsp; " + data.getEmail()
                + " &nbsp; <i>(" + data.getJumlahTransaksi() + " transaksi)</i></html>");
        lblInfo.setFont(new Font("SansSerif", Font.PLAIN, 13));
 
        JButton btnHapus = new JButton("Hapus Permanen");
        btnHapus.setFocusPainted(false);
        btnHapus.setForeground(new Color(170, 30, 30));
 
        // Bukan larangan mutlak (pengamannya tetap ada di database), hanya
        // isyarat awal bagi admin: pelanggan ini kemungkinan besar akan
        // ditolak saat dihapus karena masih punya riwayat transaksi.
        if (data.getJumlahTransaksi() > 0) {
            btnHapus.setToolTipText("Pelanggan ini masih punya riwayat transaksi, kemungkinan akan ditolak database");
        }
 
        btnHapus.addActionListener(e -> {
            if (aksi != null) {
                aksi.onHapus(data);
            }
        });
 
        add(lblInfo, BorderLayout.CENTER);
        add(btnHapus, BorderLayout.EAST);
    }
}