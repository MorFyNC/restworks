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
import com.example.restworks.data.entity.MenuItem;
import com.example.restworks.data.entity.OrderItem;
import com.example.restworks.ui.adapter.MenuItemAdapter;
import com.example.restworks.ui.viewmodel.MenuViewModel;
import com.example.restworks.ui.viewmodel.OrderViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MenuFragment extends BaseFragment {

    private MenuViewModel menuViewModel;
    private OrderViewModel orderViewModel;
    private RecyclerView recyclerView;
    private MenuItemAdapter adapter;
    private ChipGroup chipGroupCategories;
    private ProgressBar progressBar;
    private TextView tvEmptyState;

    private List<MenuItem> currentMenuItems = new ArrayList<>();
    private static final String TAG = "MenuFragment";

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_menu, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupViewModels();
        setupRecyclerView();
        loadData();
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recycler_menu);
        chipGroupCategories = view.findViewById(R.id.chip_group_categories);
        progressBar = view.findViewById(R.id.progress_bar);
        tvEmptyState = view.findViewById(R.id.tv_empty_state);
    }

    private void setupViewModels() {
        menuViewModel = new ViewModelProvider(requireActivity()).get(MenuViewModel.class);
        orderViewModel = new ViewModelProvider(requireActivity()).get(OrderViewModel.class);

        // Наблюдаем за списком блюд
        menuViewModel.getAllMenuItems().observe(getViewLifecycleOwner(), items -> {
            if (items != null) {
                // Проверяем на дубликаты
                List<MenuItem> uniqueItems = removeDuplicates(items);
                currentMenuItems = uniqueItems;
                updateMenuItemsList(uniqueItems);
                Log.d(TAG, "Получено блюд: " + items.size() + ", уникальных: " + uniqueItems.size());
            } else {
                updateMenuItemsList(new ArrayList<>());
            }
        });

        // Наблюдаем за категориями
        menuViewModel.getAllCategories().observe(getViewLifecycleOwner(), categories -> {
            if (categories != null) {
                setupCategoryChips(removeDuplicatesString(categories));
            }
        });

        menuViewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });

        menuViewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Удаление дубликатов из списка по ID
    private List<MenuItem> removeDuplicates(List<MenuItem> items) {
        Set<Integer> seenIds = new HashSet<>();
        List<MenuItem> uniqueItems = new ArrayList<>();

        for (MenuItem item : items) {
            if (!seenIds.contains(item.getId())) {
                seenIds.add(item.getId());
                uniqueItems.add(item);
            }
        }
        return uniqueItems;
    }

    // Удаление дубликатов из списка строк
    private List<String> removeDuplicatesString(List<String> items) {
        Set<String> seen = new HashSet<>();
        List<String> uniqueItems = new ArrayList<>();

        for (String item : items) {
            if (!seen.contains(item)) {
                seen.add(item);
                uniqueItems.add(item);
            }
        }
        return uniqueItems;
    }

    private void setupCategoryChips(List<String> categories) {
        chipGroupCategories.removeAllViews();

        if (categories != null && !categories.isEmpty()) {
            // Добавляем чип "Все" первым
            Chip chipAll = new Chip(requireContext());
            chipAll.setText("Все");
            chipAll.setCheckable(true);
            chipAll.setChecked(true);
            chipAll.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    filterByCategory("Все");
                }
            });
            chipGroupCategories.addView(chipAll);

            // Добавляем чипы для каждой категории
            for (String category : categories) {
                if (category != null && !category.isEmpty() && !"Все".equals(category)) {
                    Chip chip = new Chip(requireContext());
                    chip.setText(category);
                    chip.setCheckable(true);
                    chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                        if (isChecked) {
                            filterByCategory(category);
                        }
                    });
                    chipGroupCategories.addView(chip);
                }
            }
        }
    }

    private void filterByCategory(String category) {
        if (currentMenuItems == null || currentMenuItems.isEmpty()) {
            return;
        }

        if ("Все".equals(category)) {
            // Показываем все уникальные элементы
            adapter.submitList(new ArrayList<>(currentMenuItems));
        } else {
            List<MenuItem> filtered = new ArrayList<>();
            for (MenuItem item : currentMenuItems) {
                if (category.equals(item.getCategory())) {
                    filtered.add(item);
                }
            }
            adapter.submitList(filtered);
        }
    }

    private void setupRecyclerView() {
        adapter = new MenuItemAdapter(new MenuItemAdapter.OnMenuItemClickListener() {
            @Override
            public void onMenuItemClick(MenuItem menuItem) {
                showAddToOrderDialog(menuItem);
            }

            @Override
            public void onAvailabilityToggle(MenuItem menuItem, boolean isAvailable) {
                Toast.makeText(requireContext(),
                        "Изменить доступность можно в панели администратора",
                        Toast.LENGTH_SHORT).show();
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);
    }

    private void showAddToOrderDialog(MenuItem menuItem) {
        // Проверяем, есть ли активный заказ
        if (orderViewModel.getCurrentTableNumber() == 0) {
            Toast.makeText(requireContext(),
                    "Сначала выберите стол на карте", Toast.LENGTH_LONG).show();
            return;
        }

        try {
            // Создаем диалог для выбора количества
            LayoutInflater inflater = requireActivity().getLayoutInflater();
            View dialogView = inflater.inflate(R.layout.dialog_add_to_order, null);

            TextView tvItemName = dialogView.findViewById(R.id.tv_item_name);
            TextView tvItemPrice = dialogView.findViewById(R.id.tv_item_price);
            TextView tvQuantity = dialogView.findViewById(R.id.tv_quantity);
            TextInputEditText etNotes = dialogView.findViewById(R.id.et_notes);

            // Инициализируем кнопки с проверкой на null
            com.google.android.material.button.MaterialButton btnDecrease =
                    dialogView.findViewById(R.id.btn_decrease);
            com.google.android.material.button.MaterialButton btnIncrease =
                    dialogView.findViewById(R.id.btn_increase);

            // Проверяем, что все view найдены
            if (tvItemName == null || tvItemPrice == null || tvQuantity == null ||
                    btnDecrease == null || btnIncrease == null) {
                Log.e(TAG, "Ошибка: не найдены view в dialog_add_to_order.xml");
                Toast.makeText(requireContext(), "Ошибка загрузки диалога", Toast.LENGTH_SHORT).show();
                return;
            }

            tvItemName.setText(menuItem.getName());
            tvItemPrice.setText(String.format("%.2f руб.", menuItem.getPrice()));

            final int[] quantity = {1};
            tvQuantity.setText(String.valueOf(quantity[0]));

            btnDecrease.setOnClickListener(v -> {
                if (quantity[0] > 1) {
                    quantity[0]--;
                    tvQuantity.setText(String.valueOf(quantity[0]));
                }
            });

            btnIncrease.setOnClickListener(v -> {
                if (quantity[0] < 10) {
                    quantity[0]++;
                    tvQuantity.setText(String.valueOf(quantity[0]));
                }
            });

            MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext());
            builder.setTitle("Добавить в заказ")
                    .setView(dialogView)
                    .setPositiveButton("Добавить", (dialog, which) -> {
                        String notes = etNotes.getText().toString().trim();

                        orderViewModel.addItemWithQuantity(menuItem, quantity[0]);

                        if (!notes.isEmpty()) {
                            List<OrderItem> items = orderViewModel.getCurrentOrderItems().getValue();
                            if (items != null && !items.isEmpty()) {
                                OrderItem lastItem = items.get(items.size() - 1);
                                lastItem.setNotes(notes);
                            }
                        }

                        String message = String.format("%s x%d добавлено в заказ",
                                menuItem.getName(), quantity[0]);
                        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();

                        showGoToOrderHint();
                    })
                    .setNegativeButton("Отмена", null)
                    .show();

        } catch (Exception e) {
            Log.e(TAG, "Ошибка в showAddToOrderDialog", e);
            Toast.makeText(requireContext(), "Ошибка: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void showGoToOrderHint() {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext());
        builder.setTitle("Товар добавлен")
                .setMessage("Перейти к оформлению заказа?")
                .setPositiveButton("Перейти", (dialog, which) -> {
                    navController.navigate(R.id.orderFragment);
                })
                .setNegativeButton("Продолжить выбор", null)
                .show();
    }

    private void updateMenuItemsList(List<MenuItem> menuItems) {
        if (menuItems == null || menuItems.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            tvEmptyState.setVisibility(View.VISIBLE);
            tvEmptyState.setText("Меню пусто");
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            tvEmptyState.setVisibility(View.GONE);
            adapter.submitList(menuItems);
        }
    }

    private void loadData() {
        menuViewModel.refreshMenu();
    }
}