import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;

/*
 * Icons.java
 * ----------
 * Draws simple icons using lines, so the project needs NO image files.
 *
 * Every icon is drawn inside an imaginary square. Positions are written as
 * fractions of the square's size: 0.0 = left/top edge, 1.0 = right/bottom edge.
 * That way the same icon can be drawn big or small.
 *
 * Usage:  Icons.draw(g2, "send", x, y, size, colour);
 * Types:  send, receive, deposit, withdraw, history, chart, cashin, back, check
 */
public class Icons {

    public static void draw(Graphics2D g, String type, int x, int y, int s, Color color) {
        Graphics2D g2 = (Graphics2D) g.create();     // work on a copy so we don't change the caller's settings
        Theme.smooth(g2);
        g2.setColor(color);
        // Rounded line ends make the icons look friendly.
        g2.setStroke(new BasicStroke(Math.max(2f, s * 0.09f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (type) {
            case "send":        // arrow pointing up and to the right
                line(g2, x, y, s, 0.25, 0.75, 0.75, 0.25);
                line(g2, x, y, s, 0.35, 0.25, 0.75, 0.25);
                line(g2, x, y, s, 0.75, 0.25, 0.75, 0.65);
                break;

            case "receive":     // arrow pointing down and to the left
                line(g2, x, y, s, 0.75, 0.25, 0.25, 0.75);
                line(g2, x, y, s, 0.25, 0.35, 0.25, 0.75);
                line(g2, x, y, s, 0.25, 0.75, 0.65, 0.75);
                break;

            case "deposit":     // arrow pointing down into a tray
                line(g2, x, y, s, 0.50, 0.15, 0.50, 0.65);
                line(g2, x, y, s, 0.30, 0.47, 0.50, 0.67);
                line(g2, x, y, s, 0.50, 0.67, 0.70, 0.47);
                line(g2, x, y, s, 0.20, 0.85, 0.80, 0.85);
                break;

            case "withdraw":    // arrow pointing up out of a tray
                line(g2, x, y, s, 0.50, 0.70, 0.50, 0.20);
                line(g2, x, y, s, 0.30, 0.38, 0.50, 0.18);
                line(g2, x, y, s, 0.50, 0.18, 0.70, 0.38);
                line(g2, x, y, s, 0.20, 0.88, 0.80, 0.88);
                break;

            case "history":     // a clock
                g2.draw(new Ellipse2D.Double(x + 0.12 * s, y + 0.12 * s, 0.76 * s, 0.76 * s));
                line(g2, x, y, s, 0.50, 0.50, 0.50, 0.30);
                line(g2, x, y, s, 0.50, 0.50, 0.65, 0.58);
                break;

            case "back":        // a "<" arrow
                line(g2, x, y, s, 0.62, 0.20, 0.32, 0.50);
                line(g2, x, y, s, 0.32, 0.50, 0.62, 0.80);
                break;

            case "chart":       // three bars on a baseline
                line(g2, x, y, s, 0.25, 0.80, 0.25, 0.52);
                line(g2, x, y, s, 0.50, 0.80, 0.50, 0.22);
                line(g2, x, y, s, 0.75, 0.80, 0.75, 0.38);
                line(g2, x, y, s, 0.15, 0.88, 0.85, 0.88);
                break;

            case "cashin":      // a coin with a plus sign
                g2.draw(new Ellipse2D.Double(x + 0.12 * s, y + 0.12 * s, 0.76 * s, 0.76 * s));
                line(g2, x, y, s, 0.50, 0.32, 0.50, 0.68);
                line(g2, x, y, s, 0.32, 0.50, 0.68, 0.50);
                break;

            case "check":       // a tick
                line(g2, x, y, s, 0.24, 0.52, 0.43, 0.70);
                line(g2, x, y, s, 0.43, 0.70, 0.77, 0.32);
                break;

            default:
                break;
        }
        g2.dispose();
    }

    // Draws one straight line, converting fractions (0 to 1) into real pixels.
    private static void line(Graphics2D g2, int x, int y, int s,
                             double x1, double y1, double x2, double y2) {
        g2.draw(new Line2D.Double(x + x1 * s, y + y1 * s, x + x2 * s, y + y2 * s));
    }
}
