package com.example.kantinku;

import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import com.example.kantinku.db.DatabaseHelper;
import com.example.kantinku.model.CartItem;
import com.example.kantinku.model.Food;
import com.example.kantinku.model.User;
import com.example.kantinku.util.CartManager;
import com.example.kantinku.util.SessionManager;
import com.example.kantinku.util.SimpleSeekListener;
import com.example.kantinku.util.Util;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

/**
 * Customise one dish (quantity, spice or sugar level, extras, note) and add it to the cart.
 * Receives the food id through an Intent extra.
 */
public class ItemDetailActivity extends BaseActivity {

    public static final String EXTRA_FOOD_ID = "extra_food_id";

    private Food food;
    private boolean isDrink;
    private int qty = 1;

    private TextView tvQty, tvLevelValue;
    private SeekBar sbLevel;
    private final CheckBox[] cbExtras = new CheckBox[3];
    private String[] extraNames;
    private int[] extraPrices;
    private TextInputEditText etNote;
    private MaterialButton btnAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_detail);
        setupToolbar("Customise your order", true);

        DatabaseHelper db = new DatabaseHelper(this);
        food = db.getFood(getIntent().getIntExtra(EXTRA_FOOD_ID, -1));
        if (food == null) {
            Toast.makeText(this, "This dish is no longer on the menu.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        isDrink = "Drinks".equals(food.category);

        ((TextView) findViewById(R.id.tvEmoji)).setText(food.emoji);
        ((TextView) findViewById(R.id.tvName)).setText(food.name);
        ((TextView) findViewById(R.id.tvStall)).setText(food.stall);
        ((TextView) findViewById(R.id.tvPrice)).setText(Util.rupiah(food.price));
        ((TextView) findViewById(R.id.tvDesc)).setText(food.description);

        tvQty = findViewById(R.id.tvQty);
        tvLevelValue = findViewById(R.id.tvLevelValue);
        sbLevel = findViewById(R.id.sbLevel);
        etNote = findViewById(R.id.etNote);
        btnAdd = findViewById(R.id.btnAdd);
        cbExtras[0] = findViewById(R.id.cbExtra1);
        cbExtras[1] = findViewById(R.id.cbExtra2);
        cbExtras[2] = findViewById(R.id.cbExtra3);

        setupLevelSeekBar(db);
        setupExtras();

        findViewById(R.id.btnMinus).setOnClickListener(v -> {
            if (qty > 1) {
                qty--;
                updateTotal();
            }
        });
        findViewById(R.id.btnPlus).setOnClickListener(v -> {
            if (qty < 20) {
                qty++;
                updateTotal();
            }
        });
        btnAdd.setOnClickListener(v -> addToCart());

        updateTotal();
    }

    /** Drinks get a sugar level (0-3); everything else a spice level (0-5, default = profile). */
    private void setupLevelSeekBar(DatabaseHelper db) {
        TextView title = findViewById(R.id.tvLevelTitle);
        if (isDrink) {
            title.setText("Sugar level");
            sbLevel.setMax(3);
            sbLevel.setProgress(2);
        } else {
            title.setText("Spice level");
            sbLevel.setMax(5);
            User user = db.getUser(new SessionManager(this).getUserId());
            sbLevel.setProgress(user != null ? user.spicePref : 2);
        }
        tvLevelValue.setText(levelLabel(sbLevel.getProgress()));
        sbLevel.setOnSeekBarChangeListener(new SimpleSeekListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvLevelValue.setText(levelLabel(progress));
            }
        });
    }

    private String levelLabel(int level) {
        return isDrink ? Util.sugarName(level) : Util.spiceLabel(level);
    }

    private void setupExtras() {
        if (isDrink) {
            extraNames = new String[]{"Add boba", "Extra ice", "Whipped cream"};
            extraPrices = new int[]{4000, 0, 3000};
        } else if ("Snacks".equals(food.category)) {
            extraNames = new String[]{"Extra sauce", "Cheese topping", "Extra portion"};
            extraPrices = new int[]{1000, 3000, 5000};
        } else {
            extraNames = new String[]{"Fried egg", "Extra portion", "Extra chili sauce"};
            extraPrices = new int[]{4000, 6000, 1000};
        }
        for (int i = 0; i < cbExtras.length; i++) {
            String price = extraPrices[i] > 0 ? "+" + Util.rupiah(extraPrices[i]) : "free";
            cbExtras[i].setText(extraNames[i] + "  (" + price + ")");
            cbExtras[i].setOnCheckedChangeListener((button, checked) -> updateTotal());
        }
    }

    private int unitPrice() {
        int price = food.price;
        for (int i = 0; i < cbExtras.length; i++) {
            if (cbExtras[i].isChecked()) price += extraPrices[i];
        }
        return price;
    }

    private void updateTotal() {
        tvQty.setText(String.valueOf(qty));
        btnAdd.setText("Add to cart – " + Util.rupiah(unitPrice() * qty));
    }

    private void addToCart() {
        int level = sbLevel.getProgress();
        StringBuilder options = new StringBuilder();
        options.append(isDrink ? "Sugar: " + Util.sugarName(level) : "Spice: " + Util.spiceName(level));
        for (int i = 0; i < cbExtras.length; i++) {
            if (cbExtras[i].isChecked()) {
                options.append(", ").append(extraNames[i]);
            }
        }
        String note = Util.text(etNote);
        if (!note.isEmpty()) {
            options.append(", Note: ").append(note);
        }

        CartManager.add(new CartItem(food.id, food.name, food.emoji, unitPrice(), qty, options.toString()));
        Toast.makeText(this, food.name + " added to your cart", Toast.LENGTH_SHORT).show();
        finish();
    }
}
