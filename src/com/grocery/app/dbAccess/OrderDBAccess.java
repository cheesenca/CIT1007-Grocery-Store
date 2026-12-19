package com.grocery.app.dbAccess;

import com.grocery.app.db.DBConnection; 
import com.grocery.app.model.Order;
import com.grocery.app.model.OrderDetail;
import com.grocery.app.model.OrderSummary;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrderDBAccess {
    
    public String nextId() throws SQLException {
        String sql = "SELECT MAX(OID) FROM orders";
        Connection conn = DBConnection.getInstance().getConnection(); 
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            rs.next();
            
            String max = rs.getString(1);
            int next = (max == null) ? 1 : Integer.parseInt(max.substring(1)) + 1;
            return String.format("O%04d", next);
        }
    }

    public void placeOrder(Order order, List<OrderDetail> lines) throws SQLException {
        Connection conn = DBConnection.getInstance().getConnection();
        boolean oldAutoCommit = conn.getAutoCommit();
        conn.setAutoCommit(false);
        try (
            PreparedStatement insOrder = conn.prepareStatement("INSERT INTO orders (OID, CustID, Date) VALUES (?, ?, ?)");
            PreparedStatement insLine = conn.prepareStatement("INSERT INTO order_details (OID, ItemCode, Quantity, UnitPrice) VALUES(?, ?, ?, ?)");
            PreparedStatement cutStock = conn.prepareStatement("UPDATE items SET Quantity = Quantity - ? WHERE ItemCode = ? AND Quantity >= ?");
        ) {
            insOrder.setString(1, order.getId());
            insOrder.setString(2, order.getCustomerId());
            insOrder.setDate(3, java.sql.Date.valueOf(order.getDate()));
            insOrder.executeUpdate();

            for (OrderDetail d : lines) {
                insLine.setString(1, order.getId());
                insLine.setString(2, d.getItemCode());
                insLine.setInt(3, d.getQty());
                insLine.setDouble(4, d.getUnitPrice());
                insLine.executeUpdate();

                cutStock.setInt(1, d.getQty());
                cutStock.setString(2, d.getItemCode());
                cutStock.setInt(3, d.getQty());
                if (cutStock.executeUpdate() == 0) {
                    throw new IllegalArgumentException("Stock is not enough for " + d.getItemCode() + " item");
                }
            }
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(oldAutoCommit);
        }
    }

    public boolean cancelOrder(String orderId) throws SQLException {
        Connection conn = DBConnection.getInstance().getConnection();
        boolean oldAutoCommit = conn.getAutoCommit();
        conn.setAutoCommit(false);
        try (
            PreparedStatement sel = conn.prepareStatement("SELECT ItemCode, Quantity FROM order_details WHERE OID=?");
            PreparedStatement restore = conn.prepareStatement("UPDATE items SET Quantity = Quantity + ? WHERE ItemCode=?");
            PreparedStatement del = conn.prepareStatement("DELETE FROM orders WHERE OID=?")
        ) {
            sel.setString(1, orderId);
            try (ResultSet rs = sel.executeQuery()) {
                while (rs.next()) {
                    restore.setInt(1, rs.getInt("Quantity"));
                    restore.setString(2, rs.getString("ItemCode"));
                    restore.executeUpdate();
                }
            }

            del.setString(1, orderId);
            boolean deleted = del.executeUpdate() > 0;
            if (deleted) {
                conn.commit();
            } else {
                conn.rollback();
            }
            return deleted;
        } catch (SQLException | RuntimeException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(oldAutoCommit);
        }
    }

    public Order search(String orderId) throws SQLException {
        String sql = "SELECT OID, CustID, Date FROM orders WHERE OID=?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                java.sql.Date d = rs.getDate("Date");
                return new Order(rs.getString("OID"), rs.getString("CustID"), d == null ? null : d.toLocalDate()); 
            }
        }
    }

    public List<OrderSummary> getSummaries() throws SQLException {
        List<OrderSummary> orderSummaryList = new ArrayList<>();
        String sql = "SELECT o.OID, o.CustID, c.CustName, o.Date, " 
            + "COALESCE(SUM(d.Quantity * d.UnitPrice), 0) AS total, "
            + "EXISTS (SELECT 1 FROM payments p WHERE p.OID = o.OID) AS paid "
            + "FROM orders o "
            + "JOIN customers c ON c.CustID = o.CustID "
            + "LEFT JOIN order_details d ON d.OID = o.OID "
            + "GROUP BY o.OID, o.CustID, c.CustName, o.Date "
            + "ORDER BY o.OID";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                java.sql.Date d = rs.getDate("Date");
                orderSummaryList.add(
                    new OrderSummary(
                        rs.getString("OID"), 
                        rs.getString("CustID"),
                        rs.getString("CustName"), 
                        d == null ? null : d.toLocalDate(),
                        rs.getDouble("total"), 
                        rs.getBoolean("paid")
                    )
                ); 
            }
        }
        return orderSummaryList;
    }   
}