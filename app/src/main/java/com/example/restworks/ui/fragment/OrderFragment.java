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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.restworks.R;
import com.example.restworks.data.entity.OrderItem;
import com.example.restworks.ui.adapter.OrderItemAdapter;
import com.example.restworks.ui.viewmodel.OrderViewModel;
import com.example.restworks.ui.viewmodel.TableMapViewModel;
import com.example.restworks.utils.SharedPrefsManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

public class OrderFragment extends BaseFragment {

    private OrderViewModel orderViewModel;
    private TableMapViewModel tableMapViewModel;
    private TextView tvTableNumber;
    private TextView tvTotalAmount;
    private RecyclerView recyclerOrderItems;
    private OrderItemAdapter adapter;
    private TextInputEditText etCustomerName;
    private TextInputEditText etNotes;
    private MaterialButton btnSaveDraft;
    private MaterialButton btnSendToKitchen;
    private ProgressBar progressBar;

    private SharedPrefsManager prefsManager;
    private int currentTableId = -1;
    private int currentTableNumber = -1;
    private int currentWaiterId = -1;
    private String currentWaiterName = "";

    private static final String TAG = "OrderFragment";

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_order, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        initData();
        setupViewModels();
        setupRecyclerView();
        setupListeners();
        setupBackPressHandler();

        // Получаем данные из аргументов
        if (getArguments() != null) {
            int tableId = getArguments().getInt("tableId", -1);
            int tableNumber = getArguments().getInt("tableNumber", -1);

            if (tableId != -1) {
                currentTableId = tableId;
                currentTableNumber = tableNumber;
            }
        }

