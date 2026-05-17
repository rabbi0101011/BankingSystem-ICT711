import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

/**
 * BankGUI.java
 * Graphical User Interface using Java Swing.
 * Provides all operations: Add, Delete, Query/Search, Sort, Evaluate, Export.
 * Meaningful dialogs and feedback messages are shown for every action.
 *
 * ICT711 Programming and Algorithms - Assessment 4
 */
public class BankGUI extends JFrame {

    private BankManager manager;
    private FileHandler  fileHandler;

    // ── UI Components ──────────────────────────────────────────────────────
    private JTable        table;
    private DefaultTableModel tableModel;
    private JTextField    searchField;
    private JComboBox<String> searchTypeCombo;
    private JLabel        statusLabel;

    // Table columns
    private static final String[] COLUMNS = {
        "Type", "ID", "Name", "Email", "Phone", "Balance ($)", "Extra Info"
    };

    // ── Constructor ────────────────────────────────────────────────────────
    public BankGUI(BankManager manager, FileHandler fileHandler) {
        this.manager     = manager;
        this.fileHandler = fileHandler;
        initUI();
        refreshTable();
    }

    // ══════════════════════════════════════════════════════════════════════
    //  UI SETUP
    // ══════════════════════════════════════════════════════════════════════

    private void initUI() {
        setTitle("Banking Management System — ICT711 Assessment 4");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1100, 680);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(5, 5));

        // Save on close
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                int choice = JOptionPane.showConfirmDialog(BankGUI.this,
                    "Save changes before exiting?", "Exit",
                    JOptionPane.YES_NO_CANCEL_OPTION);
                if (choice == JOptionPane.YES_OPTION) {
                    fileHandler.saveAllAccounts(manager.getAccounts());
                    dispose(); System.exit(0);
                } else if (choice == JOptionPane.NO_OPTION) {
                    dispose(); System.exit(0);
                }
                // CANCEL → do nothing
            }
        });

        add(buildTopPanel(),    BorderLayout.NORTH);
        add(buildTablePanel(),  BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);
    }

    // ── Top: title + search bar ────────────────────────────────────────────
    private JPanel buildTopPanel() {
        JPanel top = new JPanel(new BorderLayout(8, 4));
        top.setBorder(BorderFactory.createEmptyBorder(8, 10, 4, 10));
        top.setBackground(new Color(30, 78, 121));

        JLabel title = new JLabel("   Banking Management System", JLabel.LEFT);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        top.add(title, BorderLayout.WEST);

        // Search bar
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        searchPanel.setOpaque(false);

        searchTypeCombo = new JComboBox<>(new String[]{
            "Search by Name", "Search by ID (Binary)", "Search by Email", "Search by Type"
        });
        searchTypeCombo.setFont(new Font("Arial", Font.PLAIN, 13));

        searchField = new JTextField(18);
        searchField.setFont(new Font("Arial", Font.PLAIN, 13));
        searchField.setToolTipText("Enter search term and press Enter or click Search");
        searchField.addActionListener(e -> doSearch());

        JButton searchBtn = styledButton(" Search", new Color(70, 130, 180));
        searchBtn.addActionListener(e -> doSearch());

        JButton showAllBtn = styledButton("Show All", new Color(80, 130, 80));
        showAllBtn.addActionListener(e -> refreshTable());

        searchPanel.add(searchTypeCombo);
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(showAllBtn);
        top.add(searchPanel, BorderLayout.EAST);

        return top;
    }

    // ── Centre: accounts table ─────────────────────────────────────────────
    private JPanel buildTablePanel() {
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setRowHeight(24);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(46, 117, 182));
        table.getTableHeader().setForeground(Color.BLACK);
        table.setSelectionBackground(new Color(189, 215, 238));
        table.setGridColor(new Color(200, 210, 220));
        table.setShowGrid(true);

        // Column widths
        int[] widths = {75, 80, 150, 200, 120, 110, 200};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        // Row colour by type
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) {
                    String type = (String) t.getValueAt(row, 0);
                    setBackground("SAVINGS".equals(type)  ? new Color(235, 245, 225)
                                : "CHECKING".equals(type) ? new Color(235, 235, 250)
                                : "LOAN".equals(type)     ? new Color(255, 240, 235)
                                : Color.WHITE);
                }
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // ── Bottom: action buttons + status bar ────────────────────────────────
    private JPanel buildBottomPanel() {
        JPanel outer = new JPanel(new BorderLayout());

        // Button row
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
        btnPanel.setBackground(new Color(245, 247, 250));
        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));

        JButton addBtn      = styledButton("➕ Add Account",      new Color(46, 139, 87));
        JButton deleteBtn   = styledButton("🗑 Delete Account",   new Color(180, 60, 60));
        JButton updateBtn   = styledButton("✏ Update Account",   new Color(80, 120, 180));
        JButton sortBtn     = styledButton("⇅ Sort",              new Color(100, 100, 180));
        JButton evalBtn     = styledButton("📊 Run Evaluation",   new Color(180, 120, 30));
        JButton exportBtn   = styledButton("💾 Export Results",   new Color(60, 140, 140));
        JButton logBtn      = styledButton("📋 Audit Log",        new Color(120, 80, 150));
        JButton saveBtn     = styledButton("💿 Save to File",     new Color(50, 90, 50));

        addBtn.addActionListener(e    -> doAdd());
        deleteBtn.addActionListener(e -> doDelete());
        updateBtn.addActionListener(e -> doUpdate());
        sortBtn.addActionListener(e   -> doSort());
        evalBtn.addActionListener(e   -> doEvaluation());
        exportBtn.addActionListener(e -> doExport());
        logBtn.addActionListener(e    -> doShowLog());
        saveBtn.addActionListener(e   -> doSaveToFile());

        for (JButton b : new JButton[]{addBtn, deleteBtn, updateBtn,
                                        sortBtn, evalBtn, exportBtn, logBtn, saveBtn})
            btnPanel.add(b);

        // Status bar
        statusLabel = new JLabel("  Ready. " + manager.size() + " account(s) loaded.");
        statusLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        statusLabel.setForeground(new Color(60, 80, 100));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(2, 10, 2, 10));

        outer.add(btnPanel,     BorderLayout.CENTER);
        outer.add(statusLabel,  BorderLayout.SOUTH);
        return outer;
    }

    private JButton styledButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Arial", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        return b;
    }

    // ══════════════════════════════════════════════════════════════════════
    //  TABLE REFRESH
    // ══════════════════════════════════════════════════════════════════════

    private void refreshTable() {
        refreshTableWith(manager.getAccounts());
    }

    private void refreshTableWith(List<Account> list) {
        tableModel.setRowCount(0);
        for (Account a : list) {
            tableModel.addRow(new Object[]{
                a.getAccountType(), a.getAccountId(), a.getOwnerName(),
                a.getEmail(), a.getPhone(),
                String.format("%.2f", a.getBalance()),
                a.getExtraInfo()
            });
        }
        setStatus(list.size() + " account(s) displayed.");
    }

    private void setStatus(String msg) {
        statusLabel.setText("  " + msg);
    }

    // ══════════════════════════════════════════════════════════════════════
    //  ADD ACCOUNT
    // ══════════════════════════════════════════════════════════════════════

    private void doAdd() {
        JComboBox<String> typeBox = new JComboBox<>(
            new String[]{"SAVINGS", "CHECKING", "LOAN"});

        JTextField idField    = new JTextField(12);
        JTextField nameField  = new JTextField(20);
        JTextField emailField = new JTextField(20);
        JTextField phoneField = new JTextField(15);
        JTextField balField   = new JTextField(10);
        JTextField extraField = new JTextField(10); // rate / fee etc.

        JLabel extraLabel = new JLabel("Interest Rate (e.g. 0.05):");

        typeBox.addActionListener(e -> {
            String t = (String) typeBox.getSelectedItem();
            extraLabel.setText("SAVINGS".equals(t) ? "Interest Rate (e.g. 0.05):"
                             : "CHECKING".equals(t)? "Monthly Fee ($):"
                             :                       "Loan Interest Rate (e.g. 0.08):");
        });

        Object[] fields = {
            "Account Type:", typeBox,
            "Account ID:", idField,
            "Owner Name:", nameField,
            "Email:", emailField,
            "Phone:", phoneField,
            "Initial Balance ($):", balField,
            extraLabel, extraField
        };

        int res = JOptionPane.showConfirmDialog(this, fields,
            "Add New Account", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        // ── Validate all inputs ────────────────────────────────────────────
        String id    = idField.getText().trim();
        String name  = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String balStr = balField.getText().trim();
        String extraStr = extraField.getText().trim();
        String type  = (String) typeBox.getSelectedItem();

        if (id.isEmpty() || name.isEmpty()) {
            showError("Account ID and Name cannot be empty.");
            return;
        }
        if (!Validator.isValidEmail(email)) {
            showError("Invalid email format.\nExample: user@example.com");
            return;
        }
        if (!Validator.isValidPhone(phone)) {
            showError("Invalid phone number.\nMust be 7-14 digits (optionally starting with +).");
            return;
        }
        if (!Validator.isValidBalance(balStr)) {
            showError("Balance must be a valid non-negative number.");
            return;
        }
        if (!Validator.isPositiveDouble(extraStr)) {
            showError("Rate/Fee must be a valid positive number.");
            return;
        }

        double balance = Double.parseDouble(balStr);
        double extra   = Double.parseDouble(extraStr);

        Account newAcc;
        if ("SAVINGS".equals(type)) {
            newAcc = new SavingsAccount(id, name, email, phone, balance, extra);
        } else if ("CHECKING".equals(type)) {
            newAcc = new CheckingAccount(id, name, email, phone, balance, extra, 35.0);
        } else {
            newAcc = new LoanAccount(id, name, email, phone, balance, extra, false);
        }

        if (!manager.addAccount(newAcc)) {
            showError("Account ID '" + id + "' already exists. Please use a unique ID.");
            return;
        }

        fileHandler.appendAccount(newAcc);
        refreshTable();
        setStatus("Account '" + id + "' added successfully.");
        JOptionPane.showMessageDialog(this,
            "Account created successfully!\n" + newAcc,
            "Account Added", JOptionPane.INFORMATION_MESSAGE);
    }

    // ══════════════════════════════════════════════════════════════════════
    //  DELETE ACCOUNT
    // ══════════════════════════════════════════════════════════════════════

    private void doDelete() {
        String[] options = {"By ID", "By Name", "By Email", "By Type"};
        String choice = (String) JOptionPane.showInputDialog(this,
            "Delete account by:", "Delete Account",
            JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
        if (choice == null) return;

        String term = JOptionPane.showInputDialog(this,
            "Enter " + choice.toLowerCase() + ":", "Delete — " + choice,
            JOptionPane.PLAIN_MESSAGE);
        if (term == null || term.trim().isEmpty()) return;

        List<Account> removed;
        switch (choice) {
            case "By ID":    removed = manager.deleteById(term);    break;
            case "By Name":  removed = manager.deleteByName(term);  break;
            case "By Email": removed = manager.deleteByEmail(term); break;
            default:         removed = manager.deleteByType(term);  break;
        }

        if (removed.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "No accounts found matching: " + term,
                "Not Found", JOptionPane.WARNING_MESSAGE);
        } else {
            int confirm = JOptionPane.showConfirmDialog(this,
                removed.size() + " account(s) will be deleted:\n"
                + formatList(removed) + "\nProceed?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                fileHandler.saveAllAccounts(manager.getAccounts());
                refreshTable();
                setStatus(removed.size() + " account(s) deleted.");
            } else {
                // Undo the deletion
                for (Account a : removed) manager.addAccount(a);
            }
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  UPDATE ACCOUNT
    // ══════════════════════════════════════════════════════════════════════

    private void doUpdate() {
        String id = JOptionPane.showInputDialog(this,
            "Enter Account ID to update:", "Update Account", JOptionPane.PLAIN_MESSAGE);
        if (id == null || id.trim().isEmpty()) return;

        Account a = manager.findById(id);
        if (a == null) { showError("Account ID '" + id + "' not found."); return; }

        JTextField nameField  = new JTextField(a.getOwnerName(), 20);
        JTextField emailField = new JTextField(a.getEmail(), 20);
        JTextField phoneField = new JTextField(a.getPhone(), 15);
        JTextField balField   = new JTextField(String.valueOf(a.getBalance()), 10);

        Object[] fields = {
            "Owner Name:", nameField,
            "Email:", emailField,
            "Phone:", phoneField,
            "Balance ($):", balField
        };

        int res = JOptionPane.showConfirmDialog(this, fields,
            "Update Account — " + id, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            if (!Validator.isValidEmail(emailField.getText()))
                throw new IllegalArgumentException("Invalid email format.");
            if (!Validator.isValidPhone(phoneField.getText()))
                throw new IllegalArgumentException("Invalid phone number.");
            if (!Validator.isValidBalance(balField.getText()))
                throw new IllegalArgumentException("Balance must be a non-negative number.");

            a.setOwnerName(nameField.getText());
            a.setEmail(emailField.getText());
            a.setPhone(phoneField.getText());
            a.setBalance(Double.parseDouble(balField.getText()));

            fileHandler.saveAllAccounts(manager.getAccounts());
            refreshTable();
            setStatus("Account '" + id + "' updated successfully.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  SEARCH
    // ══════════════════════════════════════════════════════════════════════

    private void doSearch() {
        String term = searchField.getText().trim();
        if (term.isEmpty()) { refreshTable(); return; }

        String type = (String) searchTypeCombo.getSelectedItem();
        List<Account> results;

        if ("Search by ID (Binary)".equals(type)) {
            Account found = manager.binarySearchById(term);
            results = found != null ? List.of(found) : Collections.emptyList();
        } else if ("Search by Email".equals(type)) {
            results = manager.linearSearchByEmail(term);
        } else if ("Search by Type".equals(type)) {
            results = manager.linearSearchByType(term);
        } else {
            results = manager.linearSearchByName(term);
        }

        refreshTableWith(results);
        setStatus(results.size() + " result(s) found for: \"" + term + "\" (" + type + ")");
    }

    // ══════════════════════════════════════════════════════════════════════
    //  SORT
    // ══════════════════════════════════════════════════════════════════════

    private void doSort() {
        String[] options = {
            "Bubble Sort — by Name (A→Z)",
            "Bubble Sort — by Balance (low→high)",
            "Merge Sort  — by ID (A→Z)",
            "Merge Sort  — by Balance (low→high)"
        };
        String choice = (String) JOptionPane.showInputDialog(this,
            "Select sorting method:", "Sort Accounts",
            JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
        if (choice == null) return;

        switch (choice) {
            case "Bubble Sort — by Name (A→Z)":           manager.bubbleSortByName();     break;
            case "Bubble Sort — by Balance (low→high)":   manager.bubbleSortByBalance();  break;
            case "Merge Sort  — by ID (A→Z)":             manager.mergeSortById();         break;
            case "Merge Sort  — by Balance (low→high)":   manager.mergeSortByBalance();   break;
        }
        refreshTable();
        setStatus("Accounts sorted: " + choice);
    }

    // ══════════════════════════════════════════════════════════════════════
    //  PERIODIC EVALUATION
    // ══════════════════════════════════════════════════════════════════════

    private void doEvaluation() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Run periodic evaluation on all " + manager.size() + " accounts?\n"
            + "This will apply interest, fees, and penalties.",
            "Periodic Evaluation", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        StringBuilder sb = new StringBuilder("Evaluation Results:\n\n");
        for (Account a : manager.getAccounts()) {
            double before = a.getBalance();
            a.runPeriodicEvaluation();
            double after  = a.getBalance();
            sb.append(String.format("%-20s (%s): $%.2f → $%.2f%n",
                a.getOwnerName(), a.getAccountType(), before, after));
        }

        fileHandler.saveAllAccounts(manager.getAccounts());
        refreshTable();
        setStatus("Periodic evaluation complete.");

        JTextArea ta = new JTextArea(sb.toString(), 18, 50);
        ta.setEditable(false); ta.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JOptionPane.showMessageDialog(this, new JScrollPane(ta),
            "Evaluation Summary", JOptionPane.INFORMATION_MESSAGE);
    }

    // ══════════════════════════════════════════════════════════════════════
    //  EXPORT QUERY RESULTS  (fixes A3: "No file to save query results")
    // ══════════════════════════════════════════════════════════════════════

    private void doExport() {
        String term = searchField.getText().trim();
        List<Account> toExport;
        String desc;

        if (term.isEmpty()) {
            toExport = manager.getAccounts();
            desc     = "All accounts";
        } else {
            desc = (String) searchTypeCombo.getSelectedItem() + ": " + term;
            doSearch();
            // collect whatever is in the table
            toExport = new ArrayList<>();
            for (Account a : manager.getAccounts()) {
                if (a.getOwnerName().toLowerCase().contains(term.toLowerCase())
                    || a.getAccountId().equalsIgnoreCase(term)
                    || a.getEmail().equalsIgnoreCase(term)) {
                    toExport.add(a);
                }
            }
        }

        String outFile = "query_results.txt";
        fileHandler.saveQueryResults(toExport, outFile, desc);
        JOptionPane.showMessageDialog(this,
            toExport.size() + " record(s) exported to:\n" + outFile,
            "Export Successful", JOptionPane.INFORMATION_MESSAGE);
    }

    // ══════════════════════════════════════════════════════════════════════
    //  AUDIT LOG
    // ══════════════════════════════════════════════════════════════════════

    private void doShowLog() {
        manager.printAuditLog(); // prints to console
        JOptionPane.showMessageDialog(this,
            "Audit log printed to the console/terminal.",
            "Audit Log", JOptionPane.INFORMATION_MESSAGE);
    }

    // ══════════════════════════════════════════════════════════════════════
    //  SAVE TO FILE
    // ══════════════════════════════════════════════════════════════════════

    private void doSaveToFile() {
        boolean ok = fileHandler.saveAllAccounts(manager.getAccounts());
        JOptionPane.showMessageDialog(this,
            ok ? "All accounts saved to " + fileHandler.getFilePath()
               : "Error saving file — check console for details.",
            ok ? "Saved" : "Error",
            ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
        setStatus(ok ? "File saved." : "Save failed.");
    }

    // ── Helpers ────────────────────────────────────────────────────────────
    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Input Error", JOptionPane.ERROR_MESSAGE);
    }

    private String formatList(List<Account> list) {
        StringBuilder sb = new StringBuilder();
        for (Account a : list)
            sb.append("  • ").append(a.getAccountId()).append(" — ")
              .append(a.getOwnerName()).append("\n");
        return sb.toString();
    }
}
