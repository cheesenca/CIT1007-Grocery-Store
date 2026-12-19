package com.grocery.app.model;

public class Payment extends BaseEntity {
    
    private String pid;
    private String orderId;
    private double total;
    private double discount;
    private double cash;

    public Payment(String pid, String orderId, double total, double discount, double cash) {
        this.pid = pid;
        this.orderId = orderId;
        this.total = total;
        this.discount = discount;
        this.cash = cash;
    }

    public String getPid() {
        return pid;
    }

    public void setPid(String pid) {
        this.pid = pid;
    } 

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public double getDiscount() {
        return discount;
    }

    public void setDiscount(double discount) {
        this.discount = discount;
    }

    public double getCash() {
        return cash;
    }

    public void setCash(double cash) {
        this.cash = cash;
    }

    public double getNetTotal() {
        return Math.max(0, total - discount);
    }

    public double getBalance() {
        return cash - getNetTotal();
    }

    @Override
    public String getKey() {
        return pid;
    }

    @Override 
    public String toString() {
        return "Payment[pid=" + pid + ", orderId=" + orderId + ", total=" + total + ", discount=" + discount + ", cash=" + cash + "]";
    }
}