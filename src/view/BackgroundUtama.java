package view;

import javax.swing.*;
import java.awt.*;

/**
 * Panel dengan foto sebagai latar belakang.
 * - Foto diperbesar agar MENUTUPI seluruh panel (perbandingan lebar:tinggi tetap,
 *   bagian yang berlebih dipotong) sehingga tidak gepeng.
 * - Foto diletakkan rata bawah, jadi yang terpotong adalah bagian atas (langit).
 * - Di atas foto diberi lapisan warna transparan supaya tulisan tetap terbaca.
 */
public class BackgroundUtama extends JPanel {
    private final Image image;
    private final Color overlay;

    /**
     * @param fileName nama file di folder src/images
     * @param overlay  warna lapisan di atas foto (alpha 0 = tanpa lapisan, 255 = menutup penuh)
     */
    public BackgroundUtama(String fileName, Color overlay) {
        this.overlay = overlay;
        this.image = loadImage(fileName);
    }

    /** Memuat gambar dari folder src/images. Jika tidak ada, hasilnya null. */
    private Image loadImage(String fileName) {
        // Cara 1: cari di hasil build (classpath)
        java.net.URL url = BackgroundUtama.class.getResource("/images/" + fileName);
        if (url != null) return new ImageIcon(url).getImage();

        // Cara 2: cari langsung di folder project
        java.io.File file = new java.io.File("src/images/" + fileName);
        if (file.exists()) return new ImageIcon(file.getAbsolutePath()).getImage();

        System.out.println("Gambar latar tidak ditemukan: " + fileName);
        return null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (image == null) return;          // tanpa foto: tampil seperti panel biasa

        int panelW = getWidth(), panelH = getHeight();
        int imgW = image.getWidth(this), imgH = image.getHeight(this);
        if (imgW <= 0 || imgH <= 0) return;

        // skala "cover": ambil skala terbesar agar foto menutupi seluruh panel
        double scale = Math.max((double) panelW / imgW, (double) panelH / imgH);
        int drawW = (int) (imgW * scale);
        int drawH = (int) (imgH * scale);
        int x = (panelW - drawW) / 2;       // tengah secara horizontal
        int y = panelH - drawH;             // rata bawah: yang terpotong bagian atas (langit)

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(image, x, y, drawW, drawH, this);

        // lapisan transparan di atas foto
        g2.setColor(overlay);
        g2.fillRect(0, 0, panelW, panelH);
        g2.dispose();
    }
}