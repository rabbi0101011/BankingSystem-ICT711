import javax.swing.*;
import java.util.*;

/**
 * Main.java
 * Entry point — prompts the user to choose between GUI mode and CLI (TBI) mode.
 * Loads accounts from CSV before launching either interface.
 *
 * ICT711 Programming and Algorithms - Assessment 4
 */
public class Main {

    private static final String DATA_FILE = "accounts.csv";

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║       Banking Management System  —  ICT711 A4        ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");

        // Load data
        FileHandler  fileHandler = new FileHandler(DATA_FILE);
        BankManager  manager     = new BankManager();
        ArrayList<Account> loaded = fileHandler.loadAccounts();
        manager.setAccounts(loaded);

        // Choose interface
        System.out.println("\nSelect interface mode:");
        System.out.println("  [1] Graphical User Interface (GUI)");
        System.out.println("  [2] Text-Based Interface (CLI)");
        System.out.print("Enter choice: ");

        Scanner scanner = new Scanner(System.in);
        String choice = scanner.nextLine().trim();

        if ("1".equals(choice)) {
            launchGUI(manager, fileHandler);
        } else {
            launchCLI(manager, fileHandler, scanner);
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  GUI MODE
    // ══════════════════════════════════════════════════════════════════════

    private static void launchGUI(BankManager manager, FileHandler fileHandler) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            BankGUI gui = new BankGUI(manager, fileHandler);
            gui.setVisible(true);
        });
    }

    // ══════════════════════════════════════════════════════════════════════
    //  CLI / TEXT-BASED MODE
    // ══════════════════════════════════════════════════════════════════════

    private static void launchCLI(BankManager manager,
                                   FileHandler fileHandler, Scanner scanner) {
        boolean running = true;
        while (running) {
            printMainMenu(manager.size());
            String input = scanner.nextLine().trim();

            switch (input) {
                case "1": cliAdd(manager, fileHandler, scanner);           break;
                case "2": cliDelete(manager, fileHandler, scanner);        break;
                case "3": cliQuery(manager, fileHandler, scanner);         break;
                case "4": cliUpdate(manager, fileHandler, scanner);        break;
                case "5": cliSort(manager, scanner);                       break;
                case "6": cliSearch(manager, fileHandler, scanner);        break;
                case "7": manager.runAllEvaluations();
                          fileHandler.saveAllAccounts(manager.getAccounts()); break;
                case "8": manager.printAuditLog();                         break;
                case "9": System.out.println("\n  Saving and exiting...");
                          fileHandler.saveAllAccounts(manager.getAccounts());
                          running = false;                                  break;
                default:  System.out.println("  Invalid option. Try again.");
            }
        }
        scanner.close();
    }

    private static void printMainMenu(int count) {
        System.out.println("\n╔══════════════════════════════════════════════════════╗");
        System.out.printf( "║  Accounts loaded: %-34d║%n", count);
        System.out.println("╠══════════════════════════════════════════════════════╣");
        System.out.println("║  [1] Add Account                                     ║");
        System.out.println("║  [2] Delete Account                                  ║");
        System.out.println("║  [3] Query / View Accounts                           ║");
        System.out.println("║  [4] Update Account                                  ║");
        System.out.println("║  [5] Sort Accounts                                   ║");
        System.out.println("║  [6] Search Account                                  ║");
        System.out.println("║  [7] Run Periodic Evaluation                         ║");
        System.out.println("║  [8] Show Audit Log                                  ║");
        System.out.println("║  [9] Save & Exit                                     ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");
        System.out.print("  Enter choice: ");
    }

    // ── ADD ───────────────────────────────────────────────────────────────
    private static void cliAdd(BankManager manager, FileHandler fh, Scanner sc) {
        System.out.println("\n  ── Add New Account ──────────────────────────────────");
        System.out.print("  Account type (SAVINGS / CHECKING / LOAN): ");
        String type = sc.nextLine().trim().toUpperCase();
        if (!type.matches("SAVINGS|CHECKING|LOAN")) {
            System.out.println("  [ERROR] Invalid type.");
            return;
        }

        String id    = readNonEmpty(sc, "  Account ID: ");
        String name  = readNonEmpty(sc, "  Owner Name: ");
        String email = readValidated(sc, "  Email: ", Validator::isValidEmail,
                                        "  [ERROR] Invalid email (e.g. user@bank.com).");
        String phone = readValidated(sc, "  Phone: ", Validator::isValidPhone,
                                        "  [ERROR] Invalid phone (7-14 digits).");
        String balStr = readValidated(sc, "  Initial Balance ($): ", Validator::isValidBalance,
                                         "  [ERROR] Balance must be a non-negative number.");
        double balance = Double.parseDouble(balStr);

        Account newAcc;
        try {
            switch (type) {
                case "SAVINGS": {
                    String rStr = readValidated(sc, "  Annual Interest Rate (e.g. 0.05): ",
                        Validator::isPositiveDouble, "  [ERROR] Must be a positive number.");
                    newAcc = new SavingsAccount(id, name, email, phone,
                                                balance, Double.parseDouble(rStr));
                    break;
                }
                case "CHECKING": {
                    String fStr = readValidated(sc, "  Monthly Fee ($): ",
                        Validator::isPositiveDouble, "  [ERROR] Must be positive.");
                    newAcc = new CheckingAccount(id, name, email, phone,
                                                 balance, Double.parseDouble(fStr), 35.0);
                    break;
                }
                default: {
                    String rStr = readValidated(sc, "  Loan Interest Rate (e.g. 0.08): ",
                        Validator::isPositiveDouble, "  [ERROR] Must be positive.");
                    newAcc = new LoanAccount(id, name, email, phone,
                                             balance, Double.parseDouble(rStr), false);
                }
            }
        } catch (IllegalArgumentException e) {
            System.out.println("  [ERROR] " + e.getMessage());
            return;
        }

        if (manager.addAccount(newAcc)) {
            fh.appendAccount(newAcc);
            System.out.println("  [OK] Account added: " + newAcc);
        } else {
            System.out.println("  [ERROR] Account ID '" + id + "' already exists.");
        }
    }

    // ── DELETE ────────────────────────────────────────────────────────────
    private static void cliDelete(BankManager manager, FileHandler fh, Scanner sc) {
        System.out.println("\n  ── Delete Account ───────────────────────────────────");
        System.out.println("  Delete by: [1] ID  [2] Name  [3] Email  [4] Type");
        System.out.print("  Choice: ");
        String choice = sc.nextLine().trim();
        System.out.print("  Enter value: ");
        String val = sc.nextLine().trim();

        List<Account> removed;
        switch (choice) {
            case "1": removed = manager.deleteById(val);    break;
            case "2": removed = manager.deleteByName(val);  break;
            case "3": removed = manager.deleteByEmail(val); break;
            case "4": removed = manager.deleteByType(val);  break;
            default:  System.out.println("  [ERROR] Invalid choice."); return;
        }

        if (removed.isEmpty()) {
            System.out.println("  [WARN] No accounts matched '" + val + "'.");
        } else {
            System.out.println("  [OK] Deleted " + removed.size() + " account(s).");
            fh.saveAllAccounts(manager.getAccounts());
        }
    }

    // ── QUERY ─────────────────────────────────────────────────────────────
    private static void cliQuery(BankManager manager, FileHandler fh, Scanner sc) {
        System.out.println("\n  ── Query / View Accounts ────────────────────────────");
        System.out.println("  [1] View all  [2] By type  [3] By name  [4] By ID");
        System.out.print("  Choice: ");
        String choice = sc.nextLine().trim();

        List<Account> results;
        String desc;

        if ("1".equals(choice)) {
            results = manager.getAccounts();
            desc = "All accounts";
        } else if ("2".equals(choice)) {
            System.out.print("  Account type (SAVINGS/CHECKING/LOAN): ");
            String t = sc.nextLine().trim();
            results = manager.linearSearchByType(t);
            desc = "Type = " + t;
        } else if ("3".equals(choice)) {
            System.out.print("  Name (partial): ");
            String n = sc.nextLine().trim();
            results = manager.linearSearchByName(n);
            desc = "Name contains '" + n + "'";
        } else if ("4".equals(choice)) {
            System.out.print("  Account ID: ");
            String i = sc.nextLine().trim();
            Account a = manager.findById(i);
            results = a != null ? List.of(a) : Collections.emptyList();
            desc = "ID = " + i;
        } else {
            System.out.println("  [ERROR] Invalid choice.");
            return;
        }

        if (results.isEmpty()) {
            System.out.println("  No results found.");
        } else {
            System.out.println("  Found " + results.size() + " account(s):");
            results.forEach(a -> System.out.println("  " + a));
        }

        // Offer to save
        System.out.print("  Save results to file? (y/n): ");
        if ("y".equalsIgnoreCase(sc.nextLine().trim())) {
            fh.saveQueryResults(results, "query_results.txt", desc);
        }
    }

    // ── UPDATE ────────────────────────────────────────────────────────────
    private static void cliUpdate(BankManager manager, FileHandler fh, Scanner sc) {
        System.out.println("\n  ── Update Account ───────────────────────────────────");
        System.out.print("  Account ID to update: ");
        String id = sc.nextLine().trim();
        Account a = manager.findById(id);
        if (a == null) { System.out.println("  [ERROR] Account not found."); return; }

        System.out.println("  Current: " + a);
        System.out.println("  (Press Enter to keep current value)");

        System.out.print("  New Name [" + a.getOwnerName() + "]: ");
        String name = sc.nextLine().trim();
        if (!name.isEmpty()) {
            try { a.setOwnerName(name); }
            catch (IllegalArgumentException e) { System.out.println("  " + e.getMessage()); }
        }

        System.out.print("  New Email [" + a.getEmail() + "]: ");
        String email = sc.nextLine().trim();
        if (!email.isEmpty()) {
            if (Validator.isValidEmail(email)) a.setEmail(email);
            else System.out.println("  [ERROR] Invalid email — kept existing.");
        }

        System.out.print("  New Phone [" + a.getPhone() + "]: ");
        String phone = sc.nextLine().trim();
        if (!phone.isEmpty()) {
            if (Validator.isValidPhone(phone)) a.setPhone(phone);
            else System.out.println("  [ERROR] Invalid phone — kept existing.");
        }

        System.out.print("  New Balance [" + a.getBalance() + "]: ");
        String bal = sc.nextLine().trim();
        if (!bal.isEmpty()) {
            if (Validator.isValidBalance(bal)) a.setBalance(Double.parseDouble(bal));
            else System.out.println("  [ERROR] Invalid balance — kept existing.");
        }

        fh.saveAllAccounts(manager.getAccounts());
        System.out.println("  [OK] Account updated: " + a);
    }

    // ── SORT ──────────────────────────────────────────────────────────────
    private static void cliSort(BankManager manager, Scanner sc) {
        System.out.println("\n  ── Sort Accounts ────────────────────────────────────");
        System.out.println("  [1] Bubble Sort by Name     (O(n²))");
        System.out.println("  [2] Bubble Sort by Balance  (O(n²))");
        System.out.println("  [3] Merge Sort by ID        (O(n log n))");
        System.out.println("  [4] Merge Sort by Balance   (O(n log n))");
        System.out.print("  Choice: ");
        String choice = sc.nextLine().trim();
        switch (choice) {
            case "1": manager.bubbleSortByName();    System.out.println("  Sorted by name (Bubble)."); break;
            case "2": manager.bubbleSortByBalance(); System.out.println("  Sorted by balance (Bubble)."); break;
            case "3": manager.mergeSortById();       System.out.println("  Sorted by ID (Merge)."); break;
            case "4": manager.mergeSortByBalance();  System.out.println("  Sorted by balance (Merge)."); break;
            default:  System.out.println("  [ERROR] Invalid choice.");
        }
        System.out.println("  Accounts after sort:");
        manager.getAccounts().forEach(a -> System.out.println("  " + a));
    }

    // ── SEARCH ────────────────────────────────────────────────────────────
    private static void cliSearch(BankManager manager, FileHandler fh, Scanner sc) {
        System.out.println("\n  ── Search ───────────────────────────────────────────");
        System.out.println("  [1] Linear search by name");
        System.out.println("  [2] Linear search by email");
        System.out.println("  [3] Binary search by ID (list sorted by ID first)");
        System.out.print("  Choice: ");
        String choice = sc.nextLine().trim();
        System.out.print("  Search term: ");
        String term = sc.nextLine().trim();

        List<Account> results;
        switch (choice) {
            case "1": results = manager.linearSearchByName(term);  break;
            case "2": results = manager.linearSearchByEmail(term); break;
            case "3":
                Account found = manager.binarySearchById(term);
                results = found != null ? List.of(found) : Collections.emptyList();
                break;
            default: System.out.println("  [ERROR] Invalid choice."); return;
        }

        System.out.println("  Results: " + results.size() + " account(s).");
        results.forEach(a -> System.out.println("  " + a));

        System.out.print("  Save results to file? (y/n): ");
        if ("y".equalsIgnoreCase(sc.nextLine().trim())) {
            fh.saveQueryResults(results, "query_results.txt", "Search: " + term);
        }
    }

    // ── Input helpers ─────────────────────────────────────────────────────
    private static String readNonEmpty(Scanner sc, String prompt) {
        String val;
        do {
            System.out.print(prompt);
            val = sc.nextLine().trim();
            if (val.isEmpty()) System.out.println("  [ERROR] This field cannot be empty.");
        } while (val.isEmpty());
        return val;
    }

    @FunctionalInterface interface StringPredicate { boolean test(String s); }

    private static String readValidated(Scanner sc, String prompt,
                                         StringPredicate validator, String errMsg) {
        String val;
        do {
            System.out.print(prompt);
            val = sc.nextLine().trim();
            if (!validator.test(val)) System.out.println(errMsg);
        } while (!validator.test(val));
        return val;
    }
}
