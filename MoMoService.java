import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

/*
 * MoMoService.java
 * ----------------
 * This is the "brain" of the system. It holds ALL the accounts and
 * contains the rules: who can register, who can log in, how money moves.
 *
 * Notice it has NO System.out.println and NO Scanner.
 * It only does the work. Showing messages is the screen's job.
 *
 * NEW IN THIS VERSION: it works with an AccountStore.
 *   - When the program starts, it LOADS every saved account from the store.
 *   - After every change (register, deposit, send ...) it SAVES the accounts.
 * That is why accounts are still there the next time you run the program.
 */
public class MoMoService {

    // A HashMap stores pairs of (key -> value).
    // Here: phone number (String) -> that person's Account.
    // It lets us find any account instantly by phone number.
    private final HashMap<String, Account> accounts = new HashMap<>();

    // Where the data is saved (a database or a file). We only know it as an AccountStore.
    private final AccountStore store;

    // Convenience constructor used by the older MomoApp entry point.
    // The main GUI Designer application also opens the configured store via Storage.
    public MoMoService() {
        this(Storage.open());
    }

    // CONSTRUCTOR: receives the store and loads everything that was saved before.
    public MoMoService(AccountStore store) {
        this.store = store;
        for (Account account : store.loadAll()) {
            accounts.put(account.getPhone(), account);
        }
    }

    // True when there are no accounts at all (the very first run).
    public boolean isEmpty() {
        return accounts.isEmpty();
    }

    // Registers a normal CUSTOMER account.
    public void register(String name, String phone, String pin) {
        register(name, phone, pin, false);
    }

    // Creates a new account after checking that the details are valid.
    // When "agent" is true the account is an AgentAccount (it can do cash-ins),
    // otherwise it is a plain customer Account.
    public void register(String name, String phone, String pin, boolean agent) {
        // isBlank() is true if the text is empty or only spaces.
        if (name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }

        // matches("\\d{10}") means: exactly 10 digits and nothing else.
        if (!phone.matches("\\d{10}")) {
            throw new IllegalArgumentException("Phone number must be 10 digits");
        }

        // The PIN must be exactly 4 digits.
        if (!pin.matches("\\d{4}")) {
            throw new IllegalArgumentException("PIN must be 4 digits");
        }

        // Stop two people from registering the same number.
        if (accounts.containsKey(phone)) {
            throw new IllegalArgumentException("Number already registered");
        }

        // All checks passed, so create the account with GHS 0, keep it, and SAVE it.
        Account account = agent ? new AgentAccount(name, phone, pin, 0) : new Account(name, phone, pin, 0);
        addAndSave(account);
    }

    // Keeps a brand new account and saves it. If the save fails the account is forgotten again.
    private void addAndSave(Account account) {
        accounts.put(account.getPhone(), account);
        try {
            store.save(account);
        } catch (RuntimeException e) {
            accounts.remove(account.getPhone());
            throw e;
        }
    }

    // Checks phone + PIN and returns the user's Account if they are correct.
    public Account login(String phone, String pin) {
        // get() returns null if there is no account with that phone number.
        Account acc = accounts.get(phone);

        if (acc == null) {
            throw new IllegalArgumentException("Account not found");
        }
        if (acc.isLocked()) {
            throw new IllegalArgumentException("Account is locked");
        }

        // If the PIN is wrong, tell the user whether it just got locked.
        // The "? :" is a short if/else: condition ? valueIfTrue : valueIfFalse
        if (!verifyPin(acc, pin)) {
            throw new IllegalArgumentException(acc.isLocked()
                    ? "Account locked after 3 wrong attempts" : "Wrong PIN");
        }

        return acc;   // login worked, so give the account back
    }

