package com.example.restworks.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.CompoundButton;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.restworks.R;
import com.example.restworks.data.entity.MenuItem;
import com.google.android.material.switchmaterial.SwitchMaterial;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class MenuItemAdapter extends RecyclerView.Adapter<MenuItemAdapter.MenuItemViewHolder> {

    private List<MenuItem> menuItems = new ArrayList<>();
    private OnMenuItemClickListener listener;
    private DecimalFormat currencyFormat = new DecimalFormat("#,##0.00");

    public interface OnMenuItemClickListener {
        void onMenuItemClick(MenuItem menuItem);
        void onAvailabilityToggle(MenuItem menuItem, boolean isAvailable);
    }

    public MenuItemAdapter(OnMenuItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public MenuItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_menu, parent, false);
        return new MenuItemViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull MenuItemViewHolder holder, int position) {
        // Убедитесь, что position в пределах списка
        if (position >= 0 && position < menuItems.size()) {
            MenuItem currentItem = menuItems.get(position);
            holder.bind(currentItem);
        }
    }

    public void submitList(List<MenuItem> newList) {
        this.menuItems = newList != null ? new ArrayList<>(newList) : new ArrayList<>();
        notifyDataSetChanged(); // Используем полное обновление для избежания дубликатов
    }

    @Override
    public int getItemCount() {
        return menuItems.size();
    }

    class MenuItemViewHolder extends RecyclerView.ViewHolder {
        private CardView cardItem;
        private TextView tvItemName;
        private TextView tvItemCategory;
        private TextView tvItemPrice;
        private TextView tvItemStatus;
        private SwitchMaterial switchAvailable;

        public MenuItemViewHolder(@NonNull View itemView) {
            super(itemView);
            cardItem = itemView.findViewById(R.id.card_menu_item);
            tvItemName = itemView.findViewById(R.id.tv_item_name);
            tvItemCategory = itemView.findViewById(R.id.tv_item_category);
            tvItemPrice = itemView.findViewById(R.id.tv_item_price);
            tvItemStatus = itemView.findViewById(R.id.tv_item_status);
            switchAvailable = itemView.findViewById(R.id.switch_available);

            // Проверяем, что все view найдены
            if (switchAvailable == null) {
                throw new NullPointerException("switch_available not found in layout");
            }

            // Обработчик клика по карточке
            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onMenuItemClick(menuItems.get(position));
                }
            });

            // Обработчик переключения доступности
            switchAvailable.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION && listener != null) {
                        MenuItem item = menuItems.get(position);
                        listener.onAvailabilityToggle(item, isChecked);
                    }
                }
            });
        }

        public void bind(MenuItem item) {
            tvItemName.setText(item.getName());
            tvItemCategory.setText(item.getCategory());
            tvItemPrice.setText(currencyFormat.format(item.getPrice()) + " руб.");

            // Устанавливаем статус и видимость переключателя
            if (switchAvailable != null) {
                switchAvailable.setChecked(item.isAvailable());
            }

            if (!item.isAvailable()) {
                tvItemStatus.setVisibility(View.VISIBLE);
                tvItemStatus.setText("Нет в наличии");
                tvItemStatus.setTextColor(itemView.getContext().getColor(android.R.color.holo_red_dark));
                cardItem.setAlpha(0.8f);
            } else {
                tvItemStatus.setVisibility(View.GONE);
                cardItem.setAlpha(1.0f);
            }
        }
    }
}