package com.grocery.app.model;

import java.time.LocalDate;

public class Order extends BaseEntity {
    
    private String id;
    private String customerId;
    private LocalDate date;

    public Order(String id, String customerId, LocalDate date) {
        this.id = id;
        this.customerId = customerId;
        this.date = date;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    @Override
    public String getKey() {
        return id;
    }

    @Override
    public String toString() {
        return "Order[id=" + id + ", customerId=" + customerId + ", date=" + date + "]";
    }
}   