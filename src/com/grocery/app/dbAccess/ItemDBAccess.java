package com.grocery.app.dbAccess;

import com.grocery.app.db.DBConnection;
import com.grocery.app.model.Item;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class ItemDBAccess {
    
    private Item mapRow(ResultSet rs) throws SQLException {
        return new Item(rs.getString("ItemCode"), rs.getString("Description"), rs.getInt("Quantity"), rs.getDouble("UnitPrice"));
    }

    public boolean add(Item item) throws SQLException {
        String sql = "INSERT INTO items (ItemCode, Description, Quantity, UnitPrice) VALUES (?, ?, ?, ?)";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getCode());
            ps.setString(2, item.getDescription());
            ps.setInt(3, item.getQty());
            ps.setDouble(4, item.getUnitPrice());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Item item) throws SQLException {
        String sql = "UPDATE items SET Description=?, Quantity=?, UnitPrice=? WHERE ItemCode=?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getDescription());
            ps.setInt(2, item.getQty());
            ps.setDouble(3, item.getUnitPrice());
            ps.setString(4, item.getCode());
            return ps.executeUpdate() > 0;
        } 
    }

    public boolean delete(String code) throws SQLException {
        String sql = "DELETE FROM items WHERE itemCode=?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            return ps.executeUpdate() > 0;
        }
    }

    public Item search(String code) throws SQLException {
        String sql = "SELECT itemCode, Description, Quantity, UnitPrice FROM items WHERE itemCode=?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public ArrayList<Item> getAll() throws SQLException {
        ArrayList<Item> itemList = new ArrayList<>();
        String sql = "SELECT ItemCode, Description, Quantity, UnitPrice FROM items ORDER BY ItemCode";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                itemList.add(mapRow(rs));
            }
        }  
        return itemList;
    }

    public boolean isUsedInOrders(String code) throws SQLException {
        String sql = "SELECT COUNT(*) FROM order_details WHERE ItemCode=?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code); 
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }
}