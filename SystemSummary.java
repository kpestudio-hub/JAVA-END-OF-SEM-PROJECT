/*
 * SystemSummary.java
 * ------------------
 * System-wide totals for the admin screen. MoMoService.systemSummary() fills one in.
 */
public final class SystemSummary {

    public int accounts;
    public int customers;
    public int agents;
    public int admins;
    public int lockedAccounts;
    public int transactions;         // each real transaction counted once
    public double moneyHeld;         // total of all customer and agent balances
}
