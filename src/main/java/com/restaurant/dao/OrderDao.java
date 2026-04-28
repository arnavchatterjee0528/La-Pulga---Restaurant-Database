package com.restaurant.dao;

import com.restaurant.db.DbConnection;
import com.restaurant.model.OrderLine;
import com.restaurant.model.OrderReceipt;
import com.restaurant.model.OrderReceiptLine;
import com.restaurant.model.OrderSummary;
import com.restaurant.util.TimeDisplay;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Creates orders with line items and auto-generated bills inside a transaction.
 */
public class OrderDao {

    public List<OrderSummary> findAll() throws SQLException {
        String sql =
                "SELECT o.order_id, o.customer_id, c.name AS customer_name, "
                        + "o.order_date, b.bill_id, b.total_amount "
                        + "FROM orders o "
                        + "JOIN customer c ON c.customer_id = o.customer_id "
                        + "JOIN bill b ON b.order_id = o.order_id "
                        + "ORDER BY o.order_id DESC";
        try (Connection conn = DbConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            List<OrderSummary> out = new ArrayList<>();
            while (rs.next()) {
                out.add(mapSummary(rs));
            }
            return out;
        }
    }

    /**
     * Loads one order with customer, bill totals, and all line items (for receipt modal).
     */
    public Optional<OrderReceipt> findReceiptByOrderId(int orderId) throws SQLException {
        String sql =
                "SELECT o.order_id, o.order_date, b.bill_id, b.total_amount, "
                        + "c.name AS customer_name, c.phone, "
                        + "m.item_name, m.price AS unit_price, oi.quantity "
                        + "FROM orders o "
                        + "JOIN customer c ON c.customer_id = o.customer_id "
                        + "JOIN bill b ON b.order_id = o.order_id "
                        + "JOIN order_items oi ON oi.order_id = o.order_id "
                        + "JOIN menu m ON m.item_id = oi.item_id "
                        + "WHERE o.order_id = ? "
                        + "ORDER BY m.item_name";
        try (Connection conn = DbConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                Timestamp ts = rs.getTimestamp("order_date");
                LocalDateTime orderDate = ts == null ? null : ts.toLocalDateTime();
                int oid = rs.getInt("order_id");
                int billId = rs.getInt("bill_id");
                BigDecimal totalAmount = rs.getBigDecimal("total_amount");
                String customerName = rs.getString("customer_name");
                String phone = rs.getString("phone");

                List<OrderReceiptLine> lines = new ArrayList<>();
                do {
                    lines.add(
                            new OrderReceiptLine(
                                    rs.getString("item_name"),
                                    rs.getInt("quantity"),
                                    rs.getBigDecimal("unit_price")));
                } while (rs.next());

                return Optional.of(
                        new OrderReceipt(oid, billId, orderDate, customerName, phone, totalAmount, lines));
            }
        }
    }

    /**
     * Inserts ORDERS rows, ORDER_ITEMS rows, then BILL with computed total.
     *
     * @return new order_id
     */
    public int createOrder(int customerId, List<OrderLine> lines) throws SQLException, InsufficientStockException {
        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("Order must include at least one line item.");
        }

        Connection conn = null;
        try {
            conn = DbConnection.getConnection();
            conn.setAutoCommit(false);
            ensureStockAvailable(conn, lines);

            int orderId;
            try (PreparedStatement ps =
                    conn.prepareStatement(
                            "INSERT INTO orders (customer_id) VALUES (?)",
                            Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, customerId);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Failed to read generated order_id.");
                    }
                    orderId = keys.getInt(1);
                }
            }

            String insertLine = "INSERT INTO order_items (order_id, item_id, quantity) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertLine)) {
                for (OrderLine line : lines) {
                    ps.setInt(1, orderId);
                    ps.setInt(2, line.getItemId());
                    ps.setInt(3, line.getQuantity());
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            decrementStock(conn, lines);

            BigDecimal total = computeTotal(conn, orderId);

            try (PreparedStatement ps =
                    conn.prepareStatement("INSERT INTO bill (order_id, total_amount) VALUES (?, ?)")) {
                ps.setInt(1, orderId);
                ps.setBigDecimal(2, total);
                ps.executeUpdate();
            }

            conn.commit();
            return orderId;
        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    e.addSuppressed(ex);
                }
            }
            if (e instanceof SQLException) {
                throw (SQLException) e;
            }
            throw new SQLException(e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
                conn.close();
            }
        }
    }

    public void deleteOrder(int orderId) throws SQLException {
        String sql = "DELETE FROM orders WHERE order_id = ?";
        try (Connection conn = DbConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.executeUpdate();
        }
    }

    private static BigDecimal computeTotal(Connection conn, int orderId) throws SQLException {
        String sql =
                "SELECT COALESCE(SUM(oi.quantity * m.price), 0) AS total "
                        + "FROM order_items oi "
                        + "JOIN menu m ON m.item_id = oi.item_id "
                        + "WHERE oi.order_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return BigDecimal.ZERO;
                }
                return rs.getBigDecimal("total");
            }
        }
    }

    private static void ensureStockAvailable(Connection conn, List<OrderLine> lines)
            throws SQLException, InsufficientStockException {
        Map<Integer, Integer> requestedByItem = aggregateRequestedQty(lines);
        String sql = "SELECT item_id, item_name, stock_qty FROM menu WHERE item_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Map.Entry<Integer, Integer> e : requestedByItem.entrySet()) {
                int itemId = e.getKey();
                int requested = e.getValue();
                ps.setInt(1, itemId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new InsufficientStockException(itemId, "Item #" + itemId, requested, 0);
                    }
                    int available = rs.getInt("stock_qty");
                    if (requested > available) {
                        throw new InsufficientStockException(
                                itemId, rs.getString("item_name"), requested, available);
                    }
                }
            }
        }
    }

    private static void decrementStock(Connection conn, List<OrderLine> lines) throws SQLException {
        Map<Integer, Integer> requestedByItem = aggregateRequestedQty(lines);
        String sql = "UPDATE menu SET stock_qty = stock_qty - ? WHERE item_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Map.Entry<Integer, Integer> e : requestedByItem.entrySet()) {
                ps.setInt(1, e.getValue());
                ps.setInt(2, e.getKey());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static Map<Integer, Integer> aggregateRequestedQty(List<OrderLine> lines) {
        Map<Integer, Integer> byItem = new LinkedHashMap<>();
        for (OrderLine line : lines) {
            byItem.merge(line.getItemId(), line.getQuantity(), Integer::sum);
        }
        return byItem;
    }

    private static OrderSummary mapSummary(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("order_date");
        LocalDateTime orderDate = TimeDisplay.fromSqlTimestamp(ts);
        return new OrderSummary(
                rs.getInt("order_id"),
                rs.getInt("customer_id"),
                rs.getString("customer_name"),
                orderDate,
                rs.getInt("bill_id"),
                rs.getBigDecimal("total_amount"));
    }
}
