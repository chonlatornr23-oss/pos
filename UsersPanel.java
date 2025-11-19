package com.example.pos;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class UsersPanel extends JPanel {
    private final UserDAO dao = new UserDAO();
    private final DefaultTableModel model = new DefaultTableModel(new Object[]{"ID","Username","Role"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public UsersPanel() {
        setLayout(new BorderLayout());
        JButton add = new JButton("Add User");
        add(add, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add.addActionListener(e -> addUser());
        refresh();
    }

    private void refresh() {
        model.setRowCount(0);
        for (User u : dao.listAll()) {
            model.addRow(new Object[]{u.getId(), u.getUsername(), u.getRole()});
        }
    }

    private void addUser() {
        JTextField username = new JTextField();
        JTextField password = new JTextField();
        JComboBox<Role> role = new JComboBox<>(Role.values());
        int ok = JOptionPane.showConfirmDialog(this, new Object[]{"Username:", username, "Password:", password, "Role:", role}, "Add User", JOptionPane.OK_CANCEL_OPTION);
        if (ok == JOptionPane.OK_OPTION) {
            if (dao.register(username.getText().trim(), password.getText().trim(), (Role) role.getSelectedItem())) refresh();
            else JOptionPane.showMessageDialog(this, "Failed to add user (maybe duplicate username)");
        }
    }
}
