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
import model.pelanggan_info;

/**
 * Dialog daftar pelanggan, masing-masing dengan tombol Hapus Permanen. Sama seperti FormKelolaAdminDialog: dialog ini
 * tidak mengakses database sendiri, hanya melapor lewat AksiBarisPelanggan. Controller (page.java) yang memanggil DAO
 * dan memuat ulang (setDaftarPelanggan) sesudahnya.
 */
public class FormKelolaPelangganDialog extends JDialog {
    private final JPanel panelDaftar = new JPanel();
    private final AksiBarisPelanggan aksi;
    
    public FormKelolaPelangganDialog(Frame parent, AksiBarisPelanggan aksi) {
        super(parent, "Kelola Pengguna (Pelanggan)", true);
        this.aksi = aksi;
 
        panelDaftar.setLayout(new BoxLayout(panelDaftar, BoxLayout.Y_AXIS));
 
        JScrollPane scroll = new JScrollPane(panelDaftar);
        scroll.setPreferredSize(new Dimension(480, 360));
        scroll.getVerticalScrollBar().setUnitIncrement(16);
 
        setLayout(new BorderLayout());
        add(scroll, BorderLayout.CENTER);
 
        pack();
        setLocationRelativeTo(parent);
    }
    
    
    
    public void setDaftarPelanggan(List<pelanggan_info> daftarPelanggan) {
        panelDaftar.removeAll();
        for (pelanggan_info satu : daftarPelanggan) {
            panelDaftar.add(new BarisPelanggan(satu, aksi));
        }
        panelDaftar.revalidate();
        panelDaftar.repaint();
    }
}
