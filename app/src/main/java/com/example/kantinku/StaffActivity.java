package com.example.kantinku;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.example.kantinku.db.DatabaseHelper;
import com.example.kantinku.model.Food;
import com.example.kantinku.model.Order;
import com.example.kantinku.model.User;
import com.example.kantinku.util.SessionManager;
import com.example.kantinku.util.Util;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Stall staff: register a stall, prepare orders and manage the menu. */
public class StaffActivity extends BaseActivity {

    private static final String[] CATEGORIES = {"Rice", "Noodles", "Snacks", "Drinks"};

    private DatabaseHelper db;
    private TabLayout tabs;
    private LinearLayout content;
    private int userId;
    private String stall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_staff);
        db = new DatabaseHelper(this);
        userId = new SessionManager(this).getUserId();
        User u = db.getUser(userId);
        if (u == null || !"Staff".equals(u.role)) {
            new SessionManager(this).logout();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        setupToolbar("My stall", false);
        content = findViewById(R.id.content);
        tabs = findViewById(R.id.tabs);
        tabs.addTab(tabs.newTab().setText("Orders"));
        tabs.addTab(tabs.newTab().setText("Menu"));
        tabs.addTab(tabs.newTab().setText("History"));
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            public void onTabSelected(TabLayout.Tab t) { render(); }
            public void onTabUnselected(TabLayout.Tab t) { }
            public void onTabReselected(TabLayout.Tab t) { render(); }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (content != null) render();
    }

    private void render() {
        content.removeAllViews();
        stall = db.getStall(userId);
        tabs.setVisibility(stall == null ? TabLayout.GONE : TabLayout.VISIBLE);
        if (stall == null) {
            showRegister();
            return;
        }
        if (getSupportActionBar() != null) getSupportActionBar().setTitle(stall);
        int tab = tabs.getSelectedTabPosition();
        if (tab == 0) showOrders();
        else if (tab == 1) showMenu();
        else showHistory();
    }

    private void showHistory() {
        Map<String, List<String[]>> orders = new LinkedHashMap<>();
        for (String[] row : db.stallHistory(stall)) {
            orders.computeIfAbsent(row[0], k -> new ArrayList<>()).add(row);
        }
        if (orders.isEmpty()) text("No history yet. Completed orders show up here.");
        for (List<String[]> lines : orders.values()) {
            String[] first = lines.get(0);
            StringBuilder sb = new StringBuilder("Order #" + first[0] + " (" + first[1] + ")\n"
                    + first[2] + "\n" + first[3] + "\n"
                    + Util.formatDate(Long.parseLong(first[4])));
            int total = 0;
            for (String[] l : lines) {
                sb.append("\n").append(l[5]);
                total += Integer.parseInt(l[6]);
            }
            sb.append("\nTotal: ").append(Util.rupiah(total));
            text(sb.toString());
        }
    }

    private void showRegister() {
        text("Register your stall, or take over one that has no owner yet.");
        EditText name = input(content, "New stall name", InputType.TYPE_CLASS_TEXT, "");
        button("Register stall", () -> {
            String n = Util.text(name);
            if (n.length() < 3) name.setError("Use at least 3 characters");
            else if (!db.registerStall(n, userId)) name.setError("That stall name is taken");
            else render();
        });
        for (String s : db.unownedStalls()) {
            button("Manage " + s, () -> confirm("Manage " + s + "?", () -> db.claimStall(s, userId)));
        }
    }

    private void showOrders() {
        Map<String, List<String[]>> orders = new LinkedHashMap<>();
        for (String[] row : db.stallQueue(stall)) {
            orders.computeIfAbsent(row[0], k -> new ArrayList<>()).add(row);
        }
        if (orders.isEmpty()) text("No orders to prepare. New orders show up here.");
        for (List<String[]> lines : orders.values()) {
            String[] first = lines.get(0);
            StringBuilder sb = new StringBuilder("Order #" + first[0] + " (" + first[1] + ")\n"
                    + first[2] + ", " + first[4] + "\nPickup: " + first[3]);
            for (String[] l : lines) {
                sb.append("\n\n").append(l[6]);
                if (l[7] != null && !l[7].isEmpty()) sb.append("\n").append(l[7]);
            }
            if (first[5] != null && !first[5].isEmpty()) sb.append("\n\nNote: ").append(first[5]);
            text(sb.toString());
            String next = Order.nextStatus(first[1]);
            if (next != null) {
                button("Mark as " + next.toLowerCase(), () -> {
                    // Skip if the customer cancelled while this screen was open.
                    Order o = db.getOrder(Integer.parseInt(first[0]));
                    if (o != null && !Order.CANCELLED.equals(o.status)) {
                        db.advanceStallOrder(o.id, stall, next);
                    }
                    render();
                });
            }
        }
    }

    private void showMenu() {
        button("Add menu item", () -> editFood(null));
        for (Food f : db.getStallFoods(stall)) {
            boolean on = db.isAvailable(f.id);
            text(f.name + "\n" + f.category + ", " + Util.rupiah(f.price) + (on ? "" : " (sold out)"));
            LinearLayout row = new LinearLayout(this);
            content.addView(row);
            small(row, "Edit", () -> editFood(f));
            small(row, on ? "Sold out" : "Available", () -> {
                db.setFoodFlag(f.id, "available", !on);
                render();
            });
            small(row, "Delete", () -> confirm("Delete " + f.name + "?",
                    () -> db.setFoodFlag(f.id, "deleted", true)));
        }
    }

    private void editFood(Food f) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(48, 16, 48, 0);
        EditText name = input(box, "Name", InputType.TYPE_CLASS_TEXT, f == null ? "" : f.name);
        EditText desc = input(box, "Description", InputType.TYPE_CLASS_TEXT, f == null ? "" : f.description);
        EditText price = input(box, "Price (Rp)", InputType.TYPE_CLASS_NUMBER, f == null ? "" : String.valueOf(f.price));
        Spinner category = new Spinner(this);
        category.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, CATEGORIES));
        for (int i = 0; i < CATEGORIES.length; i++) {
            if (f != null && CATEGORIES[i].equals(f.category)) category.setSelection(i);
        }
        box.addView(category);

        AlertDialog d = new MaterialAlertDialogBuilder(this)
                .setTitle(f == null ? "Add menu item" : "Edit menu item").setView(box)
                .setPositiveButton("Save", null).setNegativeButton("Cancel", null).show();
        d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String p = Util.text(price);
            if (Util.text(name).isEmpty()) name.setError("Enter a name");
            else if (!p.matches("[1-9]\\d{2,6}")) price.setError("Enter a price from 100 to 9999999");
            else {
                db.saveFood(f == null ? 0 : f.id, stall, Util.text(name), Util.text(desc),
                        category.getSelectedItem().toString(), Integer.parseInt(p));
                d.dismiss();
                Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
                render();
            }
        });
    }

    private void confirm(String title, Runnable action) {
        new MaterialAlertDialogBuilder(this).setTitle(title)
                .setPositiveButton("Yes", (d, w) -> { action.run(); render(); })
                .setNegativeButton("No", null).show();
    }

    private void text(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(16);
        t.setTextColor(getColor(R.color.text_primary));
        t.setPadding(0, 32, 0, 12);
        content.addView(t);
    }

    private void button(String label, Runnable action) {
        small(content, label, action);
    }

    private void small(LinearLayout parent, String label, Runnable action) {
        MaterialButton b = new MaterialButton(this);
        b.setText(label);
        b.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.setMarginEnd(16);
        parent.addView(b, lp);
    }

    private EditText input(LinearLayout parent, String hint, int type, String value) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setInputType(type);
        e.setText(value);
        parent.addView(e);
        return e;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add("My profile");
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        startActivity(new Intent(this, ProfileActivity.class));
        return true;
    }
}