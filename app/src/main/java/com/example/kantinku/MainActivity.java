package com.example.kantinku;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kantinku.adapter.FoodAdapter;
import com.example.kantinku.db.DatabaseHelper;
import com.example.kantinku.model.Food;
import com.example.kantinku.model.User;
import com.example.kantinku.util.CartManager;
import com.example.kantinku.util.SessionManager;
import com.example.kantinku.util.Util;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.ArrayList;
import java.util.List;

/** Home screen: browse and search the canteen menu. */
public class MainActivity extends BaseActivity {

    private static final String[] CATEGORY_LABELS = {"🍽  All", "🍚  Rice", "🍜  Noodles", "🍟  Snacks", "🥤  Drinks"};
    private static final String[] CATEGORY_VALUES = {"All", "Rice", "Noodles", "Snacks", "Drinks"};

    private DatabaseHelper db;
    private SessionManager session;
    private FoodAdapter adapter;
    private TextView tvGreeting, tvEmpty;
    private EditText etSearch;
    private ExtendedFloatingActionButton fabCart;
    private String selectedCategory = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setupToolbar("KantinKu", false);

        db = new DatabaseHelper(this);
        session = new SessionManager(this);
        tvGreeting = findViewById(R.id.tvGreeting);
        tvEmpty = findViewById(R.id.tvEmpty);
        etSearch = findViewById(R.id.etSearch);
        fabCart = findViewById(R.id.fabCart);

        RecyclerView rv = findViewById(R.id.rvFoods);
        rv.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new FoodAdapter(new ArrayList<>(), food -> {
            Intent intent = new Intent(this, ItemDetailActivity.class);
            intent.putExtra(ItemDetailActivity.EXTRA_FOOD_ID, food.id);
            startActivity(intent);
        });
        rv.setAdapter(adapter);

        setupChips();

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                loadFoods();
            }
        });

        fabCart.setOnClickListener(v -> startActivity(new Intent(this, CartActivity.class)));
        findViewById(R.id.navCart).setOnClickListener(v -> startActivity(new Intent(this, CartActivity.class)));
        findViewById(R.id.navOrders).setOnClickListener(v -> startActivity(new Intent(this, OrderHistoryActivity.class)));
        findViewById(R.id.navAccount).setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));

    }

    @Override
    protected void onResume() {
        super.onResume();
        User user = db.getUser(session.getUserId());
        if (user == null) {
            // Session points to a user that no longer exists: go back to login.
            session.logout();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            return;
        }
        String name = user.name != null ? user.name.trim() : "";
        String firstName = name.isEmpty() ? "User" : name.split("\\s+")[0];
        tvGreeting.setText("Hi, " + firstName);
        loadFoods();
        updateCartButton();
    }

    private void setupChips() {
        ChipGroup group = findViewById(R.id.chipGroup);
        for (int i = 0; i < CATEGORY_VALUES.length; i++) {
            Chip chip = (Chip) getLayoutInflater().inflate(R.layout.item_chip, group, false);
            chip.setId(View.generateViewId());
            chip.setText(CATEGORY_LABELS[i]);
            chip.setTag(CATEGORY_VALUES[i]);
            chip.setChecked(i == 0);
            group.addView(chip);
        }
        group.setOnCheckedStateChangeListener((g, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            Chip checked = g.findViewById(checkedIds.get(0));
            if (checked == null || checked.getTag() == null) return;
            selectedCategory = (String) checked.getTag();
            loadFoods();
        });
    }

    private void loadFoods() {
        List<Food> foods = db.getFoods(selectedCategory, etSearch.getText().toString());
        adapter.setData(foods);
        tvEmpty.setVisibility(foods.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void updateCartButton() {
        int count = CartManager.getCount();
        if (count == 0) {
            fabCart.hide();
        } else {
            fabCart.setText("View cart (" + count + ") – " + Util.rupiah(CartManager.getTotal()));
            fabCart.show();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_orders) {
            startActivity(new Intent(this, OrderHistoryActivity.class));
            return true;
        } else if (id == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
