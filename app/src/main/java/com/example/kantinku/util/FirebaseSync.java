package com.example.kantinku.util;

import android.util.Log;

import com.example.kantinku.model.CartItem;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Menyalin pesanan dari SQLite ke Cloud Firestore (cloud backup). */
public final class FirebaseSync {
    private static final String TAG = "FirebaseSync";

    private FirebaseSync() {
    }

    public static void uploadOrder(long orderId, int userId, String userName,
                                   List<CartItem> items, int total, String pickup,
                                   String type, String payment, String notes) {
        List<Map<String, Object>> lines = new ArrayList<>();
        for (CartItem item : items) {
            Map<String, Object> line = new HashMap<>();
            line.put("name", item.name);
            line.put("qty", item.qty);
            line.put("unitPrice", item.unitPrice);
            line.put("options", item.options);
            lines.add(line);

        }



        Map<String, Object> order = new HashMap<>();
        order.put("orderId", orderId);
        order.put("userId", userId);
        order.put("userName", userName);
        order.put("total", total);
        order.put("pickupTime", pickup);
        order.put("orderType", type);
        order.put("payment", payment);
        order.put("notes", notes);
        order.put("status", "Pending");
        order.put("createdAt", System.currentTimeMillis());
        order.put("items", lines);

        FirebaseFirestore.getInstance()
                .collection("orders")
                .document("user" + userId + "_order" + orderId)
                .set(order)
                .addOnSuccessListener(v -> Log.d(TAG, "Order uploaded"))
                .addOnFailureListener(e -> Log.e(TAG, "Upload failed", e));
    }
    public static Task<Void> uploadUser(long userId, String name, String studentId, String email,
                                  String faculty, String role, int spicePref) {
        Map<String, Object> user = new HashMap<>();
        user.put("userId", userId);
        user.put("name", name);
        user.put("studentId", studentId);
        user.put("email", email);
        user.put("faculty", faculty);
        user.put("role", role);
        user.put("spicePref", spicePref);
        user.put("createdAt", System.currentTimeMillis());

        return FirebaseFirestore.getInstance()
                .collection("users")
                .document(email)
                .set(user)
                .addOnSuccessListener(v -> Log.d(TAG, "User uploaded"))
                .addOnFailureListener(e -> Log.e(TAG, "User upload failed", e));
    }
}