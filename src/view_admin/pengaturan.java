/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view_admin;

import javax.swing.JButton;
import javax.swing.JFrame;

/**
 *
 * @author user7
 */
public class pengaturan extends JFrame {
    private final JButton jDashboardButton = new JButton();
    private final JButton jButtonKelola = new JButton();
    private final JButton jButtonTransaksi = new JButton();
    private final JButton jButtonLaporan = new JButton();
    private final JButton jButtonLogout = new JButton();
    
    
    
    public pengaturan() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        component.ResponsiveImagePanel background =
                new component.ResponsiveImagePanel("/image_pengaturan/7(2).png");
        setContentPane(background);

        for (JButton tombol : new JButton[]{
            jDashboardButton, jButtonKelola, jButtonTransaksi, jButtonLaporan, jButtonLogout
        }) {
            tombol.setContentAreaFilled(false);
            tombol.setBorderPainted(false);
            tombol.setFocusPainted(false);
        }

        background.addResponsive(jDashboardButton, 30, 117, 250, 70);
        background.addResponsive(jButtonKelola, 20, 200, 270, 70);
        background.addResponsive(jButtonTransaksi, 29, 277, 250, 80);
        background.addResponsive(jButtonLaporan, 29, 357, 250, 70);
        background.addResponsive(jButtonLogout, 29, 887, 250, 100);

        setMinimumSize(new java.awt.Dimension(800, 500));
        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }
    
    
    
    public JButton getDashboardButton() {
        return jDashboardButton;
    }
    public JButton KGget_topup_btn() {
        return jButtonKelola;
    }
    public JButton getTransaksiButton() {
        return jButtonTransaksi;
    }
    public JButton getLaporanButton() {
        return jButtonLaporan;
    }
    public JButton getLogoutButton() {
        return jButtonLogout;
    }
}