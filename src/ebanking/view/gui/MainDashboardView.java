package ebanking.view.gui;

import ebanking.controller.gui.MainDashboardController;
import ebanking.model.accounts.Account;
import ebanking.model.bill.Bill;
import ebanking.model.statement.Statement;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * (Διορθωμένη Έκδοση)
 * Το "Χαζό" View (V) για την Κύρια Οθόνη.
 */
public class MainDashboardView extends JFrame {

    private final MainDashboardController controller;
    private JTabbedPane tabbedPane;
    private JLabel welcomeLabel;

    // Καρτέλα 1: Λογαριασμοί
    private JList<Account> accountList;
    private DefaultListModel<Account> accountListModel;
    private JTextArea statementArea;

    // Καρτέλα 2: Πληρωμές (Person)
    private JList<Bill> billList;
    private DefaultListModel<Bill> billListModel;

    public MainDashboardView(MainDashboardController controller) {
        this.controller = controller;

        setTitle("Bank of TUC - Κεντρικό Μενού");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        welcomeLabel = new JLabel("Καλώς όρισες, ...", JLabel.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        add(welcomeLabel, BorderLayout.NORTH);

        tabbedPane = new JTabbedPane();
        add(tabbedPane, BorderLayout.CENTER);

        buildAccountsTab();
    }

    private void buildAccountsTab() {
        JPanel accountsPanel = new JPanel(new BorderLayout(10, 10));

        accountListModel = new DefaultListModel<>();
        accountList = new JList<>(accountListModel);
        accountList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        accountList.setCellRenderer(new AccountListRenderer()); // Βοηθητικό
        accountsPanel.add(new JScrollPane(accountList), BorderLayout.WEST);

        statementArea = new JTextArea("Επιλέξτε λογαριασμό για προβολή κινήσεων...");
        statementArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        statementArea.setEditable(false);
        accountsPanel.add(new JScrollPane(statementArea), BorderLayout.CENTER);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        JButton depositButton = new JButton("Κατάθεση");
        JButton withdrawalButton = new JButton("Ανάληψη");
        JButton transferButton = new JButton("Μεταφορά (Εντός)");
        JButton interbankTransferButton = new JButton("Έμβασμα (Εκτός)");
        JButton newAccountButton = new JButton("Άνοιγμα Νέου Λογαριασμού");

        buttonsPanel.add(depositButton);
        buttonsPanel.add(withdrawalButton);
        buttonsPanel.add(transferButton);
        buttonsPanel.add(interbankTransferButton);
        buttonsPanel.add(newAccountButton);
        accountsPanel.add(buttonsPanel, BorderLayout.SOUTH);

        tabbedPane.addTab("Οι Λογαριασμοί μου", accountsPanel);

        // --- ΣΥΝΔΕΣΗ EVENTS ΜΕ CONTROLLER (ΔΙΟΡΘΩΜΕΝΗ) ---

        accountList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && accountList.getSelectedValue() != null) {
                controller.handleAccountSelection(accountList.getSelectedValue());
            }
        });

        depositButton.addActionListener(e -> {
            if (accountList.getSelectedValue() == null) {
                showError("Πρέπει να επιλέξετε λογαριασμό.");
                return;
            }
            controller.handleDeposit(accountList.getSelectedValue());
        });

        withdrawalButton.addActionListener(e -> {
            if (accountList.getSelectedValue() == null) {
                showError("Πρέπει να επιλέξετε λογαριασμό.");
                return;
            }
            controller.handleWithdrawal(accountList.getSelectedValue());
        });

        // --- ΔΙΟΡΘΩΣΗ ΕΔΩ ---
        // Το View απλώς ειδοποιεί. Δεν φτιάχνει λίστες.
        transferButton.addActionListener(e -> {
            if (accountList.getSelectedValue() == null) {
                showError("Πρέπει να επιλέξετε λογαριασμό *από* τον οποίο θα στείλετε.");
                return;
            }
            // Απλώς δίνει τον source. Ο Controller θα βρει τον destination.
            controller.handleSimpleTransfer(accountList.getSelectedValue());
        });

        interbankTransferButton.addActionListener(e -> {
            if (accountList.getSelectedValue() == null) {
                showError("Πρέπει να επιλέξετε λογαριασμό *από* τον οποίο θα στείλετε.");
                return;
            }
            controller.handleInterbankTransfer(accountList.getSelectedValue());
        });

        // (Μόνο οι Person μπορούν να ανοίξουν νέο PersonalAccount)
        newAccountButton.addActionListener(e -> controller.handleCreateNewAccount());
    }

    public void buildPersonTabs() {
        JPanel paymentsPanel = new JPanel(new BorderLayout(10, 10));

        billListModel = new DefaultListModel<>();
        billList = new JList<>(billListModel);
        billList.setCellRenderer(new BillListRenderer());
        paymentsPanel.add(new JScrollPane(billList), BorderLayout.CENTER);

        JPanel buttonsPanel = new JPanel(new FlowLayout());
        JButton payBillButton = new JButton("Πληρωμή Επιλεγμένου Λογαριασμού");
        JButton createStandingOrderButton = new JButton("Δημιουργία Πάγιας Εντολής");
        buttonsPanel.add(payBillButton);
        buttonsPanel.add(createStandingOrderButton);
        paymentsPanel.add(buttonsPanel, BorderLayout.SOUTH);

        tabbedPane.addTab("Πληρωμές & Εντολές", paymentsPanel);

        payBillButton.addActionListener(e -> {
            Bill selectedBill = billList.getSelectedValue();
            Account selectedAccount = accountList.getSelectedValue();
            if (selectedBill == null || selectedAccount == null) {
                showError("Πρέπει να επιλέξετε λογαριασμό (στην 1η καρτέλα) ΚΑΙ λογαριασμό προς πληρωμή.");
                return;
            }
            controller.handlePayBill(selectedBill, selectedAccount);
        });

        // --- ΔΙΟΡΘΩΣΗ ΕΔΩ ---
        createStandingOrderButton.addActionListener(e -> {
            if (accountList.getSelectedValue() == null) {
                showError("Πρέπει να επιλέξετε λογαριασμό *από* τον οποίο θα στείλετε (στην 1η καρτέλα).");
                return;
            }
            // Απλώς δίνει τον source.
            controller.handleCreateStandingOrder(accountList.getSelectedValue());
        });
    }

    public void buildBusinessTabs() {
        JPanel businessPanel = new JPanel(new BorderLayout(10, 10));
        JPanel buttonsPanel = new JPanel(new FlowLayout());
        JButton createBillButton = new JButton("Δημιουργία Νέου Λογαριασμού (Bill)");
        buttonsPanel.add(createBillButton);
        businessPanel.add(buttonsPanel, BorderLayout.NORTH);

        tabbedPane.addTab("Ενέργειες Επιχείρησης", businessPanel);

        createBillButton.addActionListener(e -> controller.handleCreateBill());
    }

    /**
     * (Βοηθητικό) Δείχνει ένα pop-up για να επιλέξει ο χρήστης λογαριασμό
     * @param accountsList Η λίστα των λογαριασμών προς επιλογή
     * @param title Ο τίτλος του παραθύρου
     * @return Ο επιλεγμένος Account, ή null
     */
    public Account showAccountSelectionDialog(List<Account> accountsList, String title) {
        if (accountsList == null || accountsList.isEmpty()) {
            showError("Δεν υπάρχουν διαθέσιμοι λογαριασμοί για αυτή την ενέργεια.");
            return null;
        }

        JComboBox<Account> comboBox = new JComboBox<>(accountsList.toArray(new Account[0]));
        comboBox.setRenderer(new AccountListRenderer());

        int result = JOptionPane.showConfirmDialog(this, comboBox, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            return (Account) comboBox.getSelectedItem();
        }
        return null;
    }


    // --- ΜΕΘΟΔΟΙ ΠΟΥ "ΔΙΑΤΑΖΕΙ" Ο CONTROLLER ---

    public void setWelcomeMessage(String message) {
        this.welcomeLabel.setText(message);
    }

    public void displayAccounts(List<Account> accounts) {
        accountListModel.clear();
        for (Account acc : accounts) {
            accountListModel.addElement(acc);
        }
    }

    public void displayStatements(List<Statement> statements) {
        statementArea.setText("");
        if (statements.isEmpty()) {
            statementArea.setText("Δεν υπάρχουν κινήσεις για αυτόν τον λογαριασμό.");
            return;
        }
        for (Statement s : statements) {
            String line = String.format("%s | %-30s | %10.2f EUR | Υπόλοιπο: %.2f EUR\n",
                    s.getDate(), s.getDescription(), s.getAmount(), s.getBalanceAfter());
            statementArea.append(line);
        }
        statementArea.setCaretPosition(0);
    }

    public void displayUnpaidBills(List<Bill> bills) {
        if (billListModel == null) return;
        billListModel.clear();
        for (Bill b : bills) {
            billListModel.addElement(b);
        }
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Σφάλμα", JOptionPane.ERROR_MESSAGE);
    }

    public void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Επιτυχία", JOptionPane.INFORMATION_MESSAGE);
    }

    public String askForInput(String prompt) {
        return JOptionPane.showInputDialog(this, prompt);
    }

    public boolean askForConfirmation(String message) {
        int result = JOptionPane.showConfirmDialog(this, message, "Επιβεβαίωση",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return result == JOptionPane.YES_OPTION;
    }
}