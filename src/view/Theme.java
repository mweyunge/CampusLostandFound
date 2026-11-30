package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.JTableHeader;
import java.awt.*;

/** Kumpulan warna, font, dan komponen bergaya yang dipakai di seluruh aplikasi. */
public class Theme {
    public static final Color NAVY       = new Color(0x0F2A5C);
    public static final Color NAVY_LIGHT = new Color(0x1E3A70);
    public static final Color BLUE       = new Color(0x2563EB);
    public static final Color GREEN      = new Color(0x16A34A);
    public static final Color RED        = new Color(0xDC2626);
    public static final Color ORANGE     = new Color(0xEA580C);
    public static final Color BG         = new Color(0xF4F6FA);
    public static final Color WHITE      = Color.WHITE;
    public static final Color BORDER     = new Color(0xD1D5DB);
    public static final Color TEXT_DARK  = new Color(0x1F2937);
    public static final Color TEXT_MUTED = new Color(0x6B7280);

    public static final String FONT_NAME = "SansSerif";
    public static final Font TITLE   = new Font(FONT_NAME, Font.BOLD, 24);
    public static final Font SUBTITLE= new Font(FONT_NAME, Font.PLAIN, 14);
    public static final Font LABEL   = new Font(FONT_NAME, Font.BOLD, 13);
    public static final Font NORMAL  = new Font(FONT_NAME, Font.PLAIN, 13);
    public static final Font MONO    = new Font(Font.MONOSPACED, Font.PLAIN, 13);

    private Theme() { }

    /** Tombol berwarna dengan teks putih. */
    public static JButton button(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(LABEL);
        b.setForeground(WHITE);
        b.setBackground(color);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(9, 18, 9, 18));
        return b;
    }

    /** Judul halaman + subjudul. */
    public static JPanel pageHeader(String title, String subtitle) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setFont(TITLE);
        t.setForeground(TEXT_DARK);
        p.add(t);
        p.setBorder(new EmptyBorder(0, 0, 14, 0));
        return p;
    }
    public static ImageIcon logo(String fileName, int height) {
        java.net.URL url = Theme.class.getResource("/images/" + fileName);
        if (url == null) return null;
        ImageIcon original = new ImageIcon(url);
        int width = original.getIconWidth() * height / original.getIconHeight();
        Image img = original.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }
    public static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(LABEL);
        l.setForeground(TEXT_DARK);
        return l;
    }

    /** Panel putih dengan garis tepi tipis, dipakai sebagai "kartu". */
    public static JPanel card(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(16, 18, 16, 18)));
        return p;
    }

    public static void styleTable(JTable table) {
        table.setFont(NORMAL);
        table.setRowHeight(28);
        table.setGridColor(new Color(0xE5E7EB));
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(0xDBEAFE));
        table.setSelectionForeground(TEXT_DARK);
        table.setFillsViewportHeight(true);
        JTableHeader header = table.getTableHeader();
        header.setFont(LABEL);
        header.setBackground(NAVY);
        header.setForeground(WHITE);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 32));
    }
}