    // Checks a PIN AND saves the result.
    // Each wrong PIN adds to the "failed attempts" counter, and 3 wrong PINs lock the
    // account. That must be saved too, otherwise closing and reopening the program
    // would give a locked person a fresh set of tries.
    // The screens must use THIS method, not account.checkPin() directly.
    public boolean verifyPin(Account acc, String pin) {
        int previousAttempts = acc.getFailedAttempts();
        boolean wasLocked = acc.isLocked();

        boolean correct = acc.checkPin(pin);
        try {
            store.save(acc);
            return correct;
        } catch (RuntimeException e) {
            // Keep in-memory login state consistent if the database write fails.
            acc.restoreLoginState(previousAttempts, wasLocked);
            throw e;
        }
    }

    // Returns the name of the person who owns a phone number.
    // Used to show WHO will receive the money before it is sent.
    public String findName(String phone) {
        Account acc = accounts.get(phone);
        if (acc == null) {
            throw new IllegalArgumentException("No MoMo account found for this number");
        }
        return acc.getName();
    }

    // Adds money to an account, records it in the history, and saves.
    public void deposit(Account acc, double amount) {
        acc.deposit(amount);   // Account checks the amount and updates the balance
        acc.addHistory("Deposited GHS " + amount);
        try {
            store.save(acc);
        } catch (RuntimeException e) {
            acc.withdraw(amount);
            acc.getHistory().remove(acc.getHistory().size() - 1);
            throw e;
        }
    }

    // Takes money out of an account, records it in the history, and saves.
    public void withdraw(Account acc, double amount) {
        acc.withdraw(amount);  // Account checks for enough money
        acc.addHistory("Withdrew GHS " + amount);
        try {
            store.save(acc);
        } catch (RuntimeException e) {
            acc.deposit(amount);
            acc.getHistory().remove(acc.getHistory().size() - 1);
            throw e;
        }
    }

    // Moves money from one account to another.
    public void send(Account from, String toPhone, double amount) {
        // Find the receiver by phone number.
        Account to = accounts.get(toPhone);

        if (to == null) {
            throw new IllegalArgumentException("Recipient not found");
        }
        // "==" on objects checks if they are the exact same object.
        if (to == from) {
            throw new IllegalArgumentException("You cannot send money to yourself");
        }

        // Order matters: withdraw FIRST. If the sender has too little money,
        // withdraw() throws an error and the receiver never gets anything.
        from.withdraw(amount);
        to.deposit(amount);

        // Record the transaction for BOTH people.
        from.addHistory("Sent GHS " + amount + " to " + to.getName());
        to.addHistory("Received GHS " + amount + " from " + from.getName());

        // Save BOTH accounts together (in one database transaction).
        try {
            store.save(from, to);
        } catch (RuntimeException e) {
            // Undo the in-memory changes if the database transaction did not commit.
            from.deposit(amount);
            to.withdraw(amount);
            from.getHistory().remove(from.getHistory().size() - 1);
            to.getHistory().remove(to.getHistory().size() - 1);
            throw e;
        }
    }

    // ==================================================================
    // AGENT: CASH-IN
    // ==================================================================

    // Like findName(), but the number must belong to a CUSTOMER (used on the cash-in screen).
    public String findCustomerName(String phone) {
        Account acc = accounts.get(phone);
        if (acc == null) {
            throw new IllegalArgumentException("No MoMo account found for this number");
        }
        if (!acc.getRole().equals("CUSTOMER")) {
            throw new IllegalArgumentException("This number is not a customer account");
        }
        return acc.getName();
    }

