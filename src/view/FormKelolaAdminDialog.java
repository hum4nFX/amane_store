/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Frame;
import java.util.List;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import model.admin_info;

/**
 * Dialog daftar admin, masing-masing dengan tombol Nonaktifkan/Aktifkan.
 * Dialog ini TIDAK mengakses database sendiri -- ia hanya menampilkan
 * data yang diberikan, dan melaporkan klik tombol lewat AksiBarisAdmin.
 * Controller (page.java) yang memanggil DAO dan memuat ulang dialog ini
 * (lewat setDaftarAdmin) setiap kali ada perubahan status.
 */
public class FormKelolaAdminDialog extends JDialog {
    private final JPanel panelDaftar = new JPanel();
    private final AksiBarisAdmin aksi;
    
    
    
    public FormKelolaAdminDialog(Frame parent, AksiBarisAdmin aksi) {
        super(parent, "Kelola Admin", true);   // true = modal
        this.aksi = aksi;
 
        panelDaftar.setLayout(new BoxLayout(panelDaftar, BoxLayout.Y_AXIS));
 
        JScrollPane scroll = new JScrollPane(panelDaftar);
        scroll.setPreferredSize(new Dimension(420, 320));
        scroll.getVerticalScrollBar().setUnitIncrement(16);
 
        setLayout(new BorderLayout());
        add(scroll, BorderLayout.CENTER);
 
        pack();
        setLocationRelativeTo(parent);
    }
    
    
    
    /** Dipanggil dari page.java setiap kali data admin perlu ditampilkan/dimuat ulang. */
    public void setDaftarAdmin(List<admin_info> daftarAdmin) {
        panelDaftar.removeAll();
        for (admin_info satu : daftarAdmin) {
            panelDaftar.add(new BarisAdmin(satu, aksi));
        }
        panelDaftar.revalidate();
        panelDaftar.repaint();
    }
}