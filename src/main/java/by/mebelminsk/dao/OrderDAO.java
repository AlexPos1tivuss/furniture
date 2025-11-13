package by.mebelminsk.dao;

import by.mebelminsk.model.Order;
import by.mebelminsk.model.OrderItem;
import by.mebelminsk.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrderDAO {
    private final DatabaseManager dbManager;
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public OrderDAO() {
        this.dbManager = DatabaseManager.getInstance();
    }

    public int createOrder(Order order) {
        String orderSql = "INSERT INTO orders (user_id, order_date, total_amount, status) VALUES (?, ?, ?, ?)";
        String itemSql = "INSERT INTO order_items (order_id, product_id, product_name, quantity, price) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = dbManager.getConnection()) {
            conn.setAutoCommit(false);

            try {
                try (PreparedStatement orderStmt = conn.prepareStatement(orderSql)) {
                    orderStmt.setInt(1, order.getUserId());
                    orderStmt.setString(2, order.getOrderDate().format(formatter));
                    orderStmt.setDouble(3, order.getTotalAmount());
                    orderStmt.setString(4, order.getStatus());
                    orderStmt.executeUpdate();
                }

                int orderId = -1;
                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery("SELECT last_insert_rowid()")) {
                    if (rs.next()) {
                        orderId = rs.getInt(1);
                    }
                }

                if (orderId > 0) {
                    try (PreparedStatement itemStmt = conn.prepareStatement(itemSql)) {
                        for (OrderItem item : order.getItems()) {
                            itemStmt.setInt(1, orderId);
                            itemStmt.setInt(2, item.getProductId());
                            itemStmt.setString(3, item.getProductName());
                            itemStmt.setInt(4, item.getQuantity());
                            itemStmt.setDouble(5, item.getPrice());
                            itemStmt.executeUpdate();
                        }
                    }

                    conn.commit();
                    return orderId;
                }
                
                conn.rollback();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public List<Order> getOrdersByUserId(int userId) {
        String sql = "SELECT * FROM orders WHERE user_id = ? ORDER BY order_date DESC";
        List<Order> orders = new ArrayList<>();

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Order order = extractOrderFromResultSet(rs);
                order.setItems(getOrderItems(order.getId()));
                orders.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    public List<Order> getAllOrders() {
        String sql = "SELECT * FROM orders ORDER BY order_date DESC";
        List<Order> orders = new ArrayList<>();

        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Order order = extractOrderFromResultSet(rs);
                order.setItems(getOrderItems(order.getId()));
                orders.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    private List<OrderItem> getOrderItems(int orderId) {
        String sql = "SELECT * FROM order_items WHERE order_id = ?";
        List<OrderItem> items = new ArrayList<>();

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, orderId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                items.add(extractOrderItemFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return items;
    }

    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();

        try (Connection conn = dbManager.getConnection()) {
            String totalRevenueSql = "SELECT SUM(total_amount) as total FROM orders";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(totalRevenueSql)) {
                if (rs.next()) {
                    stats.put("totalRevenue", rs.getDouble("total"));
                }
            }

            String totalCostSql = "SELECT SUM(oi.quantity * p.cost) as total_cost FROM order_items oi " +
                    "JOIN products p ON oi.product_id = p.id";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(totalCostSql)) {
                if (rs.next()) {
                    stats.put("totalCost", rs.getDouble("total_cost"));
                }
            }

            double revenue = (double) stats.getOrDefault("totalRevenue", 0.0);
            double cost = (double) stats.getOrDefault("totalCost", 0.0);
            stats.put("totalProfit", revenue - cost);

            String orderCountSql = "SELECT COUNT(*) as count FROM orders";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(orderCountSql)) {
                if (rs.next()) {
                    stats.put("orderCount", rs.getInt("count"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return stats;
    }

    private Order extractOrderFromResultSet(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getInt("id"));
        order.setUserId(rs.getInt("user_id"));
        order.setOrderDate(LocalDateTime.parse(rs.getString("order_date"), formatter));
        order.setTotalAmount(rs.getDouble("total_amount"));
        order.setStatus(rs.getString("status"));
        return order;
    }

    private OrderItem extractOrderItemFromResultSet(ResultSet rs) throws SQLException {
        OrderItem item = new OrderItem();
        item.setId(rs.getInt("id"));
        item.setOrderId(rs.getInt("order_id"));
        item.setProductId(rs.getInt("product_id"));
        item.setProductName(rs.getString("product_name"));
        item.setQuantity(rs.getInt("quantity"));
        item.setPrice(rs.getDouble("price"));
        return item;
    }
}
