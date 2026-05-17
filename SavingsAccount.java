/**
 * SavingsAccount.java
 * Extends Account — applies monthly interest as periodic evaluation (reward).
 * Demonstrates: Inheritance, Polymorphism (overrides runPeriodicEvaluation).
 *
 * ICT711 Programming and Algorithms - Assessment 4
 */
public class SavingsAccount extends Account {

    private double interestRate; // annual interest rate, e.g. 0.05 = 5%

    public SavingsAccount(String accountId, String ownerName, String email,
                          String phone, double balance, double interestRate) {
        super(accountId, ownerName, email, phone, balance);
        this.interestRate = interestRate;
    }

    // ── Getters / Setters ──────────────────────────────────────────────────
    public double getInterestRate() { return interestRate; }
    public void setInterestRate(double rate) {
        if (rate < 0) throw new IllegalArgumentException("Interest rate cannot be negative.");
        this.interestRate = rate;
    }

    // ── Polymorphic overrides ──────────────────────────────────────────────
    @Override
    public String getAccountType() { return "SAVINGS"; }

    /**
     * Periodic evaluation: applies monthly interest = balance * (annualRate / 12).
     * This is a REWARD event — balance grows each month.
     */
    @Override
    public void runPeriodicEvaluation() {
        double monthlyInterest = getBalance() * (interestRate / 12.0);
        deposit(monthlyInterest);
        System.out.printf("  [SAVINGS REWARD] %s earned $%.2f interest (%.1f%% p.a.). New balance: $%.2f%n",
            getOwnerName(), monthlyInterest, interestRate * 100, getBalance());
    }

    @Override
    public String getExtraInfo() {
        return String.format("Interest Rate: %.2f%%", interestRate * 100);
    }

    @Override
    protected String getCsvExtraFields() {
        return String.valueOf(interestRate);
    }
}
