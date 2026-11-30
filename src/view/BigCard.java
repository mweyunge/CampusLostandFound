package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/** Kotak besar yang bisa diklik di halaman awal (sudut membulat + efek hover). */
public class BigCard extends JPanel {
    private final Color baseColor;
    private final String title;
    private final String desc;
    private boolean hover = false;
    private Runnable onClick;

    public BigCard(Color baseColor, String title, String desc) {
        this.baseColor = baseColor;
        this.title = title;
        this.desc = desc;

        setOpaque(false);
        setPreferredSize(new Dimension(330, 190));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true;  repaint(); }
            @Override public void mouseExited(MouseEvent e)  { hover = false; repaint(); }
            @Override public void mouseClicked(MouseEvent e) { if (onClick != null) onClick.run(); }
        });
    }

    public void setOnClick(Runnable r) { this.onClick = r; }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();
        int lift = hover ? 0 : 4;

        // bayangan
        g2.setColor(new Color(0, 0, 0, hover ? 45 : 25));
        g2.fill(new RoundRectangle2D.Double(4, 10, w - 8, h - 12, 28, 28));

        // badan kartu
        g2.setColor(hover ? baseColor.darker() : baseColor);
        g2.fill(new RoundRectangle2D.Double(0, lift, w - 4, h - 12, 28, 28));

        int cx = (w - 4) / 2;
        g2.setColor(Color.WHITE);
        g2.setFont(new Font(Theme.FONT_NAME, Font.BOLD, 20));
        drawCentered(g2, title, cx, lift + 72);

        g2.setFont(new Font(Theme.FONT_NAME, Font.PLAIN, 14));
        g2.setColor(new Color(255, 255, 255, 220));
        drawWrapped(g2, desc, cx, lift + 108, w - 60);

        g2.dispose();
    }

    private void drawCentered(Graphics2D g2, String text, int cx, int y) {
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, cx - fm.stringWidth(text) / 2, y);
    }

    private void drawWrapped(Graphics2D g2, String text, int cx, int y, int maxWidth) {
        FontMetrics fm = g2.getFontMetrics();
        StringBuilder line = new StringBuilder();
        int lineY = y;
        for (String word : text.split(" ")) {
            String test = line.length() == 0 ? word : line + " " + word;
            if (fm.stringWidth(test) > maxWidth) {
                drawCentered(g2, line.toString(), cx, lineY);
                line = new StringBuilder(word);
                lineY += fm.getHeight();
            } else {
                line = new StringBuilder(test);
            }
        }
        if (line.length() > 0) drawCentered(g2, line.toString(), cx, lineY);
    }
}
