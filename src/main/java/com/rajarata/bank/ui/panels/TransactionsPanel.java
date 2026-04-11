package com.rajarata.bank.ui.panels;

import com.rajarata.bank.dao.AccountDAO;
import com.rajarata.bank.dao.TransactionDAO;
import com.rajarata.bank.models.Account;
import com.rajarata.bank.models.Transaction;
import com.rajarata.bank.models.User;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class TransactionsPanel extends JPanel {

    private final User user;
    private JTable table;
    private DefaultTableModel model;
    private JComboBox<String> accountCombo, typeCombo;

    private static final Color BG    = new Color(20, 22, 40);
    private static final Color CARD  = new Color(28, 30, 55);
    private static final Color BRAND = new Color(15, 98, 254);
    private static final Color TEXT_P = new Color(230, 230, 255);
    private static final Color TEXT_S = new Color(130, 140, 170);
    private static final Color GREEN  = new Color(34, 197, 94);
    private static final Color RED    = new Color(239, 68, 68);

    public TransactionsPanel(User user) {
        this.user = user;
        setBackground(BG);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(25, 25, 25, 25));
        build();
    }

    private void build() {
        JLabel title = new JLabel("Transaction History");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(TEXT_P);
        title.setBorder(new EmptyBorder(0, 0, 15, 0));
        add(title, BorderLayout.NORTH);

        // Filter bar
        List<Account> accounts = new AccountDAO().getAccountsByUserId(user.getUserId());
        String[] accNames = accounts.stream()
            .map(a -> a.getAccountNumber() + " [" + a.getAccountType() + "]")
            .toArray(String[]::new);
        accountCombo = new JComboBox<>(accNames.length > 0 ? accNames : new String[]{"No Accounts"});
        typeCombo    = new JComboBox<>(new String[]{"All Types", "DEPOSIT", "WITHDRAWAL", "TRANSFER_IN", "TRANSFER_OUT", "BILL_PAYMENT", "LOAN_DISBURSEMENT"});
        JButton filterBtn = new JButton("🔍 Filter");
        filterBtn.setBackground(BRAND); filterBtn.setForeground(Color.WHITE); filterBtn.setFocusPainted(false); filterBtn.setBorderPainted(false);
        filterBtn.addActionListener(e -> loadData(accounts));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterBar.setBackground(CARD);
        filterBar.setBorder(new CompoundBorder(new LineBorder(new Color(40,45,75)), new EmptyBorder(10,10,10,10)));
        filterBar.add(new JLabel("Account:")); filterBar.add(accountCombo);
        filterBar.add(new JLabel("Type:"));    filterBar.add(typeCombo);
        filterBar.add(filterBtn);

        // Table
        String[] cols = {"Reference", "Type", "Amount (Rs.)", "Balance After", "Description", "Status", "Date & Time"};
        model = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        table = new JTable(model);
        styleTable(table);

        // Custom amount renderer
        table.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                String type = (String) model.getValueAt(row, 1);
                boolean credit = type.contains("IN") || "DEPOSIT".equals(type) || "LOAN_DISBURSEMENT".equals(type) || "INTEREST".equals(type);
                setForeground(credit ? GREEN : RED);
                setText((credit ? "+" : "-") + val);
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(new Color(40,45,75)));
        scroll.getViewport().setBackground(CARD);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);
        center.add(filterBar, BorderLayout.NORTH);
        center.add(scroll,    BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        if (!accounts.isEmpty()) loadData(accounts);
    }

    private void loadData(List<Account> accounts) {
        model.setRowCount(0);
        int selIdx = accountCombo.getSelectedIndex();
        if (selIdx < 0 || accounts.isEmpty()) return;
        Account acc = accounts.get(selIdx);
        String typeFilter = "All Types".equals(typeCombo.getSelectedItem()) ? null : (String) typeCombo.getSelectedItem();
        List<Transaction> list = new TransactionDAO().getTransactionsByAccountId(acc.getAccountId(), typeFilter, null, null);
        for (Transaction t : list) {
            model.addRow(new Object[]{
                t.getTxnReference(),
                t.getTxnType(),
                String.format("%,.2f", t.getAmount().doubleValue()),
                String.format("%,.2f", t.getBalanceAfter().doubleValue()),
                t.getDescription(),
                t.getStatus(),
                t.getCreatedAt() != null ? t.getCreatedAt().toString().replace("T", " ") : "-"
            });
        }
    }

    private void styleTable(JTable t) {
        t.setBackground(CARD);
        t.setForeground(TEXT_P);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        t.setRowHeight(34);
        t.setShowGrid(false);
        t.setSelectionBackground(new Color(40, 50, 100));
        t.setSelectionForeground(Color.WHITE);
        t.getTableHeader().setBackground(new Color(22, 25, 50));
        t.getTableHeader().setForeground(new Color(120, 140, 200));
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        t.setIntercellSpacing(new Dimension(0, 2));
    }
}
