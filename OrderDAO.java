package com.example.pos;

import java.sql.*;
import java.util.List;

public class OrderDAO {
    public int createOrder(int userId, List<OrderItem> items) throws SQLException {
        String insertOrder = "INSERT INTO orders(user_id, total) VALUES(?, ?)";
        String insertItem = "INSERT INTO order_items(order_id, product_id, quantity, price) VALUES(?,?,?,?)";
        String decStock = "UPDATE products SET stock = stock - ? WHERE id=? AND stock >= ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                double total = items.stream().mapToDouble(OrderItem::getLineTotal).sum();
                try (PreparedStatement ps = conn.prepareStatement(insertOrder, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, userId);
                    ps.setDouble(2, total);
                    ps.executeUpdate();
                    ResultSet keys = ps.getGeneratedKeys();
                    if (!keys.next()) throw new SQLException("Failed to get order id");
                    int orderId = keys.getInt(1);

                    try (PreparedStatement is = conn.prepareStatement(insertItem);
                         PreparedStatement ds = conn.prepareStatement(decStock)) {
                        for (OrderItem it : items) {
                            // decrease stock first to ensure enough
                            ds.setInt(1, it.getQuantity());
                            ds.setInt(2, it.getProductId());
                            ds.setInt(3, it.getQuantity());
                            if (ds.executeUpdate() != 1) throw new SQLException("Insufficient stock for product " + it.getProductId());

                            is.setInt(1, orderId);
                            is.setInt(2, it.getProductId());
                            is.setInt(3, it.getQuantity());
                            is.setDouble(4, it.getPrice());
                            is.executeUpdate();
                        }
                    }
                    conn.commit();
                    return orderId;
                }
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}
