package view;

import model.CampusMap;
import model.FoundItem;
import model.Location;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashMap;

/**
 * Komponen peta kampus yang dipakai ulang di beberapa halaman.
 * - Menggambar denah, titik lokasi (biru), dan pos pengambilan (hijau, huruf P).
 * - Ukuran titik lokasi mengikuti jumlah barang di lokasi itu.
 * - Bisa menggambar garis dari lokasi ditemukan ke pos pengambilan.
 * - Bisa di-zoom (scroll / tombol + -) dan digeser (drag).
 * - Mode titik rawan: warna titik berubah dari kuning ke merah sesuai jumlah laporan.
 */
public class MapPanel extends JPanel {
    /** Ukuran peta dalam satuan koordinat CampusMap (gambar aslinya 2x lebih besar). */
    public static final int LEBAR_PETA = 810;
    public static final int TINGGI_PETA = 1060;

    private static final Color WARNA_LOKASI = new Color(37, 99, 235);
    private static final Color WARNA_KOSONG = new Color(147, 170, 210);
    private static final Color WARNA_POS = new Color(22, 163, 74);
    private static final Color WARNA_GARIS = new Color(234, 88, 12);

    /** Dipanggil saat sebuah titik di peta diklik. */
    public interface MapListener {
        void titikDiklik(String nama);
    }

    private final Image gambarPeta;
    private final CampusMap peta = new CampusMap();

    // ---------- data yang digambar ----------
    private HashMap<String, Integer> jumlahPerLokasi = new HashMap<>();
    private HashMap<String, Integer> jumlahPerPos = new HashMap<>();
    private String satuanJumlah = "barang";
    private boolean tampilkanPos = true;
    private boolean modeRawan = false;
    private String titikDipilih = null;
    private String garisDari = null;
    private String garisKe = null;
    private String titikHover = null;
    private MapListener listener;

    // ---------- zoom dan geser ----------
    private double zoom = 1.0;      // 1.0 = seluruh peta terlihat
    private double geserX = 0;
    private double geserY = 0;
    private Point posisiDrag = null;

    private final JButton btnZoomIn = tombolKecil("+");
    private final JButton btnZoomOut = tombolKecil("−");
    private final JButton btnReset = tombolKecil("Reset");

    public MapPanel() {
        gambarPeta = muatGambar("peta_uns.png");
        setBackground(new Color(0xE8EFE3));
        setLayout(null);                 // tombol zoom diatur posisinya sendiri
        setToolTipText("");              // mengaktifkan tooltip

        btnZoomIn.addActionListener(e -> ubahZoom(zoom * 1.3, getWidth() / 2, getHeight() / 2));
        btnZoomOut.addActionListener(e -> ubahZoom(zoom / 1.3, getWidth() / 2, getHeight() / 2));
        btnReset.addActionListener(e -> resetZoom());
        add(btnZoomIn);
        add(btnZoomOut);
        add(btnReset);

        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                String nama = cariTitik(e.getX(), e.getY());
                if (nama != null && listener != null) listener.titikDiklik(nama);
            }

