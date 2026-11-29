import java.awt.Color;
import java.awt.Font;

/** Central place for colours and fonts, so the whole app looks consistent. */
public class Theme {

    // ===== GREEN THEME (active). To switch to BLUE, use the values in the comments =====
    public static final Color ACCENT      = new Color(46, 160, 90);    // blue: 33, 150, 243
    public static final Color ACCENT_DARK = new Color(27, 120, 70);    // blue: 25, 118, 210
    public static final Color ACCENT_TEAL = new Color(0, 150, 136);    // blue: 0, 172, 193
    public static final Color ACCENT_LIME = new Color(102, 187, 106);  // blue: 66, 165, 245
    public static final Color ACCENT_SOFT = new Color(232, 245, 236);  // blue: 227, 242, 253
    // =================================================================================

    public static final Color SIDEBAR_BG  = Color.WHITE;
    public static final Color CONTENT_BG  = new Color(240, 243, 246);
    public static final Color CARD_BG     = Color.WHITE;
    public static final Color TEXT_DARK   = new Color(33, 37, 41);
    public static final Color TEXT_MUTED  = new Color(120, 130, 140);
    public static final Color LINE        = new Color(225, 230, 228);

    public static final Color DANGER = new Color(229, 57, 53);
    public static final Color HIGH   = new Color(220, 38, 38);
    public static final Color MEDIUM = new Color(245, 158, 11);
    public static final Color LOW    = new Color(34, 160, 90);

    public static final Font TITLE      = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font BODY       = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font NAV        = new Font("Segoe UI", Font.PLAIN, 15);
    public static final Font LOGO       = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font SMALL      = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font STAT       = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font CARD_TITLE = new Font("Segoe UI", Font.BOLD, 16);
}