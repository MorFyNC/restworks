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

public class OrderFragment extends BaseFragment {

    private OrderViewModel orderViewModel;
    private TableMapViewModel tableMapViewModel; // Добавляем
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
        setupViewModels();
        setupRecyclerView();
        setupListeners();

        // Получаем данные из аргументов
        if (getArguments() != null) {
            currentTableId = getArguments().getInt("tableId", -1);
            currentTableNumber = getArguments().getInt("tableNumber", -1);
            int orderId = getArguments().getInt("orderId", -1);
            boolean isEditing = getArguments().getBoolean("isEditing", false);
            boolean isRepeat = getArguments().getBoolean("isRepeat", false);

            // Получаем данные текущего пользователя из SharedPreferences
            SharedPrefsManager prefsManager = SharedPrefsManager.getInstance(requireContext());
            int waiterId = prefsManager.getUserId();
            String waiterName = prefsManager.getUserName();

            if (waiterId == -1 || waiterName == null) {
                waiterId = 1;
                waiterName = "Иван Петров";
            }

            if (isEditing && orderId != -1) {
                // Режим редактирования - загружаем существующий заказ
                orderViewModel.loadOrderById(orderId);
                tvTableNumber.setText("Редактирование заказа #" + orderId);
            } else if (currentTableId != -1) {
                // Новый заказ
                orderViewModel.startNewOrder(currentTableId, currentTableNumber, waiterId, waiterName);
                tvTableNumber.setText("Стол №" + currentTableNumber);

                if (isRepeat) {
                    Toast.makeText(getContext(), "Повтор заказа", Toast.LENGTH_SHORT).show();
                }
            }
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

    private void setupViewModels() {
        orderViewModel = new ViewModelProvider(requireActivity()).get(OrderViewModel.class);
        tableMapViewModel = new ViewModelProvider(requireActivity()).get(TableMapViewModel.class); // Добавляем

        orderViewModel.getCurrentOrderItems().observe(getViewLifecycleOwner(), items -> {
            if (adapter != null) {
                adapter.submitList(items);
                if (items != null && !items.isEmpty()) {
                    Log.d(TAG, "Загружено позиций: " + items.size());
                    tvTotalAmount.setVisibility(View.VISIBLE);
                } else {
                    Log.d(TAG, "Корзина пуста");
                    tvTotalAmount.setVisibility(View.GONE);
                }
            }
        });

        orderViewModel.getTotalAmount().observe(getViewLifecycleOwner(), amount -> {
            tvTotalAmount.setText(String.format("Итого: %.2f руб.", amount));
        });

        orderViewModel.getCurrentCustomerName().observe(getViewLifecycleOwner(), name -> {
            if (name != null && !name.isEmpty()) {
                etCustomerName.setText(name);
            }
        });

        orderViewModel.getCurrentNotes().observe(getViewLifecycleOwner(), notes -> {
            if (notes != null && !notes.isEmpty()) {
                etNotes.setText(notes);
            }
        });

        orderViewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (progressBar != null) {
                progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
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

    private void setupListeners() {
        btnSaveDraft.setOnClickListener(v -> {
            String customerName = etCustomerName.getText().toString().trim();
            String notes = etNotes.getText().toString().trim();

            orderViewModel.setCustomerName(customerName);
            orderViewModel.setNotes(notes);

            if (customerName.isEmpty()) {
                etCustomerName.setError("Введите имя клиента");
                return;
            }

            orderViewModel.saveOrder(false, new OrderViewModel.OrderCallback() {
                @Override
                public void onSuccess(int orderId) {
                    // Стол становится занятым (статус "occupied") при сохранении черновика
                    if (currentTableId != -1) {
                        tableMapViewModel.updateTableStatus(currentTableId, "occupied");
                    }
                    Toast.makeText(getContext(), "Черновик сохранен", Toast.LENGTH_SHORT).show();
                    navController.popBackStack();
                }

                @Override
                public void onError(Exception e) {
                    Toast.makeText(getContext(), "Ошибка: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        btnSendToKitchen.setOnClickListener(v -> {
            String customerName = etCustomerName.getText().toString().trim();
            String notes = etNotes.getText().toString().trim();

            orderViewModel.setCustomerName(customerName);
            orderViewModel.setNotes(notes);

            if (customerName.isEmpty()) {
                etCustomerName.setError("Введите имя клиента");
                return;
            }

            orderViewModel.saveOrder(true, new OrderViewModel.OrderCallback() {
                @Override
                public void onSuccess(int orderId) {
                    // Стол становится занятым (статус "occupied") при отправке на кухню
                    if (currentTableId != -1) {
                        tableMapViewModel.updateTableStatus(currentTableId, "occupied");
                    }
                    Toast.makeText(getContext(), "Заказ отправлен на кухню", Toast.LENGTH_SHORT).show();
                    navController.popBackStack();
                }

                @Override
                public void onError(Exception e) {
                    Toast.makeText(getContext(), "Ошибка: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}