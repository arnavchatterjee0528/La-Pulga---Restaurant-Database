package com.restaurant.dao;

import com.restaurant.db.DbConnection;
import com.restaurant.model.MenuItem;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC CRUD for MENU + simple name search.
 */
public class MenuDao {

    public List<MenuItem> findAll() throws SQLException {
        String sql = "SELECT item_id, item_name, price, stock_qty FROM menu ORDER BY item_name";
        try (Connection conn = DbConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            return mapAll(rs);
        }
    }

    /**
     * Case-insensitive substring match on item_name.
     */
    public List<MenuItem> searchByName(String query) throws SQLException {
        if (query == null || query.isBlank()) {
            return findAll();
        }
        String sql =
                "SELECT item_id, item_name, price, stock_qty FROM menu "
                        + "WHERE LOWER(item_name) LIKE LOWER(?) ORDER BY item_name";
        try (Connection conn = DbConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + query.trim() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                return mapAll(rs);
            }
        }
    }

    public void insert(String itemName, BigDecimal price) throws SQLException {
        String sql = "INSERT INTO menu (item_name, price) VALUES (?, ?)";
        try (Connection conn = DbConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, itemName);
            ps.setBigDecimal(2, price);
            ps.executeUpdate();
        }
    }

    public void updatePrice(int itemId, BigDecimal price) throws SQLException {
        String sql = "UPDATE menu SET price = ? WHERE item_id = ?";
        try (Connection conn = DbConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, price);
            ps.setInt(2, itemId);
            ps.executeUpdate();
        }
    }

    public void updateStock(int itemId, int stockQty) throws SQLException {
        String sql = "UPDATE menu SET stock_qty = ? WHERE item_id = ?";
        try (Connection conn = DbConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, stockQty);
            ps.setInt(2, itemId);
            ps.executeUpdate();
        }
    }

    public void delete(int itemId) throws SQLException {
        String sql = "DELETE FROM menu WHERE item_id = ?";
        try (Connection conn = DbConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            ps.executeUpdate();
        }
    }

    private static List<MenuItem> mapAll(ResultSet rs) throws SQLException {
        List<MenuItem> out = new ArrayList<>();
        while (rs.next()) {
            out.add(
                    new MenuItem(
                            rs.getInt("item_id"),
                            rs.getString("item_name"),
                            rs.getBigDecimal("price"),
                            rs.getInt("stock_qty")));
        }
        return out;
    }
}
