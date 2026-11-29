import javax.swing.*;
import java.awt.*;

/** Draws a white rounded card with a soft shadow. Shared by all card components. */
public class CardPainter {
    /**
     * @param w,h  size of the component
     * @param top  y position where the white body starts (lets a coloured box "float" above it)
     */
    public static void paintCard(Graphics2D g2, int w, int h, int top) {
        int x = 4, bw = w - 10, bh = h - top - 8;
        for (int k = 4; k >= 1; k--) {                 // soft shadow = a few faint layers
            g2.setColor(new Color(0, 0, 0, 6));
            g2.fillRoundRect(x - k, top - k + 3, bw + 2 * k, bh + 2 * k, 18 + k, 18 + k);
        }
        g2.setColor(Theme.CARD_BG);
        g2.fillRoundRect(x, top, bw, bh, 18, 18);
    }

    /** A ready-made white card panel (shadow + padding) for screens to put their content in. */
    public static JPanel card(LayoutManager layout) {
        JPanel p = new JPanel(layout) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                paintCard(g2, getWidth(), getHeight(), 2);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(18, 22, 24, 28));
        return p;
    }
}