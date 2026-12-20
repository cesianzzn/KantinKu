package com.example.kantinku.model;

/** A menu item sold by one of the canteen stalls. */
public class Food {
    public int id;
    public String name;
    public String description;
    public String category;   // Rice, Noodles, Snacks, Drinks
    public String stall;
    public String emoji;
    public int price;         // in Rupiah
}
