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
import model.admin_info;

/**
 *
 * @author user7
 */
public class BarisAdmin extends JPanel {
    private static final Color WARNA_AKTIF = new Color(0, 150, 90);
    private static final Color WARNA_NONAKTIF = new Color(170, 40, 40);
    
    public BarisAdmin(admin_info data, AksiBarisAdmin aksi) {
        setLayout(new BorderLayout(10, 0));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
 
        JLabel lblInfo = new JLabel("<html><b>" + data.getNama() + "</b> &nbsp; " + data.getEmail() + "</html>");
        lblInfo.setFont(new Font("SansSerif", Font.PLAIN, 13));
 
        JLabel lblStatus = new JLabel(data.isAktif() ? "ACTIVE" : "INACTIVE");
        lblStatus.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblStatus.setForeground(data.isAktif() ? WARNA_AKTIF : WARNA_NONAKTIF);
        lblStatus.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 16));
 
        JButton btnToggle = new JButton(data.isAktif() ? "Nonaktifkan" : "Aktifkan");
        btnToggle.setFocusPainted(false);
        btnToggle.addActionListener(e -> {
            if (aksi != null) {
                aksi.onUbahStatus(data);
            }
        });
 
        JPanel panelKanan = new JPanel(new BorderLayout(10, 0));
        panelKanan.add(lblStatus, BorderLayout.WEST);
        panelKanan.add(btnToggle, BorderLayout.EAST);
 
        add(lblInfo, BorderLayout.CENTER);
        add(panelKanan, BorderLayout.EAST);
    }
}