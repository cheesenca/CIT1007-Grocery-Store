package com.grocery.app.controller.impl;

import com.grocery.app.controller.PaymentController;
import com.grocery.app.dbAccess.OrderDBAccess;
import com.grocery.app.dbAccess.OrderDetailDBAccess;
import com.grocery.app.dbAccess.PaymentDBAccess;
import com.grocery.app.model.OrderSummary;
import com.grocery.app.model.Payment;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PaymentImpl implements PaymentController {
    
    private static final double EPS = 0.005;

    private final PaymentDBAccess paymentDB = new PaymentDBAccess();
    private final OrderDBAccess orderDB = new OrderDBAccess();
    private final OrderDetailDBAccess detailDB = new OrderDetailDBAccess();

    @Override 
    public String nextPaymentId() throws SQLException {
        return paymentDB.nextId();
    }

    @Override
    public List<OrderSummary> getUnpaidOrders() throws SQLException {
        List<OrderSummary> unpaid = new ArrayList<>();
        for (OrderSummary s : orderDB.getSummaries()) {
            if (!s.isPaid()) {
                unpaid.add(s);
            }
        }
        return unpaid;
    }  

    @Override
    public Payment pay(String orderId, double discount, double cash) throws SQLException {
        if (orderId == null || orderId.trim().isEmpty() || orderDB.search(orderId) == null) {
            throw new IllegalArgumentException("Choose the valid order");
        }
        if (paymentDB.searchByOrder(orderId) != null) {
            throw new IllegalArgumentException("Order " + orderId + " already paid");
        }

        double total = detailDB.getTotal(orderId);
        if (total <= 0) {
            throw new IllegalArgumentException("Order " + orderId + " don't have item");
        }
        if (discount < 0 || discount > total + EPS) {
            throw new IllegalArgumentException("Discount must be in 0 and total order range");
        }

        double net = total - discount;
        if (cash + EPS < net) {
            throw new IllegalArgumentException("Insufficient money, Total: " + String.format("%.2f", net));
        }

        Payment p = new Payment(paymentDB.nextId(), orderId, total, discount, cash);
        paymentDB.add(p);
        return p;
    }

    @Override 
    public List<Payment> getAllPayments() throws SQLException {
        return paymentDB.getAll();
    }

    @Override 
    public boolean deletePayment(String paymentId) throws SQLException {
        return paymentDB.delete(paymentId);
    }  
} 