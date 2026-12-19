package com.grocery.app.controller;

import com.grocery.app.model.Order;
import com.grocery.app.model.OrderDetail;
import com.grocery.app.model.OrderSummary;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface OrderController {
    String nextOrderId() throws SQLException;

    Order placeOrder(String customerId, LocalDate date, List<OrderDetail> lines) throws SQLException;

    boolean cancelOrder(String orderId) throws SQLException;

    List<OrderSummary> getOrderSummaries() throws SQLException;
    
    List<OrderDetail> getOrderDetails(String orderId) throws SQLException;
}