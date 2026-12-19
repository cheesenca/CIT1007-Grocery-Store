package com.grocery.app.dbAccess;

import com.grocery.app.db.DBConnection;
import com.grocery.app.model.Customer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class CustomerDBAccess {

    private Customer mapRow(ResultSet rs) throws SQLException {
        return new Customer(rs.getString("CustID"), rs.getString("CustName"), rs.getString("CustAddress"), rs.getDouble("Salary"));
    }
    
    public boolean add(Customer c) throws SQLException {
        String sql = "INSERT INTO customers (CustID, CustName, CustAddress, Salary) VALUES (?, ?, ?, ?)";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getId());
            ps.setString(2, c.getName());
            ps.setString(3, c.getAddress());
            ps.setDouble(4, c.getSalary());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Customer c) throws SQLException {
        String sql = "UPDATE customers SET CustName=?, CustAddress=?, Salary=? WHERE CustID=?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.setString(2, c.getAddress());
            ps.setDouble(3, c.getSalary());
            ps.setString(4, c.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(String id) throws SQLException {
        String sql = "DELETE FROM customers WHERE CustID=?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public Customer search(String id) throws SQLException {
        String sql = "SELECT CustID, CustName, CustAddress, Salary FROM customers WHERE CustID=?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public ArrayList<Customer> getAll() throws SQLException {
        ArrayList<Customer> customersList = new ArrayList<>();
        String sql = "SELECT CustID, CustName, CustAddress, Salary FROM customers ORDER BY CustID";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                customersList.add(mapRow(rs));
            }
        }
        return customersList;
    }

    public boolean hasOrders(String id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM orders WHERE CustID=?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }
}