package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Halaman awal dengan dua kotak besar: Kehilangan & Menemukan. */
public class HomePanel extends JPanel {
    /** Warna header: abu muda dengan transparansi (angka terakhir = 0..255). */
    private static final Color HEADER_COLOR = new Color(230, 230, 230, 30);
    public HomePanel(MainFrame frame) {
        setLayout(new BorderLayout());
        setBackground(Theme.BG);

        // ---------- Header ----------
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(HEADER_COLOR);
                g.fillRect(0, 0, getWidth(), getHeight());
                super.paintComponent(g);
            }
        };
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(14, 24, 14, 24));

        JLabel title = new JLabel("LAYANAN KEAMANAN KAMPUS");
        title.setFont(new Font(Theme.FONT_NAME, Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        title.setIcon(Theme.logo("logo_uns_lambang.png", 36));     // ← logo putih di kiri tulisan
        title.setIconTextGap(10);

        // tombol untuk mahasiswa: langsung ke halaman Laporan Saya
        JButton btnMyReports = Theme.button("Laporan Saya", Theme.BLUE);
        btnMyReports.addActionListener(e -> frame.requireLogin(false, StudentDashboard.PAGE_MY_REPORTS));

        // tombol untuk admin
        JButton btnAdmin = Theme.button("Login Admin", Theme.NAVY_LIGHT);
        btnAdmin.addActionListener(e -> frame.requireLogin(true, null));

        // dua tombol disusun berdampingan di kanan header
        JPanel rightButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightButtons.setOpaque(false);
        rightButtons.add(btnMyReports);
        rightButtons.add(btnAdmin);

        header.add(title, BorderLayout.WEST);
        header.add(rightButtons, BorderLayout.EAST);

        // ---------- Isi tengah ----------
        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        JLabel bigLogo = new JLabel(Theme.logo("logo_uns_panjang_putih.png", 80));   // logo biru, tinggi 80 piksel
        JLabel heading = new JLabel("CAMPUS LOST & FOUND");
        heading.setFont(new Font(Theme.FONT_NAME, Font.BOLD, 30));
        heading.setForeground(Theme.WHITE);
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);


        JPanel cards = new JPanel(new GridLayout(1, 2, 30, 0));
        cards.setOpaque(false);
        cards.setAlignmentX(Component.CENTER_ALIGNMENT);

        BigCard lostCard = new BigCard(Theme.BLUE,
                "KEHILANGAN BARANG",
                "Lapor barang hilang di sini");
        lostCard.setOnClick(frame::showGuestSearch);           // tanpa login

        BigCard foundCard = new BigCard(Theme.GREEN,
                "MENEMUKAN BARANG",
                "Lapor barang temuan di sini");
        foundCard.setOnClick(() -> frame.requireLogin(false, Dashboard.PAGE_REPORT_FOUND));

        cards.add(lostCard);
        cards.add(foundCard);

        bigLogo.setAlignmentX(Component.CENTER_ALIGNMENT);   // logo di tengah

        content.add(bigLogo);                          // ← tambahkan logo
        content.add(Box.createVerticalStrut(16));      // jarak logo ke judul
        content.add(heading);
        content.add(Box.createVerticalStrut(36));      // jarak judul ke kotak
        content.add(cards);
        center.add(content);

        // ---------- Footer ----------

        JPanel background = new BackgroundUtama("rektorat_background.png", new Color(0, 0, 0, 120));
        background.setLayout(new BorderLayout());
        background.add(header, BorderLayout.NORTH);
        background.add(center, BorderLayout.CENTER);
        add(background, BorderLayout.CENTER);

    }
}
