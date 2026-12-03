package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.nio.Buffer;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.JPanel;

/**
 * Panel latar responsif.
 *
 * Mode CONTAIN:
 * - Seluruh gambar tetap terlihat.
 * - Gambar tidak terpotong.
 * - Rasio aspek gambar dipertahankan.
 * - Komponen anak ikut menyesuaikan ukuran panel.
 */
public class ResponsiveImagePanel extends JPanel {

    private BufferedImage backgroundImage;

    private final List<ResponsiveChild> responsiveChildren =
            new ArrayList<ResponsiveChild>();

    public ResponsiveImagePanel(String resourcePath) {
        backgroundImage = muatGambar(resourcePath);
        
        setLayout(new ResponsiveLayout());
        
        URL imageUrl =
                ResponsiveImagePanel.class.getResource(resourcePath);

        if (imageUrl == null) {
            throw new IllegalArgumentException(
                    "Resource gambar tidak ditemukan: " + resourcePath
            );
        }

        try {
            backgroundImage = ImageIO.read(imageUrl);

        } catch (IOException ex) {
            throw new IllegalStateException(
                    "Gagal membaca gambar: " + resourcePath,
                    ex
            );
        }

        if (backgroundImage == null) {
            throw new IllegalStateException(
                    "Format gambar tidak didukung: " + resourcePath
            );
        }

        setLayout(new ResponsiveLayout());

        setPreferredSize(new Dimension(1152, 768));

        setOpaque(true);

        setBackground(new Color(248, 244, 235));

        setDoubleBuffered(true);
    }
    
    /** Mengganti gambar latar. Koordinat komponen anak tetap berlaku. */
    public void setBackgroundImage(String resourcePath) {
        backgroundImage = muatGambar(resourcePath);
        revalidate();
        repaint();
    }
    
    private static BufferedImage muatGambar(String resourcePath) {
        URL imageURL = ResponsiveImagePanel.class.getResource(resourcePath);
        
        if (imageURL == null) {
            throw new IllegalArgumentException("RESOURCE GAMBAR TIDAK DITEMUKAN! " + resourcePath);
        }
        try {
            BufferedImage gambar = ImageIO.read(imageURL);
            if (gambar == null) {
                throw new IllegalStateException("FORMAT TIDAK DIDUKUNG! " + resourcePath);
            }
            return gambar;
        } catch (IOException ex) {
            throw new IllegalStateException("GAGAL MEMBACA GAMBAR! " + resourcePath, ex);
        }
    }

    /**
     * Menambahkan komponen di atas gambar.
     *
     * Koordinat x, y, width, dan height menggunakan
     * ukuran pixel gambar asli.
     */
    public void addResponsive(
            Component component,
            int x,
            int y,
            int width,
            int height
    ) {

        responsiveChildren.add(
                new ResponsiveChild(
                        component,
                        new Rectangle(x, y, width, height)
                )
        );

        add(component);

        revalidate();

        repaint();
    }

    /**
     * Menggambar gambar latar.
     */
    @Override
    protected void paintComponent(Graphics graphics) {

        super.paintComponent(graphics);

        Rectangle viewport = getImageViewport();

        if (viewport.width <= 0 || viewport.height <= 0) {
            return;
        }

        Graphics2D g2 = (Graphics2D) graphics.create();

        try {

            g2.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC
            );

            g2.setRenderingHint(
                    RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY
            );

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.drawImage(
                    backgroundImage,
                    viewport.x,
                    viewport.y,
                    viewport.width,
                    viewport.height,
                    this
            );

        } finally {

            g2.dispose();

        }
    }

    /**
     * Mengatur posisi dan ukuran komponen anak.
     */
    private void layoutResponsiveChildren() {

        Rectangle viewport = getImageViewport();

        if (viewport.width <= 0 || viewport.height <= 0) {
            return;
        }

        double scaleX =
                (double) viewport.width /
                backgroundImage.getWidth();

        double scaleY =
                (double) viewport.height /
                backgroundImage.getHeight();

        // Gunakan skala yang sama agar komponen
        // tidak mengalami perubahan proporsi.
        double scale = Math.min(scaleX, scaleY);

        for (ResponsiveChild child : responsiveChildren) {

            Rectangle original = child.imageBounds;

            int x = viewport.x +
                    (int) Math.round(original.x * scale);

            int y = viewport.y +
                    (int) Math.round(original.y * scale);

            int width = Math.max(
                    1,
                    (int) Math.round(original.width * scale)
            );

            int height = Math.max(
                    1,
                    (int) Math.round(original.height * scale)
            );

            child.component.setBounds(
                    x,
                    y,
                    width,
                    height
            );
        }
    }

    /**
     * Menghitung area gambar dengan metode CONTAIN.
     *
     * Seluruh gambar akan masuk ke dalam panel.
     * Tidak ada bagian gambar yang dipotong.
     */
    private Rectangle getImageViewport() {

        Insets insets = getInsets();

        int availableWidth =
                getWidth() - insets.left - insets.right;

        int availableHeight =
                getHeight() - insets.top - insets.bottom;

        if (availableWidth <= 0 || availableHeight <= 0) {

            return new Rectangle(0, 0, 0, 0);

        }

        double scale = Math.min(
                (double) availableWidth /
                backgroundImage.getWidth(),

                (double) availableHeight /
                backgroundImage.getHeight()
        );

        int imageWidth = Math.max(
                1,
                (int) Math.round(
                        backgroundImage.getWidth() * scale
                )
        );

        int imageHeight = Math.max(
                1,
                (int) Math.round(
                        backgroundImage.getHeight() * scale
                )
        );

        int x = insets.left +
                (availableWidth - imageWidth) / 2;

        int y = insets.top +
                (availableHeight - imageHeight) / 2;

        return new Rectangle(
                x,
                y,
                imageWidth,
                imageHeight
        );
    }

    /**
     * Layout Manager khusus untuk komponen responsif.
     */
    private final class ResponsiveLayout implements LayoutManager {

        @Override
        public void addLayoutComponent(
                String name,
                Component component
        ) {
            // Posisi komponen disimpan oleh addResponsive().
        }

        @Override
        public void removeLayoutComponent(Component component) {
            // Tidak ada state tambahan.
        }

        @Override
        public Dimension preferredLayoutSize(Container parent) {

            return new Dimension(1152, 768);

        }

        @Override
        public Dimension minimumLayoutSize(Container parent) {

            return new Dimension(800, 533);

        }

        @Override
        public void layoutContainer(Container parent) {

            layoutResponsiveChildren();

        }
    }

    /**
     * Menyimpan informasi komponen dan koordinat aslinya.
     */
    private static final class ResponsiveChild {

        private final Component component;

        private final Rectangle imageBounds;

        private ResponsiveChild(
                Component component,
                Rectangle imageBounds
        ) {

            this.component = component;

            this.imageBounds = imageBounds;

        }
    }
}
