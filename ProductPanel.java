package com.example.pos;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ProductPanel extends JPanel {
    private final ProductDAO dao = new ProductDAO();
    private final DefaultTableModel model = new DefaultTableModel(new Object[]{"ID","Name","Price","Stock"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public ProductPanel() {
        setLayout(new BorderLayout());
        JPanel top = new JPanel();
        JButton addBtn = new JButton("Add");
        JButton editBtn = new JButton("Edit");
        JButton delBtn = new JButton("Delete");
        top.add(addBtn); top.add(editBtn); top.add(delBtn);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        addBtn.addActionListener(e -> addProduct());
        editBtn.addActionListener(e -> editProduct());
        delBtn.addActionListener(e -> deleteProduct());

        refresh();
    }

    private void refresh() {
        model.setRowCount(0);
        List<Product> list = dao.listAll();
        for (Product p : list) {
            model.addRow(new Object[]{p.getId(), p.getName(), p.getPrice(), p.getStock()});
        }
    }

    private void addProduct() {
        JTextField name = new JTextField();
        JTextField price = new JTextField();
        JTextField stock = new JTextField();
        int ok = JOptionPane.showConfirmDialog(this, new Object[]{"Name:", name, "Price:", price, "Stock:", stock}, "Add Product", JOptionPane.OK_CANCEL_OPTION);
        if (ok == JOptionPane.OK_OPTION) {
            try {
                Product p = new Product(0, name.getText().trim(), Double.parseDouble(price.getText().trim()), Integer.parseInt(stock.getText().trim()));
                if (dao.add(p)) refresh();
                else JOptionPane.showMessageDialog(this, "Failed to add product");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input: " + ex.getMessage());
            }
        }
    }

    private void editProduct() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a product first"); return; }
        int id = (int) model.getValueAt(row, 0);
        JTextField name = new JTextField((String) model.getValueAt(row, 1));
        JTextField price = new JTextField(String.valueOf(model.getValueAt(row, 2)));
        JTextField stock = new JTextField(String.valueOf(model.getValueAt(row, 3)));
        int ok = JOptionPane.showConfirmDialog(this, new Object[]{"Name:", name, "Price:", price, "Stock:", stock}, "Edit Product", JOptionPane.OK_CANCEL_OPTION);
        if (ok == JOptionPane.OK_OPTION) {
            try {
                Product p = new Product(id, name.getText().trim(), Double.parseDouble(price.getText().trim()), Integer.parseInt(stock.getText().trim()));
                if (dao.update(p)) refresh();
                else JOptionPane.showMessageDialog(this, "Failed to update product");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input: " + ex.getMessage());
            }
        }
    }

    private void deleteProduct() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a product first"); return; }
        int id = (int) model.getValueAt(row, 0);
        int ok = JOptionPane.showConfirmDialog(this, "Delete product id " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            if (dao.delete(id)) refresh();
            else JOptionPane.showMessageDialog(this, "Failed to delete product");
        }
    }
}
