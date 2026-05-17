/**
 * Account.java
 * Abstract base class for all bank account types.
 * Demonstrates: Abstraction, Encapsulation, Inheritance foundation.
 *
 * ICT711 Programming and Algorithms - Assessment 4
 */
public abstract class Account {

    // ── Encapsulation: all fields are private ──────────────────────────────
    private String accountId;
    private String ownerName;
    private String email;
    private String phone;
    private double balance;

    // ── Constructor ────────────────────────────────────────────────────────
    public Account(String accountId, String ownerName, String email,
                   String phone, double balance) {
        this.accountId = accountId;
        this.ownerName = ownerName;
        this.email     = email;
        this.phone     = phone;
        this.balance   = balance;
    }

    // ── Getters (controlled read access) ──────────────────────────────────
    public String getAccountId()  { return accountId; }
    public String getOwnerName()  { return ownerName; }
    public String getEmail()      { return email; }
    public String getPhone()      { return phone; }
    public double getBalance()    { return balance; }

    // ── Setters (controlled write access with validation) ──────────────────
    public void setOwnerName(String ownerName) {
        if (ownerName == null || ownerName.trim().isEmpty())
            throw new IllegalArgumentException("Owner name cannot be empty.");
        this.ownerName = ownerName.trim();
    }

    public void setEmail(String email) {
        if (!Validator.isValidEmail(email))
            throw new IllegalArgumentException("Invalid email format: " + email);
        this.email = email.trim();
    }

    public void setPhone(String phone) {
        if (!Validator.isValidPhone(phone))
            throw new IllegalArgumentException("Invalid phone number: " + phone);
        this.phone = phone.trim();
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    // ── Deposit ───────────────────────────────────────────────────────────
    public void deposit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Deposit amount must be positive.");
        this.balance += amount;
    }

    // ── Abstract methods (Polymorphism) ────────────────────────────────────
    /** Returns the account type label (e.g. "SAVINGS", "CHECKING", "LOAN") */
    public abstract String getAccountType();

    /**
     * Runs a periodic evaluation:
     *  - SavingsAccount  → apply monthly interest (reward)
     *  - CheckingAccount → deduct monthly fee; overdraft penalty if negative
     *  - LoanAccount     → compound interest; overdue penalty
     */
    public abstract void runPeriodicEvaluation();

    /** Returns a formatted summary of any extra fields specific to subclass */
    public abstract String getExtraInfo();

    // ── Common display ─────────────────────────────────────────────────────
    @Override
    public String toString() {
        return String.format(
            "[%s] ID: %-8s | %-22s | Email: %-28s | Phone: %-14s | Balance: $%,.2f | %s",
            getAccountType(), accountId, ownerName, email, phone, balance, getExtraInfo()
        );
    }

    /** Returns a CSV line for file persistence */
    public String toCsvLine() {
        return String.join(",",
            getAccountType(), accountId, ownerName, email, phone,
            String.valueOf(balance), getCsvExtraFields()
        );
    }

    /** Subclasses provide their extra CSV fields */
    protected abstract String getCsvExtraFields();
}
