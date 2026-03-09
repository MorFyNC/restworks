package com.example.restworks.ui.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.restworks.R;
import com.example.restworks.data.entity.Order;
import com.example.restworks.data.entity.Table;
import com.example.restworks.ui.adapter.TableAdapter;
import com.example.restworks.ui.viewmodel.OrderViewModel;
import com.example.restworks.ui.viewmodel.TableMapViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;

public class TableMapFragment extends BaseFragment {

    private TableMapViewModel tableMapViewModel;
    private OrderViewModel orderViewModel;
    private RecyclerView recyclerView;
    private TableAdapter adapter;
    private FloatingActionButton fabRefresh;
    private TextView tvLegend;

    private static final String TAG = "TableMapFragment";

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_table_map, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupViewModels();
        setupRecyclerView();
        setupListeners();
        loadData();
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recycler_tables);
        fabRefresh = view.findViewById(R.id.fab_refresh);
        tvLegend = view.findViewById(R.id.tv_legend);
    }

    private void setupViewModels() {
        tableMapViewModel = new ViewModelProvider(this).get(TableMapViewModel.class);
        orderViewModel = new ViewModelProvider(requireActivity()).get(OrderViewModel.class);

        tableMapViewModel.getAllTables().observe(getViewLifecycleOwner(), tables -> {
            if (adapter != null) {
                adapter.submitList(tables);
                updateLegend(tables);
            }
        });
    }

    private void updateLegend(List<Table> tables) {
        if (tables == null || tables.isEmpty()) return;

        int freeCount = 0;
        int occupiedCount = 0;
        int reservedCount = 0;

        for (Table table : tables) {
            switch (table.getStatus()) {
                case "free":
                    freeCount++;
                    break;
                case "occupied":
                    occupiedCount++;
                    break;
                case "reserved":
                    reservedCount++;
                    break;
            }
        }

        String legend = String.format("🟢 Свободны: %d   🔴 Заняты: %d   🟡 Забронированы: %d",
                freeCount, occupiedCount, reservedCount);
        tvLegend.setText(legend);
    }

    private void setupRecyclerView() {
        adapter = new TableAdapter(table -> {
            // Обработка клика по столу
            showTableOptionsDialog(table);
        });

        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
        recyclerView.setAdapter(adapter);
    }

    private void showTableOptionsDialog(Table table) {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext());

        builder.setTitle("Стол №" + table.getNumber());

        String statusText = "";
        switch (table.getStatus()) {
            case "free":
                statusText = "🟢 Свободен";
                break;
            case "occupied":
                statusText = "🔴 Занят";
                break;
            case "reserved":
                statusText = "🟡 Забронирован";
                break;
        }

        String message = String.format("Количество мест: %d\nСтатус: %s\n%s",
                table.getCapacity(),
                statusText,
                table.getDescription() != null ? table.getDescription() : "");

        builder.setMessage(message);

        if ("free".equals(table.getStatus())) {
            // Для свободного стола
            builder.setPositiveButton("Создать заказ", (dialog, which) -> {
                createNewOrder(table);
            });
            builder.setNeutralButton("Информация", (dialog, which) -> {
                showTableInfo(table);
            });
            builder.setNegativeButton("Отмена", null);
        } else if ("occupied".equals(table.getStatus())) {
            // Для занятого стола - проверяем наличие заказа
            builder.setPositiveButton("Перейти к заказу", (dialog, which) -> {
                goToOrderForTable(table);
            });
            builder.setNeutralButton("Оплатить", (dialog, which) -> {
                payOrderForTable(table);
            });
            builder.setNegativeButton("Отмена", null);
        } else {
            // Для забронированного стола
            builder.setPositiveButton("Информация", (dialog, which) -> {
                showTableInfo(table);
            });
            builder.setNegativeButton("Отмена", null);
        }

        builder.show();
    }

    private void createNewOrder(Table table) {
        // Проверяем, свободен ли стол
        if (!"free".equals(table.getStatus())) {
            Toast.makeText(requireContext(),
                    "Стол уже занят или забронирован", Toast.LENGTH_SHORT).show();
            return;
        }

        // Создаем Bundle с данными стола
        Bundle bundle = new Bundle();
        bundle.putInt("tableId", table.getId());
        bundle.putInt("tableNumber", table.getNumber());

        // Переходим на экран создания заказа
        navController.navigate(R.id.orderFragment, bundle);

        // УБИРАЕМ немедленное обновление статуса стола
        // tableMapViewModel.updateTableStatus(table.getId(), "occupied");

        Toast.makeText(requireContext(),
                "Создание заказа для стола №" + table.getNumber(),
                Toast.LENGTH_SHORT).show();
    }

    /**
     * Переход к существующему заказу для занятого стола
     */
    private void goToOrderForTable(Table table) {
        // Показываем индикатор загрузки
        Toast.makeText(requireContext(),
                "Поиск заказа для стола №" + table.getNumber() + "...",
                Toast.LENGTH_SHORT).show();

        // Ищем активный заказ для этого стола
        orderViewModel.getActiveOrderForTable(table.getNumber()).observe(getViewLifecycleOwner(),
                new androidx.lifecycle.Observer<Order>() {
                    @Override
                    public void onChanged(Order order) {
                        if (order != null) {
                            // Нашли заказ - переходим к нему
                            Log.d(TAG, "Найден заказ #" + order.getId() + " для стола " + table.getNumber());

                            Bundle bundle = new Bundle();
                            bundle.putInt("orderId", order.getId());
                            bundle.putBoolean("isEditing", true);

                            navController.navigate(R.id.orderFragment, bundle);

                            // Отписываемся после получения
                            orderViewModel.getActiveOrderForTable(table.getNumber()).removeObserver(this);
                        } else {
                            // Заказ не найден
                            Log.d(TAG, "Заказ для стола " + table.getNumber() + " не найден");
                            Toast.makeText(requireContext(),
                                    "Активный заказ для стола №" + table.getNumber() + " не найден",
                                    Toast.LENGTH_LONG).show();

                            // Спрашиваем, создать новый?
                            askToCreateNewOrder(table);

                            // Отписываемся
                            orderViewModel.getActiveOrderForTable(table.getNumber()).removeObserver(this);
                        }
                    }
                });
    }

    /**
     * Оплата заказа для стола
     */
    private void payOrderForTable(Table table) {
        orderViewModel.getActiveOrderForTable(table.getNumber()).observe(getViewLifecycleOwner(),
                new androidx.lifecycle.Observer<Order>() {
                    @Override
                    public void onChanged(Order order) {
                        if (order != null) {
                            Bundle bundle = new Bundle();
                            bundle.putInt("orderId", order.getId());
                            navController.navigate(R.id.paymentFragment, bundle);

                            orderViewModel.getActiveOrderForTable(table.getNumber()).removeObserver(this);
                        } else {
                            Toast.makeText(requireContext(),
                                    "Активный заказ для стола №" + table.getNumber() + " не найден",
                                    Toast.LENGTH_SHORT).show();

                            askToCreateNewOrder(table);

                            orderViewModel.getActiveOrderForTable(table.getNumber()).removeObserver(this);
                        }
                    }
                });
    }

    /**
     * Спросить, создать ли новый заказ
     */
    private void askToCreateNewOrder(Table table) {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext());
        builder.setTitle("Заказ не найден")
                .setMessage("Для стола №" + table.getNumber() + " нет активного заказа. Создать новый?")
                .setPositiveButton("Создать", (dialog, which) -> {
                    createNewOrder(table);
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void showTableInfo(Table table) {
        String statusEmoji = "";
        switch (table.getStatus()) {
            case "free": statusEmoji = "🟢"; break;
            case "occupied": statusEmoji = "🔴"; break;
            case "reserved": statusEmoji = "🟡"; break;
        }

        String info = String.format(
                "📊 ИНФОРМАЦИЯ О СТОЛЕ\n\n" +
                        "Номер стола: %d\n" +
                        "Количество мест: %d\n" +
                        "Статус: %s %s\n" +
                        "Расположение: X=%d, Y=%d\n" +
                        "%s",
                table.getNumber(),
                table.getCapacity(),
                statusEmoji,
                getStatusDisplay(table.getStatus()),
                table.getX(),
                table.getY(),
                table.getDescription() != null ? "\nОписание: " + table.getDescription() : ""
        );

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext());
        builder.setTitle("Информация о столе")
                .setMessage(info)
                .setPositiveButton("OK", null)
                .show();
    }

    private String getStatusDisplay(String status) {
        switch (status) {
            case "free": return "Свободен";
            case "occupied": return "Занят";
            case "reserved": return "Забронирован";
            default: return "Неизвестно";
        }
    }

    private void setupListeners() {
        fabRefresh.setOnClickListener(v -> loadData());
    }

    private void loadData() {
        tableMapViewModel.refreshTables();
    }

    public void refreshTables() {
        loadData();
    }
}