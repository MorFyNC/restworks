package com.example.restworks.ui.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.restworks.R;
import com.example.restworks.data.entity.Order;
import com.example.restworks.data.entity.OrderItem;
import com.example.restworks.ui.adapter.OrderAdapter;
import com.example.restworks.ui.viewmodel.OrderViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class OrderListFragment extends BaseFragment {

    private OrderViewModel orderViewModel;
    private RecyclerView recyclerView;
    private OrderAdapter orderAdapter;
    private ProgressBar progressBar;
    private TextView tvEmptyState;
    private MaterialButton btnFilterAll;
    private MaterialButton btnFilterActive;
    private MaterialButton btnFilterDraft;
    private MaterialButton btnFilterClosed;
    private TextView tvStats;

    private String currentFilter = "all"; // all, active, draft, closed

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_order_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupViewModel();
        setupRecyclerView();
        setupListeners();
        loadOrders();
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recycler_orders);
        progressBar = view.findViewById(R.id.progress_bar);
        tvEmptyState = view.findViewById(R.id.tv_empty_state);
        btnFilterAll = view.findViewById(R.id.btn_filter_all);
        btnFilterActive = view.findViewById(R.id.btn_filter_active);
        btnFilterDraft = view.findViewById(R.id.btn_filter_draft);
        btnFilterClosed = view.findViewById(R.id.btn_filter_closed);
        tvStats = view.findViewById(R.id.tv_stats);

        updateFilterButtons("all");
    }

    private void setupViewModel() {
        orderViewModel = new ViewModelProvider(requireActivity()).get(OrderViewModel.class);

        orderViewModel.getAllOrders().observe(getViewLifecycleOwner(), orders -> {
            updateOrdersList(orders);
            updateStats(orders);
        });
    }

    private void setupRecyclerView() {
        orderAdapter = new OrderAdapter(new OrderAdapter.OnOrderClickListener() {
            @Override
            public void onOrderClick(Order order) {
                showOrderActionsDialog(order);
            }

            @Override
            public void onPayClick(Order order) {
                payOrder(order);
            }

            @Override
            public void onEditClick(Order order) {
                editOrder(order);
            }

            @Override
            public void onDeleteClick(Order order) {
                deleteOrder(order);
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(orderAdapter);
    }

    private void showOrderActionsDialog(Order order) {
        String[] actions;
        String title = String.format("Заказ #%d (Стол %d)", order.getId(), order.getTableNumber());

        if ("closed".equals(order.getStatus())) {
            actions = new String[]{"Просмотр деталей", "Отмена"};
        } else if ("draft".equals(order.getStatus())) {
            actions = new String[]{"Просмотр деталей", "Редактировать", "Оплатить", "Удалить", "Отмена"};
        } else {
            actions = new String[]{"Просмотр деталей", "Редактировать", "Оплатить", "Отмена"};
        }

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext());
        builder.setTitle(title)
                .setItems(actions, (dialog, which) -> {
                    String action = actions[which];
                    switch (action) {
                        case "Просмотр деталей":
                            showOrderDetails(order);
                            break;
                        case "Редактировать":
                            editOrder(order);
                            break;
                        case "Оплатить":
                            payOrder(order);
                            break;
                        case "Удалить":
                            deleteOrder(order);
                            break;
                        case "Повторить заказ":
                            repeatOrder(order);
                            break;
                    }
                })
                .show();
    }

    private void showOrderDetails(Order order) {
        String statusIcon = "";
        switch (order.getStatus()) {
            case "active": statusIcon = "🟢"; break;
            case "draft": statusIcon = "🟡"; break;
            case "closed": statusIcon = "🔴"; break;
        }

        StringBuilder itemsText = new StringBuilder();
        if (order.getItems() != null && !order.getItems().isEmpty()) {
            for (OrderItem item : order.getItems()) {
                itemsText.append(String.format("• %s x%d - %.2f руб.\n",
                        item.getMenuItemName(),
                        item.getQuantity(),
                        item.getTotalPrice()));
            }
        } else {
            itemsText.append("• Нет позиций\n");
        }

        @SuppressLint("DefaultLocale") String details = String.format(
                "🆔 Заказ: #%d\n" +
                        "📍 Стол: №%d\n" +
                        "👤 Клиент: %s\n" +
                        "👨‍🍳 Официант: %s\n" +
                        "📊 Статус: %s %s\n" +
                        "📅 Создан: %s\n\n" +
                        "📋 Позиции:\n%s\n" +
                        "💰 Итого: %.2f руб.\n" +
                        "%s",
                order.getId(),
                order.getTableNumber(),
                order.getCustomerName() != null ? order.getCustomerName() : "Не указан",
                order.getWaiterName(),
                statusIcon,
                getStatusDisplay(order.getStatus()),
                android.text.format.DateFormat.format("dd.MM.yyyy HH:mm", order.getCreatedAt()),
                itemsText.toString(),
                order.getTotalAmount(),
                order.getNotes() != null ? "\n📝 Примечание: " + order.getNotes() : ""
        );

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext());
        builder.setTitle("Детали заказа")
                .setMessage(details)
                .setPositiveButton("OK", null)
                .show();
    }

    private void editOrder(Order order) {
        // Проверяем, можно ли редактировать заказ
        if ("closed".equals(order.getStatus())) {
            Toast.makeText(requireContext(),
                    "Закрытые заказы нельзя редактировать", Toast.LENGTH_SHORT).show();
            return;
        }

        // Загружаем заказ в OrderViewModel для редактирования
        orderViewModel.loadOrderForEditing(order);

        // Переходим на экран создания заказа (который теперь будет в режиме редактирования)
        Bundle bundle = new Bundle();
        bundle.putInt("tableId", order.getTableId());
        bundle.putInt("tableNumber", order.getTableNumber());
        bundle.putInt("orderId", order.getId());
        bundle.putBoolean("isEditing", true);

        navController.navigate(R.id.orderFragment, bundle);

        Toast.makeText(requireContext(),
                "Редактирование заказа #" + order.getId(), Toast.LENGTH_SHORT).show();
    }

    private void payOrder(Order order) {
        // Проверяем, можно ли оплатить заказ
        if ("closed".equals(order.getStatus())) {
            Toast.makeText(requireContext(),
                    "Заказ уже оплачен", Toast.LENGTH_SHORT).show();
            return;
        }

        if ("draft".equals(order.getStatus())) {
            Toast.makeText(requireContext(),
                    "Черновик нельзя оплатить. Сначала отправьте заказ на кухню",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Переходим на экран оплаты
        Bundle bundle = new Bundle();
        bundle.putInt("orderId", order.getId());
        navController.navigate(R.id.paymentFragment, bundle);
    }

    private void deleteOrder(Order order) {
        // Подтверждение удаления
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext());
        builder.setTitle("Удаление заказа")
                .setMessage("Вы уверены, что хотите удалить заказ #" + order.getId() + "?")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    // ИСПРАВЛЕНО: добавляем callback
                    orderViewModel.deleteOrder(order, new OrderViewModel.OrderCallback() {
                        @Override
                        public void onSuccess(int orderId) {
                            Toast.makeText(requireContext(),
                                    "Заказ #" + orderId + " удален", Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onError(Exception e) {
                            Toast.makeText(requireContext(),
                                    "Ошибка при удалении: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void repeatOrder(Order order) {
        // Создаем новый заказ на основе существующего
        orderViewModel.repeatOrder(order);

        // Переходим на экран создания заказа с предзаполненными данными
        Bundle bundle = new Bundle();
        bundle.putInt("tableId", order.getTableId());
        bundle.putInt("tableNumber", order.getTableNumber());
        bundle.putBoolean("isRepeat", true);
        navController.navigate(R.id.orderFragment, bundle);

        Toast.makeText(requireContext(),
                "Создана копия заказа #" + order.getId(), Toast.LENGTH_SHORT).show();
    }

    private String getStatusDisplay(String status) {
        switch (status) {
            case "active": return "Активный";
            case "draft": return "Черновик";
            case "closed": return "Закрыт";
            default: return "Неизвестно";
        }
    }

    private void setupListeners() {
        btnFilterAll.setOnClickListener(v -> {
            updateFilterButtons("all");
            currentFilter = "all";
            filterOrders();
        });

        btnFilterActive.setOnClickListener(v -> {
            updateFilterButtons("active");
            currentFilter = "active";
            filterOrders();
        });

        btnFilterDraft.setOnClickListener(v -> {
            updateFilterButtons("draft");
            currentFilter = "draft";
            filterOrders();
        });

        btnFilterClosed.setOnClickListener(v -> {
            updateFilterButtons("closed");
            currentFilter = "closed";
            filterOrders();
        });
    }

    private void updateFilterButtons(String activeFilter) {
        btnFilterAll.setChecked(false);
        btnFilterActive.setChecked(false);
        btnFilterDraft.setChecked(false);
        btnFilterClosed.setChecked(false);

        switch (activeFilter) {
            case "all":
                btnFilterAll.setChecked(true);
                break;
            case "active":
                btnFilterActive.setChecked(true);
                break;
            case "draft":
                btnFilterDraft.setChecked(true);
                break;
            case "closed":
                btnFilterClosed.setChecked(true);
                break;
        }
    }

    private void filterOrders() {
        List<Order> allOrders = orderViewModel.getAllOrders().getValue();
        if (allOrders == null) return;

        List<Order> filteredOrders = new ArrayList<>();
        for (Order order : allOrders) {
            if (currentFilter.equals("all") || currentFilter.equals(order.getStatus())) {
                filteredOrders.add(order);
            }
        }
        orderAdapter.submitList(filteredOrders);
    }

    private void updateOrdersList(List<Order> orders) {
        if (orders == null || orders.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            tvEmptyState.setVisibility(View.VISIBLE);
            tvEmptyState.setText("Нет заказов");
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            tvEmptyState.setVisibility(View.GONE);
            filterOrders();
        }
        progressBar.setVisibility(View.GONE);
    }

    private void updateStats(List<Order> orders) {
        if (orders == null) return;

        int active = 0, draft = 0, closed = 0;
        double totalRevenue = 0;

        for (Order order : orders) {
            switch (order.getStatus()) {
                case "active": active++; break;
                case "draft": draft++; break;
                case "closed":
                    closed++;
                    totalRevenue += order.getTotalAmount();
                    break;
            }
        }

        String stats = String.format(
                "📊 Всего: %d  |  🟢 Активных: %d  |  🟡 Черновиков: %d  |  🔴 Закрыто: %d  |  💰 Выручка: %.2f руб.",
                orders.size(), active, draft, closed, totalRevenue);
        tvStats.setText(stats);
    }

    private void loadOrders() {
        progressBar.setVisibility(View.VISIBLE);
    }
}