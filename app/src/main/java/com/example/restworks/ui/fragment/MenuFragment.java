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
import androidx.navigation.NavController;
import androidx.navigation.NavGraph;
import androidx.navigation.NavOptions;
import androidx.navigation.Navigation;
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

        // Добавляем обработку кнопки "Назад"
        setupBackPressHandler();
        checkAndCloseOrderFragment();
    }

    private void checkAndCloseOrderFragment() {
        // Получаем текущий пункт назначения
        if (navController.getCurrentBackStackEntry() != null) {
            int currentDestinationId = navController.getCurrentBackStackEntry().getDestination().getId();

            // Если мы в меню, а предыдущий фрагмент - заказ, удаляем его из стека
            if (currentDestinationId == R.id.menuFragment) {
                // Проверяем, есть ли в стеке фрагмент заказа
                NavController navController = Navigation.findNavController(requireView());
                NavGraph graph = navController.getGraph();

                // Удаляем фрагмент заказа из стека, если он там есть
                navController.popBackStack(R.id.orderFragment, true);
                Log.d(TAG, "Фрагмент заказа удален из стека навигации");
            }
        }
    }

    /**
     * Обработка кнопки "Назад"
     */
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
                                    .setNegativeButton("Остаться в меню", (dialog, which) -> {
                                        // Ничего не делаем, остаемся в меню
                                    })
                                    .setNeutralButton("На карту столов", (dialog, which) -> {
                                        navController.popBackStack(R.id.tableMapFragment, false);
                                    })
                                    .show();
                        } else {
                            // Нет активного заказа - просто возвращаемся на карту столов
                            navController.popBackStack(R.id.tableMapFragment, false);
                        }
                    }
                });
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
        if (orderViewModel.getCurrentTableId() == -1) {
            // Нет активного заказа - предложим выбрать стол
            new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setTitle("Нет активного заказа")
                    .setMessage("Сначала выберите стол на карте")
                    .setPositiveButton("Перейти к столам", (dialog, which) -> {
                        // При переходе на карту столов очищаем стек
                        navController.popBackStack(R.id.tableMapFragment, false);
                    })
                    .setNegativeButton("Отмена", null)
                    .show();
            return;
        }

        // Создаем диалог с выбором количества
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_quantity, null);
        TextInputEditText etQuantity = dialogView.findViewById(R.id.et_quantity);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Добавить в заказ")
                .setMessage("Добавить \"" + menuItem.getName() + "\" в заказ для стола №" +
                        orderViewModel.getCurrentTableNumber() + "?")
                .setView(dialogView)
                .setPositiveButton("Добавить", (dialog, which) -> {
                    int quantity = 1;
                    try {
                        String qtyStr = etQuantity.getText().toString().trim();
                        if (!qtyStr.isEmpty()) {
                            quantity = Integer.parseInt(qtyStr);
                            if (quantity <= 0) quantity = 1;
                        }
                    } catch (NumberFormatException e) {
                        quantity = 1;
                    }

                    orderViewModel.addItemWithQuantity(menuItem, quantity);

                    Toast.makeText(requireContext(),
                            "Блюдо добавлено в заказ (" + quantity + " шт.)",
                            Toast.LENGTH_SHORT).show();

                    // Спрашиваем, остаться в меню или перейти к заказу
                    new MaterialAlertDialogBuilder(requireContext())
                            .setTitle("Блюдо добавлено")
                            .setMessage("Перейти к оформлению заказа?")
                            .setPositiveButton("Да", (dialog2, which2) -> {
                                // При переходе к заказу очищаем стек меню
                                NavOptions navOptions = new NavOptions.Builder()
                                        .setPopUpTo(R.id.menuFragment, true)
                                        .build();
                                navController.navigate(R.id.orderFragment, null, navOptions);
                            })
                            .setNegativeButton("Нет", (dialog2, which2) -> {
                                // Остаемся в меню
                            })
                            .show();
                })
                .setNegativeButton("Отмена", null)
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