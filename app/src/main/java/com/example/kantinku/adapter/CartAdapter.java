package com.example.kantinku.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kantinku.R;
import com.example.kantinku.model.CartItem;
import com.example.kantinku.util.Util;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.VH> {

    public interface Listener {
        void onCartChanged();
    }

    private final List<CartItem> items;
    private final Listener listener;

    public CartAdapter(List<CartItem> items, Listener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        CartItem item = items.get(position);
        h.tvEmoji.setText(item.emoji);
        h.tvName.setText(item.name);
        h.tvOptions.setText(item.options);
        h.tvUnit.setText(Util.rupiah(item.unitPrice) + " each");
        h.tvQty.setText(String.valueOf(item.qty));
        h.tvSubtotal.setText(Util.rupiah(item.getSubtotal()));

        h.btnPlus.setOnClickListener(v -> {
            int pos = h.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;
            CartItem c = items.get(pos);
            if (c.qty < 20) {
                c.qty++;
                notifyItemChanged(pos);
                listener.onCartChanged();
            }
        });

        h.btnMinus.setOnClickListener(v -> {
            int pos = h.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;
            CartItem c = items.get(pos);
            if (c.qty > 1) {
                c.qty--;
                notifyItemChanged(pos);
                listener.onCartChanged();
            } else {
                removeAt(pos);
            }
        });

        h.btnRemove.setOnClickListener(v -> {
            int pos = h.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) removeAt(pos);
        });
    }

    private void removeAt(int pos) {
        items.remove(pos);
        notifyItemRemoved(pos);
        notifyItemRangeChanged(pos, items.size() - pos);
        listener.onCartChanged();
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvEmoji, tvName, tvOptions, tvUnit, tvSubtotal, tvQty;
        final MaterialButton btnMinus, btnPlus, btnRemove;

        VH(@NonNull View itemView) {
            super(itemView);
            tvEmoji = itemView.findViewById(R.id.tvEmoji);
            tvName = itemView.findViewById(R.id.tvName);
            tvOptions = itemView.findViewById(R.id.tvOptions);
            tvUnit = itemView.findViewById(R.id.tvUnit);
            tvSubtotal = itemView.findViewById(R.id.tvSubtotal);
            tvQty = itemView.findViewById(R.id.tvQty);
            btnMinus = itemView.findViewById(R.id.btnMinus);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnRemove = itemView.findViewById(R.id.btnRemove);
        }
    }
}
