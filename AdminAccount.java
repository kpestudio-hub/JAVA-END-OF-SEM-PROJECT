import java.util.ArrayList;

/*
 * AdminAccount.java
 * -----------------
 * The ADMIN runs the system. An admin does not use money: instead they can see every
 * account, unlock accounts that were locked after too many wrong PINs, and read
 * system totals.
 *
 * Like AgentAccount, this class EXTENDS Account (inheritance), so it keeps the PIN
 * check, the lock rules and everything else, and only overrides the role questions.
 */
public class AdminAccount extends Account {

    // CONSTRUCTOR for a NEW admin (an admin has no money, so the balance is 0).
    public AdminAccount(String name, String phone, String pin) {
        super(name, phone, pin, 0);
    }

    // CONSTRUCTOR to RESTORE a saved admin.
    public AdminAccount(String name, String phone, String pinHash, double balance,
                        int failedAttempts, boolean locked, ArrayList<String> history) {
        super(name, phone, pinHash, balance, failedAttempts, locked, history);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }

    @Override
    public boolean canAdminister() {
        return true;
    }
}
