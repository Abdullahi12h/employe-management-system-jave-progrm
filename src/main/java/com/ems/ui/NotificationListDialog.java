package com.ems.ui;

import com.ems.EmployeeManagementSystem;
import com.ems.dao.NotificationDAO;
import com.ems.model.Notification;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class NotificationListDialog extends JDialog {

    private JList<Notification> listNotifications;
    private DefaultListModel<Notification> listModel;
    private NotificationDAO notificationDAO;
    private MainFrame parentFrame;

    public NotificationListDialog(MainFrame parent) {
        super(parent, "Notifications", true);
        this.parentFrame = parent;
        this.notificationDAO = new NotificationDAO();

        setSize(450, 400);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        initComponents();
        loadNotifications();
    }

    private void initComponents() {
        listModel = new DefaultListModel<>();
        listNotifications = new JList<>(listModel);
        listNotifications.setCellRenderer(new NotificationCellRenderer());
        listNotifications.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        listNotifications.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    Notification n = listNotifications.getSelectedValue();
                    if (n != null) {
                        showNotificationDetail(n);
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(listNotifications);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnClose = new JButton("Close");
        btnClose.addActionListener(e -> dispose());
        bottomPanel.add(btnClose);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void loadNotifications() {
        listModel.clear();
        SwingWorker<List<Notification>, Void> worker = new SwingWorker<List<Notification>, Void>() {
            @Override
            protected List<Notification> doInBackground() throws Exception {
                return notificationDAO.getByUser(EmployeeManagementSystem.getCurrentUser().getId());
            }

            @Override
            protected void done() {
                try {
                    List<Notification> list = get();
                    for (Notification n : list) {
                        listModel.addElement(n);
                    }
                    if (list.isEmpty()) {
                        Notification empty = new Notification();
                        empty.setTitle("No notifications");
                        empty.setMessage("You have no notifications at this time.");
                        empty.setRead(true);
                        listModel.addElement(empty);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void showNotificationDetail(Notification n) {
        if (n.getId() == 0) return; // Empty cell

        // Mark as read
        if (!n.isRead()) {
            SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    return notificationDAO.markAsRead(n.getId());
                }

                @Override
                protected void done() {
                    try {
                        if (get()) {
                            n.setRead(true);
                            loadNotifications();
                            parentFrame.updateNotificationCount();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            };
            worker.execute();
        }

        // Show details in custom dialog
        JTextArea textArea = new JTextArea(6, 25);
        textArea.setText(n.getMessage());
        textArea.setWrapStyleWord(true);
        textArea.setLineWrap(true);
        textArea.setEditable(false);
        textArea.setOpaque(false);
        textArea.setFont(new Font("Inter", Font.PLAIN, 13));

        JScrollPane scroll = new JScrollPane(textArea);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.add(new JLabel("<html><b>" + n.getTitle() + "</b><br><font color='gray'>" +
                (n.getCreatedAt() != null ? n.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm a")) : "") +
                "</font></html>"), BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        JOptionPane.showMessageDialog(this, panel, "Notification Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private static class NotificationCellRenderer extends JPanel implements ListCellRenderer<Notification> {
        private JLabel lblTitle;
        private JLabel lblMessage;
        private JLabel lblTime;

        public NotificationCellRenderer() {
            setLayout(new BorderLayout(5, 5));
            setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

            lblTitle = new JLabel();
            lblTitle.setFont(new Font("Inter", Font.BOLD, 13));

            lblMessage = new JLabel();
            lblMessage.setFont(new Font("Inter", Font.PLAIN, 12));
            lblMessage.setForeground(Color.GRAY);

            lblTime = new JLabel();
            lblTime.setFont(new Font("Inter", Font.ITALIC, 10));
            lblTime.setForeground(Color.LIGHT_GRAY);

            JPanel mainText = new JPanel(new GridLayout(2, 1, 2, 2));
            mainText.setOpaque(false);
            mainText.add(lblTitle);
            mainText.add(lblMessage);

            add(mainText, BorderLayout.CENTER);
            add(lblTime, BorderLayout.EAST);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Notification> list, Notification value,
                                                      int index, boolean isSelected, boolean cellHasFocus) {
            
            lblTitle.setText(value.getTitle());
            lblMessage.setText(value.getMessage().length() > 45 ? value.getMessage().substring(0, 42) + "..." : value.getMessage());
            lblTime.setText(value.getCreatedAt() != null ? value.getCreatedAt().format(DateTimeFormatter.ofPattern("hh:mm a")) : "");

            if (isSelected) {
                setBackground(list.getSelectionBackground());
                setForeground(list.getSelectionForeground());
            } else {
                setBackground(list.getBackground());
                setForeground(list.getForeground());
            }

            // Bold unread notifications
            if (!value.isRead() && value.getId() > 0) {
                lblTitle.setFont(new Font("Inter", Font.BOLD, 13));
                lblTitle.setForeground(new Color(0, 51, 102));
            } else {
                lblTitle.setFont(new Font("Inter", Font.PLAIN, 13));
                lblTitle.setForeground(list.getForeground());
            }

            setEnabled(list.isEnabled());
            setOpaque(true);
            
            // Border at bottom
            setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UIManager.getColor("Component.borderColor")));

            return this;
        }
    }
}
