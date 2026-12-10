package component;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.Timer;

public class ImageSlider {

    private final JLabel label;
    private final String[] images;
    private final int[] rotations;

    private final Timer autoTimer;
    private Timer animationTimer;

    private int currentIndex = 0;

    private BufferedImage originalImage;
    private BufferedImage currentImage;

    private boolean animating = false;
    private int animationStep = 0;

    private final int animationDuration = 350;
    private final int animationInterval = 15;

    // =========================================
    // CONSTRUCTOR
    // =========================================
    public ImageSlider(
            JLabel label,
            String[] images,
            int[] rotations,
            int delay) {

        this.label = label;
        this.images = images;
        this.rotations = rotations;

        if (images == null || images.length == 0) {
            throw new IllegalArgumentException("Banner kosong!");
        }

        if (rotations == null || rotations.length != images.length) {
            throw new IllegalArgumentException(
                    "Jumlah rotasi harus sama dengan jumlah banner!"
            );
        }

        showImage();

        autoTimer = new Timer(delay, e -> next());
        autoTimer.setCoalesce(true);
        autoTimer.start();

        label.addComponentListener(
                new java.awt.event.ComponentAdapter() {

            @Override
            public void componentResized(
                    java.awt.event.ComponentEvent e) {

                if (!animating && originalImage != null) {

                    currentImage = fitImage(originalImage);

                    label.setIcon(new ImageIcon(currentImage));

                    refreshDisplay();
                }
            }
        });
    }

    // =========================================
    // REFRESH DISPLAY
    // =========================================
    private void refreshDisplay() {

        label.revalidate();
        label.repaint();

        if (label.getParent() != null) {
            label.getParent().revalidate();
            label.getParent().repaint();
        }
    }

    // =========================================
    // LOAD BANNER
    // =========================================
    private BufferedImage loadImage(int index) {

        try {

            URL imageURL = getClass().getResource(images[index]);

            if (imageURL == null) {

                System.out.println(
                        "Banner tidak ditemukan: " + images[index]
                );

                return null;
            }

            BufferedImage image = ImageIO.read(imageURL);

            int rotation = rotations[index];

            return rotateImage(image, rotation);

        } catch (Exception e) {

            e.printStackTrace();

            return null;
        }
    }

    private void showImage() {

        originalImage = loadImage(currentIndex);

        if (originalImage == null) {
            return;
        }

        currentImage = fitImage(originalImage);

        label.setIcon(new ImageIcon(currentImage));

        refreshDisplay();
    }

    // =========================================
    // IMAGE ROTATION
    // =========================================
    private BufferedImage rotateImage(
            BufferedImage image,
            int degrees) {

        degrees = ((degrees % 360) + 360) % 360;

        if (degrees == 0) {
            return image;
        }

        int width = image.getWidth();
        int height = image.getHeight();

        boolean swap = degrees == 90 || degrees == 270;

        int newWidth = swap ? height : width;
        int newHeight = swap ? width : height;

        BufferedImage rotated = new BufferedImage(
                newWidth,
                newHeight,
                BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g = rotated.createGraphics();

        AffineTransform transform = new AffineTransform();

        transform.translate(
                newWidth / 2.0,
                newHeight / 2.0
        );

        transform.rotate(Math.toRadians(degrees));

        transform.translate(
                -width / 2.0,
                -height / 2.0
        );

        g.drawImage(image, transform, null);

        g.dispose();

        return rotated;
    }

    // =========================================
    // RESPONSIVE IMAGE
    // =========================================
    private BufferedImage fitImage(BufferedImage image) {

        int targetWidth = label.getWidth();
        int targetHeight = label.getHeight();

        if (targetWidth <= 0 || targetHeight <= 0) {
            return image;
        }

        int imageWidth = image.getWidth();
        int imageHeight = image.getHeight();

        double scale = Math.max(
                (double) targetWidth / imageWidth,
                (double) targetHeight / imageHeight
        );

        int scaledWidth = (int) Math.ceil(imageWidth * scale);
        int scaledHeight = (int) Math.ceil(imageHeight * scale);

        BufferedImage result = new BufferedImage(
                targetWidth,
                targetHeight,
                BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g = result.createGraphics();

        g.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC
        );

        Image scaled = image.getScaledInstance(
                scaledWidth,
                scaledHeight,
                Image.SCALE_SMOOTH
        );

        int x = (targetWidth - scaledWidth) / 2;
        int y = (targetHeight - scaledHeight) / 2;

        g.drawImage(scaled, x, y, null);

        g.dispose();

        return result;
    }

    // =========================================
    // NAVIGATION BUTTON
    // =========================================
    public void next() {

        changeImage(1);
    }

    public void previous() {

        changeImage(-1);
    }

    // =========================================
    // CHANGE IMAGE + SLIDE ANIMATION
    // =========================================
    private void changeImage(int direction) {

        if (animating || images.length <= 1) {
            return;
        }

        int nextIndex = (currentIndex + direction + images.length) % images.length;

        BufferedImage nextOriginal = loadImage(nextIndex);

        if (nextOriginal == null) {
            return;
        }

        BufferedImage nextFrame = fitImage(nextOriginal);

        if (currentImage == null) {

            currentIndex = nextIndex;

            originalImage = nextOriginal;

            currentImage = nextFrame;

            label.setIcon(new ImageIcon(currentImage));

            refreshDisplay();

            return;
        }

        BufferedImage oldFrame = currentImage;

        animationStep = 0;

        animating = true;

        animationTimer = new Timer(
                animationInterval,
                e -> {

                    animationStep++;

                    double progress = Math.min(
                            1.0,
                            (double) animationStep
                            / (animationDuration / animationInterval)
                    );

                    int width = label.getWidth();
                    int height = label.getHeight();

                    if (width <= 0 || height <= 0) {
                        return;
                    }

                    BufferedImage frame = new BufferedImage(
                            width,
                            height,
                            BufferedImage.TYPE_INT_ARGB
                    );

                    Graphics2D g = frame.createGraphics();

                    g.setRenderingHint(
                            RenderingHints.KEY_INTERPOLATION,
                            RenderingHints.VALUE_INTERPOLATION_BILINEAR
                    );

                    int offset = (int) (width * progress);

                    if (direction == 1) {

                        // SLIDE KE KIRI
                        g.drawImage(
                                oldFrame,
                                -offset,
                                0,
                                null
                        );

                        g.drawImage(
                                nextFrame,
                                width - offset,
                                0,
                                null
                        );

                    } else {

                        // SLIDE KE KANAN
                        g.drawImage(
                                oldFrame,
                                offset,
                                0,
                                null
                        );

                        g.drawImage(
                                nextFrame,
                                -width + offset,
                                0,
                                null
                        );
                    }

                    g.dispose();

                    label.setIcon(new ImageIcon(frame));

                    // REFRESH BANNER
                    refreshDisplay();

                    if (progress >= 1.0) {

                        animationTimer.stop();

                        currentIndex = nextIndex;

                        originalImage = nextOriginal;

                        currentImage = nextFrame;

                        label.setIcon(
                                new ImageIcon(currentImage)
                        );

                        animating = false;

                        // REFRESH SETELAH ANIMASI
                        refreshDisplay();
                    }
                });

        animationTimer.setCoalesce(true);

        animationTimer.start();
    }

    // =========================================
    // TIMER CONTROL
    // =========================================
    public void stop() {

        autoTimer.stop();

        if (animationTimer != null) {

            animationTimer.stop();
        }

        animating = false;

        refreshDisplay();
    }

    public void start() {

        autoTimer.start();
    }
}
