package com.example.kantinku.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kantinku.R;
import com.example.kantinku.model.Order;
import com.example.kantinku.util.Util;

import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.VH> {

    public interface OnOrderClick {
        void onOrderClick(Order order);
    }

    private final List<Order> orders;
    private final OnOrderClick listener;

    public OrderAdapter(List<Order> orders, OnOrderClick listener) {
        this.orders = orders;
        this.listener = listener;
    }

    public void setData(List<Order> newOrders) {
        orders.clear();
        orders.addAll(newOrders);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Order o = orders.get(position);
        h.tvOrderId.setText("Order #" + o.id);
        h.tvDate.setText(Util.formatDate(o.createdAt));
        h.tvSummary.setText(o.summary != null ? o.summary : "");
        h.tvTotal.setText(Util.rupiah(o.total));
        Util.styleStatus(h.tvStatus, o.status);
        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onOrderClick(o);
        });
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvOrderId, tvStatus, tvDate, tvSummary, tvTotal;

        VH(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvSummary = itemView.findViewById(R.id.tvSummary);
            tvTotal = itemView.findViewById(R.id.tvTotal);
        }
    }
}
