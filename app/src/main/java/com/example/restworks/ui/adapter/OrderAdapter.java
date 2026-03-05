package com.example.restworks.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.restworks.R;
import com.example.restworks.data.entity.Order;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private List<Order> orders = new ArrayList<>();
    private OnOrderClickListener listener;
    private DecimalFormat currencyFormat = new DecimalFormat("#,##0.00");
    private SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

    public interface OnOrderClickListener {
        void onOrderClick(Order order);
    }

    public OrderAdapter(OnOrderClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order currentOrder = orders.get(position);

        holder.tvOrderId.setText("Заказ #" + currentOrder.getId());
        holder.tvTableNumber.setText("Стол " + currentOrder.getTableNumber());
        holder.tvCustomerName.setText(currentOrder.getCustomerName() != null ?
                currentOrder.getCustomerName() : "Гость");
        holder.tvWaiterName.setText("Официант: " + currentOrder.getWaiterName());
        holder.tvOrderTime.setText(timeFormat.format(currentOrder.getCreatedAt()));
        holder.tvTotalAmount.setText(currencyFormat.format(currentOrder.getTotalAmount()) + " руб.");

        // Устанавливаем статус
        String statusText = getStatusText(currentOrder.getStatus());
        int statusColor = getStatusColor(currentOrder.getStatus());
        holder.tvOrderStatus.setText(statusText);
        holder.tvOrderStatus.setTextColor(holder.itemView.getContext().getColor(statusColor));

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onOrderClick(currentOrder);
            }
        });
    }

    private String getStatusText(String status) {
        switch (status) {
            case "active": return "Активный";
            case "draft": return "Черновик";
            case "closed": return "Закрыт";
            default: return "Неизвестно";
        }
    }

    private int getStatusColor(String status) {
        switch (status) {
            case "active": return android.R.color.holo_green_dark;
            case "draft": return android.R.color.holo_orange_dark;
            case "closed": return android.R.color.holo_red_dark;
            default: return android.R.color.darker_gray;
        }
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    public void submitList(List<Order> newList) {
        this.orders = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        private CardView cardOrder;
        private TextView tvOrderId;
        private TextView tvTableNumber;
        private TextView tvCustomerName;
        private TextView tvWaiterName;
        private TextView tvOrderTime;
        private TextView tvTotalAmount;
        private TextView tvOrderStatus;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            cardOrder = itemView.findViewById(R.id.card_order);
            tvOrderId = itemView.findViewById(R.id.tv_order_id);
            tvTableNumber = itemView.findViewById(R.id.tv_table_number);
            tvCustomerName = itemView.findViewById(R.id.tv_customer_name);
            tvWaiterName = itemView.findViewById(R.id.tv_waiter_name);
            tvOrderTime = itemView.findViewById(R.id.tv_order_time);
            tvTotalAmount = itemView.findViewById(R.id.tv_total_amount);
            tvOrderStatus = itemView.findViewById(R.id.tv_order_status);
        }
    }
}