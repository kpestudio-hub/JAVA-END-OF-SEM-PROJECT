/*
 * TransactionRecord.java
 * ----------------------
 * Account keeps its history as plain text lines, for example:
 *     "Sent GHS 120.0 to Kofi Boateng"
 * This class READS one such line and works out what kind of transaction it is,
 * the amount, who the other person was, and how to describe it on screen.
 *
 * Having ONE place that understands the text means the transaction list, the
 * account summary and the admin totals can never disagree with each other.
 *
 * The seven record formats:
 *   Deposited GHS 100.0                      (a customer adds money)
 *   Deposited GHS 100.0 via agent Esi        (an agent did a cash-in for them)
 *   Withdrew GHS 50.0
 *   Sent GHS 20.0 to Kofi
 *   Received GHS 20.0 from Ama
 *   Cash-in GHS 100.0 for Kofi               (an agent's side of a cash-in)
 *   Commission GHS 1.0 for Kofi              (what the agent earned for it)
 */
public final class TransactionRecord {

    // An enum is a fixed list of allowed values.
    public enum Kind { DEPOSIT, WITHDRAWAL, SENT, RECEIVED, CASH_IN, COMMISSION, UNKNOWN }

    private final Kind kind;
    private final double amount;
    private final String otherParty;     // the other person's name, or "" if there is none
    private final String rawText;

    private TransactionRecord(Kind kind, double amount, String otherParty, String rawText) {
        this.kind = kind;
        this.amount = amount;
        this.otherParty = otherParty;
        this.rawText = rawText;
    }

    // Reads one history line. Never throws: a line it does not understand becomes UNKNOWN.
    public static TransactionRecord parse(String record) {
        try {
            String[] words = record.split(" ");
            double amount = Double.parseDouble(words[2]);        // the number after "GHS"

            switch (words[0]) {
                case "Deposited":
                    return new TransactionRecord(Kind.DEPOSIT, amount, after(record, " via agent "), record);
                case "Withdrew":
                    return new TransactionRecord(Kind.WITHDRAWAL, amount, "", record);
                case "Sent":
                    return new TransactionRecord(Kind.SENT, amount, after(record, " to "), record);
                case "Received":
                    return new TransactionRecord(Kind.RECEIVED, amount, after(record, " from "), record);
                case "Cash-in":
                    return new TransactionRecord(Kind.CASH_IN, amount, after(record, " for "), record);
                case "Commission":
                    return new TransactionRecord(Kind.COMMISSION, amount, after(record, " for "), record);
                default:
                    return new TransactionRecord(Kind.UNKNOWN, 0, "", record);
            }
        } catch (RuntimeException e) {
            return new TransactionRecord(Kind.UNKNOWN, 0, "", record);
        }
    }

    // The text after a marker such as " to ", or "" when the marker is not there.
    private static String after(String text, String marker) {
        int at = text.indexOf(marker);
        return at < 0 ? "" : text.substring(at + marker.length());
    }

    public Kind getKind() { return kind; }
    public double getAmount() { return amount; }
    public String getOtherParty() { return otherParty; }

    // Money coming IN to this person (shown green).
    public boolean isIncoming() {
        return kind == Kind.DEPOSIT || kind == Kind.RECEIVED || kind == Kind.COMMISSION || kind == Kind.UNKNOWN;
    }

    // True for the line that records a transaction ONCE for the whole system.
    // (A transfer has a "Sent" line and a "Received" line, an agent cash-in has three lines.
    // Counting only these kinds counts each real transaction exactly once.)
    public boolean countsAsTransaction() {
        return kind == Kind.SENT || kind == Kind.WITHDRAWAL || kind == Kind.CASH_IN
                || (kind == Kind.DEPOSIT && otherParty.isEmpty());
    }

    // The bold first line in the list.
    public String getTitle() {
        switch (kind) {
            case DEPOSIT:    return "Deposit";
            case WITHDRAWAL: return "Withdrawal";
            case SENT:       return "Sent to " + otherParty;
            case RECEIVED:   return "Received from " + otherParty;
            case CASH_IN:    return "Cash-in for " + otherParty;
            case COMMISSION: return "Commission earned";
            default:         return rawText;
        }
    }

    // The small grey second line in the list.
    public String getSubtitle() {
        switch (kind) {
            case DEPOSIT:    return otherParty.isEmpty() ? "Cash in" : "Cash in via agent " + otherParty;
            case WITHDRAWAL: return "Cash out";
            case SENT:
            case RECEIVED:   return "Transfer";
            case CASH_IN:    return "Agent service";
            case COMMISSION: return "Cash-in for " + otherParty;
            default:         return "";
        }
    }
}
