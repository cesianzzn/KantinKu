package com.example.kantinku.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kantinku.R;
import com.example.kantinku.model.Food;
import com.example.kantinku.util.Util;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class FoodAdapter extends RecyclerView.Adapter<FoodAdapter.VH> {

    public interface OnFoodClick {
        void onFoodClick(Food food);
    }

    private final List<Food> foods;
    private final OnFoodClick listener;

    public FoodAdapter(List<Food> foods, OnFoodClick listener) {
        this.foods = foods;
        this.listener = listener;
    }

    public void setData(List<Food> newFoods) {
        foods.clear();
        foods.addAll(newFoods);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_food, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Food food = foods.get(position);
        h.tvEmoji.setText(food.emoji);
        h.tvName.setText(food.name);
        h.tvStall.setText(food.stall);
        h.tvDesc.setText(food.description);
        h.tvPrice.setText(Util.rupiah(food.price));
        View.OnClickListener click = v -> {
            if (listener != null) listener.onFoodClick(food);
        };
        h.itemView.setOnClickListener(click);
        h.btnAdd.setOnClickListener(click);
    }

    @Override
    public int getItemCount() {
        return foods.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvEmoji, tvName, tvStall, tvDesc, tvPrice;
        final MaterialButton btnAdd;

        VH(@NonNull View itemView) {
            super(itemView);
            tvEmoji = itemView.findViewById(R.id.tvEmoji);
            tvName = itemView.findViewById(R.id.tvName);
            tvStall = itemView.findViewById(R.id.tvStall);
            tvDesc = itemView.findViewById(R.id.tvDesc);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            btnAdd = itemView.findViewById(R.id.btnAdd);
        }
    }
}
