package com.restaurant.dao;

import com.restaurant.db.DbConnection;
import com.restaurant.model.Customer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC CRUD for CUSTOMER.
 */
public class CustomerDao {

    public List<Customer> findAll() throws SQLException {
        String sql = "SELECT customer_id, name, phone FROM customer ORDER BY customer_id";
        try (Connection conn = DbConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            List<Customer> out = new ArrayList<>();
            while (rs.next()) {
                out.add(
                        new Customer(
                                rs.getInt("customer_id"),
                                rs.getString("name"),
                                rs.getString("phone")));
            }
            return out;
        }
    }

    public void insert(String name, String phone) throws SQLException {
        String sql = "INSERT INTO customer (name, phone) VALUES (?, ?)";
        try (Connection conn = DbConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, phone);
            ps.executeUpdate();
        }
    }

    public void update(int customerId, String name, String phone) throws SQLException {
        String sql = "UPDATE customer SET name = ?, phone = ? WHERE customer_id = ?";
        try (Connection conn = DbConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, phone);
            ps.setInt(3, customerId);
            ps.executeUpdate();
        }
    }

    public void delete(int customerId) throws SQLException {
        String sql = "DELETE FROM customer WHERE customer_id = ?";
        try (Connection conn = DbConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ps.executeUpdate();
        }
    }
}
