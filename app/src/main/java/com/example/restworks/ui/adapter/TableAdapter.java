package com.example.restworks.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.restworks.R;
import com.example.restworks.data.entity.Table;
import java.util.ArrayList;
import java.util.List;

public class TableAdapter extends RecyclerView.Adapter<TableAdapter.TableViewHolder> {

    private List<Table> tables = new ArrayList<>();
    private OnTableClickListener listener;

    public interface OnTableClickListener {
        void onTableClick(Table table);
    }

    public TableAdapter(OnTableClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public TableViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_table, parent, false);
        return new TableViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull TableViewHolder holder, int position) {
        Table currentTable = tables.get(position);

        holder.tvTableNumber.setText("Стол " + currentTable.getNumber());
        holder.tvTableCapacity.setText(currentTable.getCapacity() + " мест");
        holder.tvTableStatus.setText(getStatusText(currentTable.getStatus()));

        // Устанавливаем цвет в зависимости от статуса
        int colorRes;
        switch (currentTable.getStatus()) {
            case "free":
                colorRes = R.color.table_free;
                holder.tvTableStatus.setTextColor(holder.itemView.getContext().getColor(android.R.color.holo_green_dark));
                break;
            case "occupied":
                colorRes = R.color.table_occupied;
                holder.tvTableStatus.setTextColor(holder.itemView.getContext().getColor(android.R.color.holo_red_dark));
                break;
            case "reserved":
                colorRes = R.color.table_reserved;
                holder.tvTableStatus.setTextColor(holder.itemView.getContext().getColor(android.R.color.holo_orange_dark));
                break;
            default:
                colorRes = R.color.white;
        }

        holder.cardTable.setCardBackgroundColor(holder.itemView.getContext().getColor(colorRes));

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTableClick(currentTable);
            }
        });
    }

    private String getStatusText(String status) {
        switch (status) {
            case "free": return "Свободен";
            case "occupied": return "Занят";
            case "reserved": return "Забронирован";
            default: return "Неизвестно";
        }
    }

    @Override
    public int getItemCount() {
        return tables.size();
    }

    public void submitList(List<Table> newList) {
        this.tables = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    static class TableViewHolder extends RecyclerView.ViewHolder {
        private CardView cardTable;
        private TextView tvTableNumber;
        private TextView tvTableCapacity;
        private TextView tvTableStatus;

        public TableViewHolder(@NonNull View itemView) {
            super(itemView);
            cardTable = itemView.findViewById(R.id.card_table);
            tvTableNumber = itemView.findViewById(R.id.tv_table_number);
            tvTableCapacity = itemView.findViewById(R.id.tv_table_capacity);
            tvTableStatus = itemView.findViewById(R.id.tv_table_status);
        }
    }
}