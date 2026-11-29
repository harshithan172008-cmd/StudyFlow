import javax.swing.*;
import java.awt.*;

/** Small statistic card: coloured icon box floating on top, value on the right, footer below. */
public class StatCard extends JPanel {
    public enum Icon { LIST, CHECK, CLOCK, ALERT }

    private final String title;
    private String value;
    private final String footer;
    private final Color color;
    private final Icon icon;

    public StatCard(String title, String value, String footer, Color color, Icon icon) {
        this.title = title;
        this.value = value;
        this.footer = footer;
        this.color = color;
        this.icon = icon;
        setOpaque(false);
        setPreferredSize(new Dimension(200, 130));
    }

    public void setValue(String value) {   // later phases will call this with real data
        this.value = value;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();
        CardPainter.paintCard(g2, w, h, 16);
        int bx = 4, bw = w - 10, bodyBottom = h - 8;

        // floating icon box
        int box = 56, ix = bx + 16;
        g2.setColor(color);
        g2.fillRoundRect(ix, 0, box, box, 14, 14);
        drawIcon(g2, ix, 0);

        // title + value (right aligned)
        g2.setFont(Theme.SMALL);
        g2.setColor(Theme.TEXT_MUTED);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(title, bx + bw - 16 - fm.stringWidth(title), 38);

        g2.setFont(Theme.STAT);
        g2.setColor(Theme.TEXT_DARK);
        fm = g2.getFontMetrics();
        g2.drawString(value, bx + bw - 16 - fm.stringWidth(value), 72);

        // divider + footer
        g2.setColor(Theme.LINE);
        g2.drawLine(bx + 16, bodyBottom - 30, bx + bw - 16, bodyBottom - 30);
        g2.setFont(Theme.SMALL);
        g2.setColor(Theme.TEXT_MUTED);
        g2.drawString(footer, bx + 16, bodyBottom - 10);
        g2.dispose();
    }

    /** Simple icons drawn with lines, so no image files are needed. */
    private void drawIcon(Graphics2D g2, int x, int y) {
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (icon) {
            case LIST:
                g2.drawLine(x + 14, y + 18, x + 42, y + 18);
                g2.drawLine(x + 14, y + 28, x + 42, y + 28);
                g2.drawLine(x + 14, y + 38, x + 32, y + 38);
                break;
            case CHECK:
                g2.drawLine(x + 15, y + 29, x + 24, y + 38);
                g2.drawLine(x + 24, y + 38, x + 41, y + 18);
                break;
            case CLOCK:
                g2.drawOval(x + 14, y + 14, 28, 28);
                g2.drawLine(x + 28, y + 28, x + 28, y + 20);
                g2.drawLine(x + 28, y + 28, x + 34, y + 32);
                break;
            case ALERT:
                g2.drawPolygon(new int[]{x + 28, x + 43, x + 13},
                               new int[]{y + 14, y + 41, y + 41}, 3);
                g2.drawLine(x + 28, y + 24, x + 28, y + 31);
                g2.fillOval(x + 26, y + 35, 4, 4);
                break;
        }
    }
}
