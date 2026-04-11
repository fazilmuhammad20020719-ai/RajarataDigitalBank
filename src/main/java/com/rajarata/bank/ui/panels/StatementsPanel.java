package com.rajarata.bank.ui.panels;

import com.rajarata.bank.dao.AccountDAO;
import com.rajarata.bank.models.Account;
import com.rajarata.bank.models.Transaction;
import com.rajarata.bank.models.User;
import com.rajarata.bank.service.BankingService;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class StatementsPanel extends JPanel {

    private final User user;
    private final BankingService bankSvc = new BankingService();

    private JComboBox<String> accountCombo, monthCombo, yearCombo;
    private JTable table;
    private DefaultTableModel model;
    private JLabel openingBalLbl, closingBalLbl, interestLbl;

    private static final Color BG    = new Color(20, 22, 40);
    private static final Color CARD  = new Color(28, 30, 55);
    private static final Color BRAND = new Color(15, 98, 254);
    private static final Color TEXT_P = new Color(230, 230, 255);
    private static final Color TEXT_S = new Color(130, 140, 170);
    private static final Color GREEN  = new Color(34, 197, 94);
    private static final Color RED    = new Color(239, 68, 68);

    public StatementsPanel(User user) {
        this.user = user;
        setBackground(BG);
        setLayout(new BorderLayout(0, 15));
        setBorder(new EmptyBorder(25, 25, 25, 25));
        build();
    }

    private void build() {
        JLabel title = new JLabel("📅 Monthly Account Statement");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(TEXT_P);
        add(title, BorderLayout.NORTH);

        // Filter
        List<Account> accounts = new AccountDAO().getAccountsByUserId(user.getUserId());
        String[] accArr = accounts.stream()
            .map(a -> a.getAccountNumber() + " [" + a.getAccountType() + "]")
            .toArray(String[]::new);
        accountCombo = new JComboBox<>(accArr.length > 0 ? accArr : new String[]{"No Accounts"});

        String[] months = {"January","February","March","April","May","June","July","August","September","October","November","December"};
        monthCombo = new JComboBox<>(months);
        monthCombo.setSelectedIndex(LocalDate.now().getMonthValue() - 1);

        int curYear = LocalDate.now().getYear();
        String[] years = new String[5];
        for (int i = 0; i < 5; i++) years[i] = String.valueOf(curYear - i);
        yearCombo = new JComboBox<>(years);

        JButton genBtn = new JButton("Generate Statement");
        genBtn.setBackground(BRAND); genBtn.setForeground(Color.WHITE);
        genBtn.setFocusPainted(false); genBtn.setBorderPainted(false);
        genBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        genBtn.addActionListener(e -> generateStatement(accounts));

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filter.setBackground(CARD);
        filter.setBorder(new CompoundBorder(new LineBorder(new Color(40,45,75)), new EmptyBorder(8,12,8,12)));
        filter.add(new JLabel("Account:")); filter.add(accountCombo);
        filter.add(new JLabel("Month:"))   ; filter.add(monthCombo);
        filter.add(new JLabel("Year:"))    ; filter.add(yearCombo);
        filter.add(genBtn);

        // Summary cards
        JPanel summary = new JPanel(new GridLayout(1, 3, 15, 0));
        summary.setOpaque(false);
        openingBalLbl = sumCard("Opening Balance", "–");
        closingBalLbl = sumCard("Closing Balance", "–");
        interestLbl   = sumCard("Interest Earned", "–");
        summary.add(openingBalLbl.getParent());
        summary.add(closingBalLbl.getParent());
        summary.add(interestLbl.getParent());

        // Table
        String[] cols = {"Date", "Reference", "Type", "Credit (Rs.)", "Debit (Rs.)", "Balance (Rs.)", "Description"};
        model = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        table = new JTable(model);
        styleTable(table);

        JScrollPane scroll = new JScrollPane(table);
        scroll.getBorder();

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);
        center.add(summary, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);

        add(filter, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }

    private void generateStatement(List<Account> accounts) {
        int accIdx = accountCombo.getSelectedIndex();
        if (accIdx < 0 || accounts.isEmpty()) return;
        Account acc = accounts.get(accIdx);
        int month = monthCombo.getSelectedIndex() + 1;
        int year  = Integer.parseInt((String) yearCombo.getSelectedItem());

        List<Transaction> stmts = bankSvc.getMonthlyStatement(acc.getAccountId(), year, month);
        model.setRowCount(0);

        BigDecimal credits = BigDecimal.ZERO, debits = BigDecimal.ZERO;
        for (Transaction t : stmts) {
            boolean isCredit = t.getTxnType().contains("IN") || "DEPOSIT".equals(t.getTxnType())
                || "LOAN_DISBURSEMENT".equals(t.getTxnType()) || "INTEREST".equals(t.getTxnType());
            String cr = isCredit  ? String.format("%,.2f", t.getAmount().doubleValue()) : "";
            String dr = !isCredit ? String.format("%,.2f", t.getAmount().doubleValue()) : "";
            if (isCredit) credits = credits.add(t.getAmount());
            else debits = debits.add(t.getAmount());

            model.addRow(new Object[]{
                t.getCreatedAt() != null ? t.getCreatedAt().toLocalDate().toString() : "-",
                t.getTxnReference(), t.getTxnType(), cr, dr,
                String.format("%,.2f", t.getBalanceAfter().doubleValue()),
                t.getDescription()
            });
        }

        // Update summary labels
        BigDecimal openingBal = stmts.isEmpty() ? acc.getBalance() :
            stmts.get(stmts.size()-1).getBalanceAfter();  // oldest first = last in DESC list
        BigDecimal closingBal = stmts.isEmpty() ? acc.getBalance() : stmts.get(0).getBalanceAfter();
        BigDecimal interest = acc.getInterestRate() != null
            ? closingBal.multiply(acc.getInterestRate()).divide(BigDecimal.valueOf(1200))
            : BigDecimal.ZERO;

        openingBalLbl.setText("Rs. " + String.format("%,.2f", openingBal.doubleValue()));
        closingBalLbl.setText("Rs. " + String.format("%,.2f", closingBal.doubleValue()));
        interestLbl.setText("Rs. " + String.format("%,.2f", interest.setScale(2, java.math.RoundingMode.HALF_UP).doubleValue()));
    }

    private JLabel sumCard(String title, String value) {
        JPanel card = new JPanel(new GridLayout(2, 1, 0, 4));
        card.setBackground(CARD);
        card.setBorder(new CompoundBorder(new LineBorder(new Color(40,45,75)), new EmptyBorder(14,18,14,18)));
        JLabel t = new JLabel(title); t.setFont(new Font("Segoe UI", Font.PLAIN, 11)); t.setForeground(TEXT_S);
        JLabel v = new JLabel(value); v.setFont(new Font("Segoe UI", Font.BOLD, 16)); v.setForeground(BRAND);
        card.add(t); card.add(v);
        // Wrap in a holder so parent hierarchy is correct
        JPanel holder = new JPanel(new BorderLayout()); holder.setOpaque(false); holder.add(card);
        return v;
    }

    private void styleTable(JTable t) {
        t.setBackground(CARD); t.setForeground(TEXT_P);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 12)); t.setRowHeight(32); t.setShowGrid(false);
        t.setSelectionBackground(new Color(40,50,100)); t.setSelectionForeground(Color.WHITE);
        t.getTableHeader().setBackground(new Color(22,25,50)); t.getTableHeader().setForeground(new Color(120,140,200));
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
    }
}
