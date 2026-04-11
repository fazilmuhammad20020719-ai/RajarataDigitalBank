package com.rajarata.bank.ui.panels;

import com.rajarata.bank.dao.NotificationDAO;
import com.rajarata.bank.models.Notification;
import com.rajarata.bank.models.User;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

public class NotificationsPanel extends JPanel {

    private final User user;
    private final NotificationDAO dao = new NotificationDAO();
    private JPanel listPanel;

    private static final Color BG    = new Color(20, 22, 40);
    private static final Color CARD  = new Color(28, 30, 55);
    private static final Color BRAND = new Color(15, 98, 254);
    private static final Color TEXT_P = new Color(230, 230, 255);
    private static final Color TEXT_S = new Color(130, 140, 170);

    public NotificationsPanel(User user) {
        this.user = user;
        setBackground(BG);
        setLayout(new BorderLayout(0, 15));
        setBorder(new EmptyBorder(25, 25, 25, 25));
        build();
    }

    private void build() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("🔔 Notifications");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(TEXT_P);
        JButton markBtn = new JButton("Mark All as Read");
        markBtn.setBackground(new Color(30,40,70)); markBtn.setForeground(TEXT_P);
        markBtn.setFocusPainted(false); markBtn.setBorderPainted(false);
        markBtn.addActionListener(e -> { dao.markAllRead(user.getUserId()); refresh(); });
        header.add(title, BorderLayout.WEST);
        header.add(markBtn, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        listPanel = new JPanel();
        listPanel.setOpaque(false);
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        add(scroll, BorderLayout.CENTER);
        refresh();
    }

    void refresh() {
        listPanel.removeAll();
        List<Notification> list = dao.getByUserId(user.getUserId());
        if (list.isEmpty()) {
            JLabel empty = new JLabel("No notifications yet.");
            empty.setForeground(TEXT_S);
            empty.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            empty.setAlignmentX(LEFT_ALIGNMENT);
            listPanel.add(empty);
        }
        for (Notification n : list) {
            JPanel row = new JPanel(new BorderLayout(15, 0));
            row.setBackground(n.isRead() ? CARD : new Color(20, 35, 65));
            row.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, new Color(35, 40, 70)),
                new EmptyBorder(14, 18, 14, 18)));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));

            JLabel dot = new JLabel(n.isRead() ? "○" : "●");
            dot.setForeground(n.isRead() ? TEXT_S : BRAND);
            dot.setFont(new Font("Segoe UI", Font.BOLD, 16));

            JPanel txt = new JPanel();
            txt.setOpaque(false);
            txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));
            JLabel titleLbl = new JLabel(n.getTitle());
            titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
            titleLbl.setForeground(TEXT_P);
            JLabel msgLbl = new JLabel("<html>" + n.getMessage() + "</html>");
            msgLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            msgLbl.setForeground(TEXT_S);
            txt.add(titleLbl); txt.add(msgLbl);

            JLabel time = new JLabel(n.getCreatedAt() != null ? n.getCreatedAt().toLocalDate().toString() : "");
            time.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            time.setForeground(TEXT_S);

            row.add(dot, BorderLayout.WEST);
            row.add(txt, BorderLayout.CENTER);
            row.add(time, BorderLayout.EAST);
            listPanel.add(row);
        }
        listPanel.revalidate(); listPanel.repaint();
    }
}
