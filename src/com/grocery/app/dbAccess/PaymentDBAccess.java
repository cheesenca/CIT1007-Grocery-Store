package com.grocery.app.dbAccess;

import com.grocery.app.db.DBConnection;
import com.grocery.app.model.Payment;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class PaymentDBAccess {
    
    private Payment mapRow(ResultSet rs) throws SQLException {
        return new Payment(rs.getString("PID"), rs.getString("OID"), rs.getDouble("Total"), rs.getDouble("Discount"), rs.getDouble("Cash"));
    }

    private Payment findOne(String sql, String param) throws SQLException {
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public String nextId() throws SQLException {
        String sql = "SELECT MAX(PID) FROM payments";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            rs.next();
            
            String max = rs.getString(1);
            int next = (max == null) ? 1 : Integer.parseInt(max.substring(1)) + 1;
            return String.format("P%04d", next);
        }
    }

    public boolean add(Payment p) throws SQLException {
        String sql = "INSERT INTO payments (PID, OID, Total, Discount, Cash) VALUES (?, ?, ?, ?, ?)";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getPid());
            ps.setString(2, p.getOrderId());
            ps.setDouble(3, p.getTotal());
            ps.setDouble(4, p.getDiscount());
            ps.setDouble(5, p.getCash());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(String pid) throws SQLException {
        String sql = "DELETE FROM payments WHERE PID=?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pid);
            return ps.executeUpdate() > 0;
        }
    }

    public Payment search(String pid) throws SQLException {
        return findOne("SELECT PID, OID, Total, Discount, Cash FROM payments WHERE PID=?", pid);
    }

    public Payment searchByOrder(String orderId) throws SQLException {
        return findOne("SELECT PID, OID, Total, Discount, Cash FROM payments WHERE OID=?", orderId);
    }

    public ArrayList<Payment> getAll() throws SQLException {
        ArrayList<Payment> paymentList = new ArrayList<>();
        String sql = "SELECT PID, OID, Total, Discount, Cash FROM payments ORDER BY PID";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                paymentList.add(mapRow(rs));
            }
        }
        return paymentList;
    }
}