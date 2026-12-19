package com.grocery.app.model;

import java.time.LocalDate;

public class OrderSummary {
    
    private final String orderId;
    private final String customerId;
    private final String customerName;
    private final LocalDate date;
    private final double total;
    private final boolean paid;

    public OrderSummary(String orderId, String customerId, String customerName, LocalDate date, double total, boolean paid) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.date = date;
        this.total = total;
        this.paid = paid;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public LocalDate getDate() {
        return date;
    }

    public double getTotal() {
        return total;
    }

    public boolean isPaid() {
        return paid;
    }
}