package com.rajarata.bank.ui.panels;

import com.rajarata.bank.models.Loan;
import com.rajarata.bank.models.User;
import com.rajarata.bank.service.LoanService;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class LoanApprovalPanel extends JPanel {

    private final User user;
    private final LoanService loanSvc = new LoanService();

    private JTable table;
    private DefaultTableModel model;
    private JComboBox<String> filterCombo;

    private static final Color BG    = new Color(20, 22, 40);
    private static final Color CARD  = new Color(28, 30, 55);
    private static final Color BRAND = new Color(15, 98, 254);
    private static final Color TEXT_P = new Color(230, 230, 255);
    private static final Color TEXT_S = new Color(130, 140, 170);
    private static final Color GREEN  = new Color(34, 197, 94);
    private static final Color RED    = new Color(239, 68, 68);
    private static final Color AMBER  = new Color(251, 146, 60);

    public LoanApprovalPanel(User user) {
        this.user = user;
        setBackground(BG);
        setLayout(new BorderLayout(0, 15));
        setBorder(new EmptyBorder(25, 25, 25, 25));
        build();
    }

    private void build() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("✅ Loan Approval Queue");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(TEXT_P);

        filterCombo = new JComboBox<>(new String[]{"PENDING", "ACTIVE", "REJECTED", "CLOSED", "ALL"});
        filterCombo.addActionListener(e -> refresh());
        JButton refreshBtn = new JButton("🔄 Refresh");
        refreshBtn.setBackground(BRAND); refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFocusPainted(false); refreshBtn.setBorderPainted(false);
        refreshBtn.addActionListener(e -> refresh());

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        controls.setOpaque(false);
        controls.add(new JLabel("Filter:")); controls.add(filterCombo); controls.add(refreshBtn);
        header.add(title, BorderLayout.WEST);
        header.add(controls, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        String[] cols = {"Loan #", "Customer", "Email", "Type", "Amount (Rs.)", "Rate %", "Term", "EMI (Rs.)", "Purpose", "Status", "Applied Date"};
        model = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        table = new JTable(model);
        styleTable(table);

        table.getColumnModel().getColumn(9).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                String s = String.valueOf(val);
                setForeground("ACTIVE".equals(s) ? GREEN : "REJECTED".equals(s) ? RED : "PENDING".equals(s) ? AMBER : TEXT_P);
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.getBorder();
        add(scroll, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        actions.setBackground(CARD);
        actions.setBorder(new CompoundBorder(new LineBorder(new Color(40,45,75)), new EmptyBorder(5,10,5,10)));

        JButton approveBtn = new JButton("✓ Approve");
        JButton rejectBtn  = new JButton("✗ Reject");
        JButton detailBtn  = new JButton("🔍 Details");

        approveBtn.setBackground(GREEN); approveBtn.setForeground(Color.WHITE); approveBtn.setFocusPainted(false); approveBtn.setBorderPainted(false);
        rejectBtn.setBackground(RED);   rejectBtn.setForeground(Color.WHITE);  rejectBtn.setFocusPainted(false);  rejectBtn.setBorderPainted(false);
        detailBtn.setBackground(new Color(30,40,70)); detailBtn.setForeground(TEXT_P); detailBtn.setFocusPainted(false); detailBtn.setBorderPainted(false);

        approveBtn.addActionListener(e -> processLoan("APPROVE"));
        rejectBtn.addActionListener(e  -> processLoan("REJECT"));
        detailBtn.addActionListener(e  -> showDetails());

        actions.add(approveBtn); actions.add(rejectBtn); actions.add(detailBtn);
        add(actions, BorderLayout.SOUTH);
        refresh();
    }

    void refresh() {
        model.setRowCount(0);
        String filter = (String) filterCombo.getSelectedItem();
        List<Loan> loans = "ALL".equals(filter) ? loanSvc.getAllLoans() : loanSvc.getAllLoans().stream()
            .filter(l -> filter.equals(l.getStatus())).toList();
        for (Loan l : loans) {
            model.addRow(new Object[]{
                l.getLoanId(), l.getCustomerName(), l.getCustomerEmail(),
                l.getLoanType(),
                String.format("%,.2f", l.getPrincipal().doubleValue()),
                l.getInterestRate(),
                l.getTermMonths() + " mo",
                String.format("%,.2f", l.getMonthlyEmi().doubleValue()),
                l.getPurpose(),
                l.getStatus(),
                l.getAppliedDate() != null ? l.getAppliedDate().toLocalDate().toString() : "-"
            });
        }
    }

    private void processLoan(String decision) {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a loan first."); return; }
        int loanId = (int) model.getValueAt(row, 0);
        String status = (String) model.getValueAt(row, 9);
        if (!"PENDING".equals(status)) { JOptionPane.showMessageDialog(this, "Only PENDING loans can be processed."); return; }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to " + decision + " Loan #" + loanId + "?",
            "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        String res = loanSvc.processLoan(loanId, decision, user.getUserId());
        if ("SUCCESS".equals(res)) {
            JOptionPane.showMessageDialog(this, "Loan " + decision + "D successfully.", "Done", JOptionPane.INFORMATION_MESSAGE);
            refresh();
        } else {
            JOptionPane.showMessageDialog(this, res, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showDetails() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a loan first."); return; }
        StringBuilder sb = new StringBuilder();
        String[] cols = {"Loan #", "Customer", "Email", "Type", "Amount", "Rate", "Term", "EMI", "Purpose", "Status", "Applied"};
        for (int i = 0; i < cols.length; i++)
            sb.append(cols[i]).append(": ").append(model.getValueAt(row, i)).append("\n");
        JOptionPane.showMessageDialog(this, sb.toString(), "Loan Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private void styleTable(JTable t) {
        t.setBackground(CARD); t.setForeground(TEXT_P);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 12)); t.setRowHeight(34); t.setShowGrid(false);
        t.setSelectionBackground(new Color(40,50,100)); t.setSelectionForeground(Color.WHITE);
        t.getTableHeader().setBackground(new Color(22,25,50)); t.getTableHeader().setForeground(new Color(120,140,200));
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
    }
}
