package com.example.kantinku.model;

public class Order {
    public static final String PENDING = "Pending";
    public static final String PREPARING = "Preparing";
    public static final String READY = "Ready for pickup";
    public static final String COMPLETED = "Completed";
    public static final String CANCELLED = "Cancelled";

    public int id;
    public int total;
    public String pickupTime;
    public String orderType;
    public String payment;
    public String notes;
    public String status;
    public long createdAt;
    public String summary;   // "2x Nasi Goreng, 1x Es Teh"

    /** Next step of the order workflow, or null when the order is finished. */
    public static String nextStatus(String current) {
        if (PENDING.equals(current)) return PREPARING;
        if (PREPARING.equals(current)) return READY;
        if (READY.equals(current)) return COMPLETED;
        return null;
    }
}
