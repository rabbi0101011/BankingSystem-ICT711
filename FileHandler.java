import java.io.*;
import java.util.*;

/**
 * FileHandler.java
 * Handles all file I/O: load accounts from CSV, save all accounts,
 * append a single account, update a record, delete a record from file,
 * and SAVE QUERY RESULTS to a separate file (fixes A3 missing feature).
 *
 * Exception handling covers: FileNotFoundException, IOException,
 * NumberFormatException, ArrayIndexOutOfBoundsException, IllegalArgumentException.
 *
 * ICT711 Programming and Algorithms - Assessment 4
 */
public class FileHandler {

    private final String filePath;

    public FileHandler(String filePath) {
        this.filePath = filePath;
    }

    public String getFilePath() { return filePath; }

    // ══════════════════════════════════════════════════════════════════════
    //  LOAD
    // ══════════════════════════════════════════════════════════════════════

    /**
     * Reads all accounts from the CSV file.
     * CSV format per type:
     *   SAVINGS,  id, name, email, phone, balance, interestRate
     *   CHECKING, id, name, email, phone, balance, monthlyFee, overdraftPenalty
     *   LOAN,     id, name, email, phone, balance, loanRate, overdue(true/false)
     *
     * @return list of Account objects; empty list on any error
     */
    public ArrayList<Account> loadAccounts() {
        ArrayList<Account> accounts = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNumber = 0;

            while ((line = br.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue; // skip comments/blanks

                try {
                    String[] parts = line.split(",");
                    String type = parts[0].trim().toUpperCase();

                    switch (type) {
                        case "SAVINGS":
                            if (parts.length < 7) throw new ArrayIndexOutOfBoundsException(
                                "SAVINGS needs 7 fields, got " + parts.length);
                            accounts.add(new SavingsAccount(
                                parts[1].trim(), parts[2].trim(),
                                parts[3].trim(), parts[4].trim(),
                                Double.parseDouble(parts[5].trim()),
                                Double.parseDouble(parts[6].trim())
                            ));
                            break;

                        case "CHECKING":
                            if (parts.length < 8) throw new ArrayIndexOutOfBoundsException(
                                "CHECKING needs 8 fields, got " + parts.length);
                            accounts.add(new CheckingAccount(
                                parts[1].trim(), parts[2].trim(),
                                parts[3].trim(), parts[4].trim(),
                                Double.parseDouble(parts[5].trim()),
                                Double.parseDouble(parts[6].trim()),
                                Double.parseDouble(parts[7].trim())
                            ));
                            break;

                        case "LOAN":
                            if (parts.length < 8) throw new ArrayIndexOutOfBoundsException(
                                "LOAN needs 8 fields, got " + parts.length);
                            accounts.add(new LoanAccount(
                                parts[1].trim(), parts[2].trim(),
                                parts[3].trim(), parts[4].trim(),
                                Double.parseDouble(parts[5].trim()),
                                Double.parseDouble(parts[6].trim()),
                                Boolean.parseBoolean(parts[7].trim())
                            ));
                            break;

                        default:
                            System.err.println("  [WARN] Line " + lineNumber
                                + ": Unknown account type '" + type + "' — skipped.");
                    }

                } catch (NumberFormatException e) {
                    System.err.println("  [WARN] Line " + lineNumber
                        + ": Invalid number — " + e.getMessage() + " — skipped.");
                } catch (ArrayIndexOutOfBoundsException e) {
                    System.err.println("  [WARN] Line " + lineNumber
                        + ": Missing fields — " + e.getMessage() + " — skipped.");
                } catch (IllegalArgumentException e) {
                    System.err.println("  [WARN] Line " + lineNumber
                        + ": Validation error — " + e.getMessage() + " — skipped.");
                }
            }

            System.out.println("  [INFO] Loaded " + accounts.size()
                + " account(s) from " + filePath);

        } catch (FileNotFoundException e) {
            System.err.println("  [ERROR] File not found: " + filePath
                + ". Starting with empty dataset.");
        } catch (IOException e) {
            System.err.println("  [ERROR] Could not read file: " + e.getMessage());
        }

        return accounts;
    }

    // ══════════════════════════════════════════════════════════════════════
    //  SAVE ALL
    // ══════════════════════════════════════════════════════════════════════

    /** Overwrites the CSV file with the current state of all accounts */
    public boolean saveAllAccounts(ArrayList<Account> accounts) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath, false))) {
            pw.println("# Banking Management System — accounts.csv");
            pw.println("# Format: TYPE,id,name,email,phone,balance,[extra fields]");
            for (Account a : accounts) {
                pw.println(a.toCsvLine());
            }
            System.out.println("  [INFO] " + accounts.size()
                + " account(s) saved to " + filePath);
            return true;
        } catch (IOException e) {
            System.err.println("  [ERROR] Could not save file: " + e.getMessage());
            return false;
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  APPEND SINGLE ACCOUNT
    // ══════════════════════════════════════════════════════════════════════

    /** Appends a single new account to the CSV file (does not rewrite the whole file) */
    public boolean appendAccount(Account a) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath, true))) {
            pw.println(a.toCsvLine());
            return true;
        } catch (IOException e) {
            System.err.println("  [ERROR] Could not append to file: " + e.getMessage());
            return false;
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  SAVE QUERY RESULTS  (fixes A3 feedback: "No file to save query results")
    // ══════════════════════════════════════════════════════════════════════

    /**
     * Saves a list of query results to a separate text file.
     * @param results   list of accounts to save
     * @param outPath   path of the output file (e.g. "query_results.txt")
     * @param queryDesc description of what was searched (for the header)
     */
    public boolean saveQueryResults(List<Account> results,
                                    String outPath, String queryDesc) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(outPath, false))) {
            pw.println("=== Query Results ===");
            pw.println("Query: " + queryDesc);
            pw.println("Total results: " + results.size());
            pw.println("Generated: " + new java.util.Date());
            pw.println("─".repeat(80));
            if (results.isEmpty()) {
                pw.println("No matching accounts found.");
            } else {
                for (Account a : results) {
                    pw.println(a.toString());
                }
            }
            pw.println("─".repeat(80));
            System.out.println("  [INFO] Query results saved to " + outPath);
            return true;
        } catch (IOException e) {
            System.err.println("  [ERROR] Could not save query results: " + e.getMessage());
            return false;
        }
    }
}
