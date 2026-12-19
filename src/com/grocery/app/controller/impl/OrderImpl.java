package com.grocery.app.controller.impl;

import com.grocery.app.controller.OrderController;
import com.grocery.app.dbAccess.CustomerDBAccess;
import com.grocery.app.dbAccess.ItemDBAccess;
import com.grocery.app.dbAccess.OrderDBAccess;
import com.grocery.app.dbAccess.OrderDetailDBAccess;
import com.grocery.app.dbAccess.PaymentDBAccess;
import com.grocery.app.model.Item;
import com.grocery.app.model.Order;
import com.grocery.app.model.OrderDetail;
import com.grocery.app.model.OrderSummary;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class OrderImpl implements OrderController {
    
    private final OrderDBAccess orderDB = new OrderDBAccess();
    private final OrderDetailDBAccess detailDB = new OrderDetailDBAccess();
    private final CustomerDBAccess customerDB = new CustomerDBAccess();
    private final ItemDBAccess itemDB = new ItemDBAccess();
    private final PaymentDBAccess paymentDB = new PaymentDBAccess();
    
    @Override 
    public String nextOrderId() throws SQLException {
        return orderDB.nextId();
    }

    @Override 
    public Order placeOrder(String customerId, LocalDate date, List<OrderDetail> lines) throws SQLException {
        if (customerId == null || customerId.trim().isEmpty()) {
            throw new IllegalArgumentException("Choose the customer first");
        }
        if (customerDB.search(customerId) == null) {
            throw new IllegalArgumentException("Customer " + customerId + " Not Found");
        }
        if (date == null) {
            throw new IllegalArgumentException("Date must be fill");
        }
        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("Cart is empty");
        }

        List<OrderDetail> clean = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (OrderDetail d : lines) {
            if (d.getQty() <= 0) {
                throw new IllegalArgumentException("Quantity item " + d.getItemCode() + " must be greater than 0");
            }
            if (!seen.add(d.getItemCode())) {
                throw new IllegalArgumentException("Item " + d.getItemCode() + " appear more than once");
            }
            
            Item item = itemDB.search(d.getItemCode());
            if (item == null) {
                throw new IllegalArgumentException("Item " + d.getItemCode() + " not found");
            }
            clean.add(new OrderDetail(null, item.getCode(), d.getQty(), item.getUnitPrice()));
        }

        Order order = new Order(orderDB.nextId(), customerId, date);
        orderDB.placeOrder(order, clean);
        return order;
    }

    @Override 
    public boolean cancelOrder(String orderId) throws SQLException {
        if (paymentDB.searchByOrder(orderId) != null) {
            throw new IllegalArgumentException("Order " + orderId + " has already been paid. Please delete the payment first");
        }
        return orderDB.cancelOrder(orderId);
    }

    @Override
    public List<OrderSummary> getOrderSummaries() throws SQLException {
        return orderDB.getSummaries();
    }

    @Override 
    public List<OrderDetail> getOrderDetails(String orderId) throws SQLException {
        return detailDB.getByOrder(orderId);
    }
}