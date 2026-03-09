package com.example.restworks.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.restworks.R;
import com.example.restworks.ui.viewmodel.StatisticsViewModel;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class PopularItemAdapter extends RecyclerView.Adapter<PopularItemAdapter.ViewHolder> {

    private List<StatisticsViewModel.PopularItem> items = new ArrayList<>();
    private DecimalFormat currencyFormat = new DecimalFormat("#,##0.00");

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_popular, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StatisticsViewModel.PopularItem item = items.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void submitList(List<StatisticsViewModel.PopularItem> newList) {
        this.items = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private TextView tvItemName;
        private TextView tvItemQuantity;
        private TextView tvItemRevenue;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvItemName = itemView.findViewById(R.id.tv_item_name);
            tvItemQuantity = itemView.findViewById(R.id.tv_item_quantity);
            tvItemRevenue = itemView.findViewById(R.id.tv_item_revenue);
        }

        public void bind(StatisticsViewModel.PopularItem item) {
            tvItemName.setText(item.getName());
            tvItemQuantity.setText(String.valueOf(item.getQuantity()));
            tvItemRevenue.setText(currencyFormat.format(item.getRevenue()) + " ₽");
        }
    }
}