package view;

import data.LostFoundData;
import model.Account;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Jendela utama aplikasi. Menyimpan akun yang sedang login dan
 * berpindah antar layar memakai CardLayout:
 *   HOME  -> halaman awal (2 kotak)
 *   GUEST -> cari barang tanpa login
 *   DASH  -> dashboard mahasiswa / admin
 */
public class MainFrame extends JFrame {
    private static final String HOME = "HOME";
    private static final String GUEST = "GUEST";
    private static final String DASH = "DASH";
    private static final String GUEST_MAP = "GUEST_MAP";

    private final LostFoundData data;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel root = new JPanel(cardLayout);
    private final SearchPanel guestSearch;
    private final MapPage guestMap;
    private Dashboard currentDashboard;
    private Account currentUser;

    public MainFrame(LostFoundData data) {
        this.data = data;
        setTitle("Campus Lost & Found");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 720);
        setResizable(false);
        setLocationRelativeTo(null);

        guestSearch = new SearchPanel(data, null);   // tamu: hanya detail publik
        guestMap = new MapPage(data);
        root.add(new HomePanel(this), HOME);
        root.add(createGuestPage(), GUEST);
        root.add(createGuestMapPage(), GUEST_MAP);
        setContentPane(root);
        showHome();
    }

    /** Halaman cari untuk tamu (tanpa login). */
    private JPanel createGuestPage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(Theme.BG);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Theme.NAVY);
        top.setBorder(new EmptyBorder(10, 16, 10, 16));

        JButton back = Theme.button("←  Beranda", Theme.NAVY_LIGHT);
        back.addActionListener(e -> showHome());

        JLabel title = new JLabel("Cari Barang", SwingConstants.CENTER);
        title.setFont(new Font(Theme.FONT_NAME, Font.BOLD, 18));
        title.setForeground(Color.WHITE);

        JButton reportLost = Theme.button("Tidak ketemu? Buat Laporan Kehilangan", Theme.ORANGE);
        reportLost.addActionListener(e -> requireLogin(false, Dashboard.PAGE_REPORT_LOST));

        JButton btnMap = Theme.button("Lihat di Peta", Theme.GREEN);
        btnMap.addActionListener(e -> showGuestMap());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(btnMap);
        right.add(reportLost);

        top.add(back, BorderLayout.WEST);
        top.add(title, BorderLayout.CENTER);
        top.add(right, BorderLayout.EAST);

        guestSearch.setBorder(new EmptyBorder(20, 24, 20, 24));
        page.add(top, BorderLayout.NORTH);
        page.add(guestSearch, BorderLayout.CENTER);
        return page;
    }

    /** Halaman peta untuk tamu (tanpa login). */
    private JPanel createGuestMapPage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(Theme.BG);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Theme.NAVY);
        top.setBorder(new EmptyBorder(10, 16, 10, 16));

        JButton back = Theme.button("\u2190  Kembali ke Daftar", Theme.NAVY_LIGHT);
        back.addActionListener(e -> showGuestSearch());

        JLabel title = new JLabel("Peta Barang Temuan", SwingConstants.CENTER);
        title.setFont(new Font(Theme.FONT_NAME, Font.BOLD, 18));
        title.setForeground(Color.WHITE);

        top.add(back, BorderLayout.WEST);
        top.add(title, BorderLayout.CENTER);

        guestMap.setBorder(new EmptyBorder(16, 24, 20, 24));
        page.add(top, BorderLayout.NORTH);
        page.add(guestMap, BorderLayout.CENTER);
        return page;
    }

    public void showGuestMap() {
        guestMap.refresh();
        cardLayout.show(root, GUEST_MAP);
    }

    public void showHome() {
        cardLayout.show(root, HOME);
    }

    public void showGuestSearch() {
        guestSearch.refresh();
        cardLayout.show(root, GUEST);
    }

    /**
     * Meminta login (jika belum), lalu membuka dashboard.
     * @param startPage halaman dashboard yang dibuka pertama (boleh null)
     */
    public void requireLogin(boolean asAdmin, String startPage) {
        if (currentUser == null) {
            Account acc = LoginDialog.showDialog(this, data, asAdmin);
            if (acc == null) return;          // pengguna menekan Batal
            currentUser = acc;
            // POLYMORPHISM: Student membuat StudentDashboard, Admin membuat AdminDashboard
            currentDashboard = acc.createDashboard(this, data);
            root.add(currentDashboard, DASH);
        }
        currentDashboard.openPage(startPage);
        cardLayout.show(root, DASH);
    }

    public void logout() {
        int ok = JOptionPane.showConfirmDialog(this, "Yakin ingin logout?", "Logout",
                JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        root.remove(currentDashboard);
        currentDashboard = null;
        currentUser = null;
        showHome();
    }

    public Account getCurrentUser() {
        return currentUser;
    }
}
