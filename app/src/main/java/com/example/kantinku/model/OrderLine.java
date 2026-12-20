package com.example.kantinku.model;

public class OrderLine {
    public String name;
    public String emoji;
    public int qty;
    public int unitPrice;
    public String options;

    public int getSubtotal() {
        return unitPrice * qty;
    }
}
