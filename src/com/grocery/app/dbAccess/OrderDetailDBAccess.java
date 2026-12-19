package com.grocery.app.dbAccess;

import com.grocery.app.db.DBConnection;
import com.grocery.app.model.OrderDetail;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class OrderDetailDBAccess {
    
    public ArrayList<OrderDetail> getByOrder(String orderId) throws SQLException {
        ArrayList<OrderDetail> orderDetailList = new ArrayList<>();
        String sql = "SELECT OID, ItemCode, Quantity, UnitPrice FROM order_details WHERE OID=? ORDER BY ItemCode";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orderDetailList.add(
                        new OrderDetail(
                            rs.getString("OID"), 
                            rs.getString("ItemCode"),
                            rs.getInt("Quantity"), 
                            rs.getDouble("UnitPrice")
                        )
                    ); 
                }
            }
        }
        return orderDetailList;
    }

    public double getTotal(String orderId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(Quantity * UnitPrice), 0) FROM order_details WHERE OID=?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getDouble(1);
            }
        }
    }
}