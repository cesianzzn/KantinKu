package com.example.kantinku.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.kantinku.model.CartItem;
import com.example.kantinku.model.Food;
import com.example.kantinku.model.Order;
import com.example.kantinku.model.OrderLine;
import com.example.kantinku.model.User;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLite database of KantinKu.
 * Tables: users, foods, orders, order_items.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "kantinku.db";
    private static final int DB_VERSION = 2;

    public DatabaseHelper(Context context) {
        super(context.getApplicationContext(), DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "name TEXT NOT NULL,"
                + "student_id TEXT NOT NULL,"
                + "email TEXT NOT NULL UNIQUE,"
                + "password TEXT NOT NULL,"
                + "faculty TEXT NOT NULL,"
                + "role TEXT NOT NULL,"
                + "spice_pref INTEGER NOT NULL DEFAULT 2,"
                + "created_at INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE foods ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "name TEXT NOT NULL,"
                + "description TEXT,"
                + "category TEXT NOT NULL,"
                + "stall TEXT,"
                + "emoji TEXT,"
                + "price INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE orders ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "user_id INTEGER NOT NULL,"
                + "total INTEGER NOT NULL,"
                + "pickup_time TEXT,"
                + "order_type TEXT,"
                + "payment TEXT,"
                + "notes TEXT,"
                + "status TEXT NOT NULL,"
                + "created_at INTEGER NOT NULL,"
                + "FOREIGN KEY(user_id) REFERENCES users(id))");

        db.execSQL("CREATE TABLE order_items ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "order_id INTEGER NOT NULL,"
                + "food_id INTEGER NOT NULL,"
                + "name TEXT NOT NULL,"
                + "emoji TEXT,"
                + "qty INTEGER NOT NULL,"
                + "unit_price INTEGER NOT NULL,"
                + "options TEXT,"
                + "FOREIGN KEY(order_id) REFERENCES orders(id))");

        seedFoods(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS order_items");
        db.execSQL("DROP TABLE IF EXISTS orders");
        db.execSQL("DROP TABLE IF EXISTS foods");
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }

    // ------------------------------------------------------------------ seed data

    private void seedFoods(SQLiteDatabase db) {
        // Rice
        addFood(db, "Nasi Goreng Spesial", "Fried rice with chicken, egg, crackers and pickles.", "Rice", "Comeback Food", "🍛", 15000);
        addFood(db, "Ayam Geprek", "Crispy fried chicken smashed with fresh sambal, served with rice.", "Rice", "Warung Teh Marni", "🍗", 12000);
        addFood(db, "Nasi Rendang", "Slow-cooked beef rendang with rice and cassava leaves.", "Rice", "Nasi Padang PU", "🍖", 18000);
        addFood(db, "Chicken Katsu Rice", "Breaded chicken cutlet with Japanese curry sauce.", "Rice", "Kantin Ibu Imanuel", "🍱", 18000);
        // Noodles
        addFood(db, "Ramyeon", "Stir-fried noodles with vegetables, egg and sweet soy sauce.", "Noodles", "Sahabat Cafe", "🍜", 14000);
        addFood(db, "Mie Ayam Bakso", "Chicken noodles topped with two meatballs and wonton.", "Noodles", "Mie Pak Joko", "🍲", 16000);
        addFood(db, "Kwetiau Goreng", "Flat rice noodles fried with shrimp and bean sprouts.", "Noodles", "Mie Pak Joko", "🥘", 17000);
        addFood(db, "Indomie Telur", "Classic instant noodles with a fried egg on top.", "Noodles", "Kantin Snack Corner", "🍝", 12000);
        // Snacks
        addFood(db, "Gorengan Mix (4 pcs)", "Tempe, tofu and vegetable fritters with green chili.", "Snacks", "Kantin Snack Corner", "🍤", 8000);
        addFood(db, "Batagor", "Fried fish dumplings with peanut sauce.", "Snacks", "Kantin Snack Corner", "🥟", 12000);
        addFood(db, "Pisang Goreng Keju", "Fried banana with grated cheese and chocolate.", "Snacks", "Kantin Snack Corner", "🍌", 10000);
        addFood(db, "French Fries", "Crispy potato fries with your choice of sauce.", "Snacks", "Kantin Snack Corner", "🍟", 10000);
        // Drinks
        addFood(db, "Es Teh Manis", "Sweet iced tea, the campus classic.", "Drinks", "Es & Kopi Corner", "🍵", 5000);
        addFood(db, "Es Jeruk", "Fresh squeezed orange over ice.", "Drinks", "Es & Kopi Corner", "🍊", 7000);
        addFood(db, "Kopi Susu", "Iced coffee with milk and palm sugar.", "Drinks", "Es & Kopi Corner", "☕", 12000);
        addFood(db, "Thai Tea", "Creamy Thai tea served cold.", "Drinks", "Thai Tea Vimi", "🧋", 18000);
    }

    private void addFood(SQLiteDatabase db, String name, String desc, String category,
                         String stall, String emoji, int price) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("description", desc);
        v.put("category", category);
        v.put("stall", stall);
        v.put("emoji", emoji);
        v.put("price", price);
        db.insert("foods", null, v);
    }

    // ------------------------------------------------------------------ users

    public boolean emailExists(String email) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT 1 FROM users WHERE email=?", new String[]{email})) {
            return c.moveToFirst();
        }
    }

    /** @return new row id, or -1 on failure */
    public long insertUser(String name, String studentId, String email, String passwordHash,
                           String faculty, String role, int spicePref) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("student_id", studentId);
        v.put("email", email);
        v.put("password", passwordHash);
        v.put("faculty", faculty);
        v.put("role", role);
        v.put("spice_pref", spicePref);
        v.put("created_at", System.currentTimeMillis());
        return getWritableDatabase().insert("users", null, v);
    }

    /** @return the user when email + password hash match, otherwise null */
    public User login(String email, String passwordHash) {
        try (Cursor c = getReadableDatabase().query("users", null, "email=? AND password=?",
                new String[]{email, passwordHash}, null, null, null)) {
            return c.moveToFirst() ? readUser(c) : null;
        }
    }

    public User getUser(int id) {
        try (Cursor c = getReadableDatabase().query("users", null, "id=?",
                new String[]{String.valueOf(id)}, null, null, null)) {
            return c.moveToFirst() ? readUser(c) : null;
        }
    }

    public void updateProfile(int id, String name, String faculty, int spicePref) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("faculty", faculty);
        v.put("spice_pref", spicePref);
        getWritableDatabase().update("users", v, "id=?", new String[]{String.valueOf(id)});
    }

    private User readUser(Cursor c) {
        User u = new User();
        u.id = c.getInt(c.getColumnIndexOrThrow("id"));
        u.name = c.getString(c.getColumnIndexOrThrow("name"));
        u.studentId = c.getString(c.getColumnIndexOrThrow("student_id"));
        u.email = c.getString(c.getColumnIndexOrThrow("email"));
        u.faculty = c.getString(c.getColumnIndexOrThrow("faculty"));
        u.role = c.getString(c.getColumnIndexOrThrow("role"));
        u.spicePref = c.getInt(c.getColumnIndexOrThrow("spice_pref"));
        return u;
    }

    // ------------------------------------------------------------------ foods

    public List<Food> getFoods(String category, String search) {
        List<Food> list = new ArrayList<>();
        StringBuilder where = new StringBuilder("1=1");
        List<String> args = new ArrayList<>();

        if (category != null && !category.equals("All")) {
            where.append(" AND category=?");
            args.add(category);
        }
        if (search != null && !search.trim().isEmpty()) {
            where.append(" AND (name LIKE ? OR stall LIKE ?)");
            String like = "%" + search.trim() + "%";
            args.add(like);
            args.add(like);
        }

        try (Cursor c = getReadableDatabase().query("foods", null, where.toString(),
                args.toArray(new String[0]), null, null, "name ASC")) {
            while (c.moveToNext()) {
                list.add(readFood(c));
            }
        }
        return list;
    }

    public Food getFood(int id) {
        try (Cursor c = getReadableDatabase().query("foods", null, "id=?",
                new String[]{String.valueOf(id)}, null, null, null)) {
            return c.moveToFirst() ? readFood(c) : null;
        }
    }

    private Food readFood(Cursor c) {
        Food f = new Food();
        f.id = c.getInt(c.getColumnIndexOrThrow("id"));
        f.name = c.getString(c.getColumnIndexOrThrow("name"));
        f.description = c.getString(c.getColumnIndexOrThrow("description"));
        f.category = c.getString(c.getColumnIndexOrThrow("category"));
        f.stall = c.getString(c.getColumnIndexOrThrow("stall"));
        f.emoji = c.getString(c.getColumnIndexOrThrow("emoji"));
        f.price = c.getInt(c.getColumnIndexOrThrow("price"));
        return f;
    }

    // ------------------------------------------------------------------ orders

    /**
     * Saves an order and all its lines in one transaction.
     * @return the new order id, or -1 on failure
     */
    public long placeOrder(int userId, List<CartItem> items, String pickupTime,
                           String orderType, String payment, String notes) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            int total = 0;
            for (CartItem item : items) {
                total += item.getSubtotal();
            }

            ContentValues order = new ContentValues();
            order.put("user_id", userId);
            order.put("total", total);
            order.put("pickup_time", pickupTime);
            order.put("order_type", orderType);
            order.put("payment", payment);
            order.put("notes", notes);
            order.put("status", Order.PENDING);
            order.put("created_at", System.currentTimeMillis());
            long orderId = db.insert("orders", null, order);
            if (orderId == -1) {
                return -1;
            }

            for (CartItem item : items) {
                ContentValues line = new ContentValues();
                line.put("order_id", orderId);
                line.put("food_id", item.foodId);
                line.put("name", item.name);
                line.put("emoji", item.emoji);
                line.put("qty", item.qty);
                line.put("unit_price", item.unitPrice);
                line.put("options", item.options);
                db.insert("order_items", null, line);
            }

            db.setTransactionSuccessful();
            return orderId;
        } finally {
            db.endTransaction();
        }
    }

    private static final String ORDER_SELECT =
            "SELECT o.id, o.total, o.pickup_time, o.order_type, o.payment, o.notes, o.status, o.created_at,"
                    + " (SELECT GROUP_CONCAT(qty || 'x ' || name, ', ') FROM order_items"
                    + "   WHERE order_id = o.id) AS summary"
                    + " FROM orders o ";

    public List<Order> getOrders(int userId) {
        List<Order> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                ORDER_SELECT + "WHERE o.user_id = ? ORDER BY o.created_at DESC, o.id DESC",
                new String[]{String.valueOf(userId)})) {
            while (c.moveToNext()) {
                list.add(readOrder(c));
            }
        }
        return list;
    }

    public Order getOrder(int orderId) {
        try (Cursor c = getReadableDatabase().rawQuery(
                ORDER_SELECT + "WHERE o.id = ?", new String[]{String.valueOf(orderId)})) {
            return c.moveToFirst() ? readOrder(c) : null;
        }
    }

    public List<OrderLine> getOrderLines(int orderId) {
        List<OrderLine> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query("order_items", null, "order_id=?",
                new String[]{String.valueOf(orderId)}, null, null, "id ASC")) {
            while (c.moveToNext()) {
                OrderLine l = new OrderLine();
                l.name = c.getString(c.getColumnIndexOrThrow("name"));
                l.emoji = c.getString(c.getColumnIndexOrThrow("emoji"));
                l.qty = c.getInt(c.getColumnIndexOrThrow("qty"));
                l.unitPrice = c.getInt(c.getColumnIndexOrThrow("unit_price"));
                l.options = c.getString(c.getColumnIndexOrThrow("options"));
                list.add(l);
            }
        }
        return list;
    }

    public void updateOrderStatus(int orderId, String status) {
        ContentValues v = new ContentValues();
        v.put("status", status);
        getWritableDatabase().update("orders", v, "id=?", new String[]{String.valueOf(orderId)});
    }

    public int countOrders(int userId) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM orders WHERE user_id=?", new String[]{String.valueOf(userId)})) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    private Order readOrder(Cursor c) {
        Order o = new Order();
        o.id = c.getInt(c.getColumnIndexOrThrow("id"));
        o.total = c.getInt(c.getColumnIndexOrThrow("total"));
        o.pickupTime = c.getString(c.getColumnIndexOrThrow("pickup_time"));
        o.orderType = c.getString(c.getColumnIndexOrThrow("order_type"));
        o.payment = c.getString(c.getColumnIndexOrThrow("payment"));
        o.notes = c.getString(c.getColumnIndexOrThrow("notes"));
        o.status = c.getString(c.getColumnIndexOrThrow("status"));
        o.createdAt = c.getLong(c.getColumnIndexOrThrow("created_at"));
        o.summary = c.getString(c.getColumnIndexOrThrow("summary"));
        return o;
    }
}
