import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

/*
 * Account.java
 * ------------
 * This class is a blueprint for ONE person's MoMo wallet.
 * Every registered user gets their own Account object.
 * It stores the user's details and knows how to deposit,
 * withdraw and check a PIN.
 *
 * NEW IN THIS VERSION: the PIN is no longer stored as plain text.
 * We store a "hash" of it (a scrambled version that cannot be turned back
 * into the PIN). To check a PIN we scramble what the user typed in the
 * same way and compare the two scrambled values. This way, if someone opens
 * the saved file or database, they do not see everybody's PIN.
 * (A 4-digit PIN is still easy to guess by brute force, so real systems
 * use stronger protection. For a class project this is a good first step.)
 */
public class Account {

    // These are "fields" (the data each account holds).
    // They are PRIVATE, so other classes can only use the public methods below.
    // This is called ENCAPSULATION.
    private String name;
    private String phone;
    private String pinHash;
    private double balance;
    private int failedAttempts;
    private boolean locked;

    // An ArrayList is a list that grows as you add items.
    // Here it stores a text record of every transaction.
    private ArrayList<String> history;

    // CONSTRUCTOR 1: used when a person REGISTERS (a brand new account).
    // We scramble the PIN, then hand over to constructor 2 using "this(...)".
    public Account(String name, String phone, String pin, double balance)
    {
        this(name, phone, hashPin(phone, pin), balance, 0,
                false, new ArrayList<>());
    }

    // CONSTRUCTOR 2: used to RESTORE an account that was saved earlier
    // (read back from the database or file). Everything is given ready-made.
    public Account(String name, String phone, String pinHash, double balance,
                   int failedAttempts, boolean locked, ArrayList<String> history)
    {
        this.name = name;
        this.phone = phone;
        this.pinHash = pinHash;
        this.balance = balance;
        this.failedAttempts = failedAttempts;
        this.locked = locked;
        this.history = history;
    }

    // GETTERS: public methods that let other classes READ a private field.
    // There is no getPin(), so the real PIN can never be read.
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public double getBalance() { return balance; }
    public boolean isLocked() { return locked; }
    public ArrayList<String> getHistory() { return history; }

    // These two exist only so the storage classes can save the account.
    public String getPinHash() { return pinHash; }
    public int getFailedAttempts() { return failedAttempts; }

    // ------------------------------------------------------------------
    // ROLES (inheritance in action)
    // A plain Account is a CUSTOMER wallet. AgentAccount and AdminAccount EXTEND this
    // class and OVERRIDE the four methods below, so every account can be asked the same
    // questions ("can you do a cash-in?") and each kind answers in its own way.
    // That is called POLYMORPHISM.
    // ------------------------------------------------------------------
    public String getRole() { return "CUSTOMER"; }
    public boolean canCashIn() { return false; }
    public boolean canAdminister() { return false; }
    public double getCommission() { return 0; }

    // Builds the right kind of account from saved data (used when loading from the database).
    public static Account restore(String role, String name, String phone, String pinHash,
                                  double balance, int failedAttempts, boolean locked,
                                  ArrayList<String> history, double commission) {
        if ("AGENT".equals(role)) {
            return new AgentAccount(name, phone, pinHash, balance, failedAttempts, locked, history, commission);
        }
        if ("ADMIN".equals(role)) {
            return new AdminAccount(name, phone, pinHash, balance, failedAttempts, locked, history);
        }
        return new Account(name, phone, pinHash, balance, failedAttempts, locked, history);
    }

    // Clears the lock and the wrong-PIN counter. Only MoMoService calls this, after an admin asks.
    void unlock() {
        this.failedAttempts = 0;
        this.locked = false;
    }

    // Used by MoMoService to restore login state if the database write fails.
    void restoreLoginState(int previousAttempts, boolean wasLocked) {
        this.failedAttempts = previousAttempts;
        this.locked = wasLocked;
    }

    // Scrambles a PIN with SHA-256 (a standard one-way scrambling method).
    // We mix the phone number in too, so two people with the same PIN
    // (for example 1234) still get different scrambled values.
    public static String hashPin(String phone, String pin) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest((phone + ":" + pin).getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : bytes) {
                hex.append(String.format("%02x", b));    // turn each byte into two letters/digits
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }

    // Checks whether the PIN typed by the user is correct.
    // Returns true if correct, false if wrong.
    public boolean checkPin(String input) {
        // If the account is already locked, nobody gets in, even with the right PIN.
        if (locked) return false;

        // Scramble what the user typed and compare it with the stored scrambled PIN.
        // .equals() is how we compare Strings in Java (never use == for Strings).
        if (pinHash.equals(hashPin(phone, input))) {
            failedAttempts = 0;    // correct PIN, so reset the wrong-attempt counter
            return true;
        }

        // If we reach here the PIN was wrong.
        failedAttempts++;          // add 1 to the counter
        if (failedAttempts >= 3) {
            locked = true;         // 3 wrong tries in a row locks the account
        }
        return false;
    }

    // Adds money to the balance.
    public void deposit(double amount) {
        // "throw" stops the method and reports an error.
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        balance = Math.round((balance + amount) * 100.0) / 100.0;   // keep exactly 2 decimals (pesewas)
    }

    // Takes money out of the balance.
    public void withdraw(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        // Stop the user from spending more than they have.
        if (amount > balance) {
            throw new IllegalArgumentException("Insufficient funds");
        }
        balance = Math.round((balance - amount) * 100.0) / 100.0;   // keep exactly 2 decimals (pesewas)
    }

    // Saves a line of text (like "Sent GHS 50 to Ama") into the history list.
    public void addHistory(String record) {
        history.add(record);
    }
}
