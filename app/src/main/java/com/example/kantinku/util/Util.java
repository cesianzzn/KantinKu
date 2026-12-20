package com.example.kantinku.util;

import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.kantinku.R;
import com.example.kantinku.model.Order;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Small helpers shared by all screens. */
public final class Util {

    private static final String[] SPICE = {"No spice", "Mild", "Medium", "Hot", "Very hot", "Extreme"};
    private static final String[] SUGAR = {"No sugar", "Less sugar", "Normal", "Extra sweet"};

    private Util() {
    }

    /** 15000 -> "Rp 15.000" */
    public static String rupiah(int amount) {
        return "Rp " + String.format(Locale.US, "%,d", amount).replace(',', '.');
    }

    /** Trimmed text of an EditText / TextInputEditText (never null). */
    public static String text(TextView tv) {
        return tv.getText() == null ? "" : tv.getText().toString().trim();
    }

    /** One-way hash so passwords are never stored in plain text. */
    public static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            return input;
        }
    }

    public static String spiceName(int level) {
        return SPICE[Math.max(0, Math.min(level, SPICE.length - 1))];
    }

    /** "Hot  🌶🌶🌶" */
    public static String spiceLabel(int level) {
        StringBuilder sb = new StringBuilder(spiceName(level));
        if (level > 0) {
            sb.append("  ");
            for (int i = 0; i < level; i++) {
                sb.append("🌶");
            }
        }
        return sb.toString();
    }

    public static String sugarName(int level) {
        return SUGAR[Math.max(0, Math.min(level, SUGAR.length - 1))];
    }

    public static String formatDate(long millis) {
        return new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.ENGLISH).format(new Date(millis));
    }

    /** Sets the status text and tints its pill-shaped background. */
    public static void styleStatus(TextView tv, String status) {
        int colorRes;
        if (Order.PREPARING.equals(status)) colorRes = R.color.status_preparing;
        else if (Order.READY.equals(status)) colorRes = R.color.status_ready;
        else if (Order.COMPLETED.equals(status)) colorRes = R.color.status_completed;
        else if (Order.CANCELLED.equals(status)) colorRes = R.color.status_cancelled;
        else colorRes = R.color.status_pending;

        tv.setText(status);
        Drawable bg = tv.getBackground();
        if (bg instanceof GradientDrawable) {
            ((GradientDrawable) bg.mutate()).setColor(ContextCompat.getColor(tv.getContext(), colorRes));
        }
    }
}
