package com.example.restworks.ui.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.restworks.R;
import com.example.restworks.data.entity.Table;
import com.example.restworks.ui.adapter.TableAdapter;
import com.example.restworks.ui.viewmodel.TableMapViewModel;
import com.example.restworks.ui.viewmodel.OrderViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;

public class TableMapFragment extends BaseFragment {

    private TableMapViewModel tableMapViewModel;
    private OrderViewModel orderViewModel;
    private RecyclerView recyclerView;
    private TableAdapter adapter;
    private ProgressBar progressBar;
    private TextView tvEmptyState;
    private FloatingActionButton fabRefresh;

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
        setupBackPressHandler();
    }

    private void setupBackPressHandler() {
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(),
                new androidx.activity.OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        // Проверяем, есть ли активный заказ
                        if (orderViewModel.getCurrentTableId() != -1) {
                            // Есть активный заказ - спрашиваем, перейти к нему
                            new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                                    .setTitle("Активный заказ")
                                    .setMessage("У вас есть активный заказ для стола №" +
                                            orderViewModel.getCurrentTableNumber() +
                                            ". Хотите перейти к нему?")
                                    .setPositiveButton("Перейти к заказу", (dialog, which) -> {
                                        navController.navigate(R.id.orderFragment);
                                    })
                                    .setNegativeButton("Остаться на карте", (dialog, which) -> {
                                        // Ничего не делаем
                                    })
                                    .setNeutralButton("Выйти из приложения", (dialog, which) -> {
                                        requireActivity().finish();
                                    })
                                    .show();
                        } else {
                            // Нет активного заказа - выходим из приложения
                            requireActivity().finish();
                        }
                    }
                });
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recycler_tables);
        progressBar = view.findViewById(R.id.progress_bar);
        tvEmptyState = view.findViewById(R.id.tv_empty_state);
        fabRefresh = view.findViewById(R.id.fab_refresh);
    }

    private void setupViewModels() {
        tableMapViewModel = new ViewModelProvider(requireActivity()).get(TableMapViewModel.class);
        orderViewModel = new ViewModelProvider(requireActivity()).get(OrderViewModel.class);

        // Наблюдаем за списком столов
        tableMapViewModel.getAllTables().observe(getViewLifecycleOwner(), tables -> {
            updateTablesList(tables);
        });

        // Наблюдаем за состоянием загрузки
        tableMapViewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (progressBar != null) {
                progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            }
        });

        // Наблюдаем за ошибками
        tableMapViewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(requireContext(), "Ошибка: " + error, Toast.LENGTH_SHORT).show();
            }
        });

        // Наблюдаем за изменениями в заказе (для обновления статусов столов)
        orderViewModel.getCurrentTableIdLiveData().observe(getViewLifecycleOwner(), tableId -> {
            Log.d(TAG, "Текущий стол заказа изменился: " + tableId);
            refreshTables();
        });

        orderViewModel.getIsOrderCleared().observe(getViewLifecycleOwner(), isCleared -> {
            if (isCleared) {
                Log.d(TAG, "Заказ очищен, обновляем карту");
                refreshTables();
            }
        });
    }

    private void setupRecyclerView() {
        adapter = new TableAdapter(new TableAdapter.OnTableClickListener() {
            @Override
            public void onTableClick(Table table) {
                handleTableClick(table);
            }
        });

        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
        recyclerView.setAdapter(adapter);

        // Добавляем разделители (опционально)
        // recyclerView.addItemDecoration(new DividerItemDecoration(getContext(), DividerItemDecoration.VERTICAL));
    }

    private void setupListeners() {
        fabRefresh.setOnClickListener(v -> refreshTables());
    }

    private void loadData() {
        showLoading(true);
        tableMapViewModel.refreshTables();
    }

    public void refreshTables() {
        showLoading(true);
        tableMapViewModel.refreshTables();
    }

    private void showLoading(boolean show) {
        if (progressBar != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        }
        if (recyclerView != null) {
            recyclerView.setVisibility(show ? View.GONE : View.VISIBLE);
        }
    }

    private void updateTablesList(List<Table> tables) {
        showLoading(false);

        if (tables == null || tables.isEmpty()) {
            Log.d(TAG, "Список столов пуст");
            recyclerView.setVisibility(View.GONE);
            tvEmptyState.setVisibility(View.VISIBLE);
            tvEmptyState.setText("Нет столов");
        } else {
            Log.d(TAG, "Обновление списка столов: " + tables.size() + " столов");
            recyclerView.setVisibility(View.VISIBLE);
            tvEmptyState.setVisibility(View.GONE);
            adapter.submitList(tables);

            // Логируем статусы для отладки
            int free = 0, occupied = 0, reserved = 0;
            for (Table table : tables) {
                switch (table.getStatus()) {
                    case "free": free++; break;
                    case "occupied": occupied++; break;
                    case "reserved": reserved++; break;
                }
            }
            Log.d(TAG, "Статусы: свободных=" + free + ", занятых=" + occupied + ", забронированных=" + reserved);
        }
    }

    private void handleTableClick(Table table) {
        Log.d(TAG, "Клик по столу №" + table.getNumber() + ", статус: " + table.getStatus());

        if ("free".equals(table.getStatus())) {
            // Свободный стол - создаем новый заказ
            new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setTitle("Создать заказ")
                    .setMessage("Создать новый заказ для стола №" + table.getNumber() + "?")
                    .setPositiveButton("Создать", (dialog, which) -> {
                        // Сбрасываем старый заказ перед созданием нового
                        orderViewModel.clearCurrentOrder();

                        Bundle bundle = new Bundle();
                        bundle.putInt("tableId", table.getId());
                        bundle.putInt("tableNumber", table.getNumber());

                        // Переходим на фрагмент заказа
                        navController.navigate(R.id.orderFragment, bundle);
                    })
                    .setNegativeButton("Отмена", null)
                    .show();

        } else if ("occupied".equals(table.getStatus())) {
            // Занятый стол - предлагаем оплатить или редактировать
            String[] options = {"Оплатить заказ", "Редактировать заказ", "Отмена"};

            new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setTitle("Стол №" + table.getNumber())
                    .setItems(options, (dialog, which) -> {
                        if (which == 0) {
                            // Оплатить заказ
                            payOrderForTable(table);
                        } else if (which == 1) {
                            // Редактировать заказ
                            editOrderForTable(table);
                        }
                    })
                    .show();
        }
    }

    private void payOrderForTable(Table table) {
        // Ищем активный заказ для этого стола
        orderViewModel.getActiveOrderForTable(table.getNumber()).observe(getViewLifecycleOwner(), order -> {
            if (order != null) {
                Bundle bundle = new Bundle();
                bundle.putInt("orderId", order.getId());
                navController.navigate(R.id.paymentFragment, bundle);
            } else {
                Toast.makeText(requireContext(),
                        "Активный заказ для стола №" + table.getNumber() + " не найден",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void editOrderForTable(Table table) {
        // Ищем активный заказ для редактирования
        orderViewModel.getActiveOrderForTable(table.getNumber()).observe(getViewLifecycleOwner(), order -> {
            if (order != null) {
                // Загружаем заказ для редактирования
                orderViewModel.loadOrderForEditing(order);

                Bundle bundle = new Bundle();
                bundle.putInt("tableId", table.getId());
                bundle.putInt("tableNumber", table.getNumber());
                navController.navigate(R.id.orderFragment, bundle);
            } else {
                Toast.makeText(requireContext(),
                        "Активный заказ для стола №" + table.getNumber() + " не найден",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}