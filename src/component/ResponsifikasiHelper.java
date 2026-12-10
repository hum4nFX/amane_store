/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package component;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Rectangle;
import javax.swing.JFrame;

/**
 * Mengubah satu JFrame yang dibuat lewat NetBeans GUI Builder (memakai
 * AbsoluteConstraints piksel tetap) menjadi responsif, TANPA perlu
 * menuliskan ulang koordinat tiap komponen satu per satu.
 *
 * Cara kerjanya: initComponents() yang digenerate NetBeans tetap dibiarkan
 * apa adanya (supaya aman dibuka ulang di Form Designer). Setelah
 * initComponents() selesai, SEMUA komponen sudah berada di content pane
 * lama dengan posisi (x, y, lebar, tinggi) masing-masing -- itulah yang
 * dulu ditulis NetBeans lewat AbsoluteConstraints. Method ini membaca
 * posisi itu langsung dari .getBounds() tiap komponen (bukan menebak dari
 * kode sumber), lalu memindahkannya ke ResponsiveImagePanel yang baru.
 *
 * CARA PAKAI (tambahkan SATU baris ini di constructor, PERSIS SETELAH
 * initComponents(); dan SEBELUM baris lain yang menata komponen manual):
 *
 *     initComponents();
 *     component.ResponsifikasiHelper.terapkan(this, jLabel1, "/image_login/login_admin.png");
 *
 * Path gambar HARUS ditulis manual (sama persis dengan yang dipakai di
 * jLabel1.setIcon(new ImageIcon(getClass().getResource("...")))), karena
 * ImageIcon tidak menyimpan path resource asli -- yang tersimpan di
 * dalamnya adalah URL hasil kompilasi, bukan path sumbernya.
 */
public final class ResponsifikasiHelper {
    private ResponsifikasiHelper() {
        // Hanya dipakai lewat method static, tidak perlu di-instance-kan.
    }
    
    
    
    /**
     * @param frame           jendela yang mau dibuat responsif (biasanya "this")
     * @param labelBackground JLabel gambar latar yang sudah dipasang NetBeans
     *                        (di semua halaman project ini, variabelnya "jLabel1")
     * @param pathGambar      path resource gambar yang sama seperti dipakai
     *                        di jLabel1.setIcon(...), misalnya "/image_login/login_admin.png"
     * @return panel responsif yang baru, kalau-kalau ingin dipakai lagi nanti
     */
    public static ResponsiveImagePanel terapkan(JFrame frame, Component labelBackground, String pathGambar) {
        Container contentPaneLama = frame.getContentPane();
        ResponsiveImagePanel background = new ResponsiveImagePanel(pathGambar);

        // getComponents() mengembalikan SALINAN array, jadi aman di-looping
        // sambil menghapus komponennya satu per satu dari container lama.
        for (Component c : contentPaneLama.getComponents()) {
            if (c == labelBackground) {
                continue;   // gambar latar tidak ikut dipindah; sudah digambar ulang oleh ResponsiveImagePanel
            }
            Rectangle posisiLama = c.getBounds();
            contentPaneLama.remove(c);
            background.addResponsive(c, posisiLama.x, posisiLama.y, posisiLama.width, posisiLama.height);
        }

        frame.setContentPane(background);
        frame.setMinimumSize(new Dimension(800, 500));
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);

        background.revalidate();
        background.repaint();

        return background;
    }
}