import javax.swing.*;
import java.awt.*;

/** White card with a coloured title bar on top, and any component (list, table...) inside. */
public class HeaderCard extends JPanel {

    public HeaderCard(String title, String subtitle, Color color, JComponent content) {
        setOpaque(false);
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(300, 260));
        setMinimumSize(new Dimension(150, 200));

        // coloured rounded title bar
        JPanel header = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }
        };
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(12, 18, 10, 18));
        header.setPreferredSize(new Dimension(10, 64));

        JLabel t = new JLabel(title);
        t.setFont(Theme.CARD_TITLE);
        t.setForeground(Color.WHITE);
        JLabel s = new JLabel(subtitle);
        s.setFont(Theme.SMALL);
        s.setForeground(new Color(255, 255, 255, 220));
        header.add(t);
        header.add(Box.createVerticalStrut(2));
        header.add(s);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 22));
        top.add(header, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(6, 22, 14, 26));
        wrapper.add(content, BorderLayout.CENTER);
        add(wrapper, BorderLayout.CENTER);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        CardPainter.paintCard(g2, getWidth(), getHeight(), 16);
        g2.dispose();
    }
}
