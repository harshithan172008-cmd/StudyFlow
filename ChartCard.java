import javax.swing.*;
import java.awt.*;
import java.text.DecimalFormat;

/** Card with a coloured chart box (line or bar) drawn with Swing graphics - no libraries. */
public class ChartCard extends JPanel {
    public enum Type { LINE, BAR }

    private final String title, subtitle, footer;
    private final Color color;
    private final Type type;
    private final String[] labels;
    private final double[] values;
    private double fixedMax = 0;   // 0 = choose the axis automatically

    public ChartCard setAxisMax(double max) { this.fixedMax = max; return this; }

    public ChartCard(String title, String subtitle, String footer, Color color,
                     Type type, String[] labels, double[] values) {
        this.title = title;
        this.subtitle = subtitle;
        this.footer = footer;
        this.color = color;
        this.type = type;
        this.labels = labels;
        this.values = values;
        setOpaque(false);
        setPreferredSize(new Dimension(300, 250));
        setMinimumSize(new Dimension(150, 200));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();
        CardPainter.paintCard(g2, w, h, 16);
        int bx = 4, bw = w - 10, bodyBottom = h - 8;

        int chartX = bx + 16, chartW = bw - 32, chartH = (int) (h * 0.52);
        g2.setColor(color);
        g2.fillRoundRect(chartX, 0, chartW, chartH, 14, 14);
        drawChart(g2, chartX, 0, chartW, chartH);

        g2.setFont(Theme.CARD_TITLE);
        g2.setColor(Theme.TEXT_DARK);
        g2.drawString(title, bx + 16, chartH + 26);
        g2.setFont(Theme.SMALL);
        g2.setColor(Theme.TEXT_MUTED);
        g2.drawString(subtitle, bx + 16, chartH + 45);

        g2.setColor(Theme.LINE);
        g2.drawLine(bx + 16, bodyBottom - 30, bx + bw - 16, bodyBottom - 30);
        g2.drawString(footer, bx + 16, bodyBottom - 10);
        g2.dispose();
    }

    private void drawChart(Graphics2D g2, int x, int y, int w, int h) {
        int padL = 34, padR = 14, padT = 16, padB = 26;
        int px = x + padL, py = y + padT, pw = w - padL - padR, ph = h - padT - padB;

        // find the biggest value (LOOP) and choose the top of the y axis
        double max = 0;
        for (double v : values) max = Math.max(max, v);
        double axisMax = fixedMax > 0 ? fixedMax : Math.max(4, Math.ceil(max * 1.15));

        DecimalFormat fmt = new DecimalFormat("0.#");
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        FontMetrics fm = g2.getFontMetrics();

        // grid lines + y labels
        for (int t = 0; t <= 4; t++) {
            int gy = py + ph - ph * t / 4;
            g2.setStroke(new BasicStroke(1f));
            g2.setColor(new Color(255, 255, 255, 60));
            g2.drawLine(px, gy, px + pw, gy);
            String s = fmt.format(axisMax * t / 4);
            g2.setColor(new Color(255, 255, 255, 210));
            g2.drawString(s, px - 6 - fm.stringWidth(s), gy + 4);
        }

        int n = values.length;
        double slot = pw / (double) n;

        if (type == Type.BAR) {
            int barW = (int) (slot * 0.45);
            g2.setColor(new Color(255, 255, 255, 235));
            for (int i = 0; i < n; i++) {
                int barH = (int) (values[i] / axisMax * ph);
                int bxx = (int) (px + slot * i + (slot - barW) / 2);
                g2.fillRoundRect(bxx, py + ph - barH, barW, barH, 4, 4);
            }
        } else {
            int[] xs = new int[n], ys = new int[n];
            for (int i = 0; i < n; i++) {
                xs[i] = (int) (px + slot * (i + 0.5));
                ys[i] = (int) (py + ph - values[i] / axisMax * ph);
            }
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < n - 1; i++) g2.drawLine(xs[i], ys[i], xs[i + 1], ys[i + 1]);
            for (int i = 0; i < n; i++) g2.fillOval(xs[i] - 4, ys[i] - 4, 8, 8);
        }

        // x labels, centred under each slot
        g2.setColor(new Color(255, 255, 255, 215));
        for (int i = 0; i < n; i++) {
            int cx = (int) (px + slot * (i + 0.5));
            g2.drawString(labels[i], cx - fm.stringWidth(labels[i]) / 2, y + h - 9);
        }
    }
}