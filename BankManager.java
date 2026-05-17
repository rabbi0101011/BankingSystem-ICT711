import java.util.*;

/**
 * BankManager.java
 * Central data manager — holds all accounts in an ArrayList,
 * uses a Queue for audit logs, and implements sorting/searching algorithms.
 *
 * Demonstrates:
 *   - Java Collections: ArrayList<Account>, LinkedList<String> as Queue
 *   - Sorting: Bubble Sort (O(n²)) and Merge Sort (O(n log n))
 *   - Searching: Linear Search (O(n)) and Binary Search (O(log n))
 *
 * ICT711 Programming and Algorithms - Assessment 4
 */
public class BankManager {

    // ── Collections ────────────────────────────────────────────────────────
    private ArrayList<Account> accounts;           // main data store
    private Queue<String>      auditLog;           // FIFO log of operations

    public BankManager() {
        accounts = new ArrayList<>();
        auditLog = new LinkedList<>();
    }

    // ══════════════════════════════════════════════════════════════════════
    //  CRUD OPERATIONS
    // ══════════════════════════════════════════════════════════════════════

    /** Add a new account; rejects duplicate IDs */
    public boolean addAccount(Account a) {
        for (Account existing : accounts) {
            if (existing.getAccountId().equalsIgnoreCase(a.getAccountId())) {
                return false; // duplicate
            }
        }
        accounts.add(a);
        log("ADD: " + a.getAccountType() + " account created for " + a.getOwnerName()
            + " (ID: " + a.getAccountId() + ")");
        return true;
    }

    /**
     * Delete by ID — exact match.
     * Fix from A3: also supports delete by NAME or EMAIL (partial, case-insensitive).
     */
    public List<Account> deleteById(String id) {
        List<Account> removed = new ArrayList<>();
        Iterator<Account> it = accounts.iterator();
        while (it.hasNext()) {
            Account a = it.next();
            if (a.getAccountId().equalsIgnoreCase(id.trim())) {
                removed.add(a);
                it.remove();
                log("DELETE: Removed account ID=" + a.getAccountId()
                    + " owner=" + a.getOwnerName());
            }
        }
        return removed;
    }

    /** Delete by owner name (partial, case-insensitive) */
    public List<Account> deleteByName(String name) {
        List<Account> removed = new ArrayList<>();
        Iterator<Account> it = accounts.iterator();
        while (it.hasNext()) {
            Account a = it.next();
            if (a.getOwnerName().toLowerCase().contains(name.toLowerCase().trim())) {
                removed.add(a);
                it.remove();
                log("DELETE: Removed account ID=" + a.getAccountId()
                    + " owner=" + a.getOwnerName());
            }
        }
        return removed;
    }

    /** Delete by email (exact, case-insensitive) */
    public List<Account> deleteByEmail(String email) {
        List<Account> removed = new ArrayList<>();
        Iterator<Account> it = accounts.iterator();
        while (it.hasNext()) {
            Account a = it.next();
            if (a.getEmail().equalsIgnoreCase(email.trim())) {
                removed.add(a);
                it.remove();
                log("DELETE: Removed account ID=" + a.getAccountId()
                    + " owner=" + a.getOwnerName());
            }
        }
        return removed;
    }

    /** Delete by account type (SAVINGS / CHECKING / LOAN) */
    public List<Account> deleteByType(String type) {
        List<Account> removed = new ArrayList<>();
        Iterator<Account> it = accounts.iterator();
        while (it.hasNext()) {
            Account a = it.next();
            if (a.getAccountType().equalsIgnoreCase(type.trim())) {
                removed.add(a);
                it.remove();
                log("DELETE: Removed " + type + " account for " + a.getOwnerName());
            }
        }
        return removed;
    }

    /** Find account by exact ID */
    public Account findById(String id) {
        for (Account a : accounts) {
            if (a.getAccountId().equalsIgnoreCase(id.trim())) return a;
        }
        return null;
    }

    // ══════════════════════════════════════════════════════════════════════
    //  QUERY / SEARCH
    // ══════════════════════════════════════════════════════════════════════

    /** Linear Search by name (partial, case-insensitive) — O(n) */
    public List<Account> linearSearchByName(String name) {
        List<Account> results = new ArrayList<>();
        for (Account a : accounts) {
            if (a.getOwnerName().toLowerCase().contains(name.toLowerCase().trim())) {
                results.add(a);
            }
        }
        log("SEARCH (Linear): name contains '" + name + "' → " + results.size() + " result(s)");
        return results;
    }

    /** Linear Search by account type — O(n) */
    public List<Account> linearSearchByType(String type) {
        List<Account> results = new ArrayList<>();
        for (Account a : accounts) {
            if (a.getAccountType().equalsIgnoreCase(type.trim())) results.add(a);
        }
        log("SEARCH (Linear): type='" + type + "' → " + results.size() + " result(s)");
        return results;
    }

    /** Linear Search by email — O(n) */
    public List<Account> linearSearchByEmail(String email) {
        List<Account> results = new ArrayList<>();
        for (Account a : accounts) {
            if (a.getEmail().equalsIgnoreCase(email.trim())) results.add(a);
        }
        log("SEARCH (Linear): email='" + email + "' → " + results.size() + " result(s)");
        return results;
    }

    /**
     * Binary Search by account ID — O(log n).
     * PRECONDITION: list must be sorted by ID (call sortById first).
     * Returns the account or null if not found.
     */
    public Account binarySearchById(String id) {
        // Sort first to guarantee precondition
        List<Account> sorted = new ArrayList<>(accounts);
        mergeSortById(sorted);

        int lo = 0, hi = sorted.size() - 1;
        while (lo <= hi) {
            int mid = (lo + hi) / 2;
            int cmp = sorted.get(mid).getAccountId()
                            .compareToIgnoreCase(id.trim());
            if      (cmp == 0) { log("SEARCH (Binary): ID='" + id + "' found."); return sorted.get(mid); }
            else if (cmp <  0) lo = mid + 1;
            else               hi = mid - 1;
        }
        log("SEARCH (Binary): ID='" + id + "' not found.");
        return null;
    }

