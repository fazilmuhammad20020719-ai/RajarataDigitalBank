package com.rajarata.bank.ui.panels;

import com.rajarata.bank.dao.AccountDAO;
import com.rajarata.bank.models.Account;
import com.rajarata.bank.models.User;
import com.rajarata.bank.service.BankingService;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class AccountsPanel extends JPanel {

    private final User user;
    private final AccountDAO accountDAO = new AccountDAO();
    private final BankingService bankSvc = new BankingService();

    private JTable table;
    private DefaultTableModel tableModel;

    private static final Color BG     = new Color(20, 22, 40);
    private static final Color CARD   = new Color(28, 30, 55);
    private static final Color BRAND  = new Color(15, 98, 254);
    private static final Color TEXT_P = new Color(230, 230, 255);
    private static final Color TEXT_S = new Color(130, 140, 170);
    private static final Color GREEN  = new Color(34, 197, 94);
    private static final Color RED    = new Color(239, 68, 68);

    public AccountsPanel(User user) {
        this.user = user;
        setBackground(BG);
        setLayout(new BorderLayout(0, 0));
        setBorder(new EmptyBorder(30, 30, 30, 30));
        build();
    }

    private void build() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("My Accounts");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(TEXT_P);
        JButton openBtn = new JButton("+ Open New Account");
        openBtn.setBackground(BRAND);
        openBtn.setForeground(Color.WHITE);
        openBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        openBtn.setFocusPainted(false);
        openBtn.setBorderPainted(false);
        openBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        openBtn.addActionListener(e -> showOpenAccountDialog());
        header.add(title, BorderLayout.WEST);
        header.add(openBtn, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Table
        String[] cols = {"Account Number", "Type", "Balance (Rs.)", "Status", "Opened", "Maturity"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(new Color(40, 45, 75)));
        scroll.getViewport().setBackground(CARD);

        // Operations panel
        JPanel ops = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        ops.setBackground(CARD);
        ops.setBorder(new CompoundBorder(new LineBorder(new Color(40,45,75)), new EmptyBorder(10,10,10,10)));

        JButton depositBtn  = opBtn("💰 Deposit",  GREEN);
        JButton withdrawBtn = opBtn("💸 Withdraw", new Color(251, 146, 60));
        JButton refreshBtn  = opBtn("🔄 Refresh",  BRAND);

        depositBtn.addActionListener(e  -> doDeposit());
        withdrawBtn.addActionListener(e -> doWithdraw());
        refreshBtn.addActionListener(e  -> refresh());

        ops.add(depositBtn); ops.add(withdrawBtn); ops.add(refreshBtn);

        add(scroll, BorderLayout.CENTER);
        add(ops, BorderLayout.SOUTH);

        refresh();
    }

    private void refresh() {
        tableModel.setRowCount(0);
        List<Account> accounts = accountDAO.getAccountsByUserId(user.getUserId());
        for (Account a : accounts) {
            tableModel.addRow(new Object[]{
                a.getAccountNumber(),
                a.getAccountType(),
                String.format("%,.2f", a.getBalance().doubleValue()),
                a.getStatus(),
                a.getOpenedDate() != null ? a.getOpenedDate().toLocalDate().toString() : "-",
                a.getMaturityDate() != null ? a.getMaturityDate().toString() : "-"
            });
        }
    }

    private void showOpenAccountDialog() {
        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this), "Open New Account", java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(400, 340);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 15));
        form.setBorder(new EmptyBorder(20, 25, 20, 25));

        String[] typeName = {"Savings (5%)",  "Checking (1%)", "Student (3.5%)", "Fixed Deposit (8.5%)"};
        int[]    typeId   = {1, 2, 3, 4};

        JComboBox<String> typeBox = new JComboBox<>(typeName);
        JTextField initField = new JTextField("1000");
        JTextField monthsField = new JTextField("12");
        JLabel monthsLabel = new JLabel("Term (months, FD only):");

        typeBox.addActionListener(e -> monthsField.setEnabled(typeBox.getSelectedIndex() == 3));
        monthsField.setEnabled(false);

        form.add(new JLabel("Account Type:")); form.add(typeBox);
        form.add(new JLabel("Initial Deposit (Rs.):")); form.add(initField);
        form.add(monthsLabel); form.add(monthsField);

        JButton ok = new JButton("Open Account");
        ok.setBackground(BRAND); ok.setForeground(Color.WHITE); ok.setFocusPainted(false); ok.setBorderPainted(false);
        ok.addActionListener(ev -> {
            try {
                int selType = typeId[typeBox.getSelectedIndex()];
                double amt = Double.parseDouble(initField.getText().trim());
                int months = monthsField.isEnabled() ? Integer.parseInt(monthsField.getText().trim()) : 12;
                String result = bankSvc.openAccount(user.getUserId(), selType, amt, months);
                if ("SUCCESS".equals(result)) {
                    JOptionPane.showMessageDialog(dlg, "Account opened successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    dlg.dispose(); refresh();
                } else {
                    JOptionPane.showMessageDialog(dlg, result, "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dlg, "Invalid amount.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel btnP = new JPanel(); btnP.add(ok);
        dlg.add(form, BorderLayout.CENTER);
        dlg.add(btnP, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void doDeposit() {
        Account acc = getSelectedAccount(); if (acc == null) return;
        String amt = JOptionPane.showInputDialog(this, "Deposit amount to " + acc.getAccountNumber() + " (Rs.):");
        if (amt == null || amt.isBlank()) return;
        try {
            String res = bankSvc.deposit(acc.getAccountId(), Double.parseDouble(amt), "Customer deposit");
            showResult(res, "Deposit"); refresh();
        } catch (NumberFormatException e) { JOptionPane.showMessageDialog(this, "Invalid amount."); }
    }

    private void doWithdraw() {
        Account acc = getSelectedAccount(); if (acc == null) return;
        String amt = JOptionPane.showInputDialog(this, "Withdrawal amount from " + acc.getAccountNumber() + " (Rs.):");
        if (amt == null || amt.isBlank()) return;
        try {
            String res = bankSvc.withdraw(acc.getAccountId(), Double.parseDouble(amt), "Customer withdrawal");
            showResult(res, "Withdrawal"); refresh();
        } catch (NumberFormatException e) { JOptionPane.showMessageDialog(this, "Invalid amount."); }
    }

    private Account getSelectedAccount() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Please select an account first."); return null; }
        String num = (String) tableModel.getValueAt(row, 0);
        return accountDAO.getAccountByNumber(num);
    }

    private void showResult(String res, String op) {
        if ("SUCCESS".equals(res))
            JOptionPane.showMessageDialog(this, op + " successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
        else
            JOptionPane.showMessageDialog(this, res, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private JButton opBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void styleTable(JTable t) {
        t.setBackground(CARD);
        t.setForeground(TEXT_P);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setRowHeight(38);
        t.setShowGrid(false);
        t.setSelectionBackground(new Color(40, 50, 100));
        t.setSelectionForeground(Color.WHITE);
        t.getTableHeader().setBackground(new Color(22, 25, 50));
        t.getTableHeader().setForeground(new Color(120, 140, 200));
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        t.setIntercellSpacing(new Dimension(0, 2));
    }
}
