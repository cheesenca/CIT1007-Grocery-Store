package com.grocery.app.model;

public class Item extends BaseEntity {
    
    private String code;
    private String description;
    private int qty;
    private double unitPrice;

    public Item(String code, String description, int qty, double unitPrice) {
        this.code = code;
        this.description = description;
        this.qty = qty;
        this.unitPrice = unitPrice;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    @Override
    public String getKey() {
        return code;
    }

    @Override
    public String toString() {
        return "Item[code=" + code + ", description=" + description + ", qty=" + qty + ", unitPrice=" + unitPrice + "]";
    }
}