    // ══════════════════════════════════════════════════════════════════════
    //  SORTING ALGORITHMS
    // ══════════════════════════════════════════════════════════════════════

    /**
     * Bubble Sort by owner name — O(n²) time, O(1) space.
     * Simple but slow for large datasets. Suitable for small lists or
     * near-sorted data (best case O(n) with early exit).
     */
    public void bubbleSortByName() {
        int n = accounts.size();
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - i - 1; j++) {
                if (accounts.get(j).getOwnerName()
                        .compareToIgnoreCase(accounts.get(j + 1).getOwnerName()) > 0) {
                    Account temp = accounts.get(j);
                    accounts.set(j, accounts.get(j + 1));
                    accounts.set(j + 1, temp);
                    swapped = true;
                }
            }
            if (!swapped) break; // early exit if already sorted
        }
        log("SORT (Bubble): Accounts sorted by name A→Z");
    }

    /**
     * Bubble Sort by balance (ascending) — O(n²).
     */
    public void bubbleSortByBalance() {
        int n = accounts.size();
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - i - 1; j++) {
                if (accounts.get(j).getBalance() > accounts.get(j + 1).getBalance()) {
                    Account temp = accounts.get(j);
                    accounts.set(j, accounts.get(j + 1));
                    accounts.set(j + 1, temp);
                    swapped = true;
                }
            }
            if (!swapped) break;
        }
        log("SORT (Bubble): Accounts sorted by balance low→high");
    }

    /**
     * Merge Sort by account ID — O(n log n) time, O(n) space.
     * More efficient than Bubble Sort for large datasets.
     * Operates on accounts ArrayList in-place (via temporary list).
     */
    public void mergeSortById() {
        mergeSortById(accounts);
        log("SORT (Merge): Accounts sorted by ID A→Z");
    }

    // Recursive merge sort helper — works on any List<Account>
    public void mergeSortById(List<Account> list) {
        if (list.size() <= 1) return;
        int mid = list.size() / 2;
        List<Account> left  = new ArrayList<>(list.subList(0, mid));
        List<Account> right = new ArrayList<>(list.subList(mid, list.size()));
        mergeSortById(left);
        mergeSortById(right);
        mergeById(list, left, right);
    }

    private void mergeById(List<Account> list,
                           List<Account> left, List<Account> right) {
        int i = 0, j = 0, k = 0;
        while (i < left.size() && j < right.size()) {
            if (left.get(i).getAccountId()
                    .compareToIgnoreCase(right.get(j).getAccountId()) <= 0) {
                list.set(k++, left.get(i++));
            } else {
                list.set(k++, right.get(j++));
            }
        }
        while (i < left.size())  list.set(k++, left.get(i++));
        while (j < right.size()) list.set(k++, right.get(j++));
    }

    /**
     * Merge Sort by balance (ascending) — O(n log n).
     */
    public void mergeSortByBalance() {
        mergeSortByBalanceHelper(accounts);
        log("SORT (Merge): Accounts sorted by balance low→high");
    }

    private void mergeSortByBalanceHelper(List<Account> list) {
        if (list.size() <= 1) return;
        int mid = list.size() / 2;
        List<Account> left  = new ArrayList<>(list.subList(0, mid));
        List<Account> right = new ArrayList<>(list.subList(mid, list.size()));
        mergeSortByBalanceHelper(left);
        mergeSortByBalanceHelper(right);
        mergeByBalance(list, left, right);
    }

    private void mergeByBalance(List<Account> list,
                                List<Account> left, List<Account> right) {
        int i = 0, j = 0, k = 0;
        while (i < left.size() && j < right.size()) {
            if (left.get(i).getBalance() <= right.get(j).getBalance()) {
                list.set(k++, left.get(i++));
            } else {
                list.set(k++, right.get(j++));
            }
        }
        while (i < left.size())  list.set(k++, left.get(i++));
        while (j < right.size()) list.set(k++, right.get(j++));
    }

    // ══════════════════════════════════════════════════════════════════════
    //  PERIODIC EVALUATION
    // ══════════════════════════════════════════════════════════════════════

    /** Runs periodic evaluation on ALL accounts (polymorphic dispatch) */
    public void runAllEvaluations() {
        System.out.println("\n  ── Periodic Evaluation ──────────────────────────");
        for (Account a : accounts) {
            a.runPeriodicEvaluation();
        }
        System.out.println("  ─────────────────────────────────────────────────");
        log("EVALUATE: Periodic evaluation run on all " + accounts.size() + " accounts");
    }

    // ══════════════════════════════════════════════════════════════════════
    //  AUDIT LOG (Queue)
    // ══════════════════════════════════════════════════════════════════════

    private void log(String entry) {
        auditLog.offer(entry);
    }

    public void printAuditLog() {
        System.out.println("\n  ── Audit Log (" + auditLog.size() + " entries) ─────────────────");
        for (String entry : auditLog) {
            System.out.println("  " + entry);
        }
        System.out.println("  ──────────────────────────────────────────────────");
    }

    // ══════════════════════════════════════════════════════════════════════
    //  ACCESSORS
    // ══════════════════════════════════════════════════════════════════════

    public ArrayList<Account> getAccounts() { return accounts; }

    public void setAccounts(ArrayList<Account> accounts) {
        this.accounts = accounts;
    }

    public int size() { return accounts.size(); }
}
