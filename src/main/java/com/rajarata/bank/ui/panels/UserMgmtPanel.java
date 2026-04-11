package com.rajarata.bank.ui.panels;

import com.rajarata.bank.dao.UserDAO;
import com.rajarata.bank.models.User;
import com.rajarata.bank.service.AuthService;
import org.mindrot.jbcrypt.BCrypt;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class UserMgmtPanel extends JPanel {

    private final User currentUser;
    private final UserDAO userDAO = new UserDAO();
    private JTable table;
    private DefaultTableModel model;

    private static final Color BG    = new Color(20, 22, 40);
    private static final Color CARD  = new Color(28, 30, 55);
    private static final Color BRAND = new Color(15, 98, 254);
    private static final Color TEXT_P = new Color(230, 230, 255);
    private static final Color TEXT_S = new Color(130, 140, 170);
    private static final Color GREEN  = new Color(34, 197, 94);
    private static final Color RED    = new Color(239, 68, 68);

    public UserMgmtPanel(User user) {
        this.currentUser = user;
        setBackground(BG);
        setLayout(new BorderLayout(0, 15));
        setBorder(new EmptyBorder(25, 25, 25, 25));
        build();
    }

    private void build() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("👥 User Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(TEXT_P);
        JButton refreshBtn = new JButton("🔄 Refresh");
        refreshBtn.setBackground(BRAND); refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFocusPainted(false); refreshBtn.setBorderPainted(false);
        refreshBtn.addActionListener(e -> refresh());
        header.add(title, BorderLayout.WEST);
        header.add(refreshBtn, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        String[] cols = {"User ID", "Full Name", "Email", "Phone", "NIC", "Role", "Status", "Registered"};
        model = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        table = new JTable(model);
        styleTable(table);

        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setForeground("Active".equals(val) ? GREEN : RED);
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        add(scroll, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        actions.setBackground(CARD);
        actions.setBorder(new CompoundBorder(new LineBorder(new Color(40,45,75)), new EmptyBorder(5,10,5,10)));

        JButton activateBtn    = new JButton("✓ Activate");
        JButton deactivateBtn  = new JButton("✗ Deactivate");
        JButton addStaffBtn    = new JButton("+ Add Staff");

        activateBtn.setBackground(GREEN);   activateBtn.setForeground(Color.WHITE); activateBtn.setFocusPainted(false); activateBtn.setBorderPainted(false);
        deactivateBtn.setBackground(RED);   deactivateBtn.setForeground(Color.WHITE); deactivateBtn.setFocusPainted(false); deactivateBtn.setBorderPainted(false);
        addStaffBtn.setBackground(BRAND);   addStaffBtn.setForeground(Color.WHITE); addStaffBtn.setFocusPainted(false); addStaffBtn.setBorderPainted(false);

        activateBtn.addActionListener(e   -> setActive(true));
        deactivateBtn.addActionListener(e -> setActive(false));
        if (currentUser.isAdmin()) addStaffBtn.addActionListener(e -> addStaff());

        actions.add(activateBtn); actions.add(deactivateBtn);
        if (currentUser.isAdmin()) actions.add(addStaffBtn);
        add(actions, BorderLayout.SOUTH);
        refresh();
    }

    void refresh() {
        model.setRowCount(0);
        for (User u : userDAO.getAllUsers()) {
            model.addRow(new Object[]{
                u.getUserId(), u.getFullName(), u.getEmail(),
                u.getPhone(), u.getNic(), u.getRole(),
                u.isActive() ? "Active" : "Inactive",
                u.getCreatedAt() != null ? u.getCreatedAt().toLocalDate().toString() : "-"
            });
        }
    }

    private void setActive(boolean active) {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a user first."); return; }
        int uid = (int) model.getValueAt(row, 0);
        if (uid == currentUser.getUserId()) { JOptionPane.showMessageDialog(this, "Cannot change your own status."); return; }
        if (userDAO.setUserActive(uid, active)) {
            JOptionPane.showMessageDialog(this, "User status updated.", "Done", JOptionPane.INFORMATION_MESSAGE);
            refresh();
        }
    }

    private void addStaff() {
        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this), "Create Staff Account", java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(400, 380);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(6, 2, 10, 12));
        form.setBorder(new EmptyBorder(20, 25, 10, 25));
        JTextField nameF = new JTextField(), emailF = new JTextField(), phoneF = new JTextField(), nicF = new JTextField();
        JPasswordField passF = new JPasswordField();
        form.add(new JLabel("Full Name:"));  form.add(nameF);
        form.add(new JLabel("Email:"));      form.add(emailF);
        form.add(new JLabel("Phone:"));      form.add(phoneF);
        form.add(new JLabel("NIC:"));        form.add(nicF);
        form.add(new JLabel("Password:"));   form.add(passF);

        JButton ok = new JButton("Create Staff");
        ok.setBackground(BRAND); ok.setForeground(Color.WHITE); ok.setFocusPainted(false); ok.setBorderPainted(false);
        ok.addActionListener(ev -> {
            String pass = new String(passF.getPassword());
            if (!new AuthService().isPasswordStrong(pass)) {
                JOptionPane.showMessageDialog(dlg, "Password too weak."); return;
            }
            User u = new User();
            u.setFullName(nameF.getText().trim()); u.setEmail(emailF.getText().trim());
            u.setPhone(phoneF.getText().trim()); u.setNic(nicF.getText().trim());
            u.setPasswordHash(BCrypt.hashpw(pass, BCrypt.gensalt(12)));
            if (userDAO.createStaff(u)) {
                JOptionPane.showMessageDialog(dlg, "Staff account created.", "Success", JOptionPane.INFORMATION_MESSAGE);
                dlg.dispose(); refresh();
            } else {
                JOptionPane.showMessageDialog(dlg, "Failed (email may exist).", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        JPanel btn = new JPanel(); btn.add(ok);
        dlg.add(form, BorderLayout.CENTER);
        dlg.add(btn, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void styleTable(JTable t) {
        t.setBackground(CARD); t.setForeground(TEXT_P);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 12)); t.setRowHeight(34); t.setShowGrid(false);
        t.setSelectionBackground(new Color(40,50,100)); t.setSelectionForeground(Color.WHITE);
        t.getTableHeader().setBackground(new Color(22,25,50)); t.getTableHeader().setForeground(new Color(120,140,200));
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
    }
}
