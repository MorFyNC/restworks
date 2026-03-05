package com.example.restworks.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class OrderFragment extends BaseFragment {

    private OrderViewModel viewModel;
    private TextView tvTableNumber;
    private TextView tvTotalAmount;
    private RecyclerView recyclerOrderItems;
    private OrderItemAdapter adapter;
    private TextInputEditText etCustomerName;
    private TextInputEditText etNotes;
    private MaterialButton btnSaveDraft;
    private MaterialButton btnSendToKitchen;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_order, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupViewModel();
        setupRecyclerView();
        setupListeners();

        // Получаем данные из аргументов
        if (getArguments() != null) {
            int tableId = getArguments().getInt("tableId", -1);
            int tableNumber = getArguments().getInt("tableNumber", -1);
            if (tableId != -1) {
                viewModel.startNewOrder(tableId, tableNumber);
                tvTableNumber.setText("Стол №" + tableNumber);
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
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(OrderViewModel.class);

        viewModel.getCurrentOrderItems().observe(getViewLifecycleOwner(), items -> {
            if (adapter != null) {
                adapter.submitList(items);
            }
        });

        viewModel.getTotalAmount().observe(getViewLifecycleOwner(), amount -> {
            tvTotalAmount.setText(String.format("Итого: %.2f руб.", amount));
        });
    }

    private void setupRecyclerView() {
        // Исправляем: явно указываем типы в лямбда-выражениях
        adapter = new OrderItemAdapter(
                new OrderItemAdapter.OnItemClickListener() {
                    @Override
                    public void onItemClick(OrderItem item) {
                        // Опционально: показать детали или редактировать
                    }

                    @Override
                    public void onItemRemove(OrderItem item) {
                        viewModel.removeItem(item);
                    }
                },
                new OrderItemAdapter.OnQuantityChangeListener() {
                    @Override
                    public void onQuantityChanged(OrderItem item, int newQuantity) {
                        viewModel.updateItemQuantity(item, newQuantity);
                    }
                }
        );

        recyclerOrderItems.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerOrderItems.setAdapter(adapter);
    }

    private void setupListeners() {
        btnSaveDraft.setOnClickListener(v -> {
            String customerName = etCustomerName.getText().toString().trim();
            String notes = etNotes.getText().toString().trim();

            if (customerName.isEmpty()) {
                Toast.makeText(getContext(), "Введите имя клиента", Toast.LENGTH_SHORT).show();
                return;
            }

            viewModel.saveOrder(false, customerName, notes, new OrderViewModel.OrderCallback() {
                @Override
                public void onSuccess(int orderId) {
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

            if (customerName.isEmpty()) {
                Toast.makeText(getContext(), "Введите имя клиента", Toast.LENGTH_SHORT).show();
                return;
            }

            viewModel.saveOrder(true, customerName, notes, new OrderViewModel.OrderCallback() {
                @Override
                public void onSuccess(int orderId) {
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