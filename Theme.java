import javax.swing.*;
import java.awt.*;
import java.util.Locale;

/*
 * Theme.java
 * ----------
 * ONE place for the look of the whole app: colours, fonts and small helpers.
 *
 * Want a different look? Change the colours below and every screen updates.
 * (If you have Kpe Studio brand colours, put them in NAVY, BLUE and GOLD.)
 *
 * A colour written as 0x0B1F3A is a "hex colour": 0x, then Red, Green, Blue.
 */
public class Theme {

    // ---- Main brand colours ----
    public static final Color NAVY = new Color(0x0B1F3A);        // deep blue (headers, dark text on gold)
    public static final Color BLUE = new Color(0x1E4FD8);        // bright blue (links, focus, icons)
    public static final Color GOLD = new Color(0xFFC83D);        // warm yellow (main buttons, highlights)

    // ---- Backgrounds ----
    public static final Color BACKGROUND = new Color(0xF3F5FA);  // light grey-blue page background
    public static final Color CARD = Color.WHITE;                // cards sit on top of the background
    public static final Color SOFT_BLUE = new Color(0xE8EEFC);   // very light blue (icon circles, chips)

    // ---- Text and lines ----
    public static final Color TEXT = new Color(0x1A2233);        // main text
    public static final Color MUTED = new Color(0x6B7686);       // small grey text
    public static final Color BORDER = new Color(0xDDE2EC);      // thin outlines and dividers
    public static final Color LIGHT_TEXT = new Color(0xC9D4F2);  // small text on dark headers

    // ---- Status colours ----
    public static final Color SUCCESS = new Color(0x16A34A);      // money in, success
    public static final Color SUCCESS_SOFT = new Color(0xDCF5E6);
    public static final Color DANGER = new Color(0xE5484D);       // money out, errors
    public static final Color DANGER_SOFT = new Color(0xFDE6E7);

    // Creates a font. Font.SANS_SERIF works on every computer.
    public static Font font(int style, int size) {
        return new Font(Font.SANS_SERIF, style, size);
    }

    // Turns on smooth edges for shapes and text. Call it on a Graphics2D before drawing.
    public static void smooth(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    // Formats a number as money, e.g. 1234.5 -> "GHS 1,234.50"
    public static String money(double amount) {
        return String.format(Locale.US, "GHS %,.2f", amount);
    }

    // Blends colour a towards colour b. t = 0 gives a, t = 1 gives b.
    // Used to make a button a little darker when the mouse is over it.
    public static Color mix(Color a, Color b, double t) {
        int r = (int) (a.getRed() + (b.getRed() - a.getRed()) * t);
        int g = (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t);
        int bl = (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t);
        return new Color(r, g, bl, a.getAlpha());
    }

    // A plain text button with no border or background (like a web link).
    public static JButton link(String text, Color color) {
        JButton button = new JButton(text);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setMargin(new Insets(0, 0, 0, 0));
        button.setForeground(color);
        button.setFont(font(Font.BOLD, 13));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }
}