        // Проверяем, нужно ли создавать новый заказ
        if (currentTableId != -1 && orderViewModel.getCurrentTableId() != currentTableId) {
            orderViewModel.startNewOrder(currentTableId, currentTableNumber, currentWaiterId, currentWaiterName);
            tvTableNumber.setText("Стол №" + currentTableNumber);
        } else if (orderViewModel.getCurrentTableId() != -1) {
            // Если уже есть активный заказ, показываем его стол
            tvTableNumber.setText("Стол №" + orderViewModel.getCurrentTableNumber());
            currentTableId = orderViewModel.getCurrentTableId();
            currentTableNumber = orderViewModel.getCurrentTableNumber();
        }
    }

    private void initViews(View view) {
        tvTableNumber = view.findViewById(R.id.tv_table_number);
        tvTotalAmount = view.findViewById(R.id.tv_total_amount);
        recyclerOrderItems = view.findViewById(R.id.recycler_order_items);
        etCustomerName = view.findViewById(R.id.et_customer_name);
        etNotes = view.findViewById(R.id.et_notes);
        btnSaveDraft = view.findViewById(R.id.btn_save_draft);
        btnSendToKitchen = view.findViewById(R.id.btn_send_to_kitchen);
        progressBar = view.findViewById(R.id.progress_bar);
    }

    private void initData() {
        prefsManager = SharedPrefsManager.getInstance(requireContext());
        currentWaiterId = prefsManager.getUserId();
        currentWaiterName = prefsManager.getUserName();

        if (currentWaiterName == null || currentWaiterName.isEmpty()) {
            currentWaiterName = "Официант";
        }
    }

    private void setupViewModels() {
        orderViewModel = new ViewModelProvider(requireActivity()).get(OrderViewModel.class);
        tableMapViewModel = new ViewModelProvider(requireActivity()).get(TableMapViewModel.class);

        // Наблюдаем за списком позиций
        orderViewModel.getCurrentOrderItems().observe(getViewLifecycleOwner(), items -> {
            if (adapter != null) {
                adapter.submitList(items);
                if (items != null && !items.isEmpty()) {
                    Log.d(TAG, "Загружено позиций: " + items.size());
                    for (OrderItem item : items) {
                        Log.d(TAG, "  - " + item.getMenuItemName() + " x" + item.getQuantity());
                    }
                } else {
                    Log.d(TAG, "Корзина пуста");
                }
            }
        });

        // Наблюдаем за общей суммой
        orderViewModel.getTotalAmount().observe(getViewLifecycleOwner(), amount -> {
            tvTotalAmount.setText(String.format("Итого: %.2f руб.", amount));
        });

        // Наблюдаем за именем клиента
        orderViewModel.getCurrentCustomerName().observe(getViewLifecycleOwner(), name -> {
            if (name != null && !name.isEmpty() && etCustomerName != null) {
                etCustomerName.setText(name);
            }
        });

        // Наблюдаем за примечаниями
        orderViewModel.getCurrentNotes().observe(getViewLifecycleOwner(), notes -> {
            if (notes != null && !notes.isEmpty() && etNotes != null) {
                etNotes.setText(notes);
            }
        });

        // Наблюдаем за состоянием загрузки
        orderViewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (progressBar != null) {
                progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            }
        });

        // Наблюдаем за ошибками
        orderViewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(requireContext(), "Ошибка: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupRecyclerView() {
        adapter = new OrderItemAdapter(
                new OrderItemAdapter.OnItemClickListener() {
                    @Override
                    public void onItemClick(OrderItem item) {
                        showItemDetails(item);
                    }

                    @Override
                    public void onItemRemove(OrderItem item) {
                        orderViewModel.removeItem(item);
                        Toast.makeText(getContext(), "Позиция удалена", Toast.LENGTH_SHORT).show();
                    }
                },
                new OrderItemAdapter.OnQuantityChangeListener() {
                    @Override
                    public void onQuantityChanged(OrderItem item, int newQuantity) {
                        orderViewModel.updateItemQuantity(item, newQuantity);
                    }
                }
        );

        recyclerOrderItems.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerOrderItems.setAdapter(adapter);
    }

    private void showItemDetails(OrderItem item) {
        String details = String.format(
                "Блюдо: %s\n" +
                        "Количество: %d\n" +
                        "Цена: %.2f руб.\n" +
                        "Сумма: %.2f руб.\n" +
                        "%s",
                item.getMenuItemName(),
                item.getQuantity(),
                item.getPrice(),
                item.getTotalPrice(),
                item.getNotes() != null ? "Примечание: " + item.getNotes() : ""
        );

        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Детали позиции")
                .setMessage(details)
                .setPositiveButton("OK", null)
                .show();
    }

    /**
     * Обработка кнопки "Назад"
     */
    private void setupBackPressHandler() {
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(),
                new androidx.activity.OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        handleBackPress();
                    }
                });
    }

    private void handleBackPress() {
        // Проверяем, есть ли позиции в заказе
        List<OrderItem> items = orderViewModel.getCurrentOrderItems().getValue();
        String customerName = etCustomerName.getText().toString().trim();

        boolean hasItems = items != null && !items.isEmpty();
        boolean hasCustomerName = !customerName.isEmpty();

        if (hasItems || hasCustomerName) {
            // Есть незавершенный заказ - предлагаем сохранить
            new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setTitle("Сохранить черновик?")
                    .setMessage("Хотите сохранить текущий заказ как черновик?")
                    .setPositiveButton("Сохранить", (dialog, which) -> {
                        saveOrder(false);
                    })
                    .setNegativeButton("Не сохранять", (dialog, which) -> {
                        // Просто выходим без сохранения, заказ остается в ViewModel
                        navController.popBackStack(R.id.tableMapFragment, false);
                    })
                    .setNeutralButton("Отмена", null)
                    .show();
        } else {
            // Нет данных для сохранения - просто выходим
            navController.popBackStack(R.id.tableMapFragment, false);
        }
    }

    private void setupListeners() {
        // Обработка кнопки назад
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(),
                new androidx.activity.OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        handleBackPress();
                    }
                });

        btnSaveDraft.setOnClickListener(v -> {
            saveOrder(false);
        });

        btnSendToKitchen.setOnClickListener(v -> {
            saveOrder(true);
        });
    }

    private void saveOrder(boolean sendToKitchen) {
        String customerName = etCustomerName.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();

        // Устанавливаем имя и примечания в ViewModel
        orderViewModel.setCustomerName(customerName);
        orderViewModel.setNotes(notes);

        // Проверяем, есть ли позиции в заказе
        if (orderViewModel.getCurrentOrderItems().getValue() == null ||
                orderViewModel.getCurrentOrderItems().getValue().isEmpty()) {
            Toast.makeText(getContext(), "Добавьте хотя бы одно блюдо в заказ", Toast.LENGTH_SHORT).show();
            return;
        }

        // Проверяем имя клиента
        if (customerName.isEmpty()) {
            etCustomerName.setError("Введите имя клиента");
            return;
        }

        // Показываем прогресс
        progressBar.setVisibility(View.VISIBLE);

        // Сохраняем заказ
        orderViewModel.saveOrder(sendToKitchen, new OrderViewModel.OrderCallback() {
            @Override
            public void onSuccess(int orderId) {
                progressBar.setVisibility(View.GONE);

                String message = sendToKitchen ? "Заказ отправлен на кухню" : "Черновик сохранен";
                Toast.makeText(getContext(), message + " (№" + orderId + ")", Toast.LENGTH_LONG).show();

                // Обновляем статус стола в TableMapViewModel
                if (currentTableId != -1) {
                    tableMapViewModel.updateTableStatus(currentTableId, "occupied");
                }

                // Возвращаемся на карту столов
                navController.popBackStack(R.id.tableMapFragment, false);
            }

            @Override
            public void onError(Exception e) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(getContext(), "Ошибка: " + e.getMessage(), Toast.LENGTH_LONG).show();
                Log.e(TAG, "Ошибка сохранения заказа", e);
            }
        });
    }
}