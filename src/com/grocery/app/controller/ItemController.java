package com.grocery.app.controller;

import com.grocery.app.model.Item;
import java.sql.SQLException;
import java.util.ArrayList;

public interface ItemController {
    boolean addItem(Item item) throws SQLException;
    
    boolean updateItem(Item item) throws SQLException;

    boolean deleteItem(String code) throws SQLException;

    Item searchItem(String code) throws SQLException;

    ArrayList<Item> getAllItems() throws SQLException;
}