import javax.swing.*;
import java.awt.*;

/**
 * Base class for every screen (INHERITANCE).
 * It gives each screen a title + subtitle. Later each panel
 * extends this and adds its own components.
 */
public class ModulePanel extends JPanel {
    public ModulePanel(String title, String subtitle) {
        setLayout(new BorderLayout());
        setBackground(Theme.CONTENT_BG);
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.TITLE);
        titleLabel.setForeground(Theme.TEXT_DARK);

        JLabel subLabel = new JLabel(subtitle);
        subLabel.setFont(Theme.BODY);
        subLabel.setForeground(Theme.TEXT_MUTED);

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(titleLabel);
        header.add(Box.createVerticalStrut(4));
        header.add(subLabel);

        add(header, BorderLayout.NORTH);
    }
}