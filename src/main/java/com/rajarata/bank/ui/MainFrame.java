package com.rajarata.bank.ui;

import com.rajarata.bank.dao.AccountDAO;
import com.rajarata.bank.dao.AuditLogDAO;
import com.rajarata.bank.dao.LoanDAO;
import com.rajarata.bank.dao.TransactionDAO;
import com.rajarata.bank.models.Account;
import com.rajarata.bank.models.Transaction;
import com.rajarata.bank.models.User;
import com.rajarata.bank.ui.panels.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Main application frame — role-aware sidebar + content card switcher.
 */
public class MainFrame extends JFrame {

    private final User currentUser;
    private JPanel contentPanel;
    private CardLayout cardLayout;
    private JLabel notifCountLbl;

    private static final Color SIDEBAR_BG  = new Color(15, 20, 40);
    private static final Color SIDEBAR_SEL = new Color(15, 98, 254);
    private static final Color SIDEBAR_HOV = new Color(30, 40, 70);
    private static final Color TEXT_WHITE  = new Color(230, 230, 255);
    private static final Color TEXT_GRAY   = new Color(130, 140, 170);

    public MainFrame(User user) {
        this.currentUser = user;
        setTitle("Rajarata Digital Bank — " + user.getFullName());
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(buildSidebar(), BorderLayout.WEST);
        add(buildContent(), BorderLayout.CENTER);

        showPanel("dashboard");
    }

    // ----------------------------------------------------------------
    // SIDEBAR
    // ----------------------------------------------------------------
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(new EmptyBorder(0, 0, 0, 0));

        // Bank header
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(new EmptyBorder(25, 20, 20, 20));

        JLabel logo = new JLabel("🏦 Rajarata Bank");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(LEFT_ALIGNMENT);

        JLabel roleTag = new JLabel(currentUser.getRole());
        roleTag.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        roleTag.setForeground(SIDEBAR_SEL);
        roleTag.setAlignmentX(LEFT_ALIGNMENT);

        header.add(logo);
        header.add(Box.createRigidArea(new Dimension(0, 4)));
        header.add(roleTag);
        sidebar.add(header);

        // Divider
        JSeparator div = new JSeparator();
        div.setForeground(new Color(40, 50, 80));
        div.setMaximumSize(new Dimension(220, 1));
        sidebar.add(div);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));

        // Navigation items — per role
        sidebar.add(navBtn("📊  Dashboard",      "dashboard"));
        sidebar.add(navBtn("💳  My Accounts",    "accounts"));
        sidebar.add(navBtn("💸  Transfers",      "transfers"));
        sidebar.add(navBtn("📜  Transactions",   "transactions"));
        sidebar.add(navBtn("🏦  Loans",          "loans"));
        sidebar.add(navBtn("🧾  Bill Payments",  "bills"));
        sidebar.add(navBtn("📅  Statements",     "statements"));

        if (currentUser.isStaff() || currentUser.isAdmin()) {
            sidebar.add(sectionLabel("STAFF TOOLS"));
            sidebar.add(navBtn("✅  Loan Approvals", "loanapproval"));
            sidebar.add(navBtn("👥  User Accounts",  "usermgmt"));
        }
        if (currentUser.isAdmin()) {
            sidebar.add(sectionLabel("ADMIN"));
            sidebar.add(navBtn("🔍  Audit Log",    "auditlog"));
            sidebar.add(navBtn("📈  Reports",      "reports"));
        }

        // Notification + Logout at bottom
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(buildNotifBtn());
        sidebar.add(navBtn("👤  My Profile",       "profile"));
        sidebar.add(navBtn("🔓  Logout",           "logout"));

        return sidebar;
    }

    private JButton navBtn(String text, String panelId) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(220, 42));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(10, 22, 10, 10));
        btn.setBackground(SIDEBAR_BG);
        btn.setForeground(TEXT_WHITE);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(SIDEBAR_HOV); }
            public void mouseExited(java.awt.event.MouseEvent e)  { btn.setBackground(SIDEBAR_BG); }
        });
        btn.addActionListener(e -> {
            if ("logout".equals(panelId)) { doLogout(); return; }
            showPanel(panelId);
        });
        return btn;
    }

    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel("  " + text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 10));
        l.setForeground(TEXT_GRAY);
        l.setBorder(new EmptyBorder(14, 10, 6, 10));
        l.setMaximumSize(new Dimension(220, 30));
        return l;
    }

    private JPanel buildNotifBtn() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(220, 42));
        JButton btn = navBtn("🔔  Notifications", "notifications");
        notifCountLbl = new JLabel("  ");
        notifCountLbl.setForeground(new Color(255, 80, 80));
        notifCountLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        p.add(btn, BorderLayout.CENTER);
        p.add(notifCountLbl, BorderLayout.EAST);
        return p;
    }

    // ----------------------------------------------------------------
    // CONTENT
    // ----------------------------------------------------------------
    private JPanel buildContent() {
        cardLayout  = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        contentPanel.add(new DashboardPanel(currentUser, this), "dashboard");
        contentPanel.add(new AccountsPanel(currentUser), "accounts");
        contentPanel.add(new TransferPanel(currentUser), "transfers");
        contentPanel.add(new TransactionsPanel(currentUser), "transactions");
        contentPanel.add(new LoansPanel(currentUser), "loans");
        contentPanel.add(new BillPaymentPanel(currentUser), "bills");
        contentPanel.add(new StatementsPanel(currentUser), "statements");
        contentPanel.add(new NotificationsPanel(currentUser), "notifications");
        contentPanel.add(new ProfilePanel(currentUser), "profile");

        if (currentUser.isStaff() || currentUser.isAdmin()) {
            contentPanel.add(new LoanApprovalPanel(currentUser), "loanapproval");
            contentPanel.add(new UserMgmtPanel(currentUser), "usermgmt");
        }
        if (currentUser.isAdmin()) {
            contentPanel.add(new AuditLogPanel(currentUser), "auditlog");
            contentPanel.add(new ReportsPanel(currentUser), "reports");
        }
        return contentPanel;
    }

    public void showPanel(String name) {
        cardLayout.show(contentPanel, name);
        // Refresh notification count
        SwingWorker<Integer, Void> w = new SwingWorker<>() {
            protected Integer doInBackground() {
                return new com.rajarata.bank.dao.NotificationDAO().countUnread(currentUser.getUserId());
            }
            protected void done() {
                try {
                    int cnt = get();
                    notifCountLbl.setText(cnt > 0 ? " (" + cnt + ")" : "");
                } catch (Exception ignored) {}
            }
        };
        w.execute();
    }

    private void doLogout() {
        int ok = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?",
            "Logout Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (ok == JOptionPane.YES_OPTION) {
            new AuditLogDAO().log(currentUser.getUserId(), "LOGOUT", "User logged out", "SUCCESS");
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}