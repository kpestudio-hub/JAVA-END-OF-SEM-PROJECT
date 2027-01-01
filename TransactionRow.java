import javax.swing.*;
import java.awt.*;

/*
 * TransactionRow.java
 * -------------------
 * Draws ONE line of the transaction list:
 *
 *    (icon)  Sent to Kofi Boateng                 -GHS 120.00
 *            Transfer
 *
 * Money coming IN is green with a "receive" arrow. Money going OUT is red.
 *
 * Our Account class stores history as plain text, like:
 *     "Sent GHS 120.0 to Kofi Boateng"
 * TransactionRecord reads that text and works out the title, type and amount.
 */
public class TransactionRow extends JPanel {

    private String title;
    private String subtitle = "";
    private String amountText = "";
    private boolean incoming = true;
    private final boolean showDivider;      // thin line under the row (not for the last row)

    public TransactionRow(String history, boolean showDivider) {
        this.showDivider = showDivider;
        setOpaque(false);
        setPreferredSize(new Dimension(100, 66));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));

        // TransactionRecord understands the saved text (see TransactionRecord.java).
        TransactionRecord record = TransactionRecord.parse(history);
        title = record.getTitle();
        subtitle = record.getSubtitle();
        incoming = record.isIncoming();
        if (record.getKind() != TransactionRecord.Kind.UNKNOWN) {
            amountText = (incoming ? "+" : "-") + Theme.money(record.getAmount());
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.smooth(g2);
        int w = getWidth();
        int h = getHeight();

        // The round icon on the left (green for money in, red for money out).
        int circle = 40;
        int circleX = 18;
        int circleY = (h - circle) / 2;
        g2.setColor(incoming ? Theme.SUCCESS_SOFT : Theme.DANGER_SOFT);
        g2.fillOval(circleX, circleY, circle, circle);
        Icons.draw(g2, incoming ? "receive" : "send", circleX + 10, circleY + 10, 20,
                incoming ? Theme.SUCCESS : Theme.DANGER);

        // Title (top) and subtitle (bottom).
        int textX = circleX + circle + 14;
        g2.setFont(Theme.font(Font.BOLD, 14));
        g2.setColor(Theme.TEXT);
        // Leave just enough room on the right for the amount, and give the rest to the title.
        int amountWidth = g2.getFontMetrics(Theme.font(Font.BOLD, 14)).stringWidth(amountText);
        g2.drawString(shorten(title, g2.getFontMetrics(), w - textX - amountWidth - 28), textX, h / 2 - 3);
        g2.setFont(Theme.font(Font.PLAIN, 12));
        g2.setColor(Theme.MUTED);
        g2.drawString(subtitle, textX, h / 2 + 15);

        // The amount on the right, in green or red.
        g2.setFont(Theme.font(Font.BOLD, 14));
        g2.setColor(incoming ? Theme.SUCCESS : Theme.DANGER);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(amountText, w - 18 - fm.stringWidth(amountText), h / 2 + 5);

        // Thin divider line at the bottom.
        if (showDivider) {
            g2.setColor(Theme.BORDER);
            g2.drawLine(18, h - 1, w - 18, h - 1);
        }
        g2.dispose();
    }

    // If the title is too long for the space, cut it and add "..." at the end.
    private String shorten(String text, FontMetrics fm, int maxWidth) {
        if (fm.stringWidth(text) <= maxWidth) return text;
        while (text.length() > 1 && fm.stringWidth(text + "...") > maxWidth) {
            text = text.substring(0, text.length() - 1);
        }
        return text + "...";
    }
}
