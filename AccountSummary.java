import java.util.ArrayList;

/*
 * AccountSummary.java
 * -------------------
 * The totals shown on the "Account summary" screen. AccountSummary.of(account)
 * reads every line of the account's history (using TransactionRecord) and adds
 * the amounts up by type.
 *
 *   money in  = deposits + money received + commission earned
 *   money out = withdrawals + money sent + cash-ins given to customers
 */
public final class AccountSummary {

    public double deposits;
    public double received;
    public double commission;
    public double withdrawals;
    public double sent;
    public double cashIns;
    public int transactionCount;

    private AccountSummary() {
    }

    public static AccountSummary of(Account account) {
        AccountSummary summary = new AccountSummary();
        ArrayList<String> history = account.getHistory();

        for (String line : history) {
            TransactionRecord record = TransactionRecord.parse(line);
            double amount = record.getAmount();

            switch (record.getKind()) {
                case DEPOSIT:    summary.deposits += amount; break;
                case RECEIVED:   summary.received += amount; break;
                case COMMISSION: summary.commission += amount; break;
                case WITHDRAWAL: summary.withdrawals += amount; break;
                case SENT:       summary.sent += amount; break;
                case CASH_IN:    summary.cashIns += amount; break;
                default:         break;      // lines we do not understand add nothing
            }
            // Every money movement this person took part in counts once. A commission line is
            // only the agent's reward for a cash-in that is already counted, so it is skipped.
            if (record.getKind() != TransactionRecord.Kind.UNKNOWN
                    && record.getKind() != TransactionRecord.Kind.COMMISSION) {
                summary.transactionCount++;
            }
        }
        return summary;
    }

    public double moneyIn() {
        return deposits + received + commission;
    }

    public double moneyOut() {
        return withdrawals + sent + cashIns;
    }
}
