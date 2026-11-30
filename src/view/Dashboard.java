package view;

import model.Account;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Kerangka dashboard (abstract): header di atas, menu sidebar di kiri,
 * isi halaman di kanan (CardLayout).
 * StudentDashboard dan AdminDashboard mewarisi class ini dan hanya
 * menentukan menu apa saja yang ada (INHERITANCE).
 */
public abstract class Dashboard extends JPanel {
    public static final String PAGE_REPORT_LOST = "REPORT_LOST";
    public static final String PAGE_REPORT_FOUND = "REPORT_FOUND";
    public static final String PAGE_SEARCH = "SEARCH";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);
    private final JPanel sidebar = new JPanel();
    private final Map<String, JComponent> pages = new LinkedHashMap<>();
    private final Map<String, JButton> menuButtons = new LinkedHashMap<>();

    protected Dashboard(MainFrame frame, Account user) {
        setLayout(new BorderLayout());
        setBackground(Theme.BG);

        // ---------- Header ----------
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.NAVY);
        header.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel title = new JLabel("Campus Lost & Found UNS");
        title.setFont(new Font(Theme.FONT_NAME, Font.BOLD, 18));
        title.setForeground(Color.WHITE);

        title.setForeground(Color.WHITE);
        title.setIcon(Theme.logo("logo_uns_lambang.png", 36));
        title.setIconTextGap(10);

        JLabel who = new JLabel(user.getName() + "  (" + user.getRoleLabel() + ")   ");
        who.setFont(Theme.NORMAL);
        who.setForeground(new Color(0xCBD5E1));

        JButton logout = Theme.button("Logout", Theme.RED);
        logout.addActionListener(e -> frame.logout());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.add(who);
        right.add(logout);

        header.add(title, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);

        // ---------- Sidebar ----------
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Theme.WHITE);
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER),
                new EmptyBorder(16, 12, 16, 12)));
        sidebar.setPreferredSize(new Dimension(220, 0));

        JLabel menuLabel = new JLabel("MENU " + user.getRoleLabel().toUpperCase());
        menuLabel.setFont(new Font(Theme.FONT_NAME, Font.BOLD, 11));
        menuLabel.setForeground(Theme.TEXT_MUTED);
        menuLabel.setBorder(new EmptyBorder(0, 6, 10, 0));
        menuLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(menuLabel);

        content.setBackground(Theme.BG);

        add(header, BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
    }

    /** Dipanggil subclass untuk menambah satu menu beserta halamannya. */
    protected void addMenu(String key, String label, JComponent page) {
        JButton btn = new JButton(label);
        btn.setFont(Theme.LABEL);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setBorder(new EmptyBorder(10, 12, 10, 12));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> openPage(key));

        sidebar.add(btn);
        sidebar.add(Box.createVerticalStrut(4));
        menuButtons.put(key, btn);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Theme.BG);
        wrapper.setBorder(new EmptyBorder(22, 26, 22, 26));
        wrapper.add(page, BorderLayout.CENTER);
        content.add(wrapper, key);
        pages.put(key, page);
    }

    /** Membuka halaman tertentu. Jika key null / tidak ada, buka menu pertama. */
    public void openPage(String key) {
        if (key == null || !pages.containsKey(key)) {
            key = pages.keySet().iterator().next();
        }
        JComponent page = pages.get(key);
        if (page instanceof Refreshable) ((Refreshable) page).refresh();
        cardLayout.show(content, key);

        // tandai menu yang aktif
        for (Map.Entry<String, JButton> entry : menuButtons.entrySet()) {
            boolean active = entry.getKey().equals(key);
            entry.getValue().setBackground(active ? new Color(0xDBEAFE) : Theme.WHITE);
            entry.getValue().setForeground(active ? Theme.BLUE : Theme.TEXT_DARK);
        }
    }
}
