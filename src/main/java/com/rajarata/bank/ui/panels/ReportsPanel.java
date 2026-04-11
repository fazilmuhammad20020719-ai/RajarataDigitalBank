package com.rajarata.bank.ui.panels;

import com.rajarata.bank.dao.AccountDAO;
import com.rajarata.bank.dao.AuditLogDAO;
import com.rajarata.bank.dao.LoanDAO;
import com.rajarata.bank.dao.TransactionDAO;
import com.rajarata.bank.dao.UserDAO;
import com.rajarata.bank.models.Account;
import com.rajarata.bank.models.User;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

public class ReportsPanel extends JPanel {

    private final User user;

    private static final Color BG    = new Color(20, 22, 40);
    private static final Color CARD  = new Color(28, 30, 55);
    private static final Color BRAND = new Color(15, 98, 254);
    private static final Color TEXT_P = new Color(230, 230, 255);
    private static final Color TEXT_S = new Color(130, 140, 170);
    private static final Color GREEN  = new Color(34, 197, 94);
    private static final Color AMBER  = new Color(251, 146, 60);
    private static final Color RED    = new Color(239, 68, 68);

    public ReportsPanel(User user) {
        this.user = user;
        setBackground(BG);
        setLayout(new BorderLayout(0, 20));
        setBorder(new EmptyBorder(30, 30, 30, 30));
        build();
    }

    private void build() {
        JLabel title = new JLabel("📈 Compliance Reports & System Overview");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(TEXT_P);
        add(title, BorderLayout.NORTH);

        // Gather stats
        UserDAO uDao = new UserDAO();
        AccountDAO aDao = new AccountDAO();
        LoanDAO lDao = new LoanDAO();
        AuditLogDAO alDao = new AuditLogDAO();

        List<User>    allUsers    = uDao.getAllUsers();
        List<Account> allAccounts = aDao.getAllAccounts();

        long totalCustomers   = allUsers.stream().filter(u -> "CUSTOMER".equalsIgnoreCase(u.getRole())).count();
        long totalStaff       = allUsers.stream().filter(u -> "STAFF".equalsIgnoreCase(u.getRole())).count();
        double totalDeposits  = allAccounts.stream().mapToDouble(a -> a.getBalance().doubleValue()).sum();
        long activeAccounts   = allAccounts.stream().filter(a -> "ACTIVE".equals(a.getStatus())).count();

        long pendingLoans     = lDao.getLoansByStatus("PENDING").size();
        long activeLoans      = lDao.getLoansByStatus("ACTIVE").size();
        long failedAuditLogs  = alDao.countByStatus("FAILURE");
        long warningAuditLogs = alDao.countByStatus("WARNING");

        // Stats grid
        JPanel grid = new JPanel(new GridLayout(2, 4, 20, 20));
        grid.setOpaque(false);
        grid.add(statCard("Total Customers",    String.valueOf(totalCustomers),   BRAND));
        grid.add(statCard("Total Staff",         String.valueOf(totalStaff),       BRAND));
        grid.add(statCard("Active Accounts",     String.valueOf(activeAccounts),   GREEN));
        grid.add(statCard("Total Deposits",      "Rs. " + String.format("%,.0f", totalDeposits), GREEN));
        grid.add(statCard("Pending Loans",       String.valueOf(pendingLoans),     AMBER));
        grid.add(statCard("Active Loans",        String.valueOf(activeLoans),      AMBER));
        grid.add(statCard("Failed Operations",   String.valueOf(failedAuditLogs),  RED));
        grid.add(statCard("Security Warnings",   String.valueOf(warningAuditLogs), RED));

        // Account breakdown by type
        JTextArea breakdown = new JTextArea();
        breakdown.setEditable(false);
        breakdown.setFont(new Font("Segoe UI Mono", Font.PLAIN, 13));
        breakdown.setBackground(CARD);
        breakdown.setForeground(TEXT_P);
        breakdown.setBorder(new EmptyBorder(15, 15, 15, 15));

        StringBuilder sb = new StringBuilder();
        sb.append("ACCOUNT TYPE BREAKDOWN\n");
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        String[] types = {"SAVINGS", "CHECKING", "STUDENT", "FIXED_DEPOSIT"};
        for (String type : types) {
            long count = allAccounts.stream().filter(a -> type.equals(a.getAccountType())).count();
            double total = allAccounts.stream().filter(a -> type.equals(a.getAccountType()))
                .mapToDouble(a -> a.getBalance().doubleValue()).sum();
            sb.append(String.format("%-18s %3d accounts    Rs. %,.2f%n", type, count, total));
        }
        sb.append("\nLOAN TYPE SUMMARY\n");
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        String[] loanTypes = {"PERSONAL","HOME","VEHICLE","EDUCATION","BUSINESS"};
        for (String lt : loanTypes) {
            long cnt = lDao.getAllLoans().stream().filter(l -> lt.equals(l.getLoanType())).count();
            if (cnt > 0) sb.append(String.format("%-14s %3d applications%n", lt, cnt));
        }
        breakdown.setText(sb.toString());

        JScrollPane scroll = new JScrollPane(breakdown);
        scroll.setBorder(new LineBorder(new Color(40,45,75)));

        JPanel center = new JPanel(new BorderLayout(0, 20));
        center.setOpaque(false);
        center.add(grid, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private JPanel statCard(String label, String value, Color accent) {
        JPanel card = new JPanel(new GridLayout(2, 1, 0, 6));
        card.setBackground(CARD);
        card.setBorder(new CompoundBorder(new LineBorder(accent.darker(), 1), new EmptyBorder(18, 20, 18, 20)));
        JLabel val = new JLabel(value); val.setFont(new Font("Segoe UI", Font.BOLD, 20)); val.setForeground(accent);
        JLabel lbl = new JLabel(label); lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11)); lbl.setForeground(TEXT_S);
        card.add(val); card.add(lbl);
        return card;
    }
}
