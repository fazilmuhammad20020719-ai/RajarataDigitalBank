package com.rajarata.bank.ui.panels;

import com.rajarata.bank.dao.AuditLogDAO;
import com.rajarata.bank.models.AuditLog;
import com.rajarata.bank.models.User;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class AuditLogPanel extends JPanel {

    private final User user;
    private final AuditLogDAO dao = new AuditLogDAO();
    private JTable table;
    private DefaultTableModel model;
    private JComboBox<String> statusFilter;

    private static final Color BG    = new Color(20, 22, 40);
    private static final Color CARD  = new Color(28, 30, 55);
    private static final Color BRAND = new Color(15, 98, 254);
    private static final Color TEXT_P = new Color(230, 230, 255);
    private static final Color TEXT_S = new Color(130, 140, 170);
    private static final Color GREEN  = new Color(34, 197, 94);
    private static final Color RED    = new Color(239, 68, 68);
    private static final Color AMBER  = new Color(251, 146, 60);

    public AuditLogPanel(User user) {
        this.user = user;
        setBackground(BG);
        setLayout(new BorderLayout(0, 15));
        setBorder(new EmptyBorder(25, 25, 25, 25));
        build();
    }

    private void build() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("🔍 System Audit Log");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(TEXT_P);

        statusFilter = new JComboBox<>(new String[]{"ALL", "SUCCESS", "FAILURE", "WARNING"});
        JButton filterBtn = new JButton("Filter");
        filterBtn.setBackground(BRAND); filterBtn.setForeground(Color.WHITE);
        filterBtn.setFocusPainted(false); filterBtn.setBorderPainted(false);
        filterBtn.addActionListener(e -> refresh());

        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        ctrl.setOpaque(false);
        ctrl.add(new JLabel("Status:")); ctrl.add(statusFilter); ctrl.add(filterBtn);
        header.add(title, BorderLayout.WEST);
        header.add(ctrl, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        String[] cols = {"Log ID", "User ID", "Action", "Details", "Status", "Timestamp"};
        model = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        table = new JTable(model);
        styleTable(table);

        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                String s = String.valueOf(val);
                setForeground("SUCCESS".equals(s) ? GREEN : "FAILURE".equals(s) ? RED : AMBER);
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        add(scroll, BorderLayout.CENTER);
        refresh();
    }

    void refresh() {
        model.setRowCount(0);
        String sf = (String) statusFilter.getSelectedItem();
        List<AuditLog> logs = dao.getAll(null, null, "ALL".equals(sf) ? null : sf);
        for (AuditLog l : logs) {
            model.addRow(new Object[]{
                l.getLogId(), l.getUserId(), l.getAction(), l.getDetails(), l.getStatus(),
                l.getLoggedAt() != null ? l.getLoggedAt().toString().replace("T", " ") : "-"
            });
        }
    }

    private void styleTable(JTable t) {
        t.setBackground(CARD); t.setForeground(TEXT_P);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 12)); t.setRowHeight(32); t.setShowGrid(false);
        t.setSelectionBackground(new Color(40,50,100)); t.setSelectionForeground(Color.WHITE);
        t.getTableHeader().setBackground(new Color(22,25,50)); t.getTableHeader().setForeground(new Color(120,140,200));
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
    }
}
