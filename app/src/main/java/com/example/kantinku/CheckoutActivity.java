package com.example.kantinku;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.example.kantinku.db.DatabaseHelper;
import com.example.kantinku.model.CartItem;
import com.example.kantinku.util.CartManager;
import com.example.kantinku.util.SessionManager;
import com.example.kantinku.util.Util;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import com.example.kantinku.model.User;
import com.example.kantinku.util.FirebaseSync;

/**
 * Checkout form: pickup time (Spinner), dine-in or takeaway (RadioGroup),
 * payment (RadioGroup), eco option (CheckBox), note (text input) and a Button to place the order.
 */
public class CheckoutActivity extends BaseActivity {

    private Spinner spPickup;
    private RadioGroup rgType, rgPayment;
    private CheckBox cbEco;
    private TextInputEditText etNotes;
    private DatabaseHelper db;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);
        setupToolbar("Checkout", true);

        if (CartManager.getItems().isEmpty()) {
            finish();
            return;
        }

        db = new DatabaseHelper(this);
        session = new SessionManager(this);
        spPickup = findViewById(R.id.spPickup);
        rgType = findViewById(R.id.rgType);
        rgPayment = findViewById(R.id.rgPayment);
        cbEco = findViewById(R.id.cbEco);
        etNotes = findViewById(R.id.etNotes);
        MaterialButton btnPlace = findViewById(R.id.btnPlace);

        int count = CartManager.getCount();
        ((TextView) findViewById(R.id.tvSummary)).setText(count + (count == 1 ? " item" : " items") + " in your order");
        ((TextView) findViewById(R.id.tvItemsPreview)).setText(buildPreview());

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, buildPickupSlots());
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spPickup.setAdapter(adapter);

        btnPlace.setText("Place order – " + Util.rupiah(CartManager.getTotal()));
        btnPlace.setOnClickListener(v -> placeOrder());
    }

    private String buildPreview() {
        StringBuilder sb = new StringBuilder();
        for (CartItem item : CartManager.getItems()) {
            if (sb.length() > 0) sb.append("\n");
            sb.append(item.qty).append("x ").append(item.name);
        }
        return sb.toString();
    }

    /** "As soon as possible" plus 8 quarter-hour slots starting at least ~15 minutes from now. */
    private List<String> buildPickupSlots() {
        List<String> slots = new ArrayList<>();
        slots.add("As soon as possible (about 15 min)");

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MINUTE, 30 - (cal.get(Calendar.MINUTE) % 15));
        SimpleDateFormat fmt = new SimpleDateFormat("HH:mm", Locale.getDefault());
        for (int i = 0; i < 8; i++) {
            slots.add(fmt.format(cal.getTime()));
            cal.add(Calendar.MINUTE, 15);
        }
        return slots;
    }

    private void placeOrder() {
        Object selectedPickup = spPickup.getSelectedItem();
        String pickup = selectedPickup != null ? selectedPickup.toString() : "As soon as possible";

        int typeId = rgType.getCheckedRadioButtonId();
        RadioButton rbType = findViewById(typeId);
        String type = rbType != null ? rbType.getText().toString() : "Dine in";

        int paymentId = rgPayment.getCheckedRadioButtonId();
        RadioButton rbPayment = findViewById(paymentId);
        String payment = rbPayment != null ? rbPayment.getText().toString() : "Cash at the counter";

        String notes = Util.text(etNotes);
        if (cbEco.isChecked()) {
            notes = (notes.isEmpty() ? "" : notes + " | ") + "Customer brings own container";
        }

        for (CartItem item : CartManager.getItems()) {
            if (!db.isAvailable(item.foodId)) {
                Toast.makeText(this, item.name + " is sold out. Remove it from your cart.", Toast.LENGTH_LONG).show();
                return;
            }
        }

        long orderId = db.placeOrder(session.getUserId(), CartManager.getItems(), pickup, type, payment, notes);
        if (orderId == -1) {
            Toast.makeText(this, "We could not place your order. Please try again.", Toast.LENGTH_LONG).show();
            return;
        }
        User u = db.getUser(session.getUserId());
        FirebaseSync.uploadOrder(orderId, session.getUserId(), u != null ? u.name : "",
                CartManager.getItems(), CartManager.getTotal(), pickup, type, payment, notes);
        CartManager.clear();

        // Back stack becomes: Main -> OrderDetail (cart and checkout are cleared).
        Intent main = new Intent(this, MainActivity.class);
        main.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        Intent detail = new Intent(this, OrderDetailActivity.class);
        detail.putExtra(OrderDetailActivity.EXTRA_ORDER_ID, (int) orderId);
        detail.putExtra(OrderDetailActivity.EXTRA_NEW_ORDER, true);
        startActivities(new Intent[]{main, detail});
        finish();
    }
}
