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
    private static final int DB_VERSION = 3;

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
        upgradeToV3(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion == 2) {
            upgradeToV3(db);   // keeps existing accounts and orders
            return;
        }
        db.execSQL("DROP TABLE IF EXISTS stalls");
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

    public User findByEmail(String email) {
        try (Cursor c = getReadableDatabase().query("users", null, "email=?",
                new String[]{email}, null, null, null)) {
            return c.moveToFirst() ? readUser(c) : null;
        }
    }

    /** Local profile copy. Passwords live only in Firebase. Keeps the id, so orders and stall stay linked. */
    public User upsertUser(String name, String studentId, String email, String faculty,
                           String role, int spicePref) {
        User old = findByEmail(email);
        if (old == null) {
            insertUser(name, studentId, email, "", faculty, role, spicePref);
        } else {
            ContentValues v = new ContentValues();
            v.put("name", name);
            v.put("student_id", studentId);
            v.put("faculty", faculty);
            v.put("role", role);
            v.put("spice_pref", spicePref);
            v.put("password", "");
            getWritableDatabase().update("users", v, "email=?", new String[]{email});
        }
        return findByEmail(email);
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
        StringBuilder where = new StringBuilder("available=1 AND deleted=0");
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
                line.put("status", Order.PENDING);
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
        getWritableDatabase().update("order_items", v, "order_id=?", new String[]{String.valueOf(orderId)});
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

    // ------------------------------------------------------------------ stalls (staff)

    private void upgradeToV3(SQLiteDatabase db) {
        db.execSQL("ALTER TABLE foods ADD COLUMN available INTEGER NOT NULL DEFAULT 1");
        db.execSQL("ALTER TABLE foods ADD COLUMN deleted INTEGER NOT NULL DEFAULT 0");
        db.execSQL("ALTER TABLE order_items ADD COLUMN status TEXT NOT NULL DEFAULT 'Pending'");
        db.execSQL("UPDATE order_items SET status=(SELECT status FROM orders WHERE orders.id=order_id)");
        db.execSQL("CREATE TABLE stalls (name TEXT PRIMARY KEY COLLATE NOCASE, owner_id INTEGER UNIQUE)");
        db.execSQL("INSERT OR IGNORE INTO stalls(name) SELECT DISTINCT stall FROM foods");
    }

    /** @return the stall owned by this user, or null */
    public String getStall(int ownerId) {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT name FROM stalls WHERE owner_id=?",
                new String[]{String.valueOf(ownerId)})) {
            return c.moveToFirst() ? c.getString(0) : null;
        }
    }

    public List<String> unownedStalls() {
        List<String> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT name FROM stalls WHERE owner_id IS NULL ORDER BY name", null)) {
            while (c.moveToNext()) list.add(c.getString(0));
        }
        return list;
    }

    public boolean registerStall(String name, int ownerId) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("owner_id", ownerId);
        return getWritableDatabase().insert("stalls", null, v) != -1;
    }

    public void claimStall(String name, int ownerId) {
        ContentValues v = new ContentValues();
        v.put("owner_id", ownerId);
        getWritableDatabase().update("stalls", v, "name=? AND owner_id IS NULL", new String[]{name});
    }

    /** Includes sold-out items. */
    public List<Food> getStallFoods(String stall) {
        List<Food> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query("foods", null, "stall=? AND deleted=0",
                new String[]{stall}, null, null, "name ASC")) {
            while (c.moveToNext()) list.add(readFood(c));
        }
        return list;
    }

    public boolean isAvailable(int foodId) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT 1 FROM foods WHERE id=? AND available=1 AND deleted=0",
                new String[]{String.valueOf(foodId)})) {
            return c.moveToFirst();
        }
    }

    /** id 0 adds a new item. */
    public void saveFood(int id, String stall, String name, String desc, String category, int price) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("description", desc);
        v.put("category", category);
        v.put("price", price);
        if (id == 0) {
            v.put("stall", stall);
            v.put("emoji", "🍽️");
            getWritableDatabase().insert("foods", null, v);
        } else {
            getWritableDatabase().update("foods", v, "id=? AND stall=?",
                    new String[]{String.valueOf(id), stall});
        }
    }

    /** column is "available" or "deleted". */
    public void setFoodFlag(int id, String column, boolean on) {
        ContentValues v = new ContentValues();
        v.put(column, on ? 1 : 0);
        getWritableDatabase().update("foods", v, "id=?", new String[]{String.valueOf(id)});
    }

    /** Open lines for one stall: {orderId, status, customer, pickup, type, notes, item, options}. */
    public List<String[]> stallQueue(String stall) {
        List<String[]> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT o.id, i.status, u.name, o.pickup_time, o.order_type, o.notes,"
                        + " i.qty || 'x ' || i.name, i.options FROM order_items i"
                        + " JOIN orders o ON o.id=i.order_id JOIN foods f ON f.id=i.food_id"
                        + " JOIN users u ON u.id=o.user_id WHERE f.stall=?"
                        + " AND i.status NOT IN ('Completed','Cancelled') ORDER BY o.created_at, i.id",
                new String[]{stall})) {
            while (c.moveToNext()) {
                String[] row = new String[8];
                for (int i = 0; i < 8; i++) row[i] = c.getString(i);
                list.add(row);
            }
        }
        return list;
    }

    /** Moves this stall's lines forward, then derives the whole order's status. */
    public void advanceStallOrder(int orderId, String stall, String next) {
        SQLiteDatabase db = getWritableDatabase();
        String[] id = {String.valueOf(orderId)};
        db.execSQL("UPDATE order_items SET status=? WHERE order_id=? AND status<>'Cancelled'"
                        + " AND food_id IN (SELECT id FROM foods WHERE stall=?)",
                new Object[]{next, orderId, stall});
        int total = 0, pending = 0, done = 0, ready = 0;
        try (Cursor c = db.rawQuery("SELECT status FROM order_items WHERE order_id=?", id)) {
            while (c.moveToNext()) {
                total++;
                String s = c.getString(0);
                if (Order.PENDING.equals(s)) pending++;
                if (Order.READY.equals(s)) ready++;
                if (Order.COMPLETED.equals(s)) done++;
            }
        }
        ContentValues v = new ContentValues();
        v.put("status", done == total ? Order.COMPLETED : ready + done == total ? Order.READY
                                                          : pending == total ? Order.PENDING : Order.PREPARING);
        db.update("orders", v, "id=?", id);
    }

    /** Finished lines of one stall: {orderId, status, buyer, email, createdAt, item, subtotal}. */
    public List<String[]> stallHistory(String stall) {
        List<String[]> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT o.id, i.status, u.name, u.email, o.created_at,"
                        + " i.qty || 'x ' || i.name, i.qty * i.unit_price FROM order_items i"
                        + " JOIN orders o ON o.id=i.order_id JOIN foods f ON f.id=i.food_id"
                        + " JOIN users u ON u.id=o.user_id WHERE f.stall=?"
                        + " AND i.status IN ('Completed','Cancelled')"
                        + " ORDER BY o.created_at DESC, i.id",
                new String[]{stall})) {
            while (c.moveToNext()) {
                String[] row = new String[7];
                for (int i = 0; i < 7; i++) row[i] = c.getString(i);
                list.add(row);
            }
        }
        return list;
    }
}
