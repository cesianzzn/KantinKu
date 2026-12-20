package com.example.kantinku.model;

/** One line in the shopping cart (kept in memory by CartManager). */
public class CartItem {
    public final int foodId;
    public final String name;
    public final String emoji;
    public final int unitPrice;   // base price + extras
    public int qty;
    public final String options;  // e.g. "Spice: Hot, Fried egg"

    public CartItem(int foodId, String name, String emoji, int unitPrice, int qty, String options) {
        this.foodId = foodId;
        this.name = name;
        this.emoji = emoji;
        this.unitPrice = unitPrice;
        this.qty = qty;
        this.options = options;
    }

    public int getSubtotal() {
        return unitPrice * qty;
    }
}
