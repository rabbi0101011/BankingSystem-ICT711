/**
 * LoanAccount.java
 * Extends Account — compounds loan interest monthly; penalty if overdue.
 * balance represents the outstanding loan amount (negative is ideal = paid off).
 * Demonstrates: Inheritance, Polymorphism (overrides runPeriodicEvaluation).
 *
 * ICT711 Programming and Algorithms - Assessment 4
 */
public class LoanAccount extends Account {

    private double loanInterestRate; // annual, e.g. 0.08 = 8%
    private boolean overdue;         // true = penalty applied each period

    public LoanAccount(String accountId, String ownerName, String email,
                       String phone, double balance,
                       double loanInterestRate, boolean overdue) {
        super(accountId, ownerName, email, phone, balance);
        this.loanInterestRate = loanInterestRate;
        this.overdue          = overdue;
    }

    // ── Getters / Setters ──────────────────────────────────────────────────
    public double  getLoanInterestRate() { return loanInterestRate; }
    public boolean isOverdue()           { return overdue; }
    public void setOverdue(boolean overdue) { this.overdue = overdue; }
    public void setLoanInterestRate(double rate) {
        if (rate < 0) throw new IllegalArgumentException("Loan interest rate cannot be negative.");
        this.loanInterestRate = rate;
    }

    // ── Polymorphic overrides ──────────────────────────────────────────────
    @Override
    public String getAccountType() { return "LOAN"; }

    /**
     * Periodic evaluation: compounds monthly interest on outstanding loan.
     * If overdue, an additional $50 penalty is added (NEGATIVE event).
     */
    @Override
    public void runPeriodicEvaluation() {
        double interest = getBalance() * (loanInterestRate / 12.0);
        setBalance(getBalance() + interest);
        System.out.printf("  [LOAN INTEREST]  %s accrued $%.2f interest. Outstanding: $%.2f%n",
            getOwnerName(), interest, getBalance());

        if (overdue) {
            setBalance(getBalance() + 50.0);
            System.out.printf("  [OVERDUE PENALTY] %s charged $50.00 late fee. Outstanding: $%.2f%n",
                getOwnerName(), getBalance());
        }
    }

    @Override
    public String getExtraInfo() {
        return String.format("Loan Rate: %.2f%% | Overdue: %s",
            loanInterestRate * 100, overdue ? "YES" : "No");
    }

    @Override
    protected String getCsvExtraFields() {
        return loanInterestRate + "," + overdue;
    }
}
