package com.grocery.app.controller;

import com.grocery.app.model.OrderSummary;
import com.grocery.app.model.Payment;
import java.sql.SQLException;
import java.util.List;

public interface PaymentController {
    String nextPaymentId() throws SQLException;

    List<OrderSummary> getUnpaidOrders() throws SQLException;

    Payment pay(String orderId, double discount, double cash) throws SQLException;
    
    List<Payment> getAllPayments() throws SQLException;

    boolean deletePayment(String paymentId) throws SQLException;
}   