/**
 * CheckingAccount.java
 * Extends Account — deducts monthly fee; overdraft penalty if balance goes negative.
 * Demonstrates: Inheritance, Polymorphism (overrides runPeriodicEvaluation).
 *
 * ICT711 Programming and Algorithms - Assessment 4
 */
public class CheckingAccount extends Account {

    private double monthlyFee;       // e.g. 10.00
    private double overdraftPenalty; // e.g. 35.00

    public CheckingAccount(String accountId, String ownerName, String email,
                           String phone, double balance,
                           double monthlyFee, double overdraftPenalty) {
        super(accountId, ownerName, email, phone, balance);
        this.monthlyFee       = monthlyFee;
        this.overdraftPenalty = overdraftPenalty;
    }

    // ── Getters / Setters ──────────────────────────────────────────────────
    public double getMonthlyFee()       { return monthlyFee; }
    public double getOverdraftPenalty() { return overdraftPenalty; }
    public void setMonthlyFee(double fee) {
        if (fee < 0) throw new IllegalArgumentException("Monthly fee cannot be negative.");
        this.monthlyFee = fee;
    }

    // ── Polymorphic overrides ──────────────────────────────────────────────
    @Override
    public String getAccountType() { return "CHECKING"; }

    /**
     * Periodic evaluation: deducts monthly fee.
     * If balance drops below 0, a further overdraft penalty is applied (NEGATIVE event).
     */
    @Override
    public void runPeriodicEvaluation() {
        setBalance(getBalance() - monthlyFee);
        System.out.printf("  [CHECKING FEE]   %s charged $%.2f monthly fee. Balance: $%.2f%n",
            getOwnerName(), monthlyFee, getBalance());

        if (getBalance() < 0) {
            setBalance(getBalance() - overdraftPenalty);
            System.out.printf("  [OVERDRAFT PENALTY] %s incurred $%.2f penalty! Balance: $%.2f%n",
                getOwnerName(), overdraftPenalty, getBalance());
        }
    }

    @Override
    public String getExtraInfo() {
        return String.format("Monthly Fee: $%.2f | Overdraft Penalty: $%.2f",
            monthlyFee, overdraftPenalty);
    }

    @Override
    protected String getCsvExtraFields() {
        return monthlyFee + "," + overdraftPenalty;
    }
}
