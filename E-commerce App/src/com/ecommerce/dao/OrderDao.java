package com.ecommerce.dao;

import com.ecommerce.model.CartItem;

import java.sql.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class OrderDao {
    private Connection connection;

    public OrderDao(Connection connection) {
        this.connection = connection;
    }

    public int placeOrder(int userId, List<CartItem> cart, String paymentMethod) throws SQLException {
        String checkStockSql = "SELECT stock_quantity FROM products WHERE product_id = ?";
        String updateStockSql = "UPDATE products SET stock_quantity = stock_quantity - ? WHERE product_id = ?";
        String createOrderSql = "INSERT INTO orders (user_id, total_amount, payment_method) VALUES (?, ?, ?)";
        String createOrderItemSql = "INSERT INTO order_items (order_id, product_id, quantity, price_per_unit) VALUES (?, ?, ?, ?)";
        
        int orderId = -1;
        double totalAmount = 0;

        try {
            connection.setAutoCommit(false); // Start transaction

            // 1. Validate stock for all items
            for (CartItem item : cart) {
                try (PreparedStatement stmt = connection.prepareStatement(checkStockSql)) {
                    stmt.setInt(1, item.getProduct().getProductId());
                    ResultSet rs = stmt.executeQuery();
                    if (rs.next()) {
                        if (rs.getInt("stock_quantity") < item.getQuantity()) {
                            throw new SQLException("Insufficient stock for product: " + item.getProduct().getName());
                        }
                    } else {
                        throw new SQLException("Product not found: " + item.getProduct().getName());
                    }
                }
                totalAmount += item.getTotalPrice();
            }

            // 2. Create the order
            try (PreparedStatement orderStmt = connection.prepareStatement(createOrderSql, new String[]{"order_id"})) {
                orderStmt.setInt(1, userId);
                orderStmt.setDouble(2, totalAmount);
                orderStmt.setString(3, paymentMethod);
                orderStmt.executeUpdate();

                try (ResultSet generatedKeys = orderStmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        orderId = generatedKeys.getInt(1);
                    } else {
                        throw new SQLException("Creating order failed, no ID obtained.");
                    }
                }
            }

            // 3. Insert order items and update stock
            try (PreparedStatement orderItemStmt = connection.prepareStatement(createOrderItemSql);
                 PreparedStatement stockUpdateStmt = connection.prepareStatement(updateStockSql)) {

                for (CartItem item : cart) {
                    // Insert order item
                    orderItemStmt.setInt(1, orderId);
                    orderItemStmt.setInt(2, item.getProduct().getProductId());
                    orderItemStmt.setInt(3, item.getQuantity());
                    orderItemStmt.setDouble(4, item.getProduct().getPrice());
                    orderItemStmt.addBatch();
                    
                    // Prepare stock update
                    stockUpdateStmt.setInt(1, item.getQuantity());
                    stockUpdateStmt.setInt(2, item.getProduct().getProductId());
                    stockUpdateStmt.addBatch();
                }
                orderItemStmt.executeBatch();
                stockUpdateStmt.executeBatch();
            }

            connection.commit(); // Commit transaction
            return orderId;

        } catch (SQLException e) {
            connection.rollback(); // Rollback on error
            System.err.println("Order placement failed. Transaction is being rolled back.");
            e.printStackTrace();
            return -1;
        } finally {
            connection.setAutoCommit(true); // Restore default behavior
        }
    }
    
    public void getOrderHistory(int userId) throws SQLException {
        String sql = "SELECT o.order_id, o.order_date, o.total_amount, oi.quantity, p.name " +
                     "FROM orders o " +
                     "JOIN order_items oi ON o.order_id = oi.order_id " +
                     "JOIN products p ON oi.product_id = p.product_id " +
                     "WHERE o.user_id = ? ORDER BY o.order_date DESC";

        Map<Integer, List<String>> orderMap = new LinkedHashMap<>();
        Map<Integer, Double> orderTotals = new LinkedHashMap<>();
        Map<Integer, Timestamp> orderDates = new LinkedHashMap<>();

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                int orderId = rs.getInt("order_id");
                orderMap.putIfAbsent(orderId, new java.util.ArrayList<>());
                orderTotals.putIfAbsent(orderId, rs.getDouble("total_amount"));
                orderDates.putIfAbsent(orderId, rs.getTimestamp("order_date"));
                
                String itemDetail = String.format("  - Product: %s, Quantity: %d", rs.getString("name"), rs.getInt("quantity"));
                orderMap.get(orderId).add(itemDetail);
            }
        }
        
        if (orderMap.isEmpty()) {
            System.out.println("\nNo order history found.");
        } else {
            System.out.println("\n--- Your Order History ---");
            orderMap.forEach((orderId, items) -> {
                System.out.println("-------------------------------------");
                System.out.printf("Order ID: %d | Date: %s | Total: $%.2f%n", orderId, orderDates.get(orderId), orderTotals.get(orderId));
                items.forEach(System.out::println);
            });
            System.out.println("-------------------------------------");
        }
    }

    public Map<String, Integer> getSalesData() throws SQLException {
        Map<String, Integer> sales = new LinkedHashMap<>();
        String sql = "SELECT p.name, SUM(oi.quantity) as total_quantity " +
                     "FROM order_items oi " +
                     "JOIN products p ON oi.product_id = p.product_id " +
                     "GROUP BY p.name " +
                     "ORDER BY total_quantity DESC";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                sales.put(rs.getString("name"), rs.getInt("total_quantity"));
            }
        }
        return sales;
    }
}
