import java.util.ArrayList;

/*
 * AgentAccount.java
 * -----------------
 * An AGENT is a shop owner who handles cash for customers (like a real MoMo agent).
 *
 * INHERITANCE: "extends Account" means an AgentAccount IS an Account. It gets every
 * field and method of Account for free (balance, PIN check, deposit, withdraw, history)
 * and then adds or changes only what is different about agents:
 *     - it keeps track of the COMMISSION the agent has earned
 *     - it can do a CASH-IN for a customer (canCashIn() answers true)
 *
 * The agent's balance works as their "float": the electronic money they hand out
 * when a customer gives them cash. Every cash-in earns a small commission.
 */
public class AgentAccount extends Account {

    // The share of each cash-in that the agent earns: 0.01 = 1%.
    public static final double COMMISSION_RATE = 0.01;

    private double commission;      // total commission earned so far (GHS)

    // CONSTRUCTOR for a NEW agent. super(...) runs the Account constructor first.
    public AgentAccount(String name, String phone, String pin, double balance) {
        super(name, phone, pin, balance);
    }

    // CONSTRUCTOR to RESTORE a saved agent (read back from the database).
    public AgentAccount(String name, String phone, String pinHash, double balance,
                        int failedAttempts, boolean locked, ArrayList<String> history,
                        double commission) {
        super(name, phone, pinHash, balance, failedAttempts, locked, history);
        this.commission = commission;
    }

    // @Override means: "Account already has this method, and here I replace it".
    @Override
    public String getRole() {
        return "AGENT";
    }

    @Override
    public boolean canCashIn() {
        return true;
    }

    @Override
    public double getCommission() {
        return commission;
    }

    // Only MoMoService changes the commission (package-private, no "public").
    void addCommission(double amount) {
        commission = Math.round((commission + amount) * 100.0) / 100.0;
    }

    void removeCommission(double amount) {
        commission = Math.round((commission - amount) * 100.0) / 100.0;
    }

    // How much commission an agent earns for a cash-in of this size (rounded to pesewas).
    public static double commissionFor(double amount) {
        return Math.round(amount * COMMISSION_RATE * 100.0) / 100.0;
    }
}