    // An agent takes cash from a customer and puts the same amount into the customer's wallet.
    //   - the agent's float (balance) goes DOWN by the amount
    //   - the customer's balance goes UP by the amount
    //   - the agent earns a small commission
    public void cashIn(Account agentAccount, String customerPhone, double amount) {
        if (!agentAccount.canCashIn()) {
            throw new IllegalArgumentException("Only agents can do a cash-in");
        }
        Account customer = accounts.get(customerPhone);
        if (customer == null) {
            throw new IllegalArgumentException("Customer not found");
        }
        if (customer == agentAccount) {
            throw new IllegalArgumentException("You cannot cash-in to your own account");
        }
        if (!customer.getRole().equals("CUSTOMER")) {
            throw new IllegalArgumentException("Cash-in is only for customer accounts");
        }

        AgentAccount agent = (AgentAccount) agentAccount;      // safe: canCashIn() is only true for agents
        double commission = AgentAccount.commissionFor(amount);

        agent.withdraw(amount);               // throws "Insufficient funds" if the float is too small
        customer.deposit(amount);
        agent.addHistory("Cash-in GHS " + amount + " for " + customer.getName());
        if (commission > 0) {
            agent.addCommission(commission);
            agent.addHistory("Commission GHS " + commission + " for " + customer.getName());
        }
        customer.addHistory("Deposited GHS " + amount + " via agent " + agent.getName());

        try {
            store.save(agent, customer);
        } catch (RuntimeException e) {
            // Undo everything in memory if the database did not accept the change.
            agent.deposit(amount);
            customer.withdraw(amount);
            if (commission > 0) {
                agent.removeCommission(commission);
                agent.getHistory().remove(agent.getHistory().size() - 1);
            }
            agent.getHistory().remove(agent.getHistory().size() - 1);
            customer.getHistory().remove(customer.getHistory().size() - 1);
            throw e;
        }
    }

    // ==================================================================
    // ADMIN
    // ==================================================================

    // True when at least one admin account exists.
    public boolean hasAdmin() {
        for (Account account : accounts.values()) {
            if (account.canAdminister()) {
                return true;
            }
        }
        return false;
    }

    // Creates an admin account. The screens never offer this to users: the app calls it
    // once at start-up to make the first admin.
    public void createAdmin(String name, String phone, String pin) {
        if (!phone.matches("\\d{10}")) {
            throw new IllegalArgumentException("Phone number must be 10 digits");
        }
        if (!pin.matches("\\d{4}")) {
            throw new IllegalArgumentException("PIN must be 4 digits");
        }
        if (accounts.containsKey(phone)) {
            throw new IllegalArgumentException("Number already registered");
        }
        addAndSave(new AdminAccount(name, phone, pin));
    }

    private void requireAdmin(Account admin) {
        if (!admin.canAdminister()) {
            throw new IllegalArgumentException("Only an admin can do this");
        }
    }

    // Every account, sorted by name (admin only).
    public List<Account> allAccounts(Account admin) {
        requireAdmin(admin);
        List<Account> list = new ArrayList<>(accounts.values());
        list.sort(Comparator.comparing(Account::getName, String.CASE_INSENSITIVE_ORDER));
        return list;
    }

    // Unlocks an account that was locked after too many wrong PINs (admin only).
    public void unlock(Account admin, String phone) {
        requireAdmin(admin);
        Account account = accounts.get(phone);
        if (account == null) {
            throw new IllegalArgumentException("Account not found");
        }
        if (!account.isLocked()) {
            throw new IllegalArgumentException("This account is not locked");
        }
        int previousAttempts = account.getFailedAttempts();
        account.unlock();
        try {
            store.save(account);
        } catch (RuntimeException e) {
            account.restoreLoginState(previousAttempts, true);
            throw e;
        }
    }

    // System-wide totals (admin only).
    public SystemSummary systemSummary(Account admin) {
        requireAdmin(admin);
        SystemSummary summary = new SystemSummary();
        for (Account account : accounts.values()) {
            summary.accounts++;
            if (account.canAdminister()) {
                summary.admins++;
            } else if (account.canCashIn()) {
                summary.agents++;
                summary.moneyHeld += account.getBalance();
            } else {
                summary.customers++;
                summary.moneyHeld += account.getBalance();
            }
            if (account.isLocked()) {
                summary.lockedAccounts++;
            }
            for (String line : account.getHistory()) {
                if (TransactionRecord.parse(line).countsAsTransaction()) {
                    summary.transactions++;
                }
            }
        }
        summary.moneyHeld = Math.round(summary.moneyHeld * 100.0) / 100.0;
        return summary;
    }
}
