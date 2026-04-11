package com.rajarata.bank.ui.panels;

import com.rajarata.bank.dao.AccountDAO;
import com.rajarata.bank.dao.LoanDAO;
import com.rajarata.bank.dao.NotificationDAO;
import com.rajarata.bank.dao.TransactionDAO;
import com.rajarata.bank.models.Account;
import com.rajarata.bank.models.Notification;
import com.rajarata.bank.models.Transaction;
import com.rajarata.bank.models.User;
import com.rajarata.bank.ui.MainFrame;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

/**
 * Dashboard Panel — overview cards: total balance, account count, recent transactions,
 * unread notifications. Responsive to role.
 */
public class DashboardPanel extends JPanel {

    private final User      user;
    private final MainFrame main;

    private static final Color BG      = new Color(20, 22, 40);
    private static final Color CARD_BG = new Color(28, 30, 55);
    private static final Color BRAND   = new Color(15, 98, 254);
    private static final Color GREEN   = new Color(34, 197, 94);
    private static final Color AMBER   = new Color(251, 146, 60);
    private static final Color TEXT_P  = new Color(230, 230, 255);
    private static final Color TEXT_S  = new Color(130, 140, 170);

    public DashboardPanel(User user, MainFrame main) {
        this.user = user;
        this.main = main;
        setBackground(BG);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(30, 30, 30, 30));
        build();
    }

    private void build() {
        removeAll();

        // Title bar
        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setOpaque(false);
        JLabel title = new JLabel("Welcome back, " + user.getFullName() + " 👋");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(TEXT_P);
        JLabel sub = new JLabel("Here's your financial overview");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(TEXT_S);
        JPanel tf = new JPanel();
        tf.setOpaque(false);
        tf.setLayout(new BoxLayout(tf, BoxLayout.Y_AXIS));
        tf.add(title); tf.add(sub);
        titleBar.add(tf, BorderLayout.WEST);
        add(titleBar, BorderLayout.NORTH);

        // Main content scroll
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        // --- Summary cards row ---
        JPanel cards = new JPanel(new GridLayout(1, 3, 20, 0));
        cards.setOpaque(false);
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        List<Account> accounts = new AccountDAO().getAccountsByUserId(user.getUserId());
        double totalBal = accounts.stream().mapToDouble(a -> a.getBalance().doubleValue()).sum();
        int pendingLoans = new LoanDAO().getLoansByUserId(user.getUserId())
            .stream().filter(l -> "PENDING".equals(l.getStatus()) || "ACTIVE".equals(l.getStatus())).mapToInt(l -> 1).sum();
        int unread = new NotificationDAO().countUnread(user.getUserId());

        cards.add(buildSummaryCard("Total Balance",    "Rs. " + String.format("%,.2f", totalBal), BRAND, "💰"));
        cards.add(buildSummaryCard("Active Accounts",  String.valueOf(accounts.size()),            GREEN, "💳"));
        cards.add(buildSummaryCard("Active Loans",     String.valueOf(pendingLoans),               AMBER, "📋"));

        body.add(Box.createRigidArea(new Dimension(0, 20)));
        body.add(cards);
        body.add(Box.createRigidArea(new Dimension(0, 30)));

        // --- My Accounts row ---
        JLabel accTitle = sectionLabel("My Accounts");
        body.add(accTitle);
        body.add(Box.createRigidArea(new Dimension(0, 10)));

        if (accounts.isEmpty()) {
            JLabel noAcc = new JLabel("  No accounts yet. Open an account from the 'My Accounts' section.");
            noAcc.setForeground(TEXT_S);
            body.add(noAcc);
        } else {
            JPanel accRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
            accRow.setOpaque(false);
            for (Account a : accounts) accRow.add(buildAccCard(a));
            body.add(accRow);
        }

        body.add(Box.createRigidArea(new Dimension(0, 30)));

        // --- Recent Transactions ---
        JLabel txnTitle = sectionLabel("Recent Transactions");
        body.add(txnTitle);
        body.add(Box.createRigidArea(new Dimension(0, 10)));

        if (!accounts.isEmpty()) {
            // Fetch from first account
            Account first = accounts.get(0);
            List<Transaction> recent = new TransactionDAO().getTransactionsByAccountId(first.getAccountId());
            int limit = Math.min(5, recent.size());
            for (int i = 0; i < limit; i++) body.add(buildTxnRow(recent.get(i)));
            if (recent.isEmpty()) {
                JLabel noTxn = new JLabel("  No transactions yet.");
                noTxn.setForeground(TEXT_S);
                body.add(noTxn);
            }
        }

        // --- Notifications ---
        if (unread > 0) {
            body.add(Box.createRigidArea(new Dimension(0, 20)));
            body.add(sectionLabel("🔔 Unread Notifications (" + unread + ")"));
            body.add(Box.createRigidArea(new Dimension(0, 6)));
            List<Notification> notifs = new NotificationDAO().getByUserId(user.getUserId());
            int lim = Math.min(3, notifs.size());
            for (int i = 0; i < lim; i++) {
                Notification n = notifs.get(i);
                if (!n.isRead()) body.add(buildNotifRow(n));
            }
        }

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        add(scroll, BorderLayout.CENTER);
        revalidate(); repaint();
    }

    // ---- Card builders ----
    private JPanel buildSummaryCard(String label, String value, Color accent, String icon) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(CARD_BG);
        card.setBorder(new CompoundBorder(
            new LineBorder(accent.darker(), 1),
            new EmptyBorder(18, 20, 18, 20)));

        JLabel iconLbl = new JLabel(icon);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        JLabel valLbl = new JLabel(value);
        valLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valLbl.setForeground(accent);
        JLabel desc = new JLabel(label);
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        desc.setForeground(TEXT_S);

        JPanel txt = new JPanel();
        txt.setOpaque(false);
        txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));
        txt.add(valLbl); txt.add(desc);

        card.add(iconLbl, BorderLayout.WEST);
        card.add(txt,     BorderLayout.CENTER);
        return card;
    }

    private JPanel buildAccCard(Account acc) {
        JPanel card = new JPanel(new GridLayout(4, 1, 0, 4));
        card.setBackground(CARD_BG);
        card.setBorder(new CompoundBorder(new LineBorder(BRAND, 1), new EmptyBorder(14, 16, 14, 16)));
        card.setPreferredSize(new Dimension(220, 110));

        JLabel type = new JLabel(acc.getAccountType());
        type.setFont(new Font("Segoe UI", Font.BOLD, 13));
        type.setForeground(BRAND);

        JLabel num = new JLabel(acc.getAccountNumber());
        num.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        num.setForeground(TEXT_S);

        JLabel bal = new JLabel("Rs. " + String.format("%,.2f", acc.getBalance().doubleValue()));
        bal.setFont(new Font("Segoe UI", Font.BOLD, 16));
        bal.setForeground(TEXT_P);

        JLabel status = new JLabel(acc.getStatus());
        status.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        status.setForeground("ACTIVE".equals(acc.getStatus()) ? GREEN : AMBER);

        card.add(type); card.add(num); card.add(bal); card.add(status);
        return card;
    }

    private JPanel buildTxnRow(Transaction t) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(CARD_BG);
        row.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, new Color(40, 45, 70)), new EmptyBorder(10, 16, 10, 16)));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        String typeIcon = t.getTxnType().contains("IN") || "DEPOSIT".equals(t.getTxnType()) || "LOAN_DISBURSEMENT".equals(t.getTxnType()) ? "↑" : "↓";
        boolean isCredit = typeIcon.equals("↑");
        Color amtColor = isCredit ? GREEN : new Color(239, 68, 68);

        JLabel desc = new JLabel(typeIcon + "  " + t.getTxnType().replace("_", " ") + " — " + (t.getDescription() != null ? t.getDescription() : ""));
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        desc.setForeground(TEXT_P);

        JLabel amt = new JLabel((isCredit ? "+" : "-") + "Rs. " + String.format("%,.2f", t.getAmount().doubleValue()));
        amt.setFont(new Font("Segoe UI", Font.BOLD, 12));
        amt.setForeground(amtColor);

        row.add(desc, BorderLayout.WEST);
        row.add(amt,  BorderLayout.EAST);
        return row;
    }

    private JPanel buildNotifRow(Notification n) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(new Color(25, 35, 60));
        row.setBorder(new CompoundBorder(new LineBorder(new Color(15, 98, 254, 60), 1), new EmptyBorder(8, 14, 8, 14)));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        JLabel title = new JLabel("🔔 " + n.getTitle());
        title.setFont(new Font("Segoe UI", Font.BOLD, 12));
        title.setForeground(TEXT_P);

        JLabel msg = new JLabel("<html>" + n.getMessage() + "</html>");
        msg.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        msg.setForeground(TEXT_S);

        JPanel txt = new JPanel();
        txt.setOpaque(false);
        txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));
        txt.add(title); txt.add(msg);

        row.add(txt, BorderLayout.CENTER);
        return row;
    }

    private JLabel sectionLabel(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("Segoe UI", Font.BOLD, 15));
        l.setForeground(TEXT_P);
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));
        return l;
    }
}
