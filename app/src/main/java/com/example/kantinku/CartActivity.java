package com.example.kantinku;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kantinku.adapter.CartAdapter;
import com.example.kantinku.util.CartManager;
import com.example.kantinku.util.Util;

public class CartActivity extends BaseActivity {

    private CartAdapter adapter;
    private TextView tvTotal, tvEmpty;
    private View bottomBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);
        setupToolbar("My cart", true);

        tvTotal = findViewById(R.id.tvTotal);
        tvEmpty = findViewById(R.id.tvEmpty);
        bottomBar = findViewById(R.id.bottomBar);

        RecyclerView rv = findViewById(R.id.rvCart);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CartAdapter(CartManager.getItems(), this::refresh);
        rv.setAdapter(adapter);

        findViewById(R.id.btnCheckout).setOnClickListener(v -> {
            if (!CartManager.getItems().isEmpty()) {
                startActivity(new Intent(this, CheckoutActivity.class));
            }
        });

        refresh();
    }

    private void refresh() {
        boolean empty = CartManager.getItems().isEmpty();
        tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        bottomBar.setVisibility(empty ? View.GONE : View.VISIBLE);
        tvTotal.setText(Util.rupiah(CartManager.getTotal()));
    }
}
