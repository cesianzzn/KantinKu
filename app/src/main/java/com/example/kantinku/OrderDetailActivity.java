package com.example.kantinku;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.kantinku.db.DatabaseHelper;
import com.example.kantinku.model.Order;
import com.example.kantinku.model.OrderLine;
import com.example.kantinku.util.Util;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

/** Shows one order with its status. Status can be advanced (demo) or cancelled while pending. */
public class OrderDetailActivity extends BaseActivity {

    public static final String EXTRA_ORDER_ID = "extra_order_id";
    public static final String EXTRA_NEW_ORDER = "extra_new_order";

    private DatabaseHelper db;
    private int orderId;
    private LinearLayout llItems;
    private MaterialButton btnAdvance, btnCancel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail);
        setupToolbar("Order details", true);

        db = new DatabaseHelper(this);
        orderId = getIntent().getIntExtra(EXTRA_ORDER_ID, -1);
        llItems = findViewById(R.id.llItems);
        btnAdvance = findViewById(R.id.btnAdvance);
        btnCancel = findViewById(R.id.btnCancel);

        if (getIntent().getBooleanExtra(EXTRA_NEW_ORDER, false)) {
            findViewById(R.id.tvBanner).setVisibility(View.VISIBLE);
        }

        btnAdvance.setOnClickListener(v -> {
            Order order = db.getOrder(orderId);
            String next = order == null ? null : Order.nextStatus(order.status);
            if (next != null) {
                db.updateOrderStatus(orderId, next);
                load();
            }
        });

        btnCancel.setOnClickListener(v -> new MaterialAlertDialogBuilder(this)
                .setTitle("Cancel this order?")
                .setMessage("The stall will stop preparing it. This cannot be undone.")
                .setPositiveButton("Cancel order", (dialog, which) -> {
                    db.updateOrderStatus(orderId, Order.CANCELLED);
                    load();
                })
                .setNegativeButton("Keep order", null)
                .show());

        load();
    }

    private void load() {
        Order order = db.getOrder(orderId);
        if (order == null) {
            finish();
            return;
        }

        ((TextView) findViewById(R.id.tvOrderId)).setText("Order #" + order.id);
        Util.styleStatus((TextView) findViewById(R.id.tvStatus), order.status);
        ((TextView) findViewById(R.id.tvDate)).setText("Placed " + Util.formatDate(order.createdAt));
        ((TextView) findViewById(R.id.tvPickup)).setText("Pickup: " + (order.pickupTime != null ? order.pickupTime : "-"));
        ((TextView) findViewById(R.id.tvType)).setText("Eating: " + (order.orderType != null ? order.orderType : "-"));
        ((TextView) findViewById(R.id.tvPayment)).setText("Payment: " + (order.payment != null ? order.payment : "-"));

        TextView tvNotes = findViewById(R.id.tvNotes);
        if (order.notes == null || order.notes.isEmpty()) {
            tvNotes.setVisibility(View.GONE);
        } else {
            tvNotes.setVisibility(View.VISIBLE);
            tvNotes.setText("Note: " + order.notes);
        }

        llItems.removeAllViews();
        List<OrderLine> lines = db.getOrderLines(orderId);
        for (OrderLine line : lines) {
            View row = getLayoutInflater().inflate(R.layout.item_order_line, llItems, false);
            ((TextView) row.findViewById(R.id.tvEmoji)).setText(line.emoji);
            ((TextView) row.findViewById(R.id.tvName)).setText(line.qty + " x " + line.name);
            ((TextView) row.findViewById(R.id.tvOptions)).setText(line.options);
            ((TextView) row.findViewById(R.id.tvPrice)).setText(Util.rupiah(line.getSubtotal()));
            llItems.addView(row);
        }
        ((TextView) findViewById(R.id.tvTotal)).setText(Util.rupiah(order.total));

        String next = Order.nextStatus(order.status);
        if (next == null) {
            btnAdvance.setVisibility(View.GONE);
        } else {
            btnAdvance.setVisibility(View.VISIBLE);
            btnAdvance.setText("Demo: mark as " + next.toLowerCase());
        }
        btnCancel.setVisibility(Order.PENDING.equals(order.status) ? View.VISIBLE : View.GONE);
    }
}
