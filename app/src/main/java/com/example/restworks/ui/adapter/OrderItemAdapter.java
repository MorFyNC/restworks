package com.example.restworks.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.restworks.R;
import com.example.restworks.data.entity.OrderItem;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class OrderItemAdapter extends RecyclerView.Adapter<OrderItemAdapter.OrderItemViewHolder> {

    private List<OrderItem> orderItems = new ArrayList<>();
    private OnItemClickListener listener;
    private OnQuantityChangeListener quantityListener;
    private DecimalFormat currencyFormat = new DecimalFormat("#,##0.00");

    public interface OnItemClickListener {
        void onItemClick(OrderItem item);
        void onItemRemove(OrderItem item);
    }

    public interface OnQuantityChangeListener {
        void onQuantityChanged(OrderItem item, int newQuantity);
    }

    public OrderItemAdapter(OnItemClickListener listener, OnQuantityChangeListener quantityListener) {
        this.listener = listener;
        this.quantityListener = quantityListener;
    }

    @NonNull
    @Override
    public OrderItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order_item, parent, false);
        return new OrderItemViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderItemViewHolder holder, int position) {
        OrderItem currentItem = orderItems.get(position);

        holder.tvItemName.setText(currentItem.getMenuItemName());
        holder.tvItemPrice.setText(currencyFormat.format(currentItem.getPrice()) + " руб.");
        holder.tvQuantity.setText(String.valueOf(currentItem.getQuantity()));
        holder.tvTotalPrice.setText(currencyFormat.format(currentItem.getTotalPrice()) + " руб.");

        // Кнопка увеличения количества
        holder.btnIncrease.setOnClickListener(v -> {
            int newQuantity = currentItem.getQuantity() + 1;
            if (quantityListener != null) {
                quantityListener.onQuantityChanged(currentItem, newQuantity);
            }
        });

        // Кнопка уменьшения количества
        holder.btnDecrease.setOnClickListener(v -> {
            int newQuantity = currentItem.getQuantity() - 1;
            if (newQuantity >= 1) {
                if (quantityListener != null) {
                    quantityListener.onQuantityChanged(currentItem, newQuantity);
                }
            }
        });

        // Кнопка удаления
        holder.btnRemove.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemRemove(currentItem);
            }
        });

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(currentItem);
            }
        });
    }

    @Override
    public int getItemCount() {
        return orderItems.size();
    }

    public void submitList(List<OrderItem> newList) {
        this.orderItems = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    static class OrderItemViewHolder extends RecyclerView.ViewHolder {
        private TextView tvItemName;
        private TextView tvItemPrice;
        private TextView tvQuantity;
        private TextView tvTotalPrice;
        private ImageButton btnDecrease;
        private ImageButton btnIncrease;
        private ImageButton btnRemove;

        public OrderItemViewHolder(@NonNull View itemView) {
            super(itemView);
            tvItemName = itemView.findViewById(R.id.tv_item_name);
            tvItemPrice = itemView.findViewById(R.id.tv_item_price);
            tvQuantity = itemView.findViewById(R.id.tv_quantity);
            tvTotalPrice = itemView.findViewById(R.id.tv_total_price);
            btnDecrease = itemView.findViewById(R.id.btn_decrease);
            btnIncrease = itemView.findViewById(R.id.btn_increase);
            btnRemove = itemView.findViewById(R.id.btn_remove);
        }
    }
}