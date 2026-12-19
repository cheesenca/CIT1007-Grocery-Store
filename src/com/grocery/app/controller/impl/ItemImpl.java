package com.grocery.app.controller.impl;

import com.grocery.app.controller.ItemController;
import com.grocery.app.dbAccess.ItemDBAccess;
import com.grocery.app.model.Item;
import java.sql.SQLException;
import java.util.ArrayList;

public class ItemImpl implements ItemController {
    
    private final ItemDBAccess dbAccess = new ItemDBAccess();

    @Override 
    public boolean addItem(Item item) throws SQLException {
        validate(item);
        return dbAccess.add(item);
    }

    @Override 
    public boolean updateItem(Item item) throws SQLException {
        validate(item);
        return dbAccess.update(item);
    }

    @Override 
    public boolean deleteItem(String code) throws SQLException {
        if (dbAccess.isUsedInOrders(code)) {
            throw new IllegalArgumentException(code + " item already used in order, cannot be delete");
        }
        return dbAccess.delete(code);
    }

    @Override
    public Item searchItem(String code) throws SQLException {
        return dbAccess.search(code);
    }

    @Override 
    public ArrayList<Item> getAllItems() throws SQLException {
        return dbAccess.getAll();
    }

    private void validate(Item i) {
        if (i.getCode() == null || i.getCode().trim().isEmpty()) {
            throw new IllegalArgumentException("Code item cannot be empty");
        }
        if (i.getCode().length() > 6) {
            throw new IllegalArgumentException("Code item cannot exceed 6 characters");
        }
        if (i.getDescription() == null || i.getDescription().trim().isEmpty()) {
            throw new IllegalArgumentException("Description cannot be empty");
        }
        if (i.getQty() < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        if (i.getUnitPrice() < 0) {
            throw new IllegalArgumentException("Unit price cannot be negative");
        }
    }
}