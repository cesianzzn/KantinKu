package com.example.kantinku.util;

import com.example.kantinku.model.CartItem;

import java.util.ArrayList;
import java.util.List;

/** In-memory shopping cart shared by all activities. */
public final class CartManager {
    private static final List<CartItem> ITEMS = new ArrayList<>();

    private CartManager() {
    }

    public static List<CartItem> getItems() {
        return ITEMS;
    }

    /** Adds an item; identical dish + options are merged into one line. */
    public static void add(CartItem item) {
        if (item == null) return;
        for (CartItem existing : ITEMS) {
            if (existing.foodId == item.foodId && java.util.Objects.equals(existing.options, item.options)) {
                existing.qty = Math.min(20, existing.qty + item.qty);
                return;
            }
        }
        ITEMS.add(item);
    }

    public static int getCount() {
        int count = 0;
        for (CartItem item : ITEMS) count += item.qty;
        return count;
    }

    public static int getTotal() {
        int total = 0;
        for (CartItem item : ITEMS) total += item.getSubtotal();
        return total;
    }

    public static void clear() {
        ITEMS.clear();
    }
}
