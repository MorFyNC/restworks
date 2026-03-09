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
import com.google.android.material.button.MaterialButton;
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
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM", Locale.getDefault());

    public interface OnOrderClickListener {
        void onOrderClick(Order order);
        void onPayClick(Order order);
        void onEditClick(Order order);
        void onDeleteClick(Order order);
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
        holder.bind(currentOrder);
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    public void submitList(List<Order> newList) {
        this.orders = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    class OrderViewHolder extends RecyclerView.ViewHolder {
        private CardView cardOrder;
        private TextView tvOrderId;
        private TextView tvTableNumber;
        private TextView tvCustomerName;
        private TextView tvWaiterName;
        private TextView tvOrderTime;
        private TextView tvOrderDate;
        private TextView tvTotalAmount;
        private TextView tvOrderStatus;
        private TextView tvItemsCount;
        private MaterialButton btnPay;
        private MaterialButton btnEdit;
        private MaterialButton btnDelete;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            cardOrder = itemView.findViewById(R.id.card_order);
            tvOrderId = itemView.findViewById(R.id.tv_order_id);
            tvTableNumber = itemView.findViewById(R.id.tv_table_number);
            tvCustomerName = itemView.findViewById(R.id.tv_customer_name);
            tvWaiterName = itemView.findViewById(R.id.tv_waiter_name);
            tvOrderTime = itemView.findViewById(R.id.tv_order_time);
            tvOrderDate = itemView.findViewById(R.id.tv_order_date);
            tvTotalAmount = itemView.findViewById(R.id.tv_total_amount);
            tvOrderStatus = itemView.findViewById(R.id.tv_order_status);
            tvItemsCount = itemView.findViewById(R.id.tv_items_count);
            btnPay = itemView.findViewById(R.id.btn_pay);
            btnEdit = itemView.findViewById(R.id.btn_edit);
            btnDelete = itemView.findViewById(R.id.btn_delete);

            // Клик по карточке
            cardOrder.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onOrderClick(orders.get(position));
                }
            });

            // Кнопка оплаты
            btnPay.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onPayClick(orders.get(position));
                }
            });

            // Кнопка редактирования
            btnEdit.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onEditClick(orders.get(position));
                }
            });

            // Кнопка удаления
            btnDelete.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onDeleteClick(orders.get(position));
                }
            });
        }

        public void bind(Order order) {
            tvOrderId.setText("Заказ #" + order.getId());
            tvTableNumber.setText("Стол " + order.getTableNumber());
            tvCustomerName.setText(order.getCustomerName() != null ? order.getCustomerName() : "Гость");
            tvWaiterName.setText("👨‍🍳 " + order.getWaiterName());

            if (order.getCreatedAt() != null) {
                tvOrderTime.setText(timeFormat.format(order.getCreatedAt()));
                tvOrderDate.setText(dateFormat.format(order.getCreatedAt()));
            }

            tvTotalAmount.setText(currencyFormat.format(order.getTotalAmount()) + " ₽");

            // Количество позиций
            int itemsCount = order.getItems() != null ? order.getItems().size() : 0;
            tvItemsCount.setText("📦 " + itemsCount + " поз.");

            // Статус и видимость кнопок
            String status = order.getStatus();
            String statusText = "";
            int statusColor = android.R.color.darker_gray;

            switch (status) {
                case "active":
                    statusText = "🟢 Активный";
                    statusColor = android.R.color.holo_green_dark;
                    btnPay.setVisibility(View.VISIBLE);
                    btnEdit.setVisibility(View.VISIBLE);
                    btnDelete.setVisibility(View.GONE);
                    break;
                case "draft":
                    statusText = "🟡 Черновик";
                    statusColor = android.R.color.holo_orange_dark;
                    btnPay.setVisibility(View.GONE);
                    btnEdit.setVisibility(View.VISIBLE);
                    btnDelete.setVisibility(View.VISIBLE);
                    break;
                case "closed":
                    statusText = "🔴 Закрыт";
                    statusColor = android.R.color.holo_red_dark;
                    btnPay.setVisibility(View.GONE);
                    btnEdit.setVisibility(View.GONE);
                    btnDelete.setVisibility(View.GONE);
                    break;
                default:
                    statusText = "⚪ Неизвестно";
                    btnPay.setVisibility(View.GONE);
                    btnEdit.setVisibility(View.GONE);
                    btnDelete.setVisibility(View.GONE);
                    break;
            }

            tvOrderStatus.setText(statusText);
            tvOrderStatus.setTextColor(itemView.getContext().getColor(statusColor));
        }
    }
}