            @Override
            public void mousePressed(MouseEvent e) {
                posisiDrag = e.getPoint();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (posisiDrag == null || zoom <= 1.0) return;
                geserX += e.getX() - posisiDrag.x;
                geserY += e.getY() - posisiDrag.y;
                posisiDrag = e.getPoint();
                repaint();
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                String nama = cariTitik(e.getX(), e.getY());
                setCursor(Cursor.getPredefinedCursor(nama != null ? Cursor.HAND_CURSOR
                        : (zoom > 1.0 ? Cursor.MOVE_CURSOR : Cursor.DEFAULT_CURSOR)));
                if (nama == null ? titikHover != null : !nama.equals(titikHover)) {
                    titikHover = nama;
                    repaint();
                }
            }

            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                double faktor = e.getPreciseWheelRotation() < 0 ? 1.15 : 1 / 1.15;
                ubahZoom(zoom * faktor, e.getX(), e.getY());
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        addMouseWheelListener(mouse);
    }

    // =====================================================================
    // Pengaturan dari halaman yang memakai peta
    // =====================================================================

    public void setMapListener(MapListener listener) { this.listener = listener; }

    /** Jumlah barang per lokasi (menentukan ukuran / warna titik biru). */
    public void setJumlahPerLokasi(HashMap<String, Integer> jumlah) {
        this.jumlahPerLokasi = jumlah;
        repaint();
    }

    /** Jumlah barang yang disimpan di setiap pos. */
    public void setJumlahPerPos(HashMap<String, Integer> jumlah) {
        this.jumlahPerPos = jumlah;
        repaint();
    }

    /** Kata satuan untuk tooltip, misalnya "barang temuan" atau "laporan". */
    public void setSatuanJumlah(String satuan) { this.satuanJumlah = satuan; }

    public void setTampilkanPos(boolean tampil) {
        this.tampilkanPos = tampil;
        repaint();
    }

    public void setModeRawan(boolean rawan) {
        this.modeRawan = rawan;
        repaint();
    }

    public void setTitikDipilih(String nama) {
        this.titikDipilih = nama;
        repaint();
    }

    /** Menggambar garis putus-putus dari lokasi ditemukan ke pos pengambilan (null = hapus garis). */
    public void setGaris(String dariLokasi, String kePos) {
        this.garisDari = dariLokasi;
        this.garisKe = kePos;
        repaint();
    }

    // =====================================================================
    // Zoom dan konversi posisi
    // =====================================================================

    /** Skala dasar agar seluruh peta muat di panel. */
    private double skalaDasar() {
        return Math.min((double) getWidth() / LEBAR_PETA, (double) getHeight() / TINGGI_PETA);
    }

    private double skala() {
        return skalaDasar() * zoom;
    }

    /** Posisi kiri-atas peta di layar. */
    private double awalX() {
        return (getWidth() - LEBAR_PETA * skala()) / 2 + geserX;
    }

    private double awalY() {
        return (getHeight() - TINGGI_PETA * skala()) / 2 + geserY;
    }

    /** Mengubah koordinat peta menjadi posisi di layar. */
    private Point keLayar(Point titikPeta) {
        int x = (int) Math.round(titikPeta.x * skala() + awalX());
        int y = (int) Math.round(titikPeta.y * skala() + awalY());
        return new Point(x, y);
    }

    /** Mengubah zoom sambil menjaga titik di bawah kursor tetap di tempatnya. */
    private void ubahZoom(double zoomBaru, int kursorX, int kursorY) {
        zoomBaru = Math.max(1.0, Math.min(4.0, zoomBaru));
        double petaX = (kursorX - awalX()) / skala();
        double petaY = (kursorY - awalY()) / skala();
        zoom = zoomBaru;
        if (zoom == 1.0) {
            geserX = 0;
            geserY = 0;
        } else {
            double skalaBaru = skala();
            geserX = kursorX - petaX * skalaBaru - (getWidth() - LEBAR_PETA * skalaBaru) / 2;
            geserY = kursorY - petaY * skalaBaru - (getHeight() - TINGGI_PETA * skalaBaru) / 2;
        }
        repaint();
    }

    public void resetZoom() {
        zoom = 1.0;
        geserX = 0;
        geserY = 0;
        repaint();
    }

    /** Mencari titik (lokasi / pos) yang paling dekat dengan posisi mouse. */
    private String cariTitik(int mouseX, int mouseY) {
        String terdekat = null;
        double jarakTerkecil = 14;      // radius klik dalam piksel layar
        for (String nama : daftarTitik()) {
            Point p = peta.getTitik(nama);
            if (p == null) continue;
            Point layar = keLayar(p);
            double jarak = layar.distance(mouseX, mouseY);
            if (jarak < jarakTerkecil) {
                jarakTerkecil = jarak;
                terdekat = nama;
            }
        }
        return terdekat;
    }

    /** Semua nama titik yang sedang ditampilkan. */
    private java.util.List<String> daftarTitik() {
        java.util.List<String> daftar = new java.util.ArrayList<>();
        for (String lokasi : Location.CAMPUS_BUILDINGS) daftar.add(lokasi);
        if (tampilkanPos) {
            for (String pos : FoundItem.ADMIN_POSTS) daftar.add(pos);
        }
        return daftar;
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        String nama = cariTitik(e.getX(), e.getY());
        if (nama == null) return null;
        if (peta.isPos(nama)) {
            int jumlah = jumlahPerPos.getOrDefault(nama, 0);
            return nama + " (lokasi pengambilan): " + jumlah + " barang disimpan";
        }
        if (satuanJumlah.isEmpty()) return nama;      // mode pilih lokasi: cukup namanya
        int jumlah = jumlahPerLokasi.getOrDefault(nama, 0);
        return nama + ": " + jumlah + " " + satuanJumlah;
    }

    // =====================================================================
    // Menggambar
    // =====================================================================

    @Override
    public void doLayout() {
        // tombol zoom di pojok kanan atas
        int x = getWidth() - 44;
        btnZoomIn.setBounds(x, 10, 34, 30);
        btnZoomOut.setBounds(x, 42, 34, 30);
        btnReset.setBounds(x - 30, 76, 64, 26);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // 1. gambar denah
        if (gambarPeta != null) {
            g2.drawImage(gambarPeta, (int) awalX(), (int) awalY(),
                    (int) (LEBAR_PETA * skala()), (int) (TINGGI_PETA * skala()), this);
        }

        // 2. garis dari lokasi ditemukan ke pos pengambilan
        gambarGaris(g2);

        // 3. titik lokasi
        int jumlahMaks = 1;
        for (int j : jumlahPerLokasi.values()) jumlahMaks = Math.max(jumlahMaks, j);
        for (String lokasi : Location.CAMPUS_BUILDINGS) {
            gambarTitikLokasi(g2, lokasi, jumlahMaks);
        }

        // 4. pos pengambilan
        if (tampilkanPos) {
            for (String pos : FoundItem.ADMIN_POSTS) gambarPos(g2, pos);
        }

        // 5. label (digambar paling akhir agar tidak tertutup titik lain)
        for (String lokasi : Location.CAMPUS_BUILDINGS) {
            if (perluLabel(lokasi)) gambarLabel(g2, lokasi, false);
        }
        if (tampilkanPos) {
            for (String pos : FoundItem.ADMIN_POSTS) gambarLabel(g2, pos, true);
        }
        g2.dispose();
    }

    private void gambarGaris(Graphics2D g2) {
        if (garisDari == null || garisKe == null) return;
        Point a = peta.getTitik(garisDari);
        Point b = peta.getTitik(garisKe);
        if (a == null || b == null) return;
        Point la = keLayar(a);
        Point lb = keLayar(b);
        g2.setColor(WARNA_GARIS);
        g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                10f, new float[]{10f, 8f}, 0f));
        g2.drawLine(la.x, la.y, lb.x, lb.y);
        g2.setStroke(new BasicStroke(1f));
    }

    private void gambarTitikLokasi(Graphics2D g2, String lokasi, int jumlahMaks) {
        Point p = peta.getTitik(lokasi);
        if (p == null) return;
        Point l = keLayar(p);
        int jumlah = jumlahPerLokasi.getOrDefault(lokasi, 0);

        int r;
        Color warna;
        if (jumlah == 0) {
            r = 4;
            warna = WARNA_KOSONG;
        } else if (modeRawan) {
            r = 7 + Math.min(jumlah, 6) * 2;
            float tingkat = (float) jumlah / jumlahMaks;          // 0..1
            warna = new Color(250, (int) (200 - 170 * tingkat), 40); // kuning -> merah
        } else {
            r = 8 + Math.min(jumlah, 5) * 2;
            warna = WARNA_LOKASI;
        }

        boolean disorot = lokasi.equals(titikDipilih) || lokasi.equals(garisDari);
        if (disorot) {
            g2.setColor(new Color(234, 88, 12, 90));
            g2.fillOval(l.x - r - 6, l.y - r - 6, (r + 6) * 2, (r + 6) * 2);
        }
        g2.setColor(warna);
        g2.fillOval(l.x - r, l.y - r, r * 2, r * 2);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(l.x - r, l.y - r, r * 2, r * 2);

        // angka jumlah di tengah titik
        if (jumlah > 0) {
            g2.setFont(new Font(Theme.FONT_NAME, Font.BOLD, 11));
            String teks = String.valueOf(jumlah);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(teks, l.x - fm.stringWidth(teks) / 2, l.y + fm.getAscent() / 2 - 1);
        }
    }

    private void gambarPos(Graphics2D g2, String pos) {
        Point p = peta.getTitik(pos);
        if (p == null) return;
        Point l = keLayar(p);
        int s = 18;
        boolean disorot = pos.equals(titikDipilih) || pos.equals(garisKe);
        if (disorot) {
            g2.setColor(new Color(22, 163, 74, 90));
            g2.fillRoundRect(l.x - s / 2 - 6, l.y - s / 2 - 6, s + 12, s + 12, 10, 10);
        }
        g2.setColor(WARNA_POS);
        g2.fillRoundRect(l.x - s / 2, l.y - s / 2, s, s, 6, 6);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(l.x - s / 2, l.y - s / 2, s, s, 6, 6);
        g2.setFont(new Font(Theme.FONT_NAME, Font.BOLD, 12));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString("P", l.x - fm.stringWidth("P") / 2, l.y + fm.getAscent() / 2 - 1);
    }

    /**
     * Label lokasi hanya ditampilkan jika ada barangnya, sedang disorot,
     * atau peta sudah diperbesar (agar peta tidak penuh tulisan).
     */
    private boolean perluLabel(String lokasi) {
        return jumlahPerLokasi.getOrDefault(lokasi, 0) > 0
                || zoom >= 1.6
                || lokasi.equals(titikDipilih)
                || lokasi.equals(titikHover)
                || lokasi.equals(garisDari);
    }

    private void gambarLabel(Graphics2D g2, String nama, boolean isPos) {
        Point p = peta.getTitik(nama);
        if (p == null) return;
        Point l = keLayar(p);
        String teks = nama.replace("Area ", "");
        g2.setFont(new Font(Theme.FONT_NAME, Font.BOLD, 11));
        FontMetrics fm = g2.getFontMetrics();
        int w = fm.stringWidth(teks) + 8;
        int h = 16;

        // arah label: kanan (biasa), kiri, atau atas, agar tidak saling menutupi
        int x = l.x + 13;
        int y = l.y - h / 2;
        String arah = arahLabel(nama);
        if (arah.equals("kiri")) {
            x = l.x - 13 - w;
        } else if (arah.equals("atas")) {
            x = l.x - w / 2;
            y = l.y - 14 - h;
        }

        g2.setColor(isPos ? new Color(220, 252, 231) : new Color(255, 255, 255, 235));
        g2.fillRoundRect(x, y, w, h, 6, 6);
        g2.setColor(isPos ? new Color(21, 128, 61) : new Color(40, 40, 40));
        g2.drawString(teks, x + 4, y + h - 4);
    }

    /** Beberapa label diberi arah khusus karena letaknya berdekatan. */
    private String arahLabel(String nama) {
        if (nama.equals("Masjid Nurul Huda") || nama.equals("Pos Barat")) return "kiri";
        if (nama.equals("Pos Satpam Gerbang Belakang")) return "atas";
        return "kanan";
    }

    // =====================================================================
    // Bantuan
    // =====================================================================

    private static JButton tombolKecil(String teks) {
        JButton b = new JButton(teks);
        b.setFont(new Font(Theme.FONT_NAME, Font.BOLD, teks.length() > 1 ? 11 : 16));
        b.setMargin(new Insets(0, 0, 0, 0));
        b.setFocusPainted(false);
        b.setBackground(Color.WHITE);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private Image muatGambar(String namaFile) {
        java.net.URL url = MapPanel.class.getResource("/images/" + namaFile);
        if (url != null) return new ImageIcon(url).getImage();
        java.io.File file = new java.io.File("src/images/" + namaFile);
        if (file.exists()) return new ImageIcon(file.getAbsolutePath()).getImage();
        System.out.println("Gambar peta tidak ditemukan: " + namaFile);
        return null;
    }
}
