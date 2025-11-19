package com.example.pos;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class POSPanel extends JPanel {
    private final AuthService auth;
    private final ProductDAO productDAO = new ProductDAO();
    private final OrderDAO orderDAO = new OrderDAO();

    private final DefaultTableModel prodModel = new DefaultTableModel(new Object[]{"ID","Name","Price","Stock"}, 0) { public boolean isCellEditable(int r,int c){return false;} };
    private final JTable prodTable = new JTable(prodModel);

    private final DefaultTableModel cartModel = new DefaultTableModel(new Object[]{"ID","Name","Qty","Price","Total"}, 0) { public boolean isCellEditable(int r,int c){return false;} };
    private final JTable cartTable = new JTable(cartModel);

    public POSPanel(AuthService auth) {
        this.auth = auth;
        setLayout(new BorderLayout());

        refreshProducts();

        JButton addToCart = new JButton("Add to Cart");
        JButton remove = new JButton("Remove");
        JButton checkout = new JButton("Checkout");

        JPanel actions = new JPanel();
        actions.add(addToCart); actions.add(remove); actions.add(checkout);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(prodTable), new JScrollPane(cartTable));
        split.setDividerLocation(450);

        add(actions, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);

        addToCart.addActionListener(e -> addSelectedToCart());
        remove.addActionListener(e -> removeSelectedFromCart());
        checkout.addActionListener(e -> doCheckout());
    }

    private void refreshProducts() {
        prodModel.setRowCount(0);
        for (Product p : productDAO.listAll()) {
            prodModel.addRow(new Object[]{p.getId(), p.getName(), p.getPrice(), p.getStock()});
        }
    }

    private void addSelectedToCart() {
        int row = prodTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a product first"); return; }
        int id = (int) prodModel.getValueAt(row, 0);
        String name = (String) prodModel.getValueAt(row, 1);
        double price = (double) prodModel.getValueAt(row, 2);
        int stock = (int) prodModel.getValueAt(row, 3);

        String qtyStr = JOptionPane.showInputDialog(this, "Quantity:", "1");
        if (qtyStr == null) return;
        try {
            int qty = Integer.parseInt(qtyStr.trim());
            if (qty <= 0 || qty > stock) { JOptionPane.showMessageDialog(this, "Invalid quantity"); return; }
            cartModel.addRow(new Object[]{id, name, qty, price, qty*price});
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid number");
        }
    }

    private void removeSelectedFromCart() {
        int row = cartTable.getSelectedRow();
        if (row >= 0) cartModel.removeRow(row);
    }

    private void doCheckout() {
        if (cartModel.getRowCount() == 0) { JOptionPane.showMessageDialog(this, "Cart is empty"); return; }
        List<OrderItem> items = new ArrayList<>();
        for (int i=0;i<cartModel.getRowCount();i++) {
            int id = (int) cartModel.getValueAt(i, 0);
            String name = (String) cartModel.getValueAt(i, 1);
            int qty = (int) cartModel.getValueAt(i, 2);
            double price = (double) cartModel.getValueAt(i, 3);
            items.add(new OrderItem(id, name, qty, price));
        }
        try {
            int orderId = orderDAO.createOrder(auth.getCurrentUser().getId(), items);
            JOptionPane.showMessageDialog(this, "Checkout success! Order ID: " + orderId);
            cartModel.setRowCount(0);
            refreshProducts();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Checkout failed: " + ex.getMessage());
        }
    }
}
