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
import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.restworks.R;
import com.example.restworks.data.entity.MenuItem;
import com.example.restworks.ui.adapter.MenuItemAdapter;
import com.example.restworks.ui.viewmodel.AdminViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.switchmaterial.SwitchMaterial;
import java.util.ArrayList;
import java.util.List;

public class MenuManagementFragment extends BaseFragment {

    private AdminViewModel adminViewModel;

    private RecyclerView recyclerView;
    private MenuItemAdapter menuItemAdapter;
    private FloatingActionButton fabAddMenuItem;
    private ProgressBar progressBar;
    private TextView tvEmptyState;
    private ChipGroup chipGroupCategories;
    private MaterialButton btnShowAll;
    private MaterialButton btnShowAvailable;
    private MaterialButton btnShowUnavailable;
    private TextView tvTotalItems;

    private String currentCategory = "Все";
    private String currentFilter = "all";

    private static final String TAG = "MenuManagementFragment";

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_menu_management, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupViewModel();
        setupRecyclerView();
        setupListeners();
        loadData();
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recycler_menu);
        fabAddMenuItem = view.findViewById(R.id.fab_add_menu_item);
        progressBar = view.findViewById(R.id.progress_bar);
        tvEmptyState = view.findViewById(R.id.tv_empty_state);
        chipGroupCategories = view.findViewById(R.id.chip_group_categories);
        btnShowAll = view.findViewById(R.id.btn_show_all);
        btnShowAvailable = view.findViewById(R.id.btn_show_available);
        btnShowUnavailable = view.findViewById(R.id.btn_show_unavailable);
        tvTotalItems = view.findViewById(R.id.tv_total_items);

        updateFilterButtons("all");
    }

    private void setupViewModel() {
        adminViewModel = new ViewModelProvider(requireActivity()).get(AdminViewModel.class);

        adminViewModel.getFilteredMenuItems(currentCategory, currentFilter)
                .observe(getViewLifecycleOwner(), menuItems -> {
                    updateMenuItemsList(menuItems);
                    Log.d(TAG, "Получено блюд: " + (menuItems != null ? menuItems.size() : 0));
                });

        adminViewModel.getAllCategories().observe(getViewLifecycleOwner(), categories -> {
            setupCategoryChips(categories);
            Log.d(TAG, "Получено категорий: " + (categories != null ? categories.size() : 0));
        });

        adminViewModel.getActionState().observe(getViewLifecycleOwner(), state -> {
            if (state instanceof AdminViewModel.AdminActionState.Loading) {
                showLoading(true);
                String message = ((AdminViewModel.AdminActionState.Loading) state).message;
                if (message != null) {
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                }
            } else if (state instanceof AdminViewModel.AdminActionState.Success) {
                showLoading(false);
                String message = ((AdminViewModel.AdminActionState.Success) state).message;
                if (message != null) {
                    Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
                }
            } else if (state instanceof AdminViewModel.AdminActionState.Error) {
                showLoading(false);
                String message = ((AdminViewModel.AdminActionState.Error) state).message;
                if (message != null) {
                    showErrorDialog("Ошибка", message);
                }
            }
        });

        adminViewModel.getTotalMenuItemsCount().observe(getViewLifecycleOwner(), count -> {
            tvTotalItems.setText("Всего: " + count);
        });
    }

    private void setupCategoryChips(List<String> categories) {
        chipGroupCategories.removeAllViews();

        if (categories != null && !categories.isEmpty()) {
            Chip chipAll = new Chip(requireContext());
            chipAll.setText("Все");
            chipAll.setCheckable(true);
            chipAll.setChecked("Все".equals(currentCategory));
            chipAll.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    currentCategory = "Все";
                    loadFilteredData();
                }
            });
            chipGroupCategories.addView(chipAll);

            for (String category : categories) {
                if (category != null && !category.isEmpty() && !"Все".equals(category)) {
                    Chip chip = new Chip(requireContext());
                    chip.setText(category);
                    chip.setCheckable(true);
                    chip.setChecked(category.equals(currentCategory));
                    chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                        if (isChecked) {
                            currentCategory = category;
                            loadFilteredData();
                        }
                    });
                    chipGroupCategories.addView(chip);
                }
            }
        }
    }

    private void setupRecyclerView() {
        menuItemAdapter = new MenuItemAdapter(new MenuItemAdapter.OnMenuItemClickListener() {
            @Override
            public void onMenuItemClick(MenuItem menuItem) {
                showEditMenuItemDialog(menuItem);
            }

            @Override
            public void onAvailabilityToggle(MenuItem menuItem, boolean isAvailable) {
                adminViewModel.toggleMenuItemAvailability(menuItem.getId(), isAvailable);
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(menuItemAdapter);
    }

    private void setupListeners() {
        fabAddMenuItem.setOnClickListener(v -> showAddMenuItemDialog());

        btnShowAll.setOnClickListener(v -> {
            btnShowAll.setChecked(true);
            btnShowAvailable.setChecked(false);
            btnShowUnavailable.setChecked(false);

            currentFilter = "all";
            loadFilteredData();
            Log.d(TAG, "Фильтр: все");
        });

        btnShowAvailable.setOnClickListener(v -> {
            btnShowAvailable.setChecked(true);
            btnShowAll.setChecked(false);
            btnShowUnavailable.setChecked(false);

            currentFilter = "available";
            loadFilteredData();
            Log.d(TAG, "Фильтр: доступные");
        });

        btnShowUnavailable.setOnClickListener(v -> {
            btnShowUnavailable.setChecked(true);
            btnShowAll.setChecked(false);
            btnShowAvailable.setChecked(false);

            currentFilter = "unavailable";
            loadFilteredData();
            Log.d(TAG, "Фильтр: недоступные");
        });
    }

    private void updateFilterButtons(String activeFilter) {
        btnShowAll.setChecked(false);
        btnShowAvailable.setChecked(false);
        btnShowUnavailable.setChecked(false);

        switch (activeFilter) {
            case "all":
                btnShowAll.setChecked(true);
                break;
            case "available":
                btnShowAvailable.setChecked(true);
                break;
            case "unavailable":
                btnShowUnavailable.setChecked(true);
                break;
        }
    }

    private void loadFilteredData() {
        Log.d(TAG, "Загрузка отфильтрованных данных: категория=" + currentCategory +
                ", фильтр=" + currentFilter);
        adminViewModel.setMenuFilter(currentCategory, currentFilter);
    }

    private void updateMenuItemsList(List<MenuItem> menuItems) {
        if (menuItems == null || menuItems.isEmpty()) {
            // Если список пуст - показываем сообщение
            recyclerView.setVisibility(View.GONE);
            tvEmptyState.setVisibility(View.VISIBLE);

            // Обновляем текст сообщения в зависимости от фильтра
            String emptyMessage;
            if ("available".equals(currentFilter)) {
                emptyMessage = "Нет доступных блюд в этой категории";
            } else if ("unavailable".equals(currentFilter)) {
                emptyMessage = "Нет недоступных блюд в этой категории";
            } else {
                emptyMessage = "Нет блюд в этой категории";
            }
            tvEmptyState.setText(emptyMessage);

            // Очищаем адаптер, чтобы старые данные не отображались
            menuItemAdapter.submitList(new ArrayList<>());

            Log.d(TAG, "Список пуст, показываем сообщение: " + emptyMessage);
        } else {
            // Если есть данные - показываем RecyclerView
            recyclerView.setVisibility(View.VISIBLE);
            tvEmptyState.setVisibility(View.GONE);
            menuItemAdapter.submitList(menuItems);

            Log.d(TAG, "Обновлен список, элементов: " + menuItems.size());
        }
        showLoading(false);
    }

    private void loadData() {
        showLoading(true);
        adminViewModel.loadMenuItems();
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        // Не скрываем RecyclerView при загрузке, чтобы не было моргания
    }

    private void showAddMenuItemDialog() {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_menu_item, null);
        builder.setView(dialogView);

        TextInputEditText etName = dialogView.findViewById(R.id.et_name);
        TextInputEditText etPrice = dialogView.findViewById(R.id.et_price);
        ChipGroup chipGroupCategory = dialogView.findViewById(R.id.chip_group_category);
        TextInputEditText etDescription = dialogView.findViewById(R.id.et_description);
        SwitchMaterial switchAvailable = dialogView.findViewById(R.id.switch_available);

        // Загружаем категории для диалога
        adminViewModel.getAllCategories().observe(getViewLifecycleOwner(), categories -> {
            setupCategoryChipsInDialog(chipGroupCategory, categories);
        });

        builder.setTitle("Добавить блюдо")
                .setPositiveButton("Сохранить", null)
                .setNegativeButton("Отмена", null);

        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(dialogInterface -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String name = etName.getText().toString().trim();
                String priceStr = etPrice.getText().toString().trim();
                String description = etDescription.getText().toString().trim();
                boolean available = switchAvailable.isChecked();

                int selectedChipId = chipGroupCategory.getCheckedChipId();
                String category = null;
                if (selectedChipId != View.NO_ID) {
                    Chip selectedChip = dialogView.findViewById(selectedChipId);
                    category = selectedChip.getText().toString();
                }

                if (name.isEmpty()) {
                    etName.setError("Введите название блюда");
                    return;
                }

                if (category == null || category.isEmpty()) {
                    Toast.makeText(requireContext(), "Выберите категорию", Toast.LENGTH_SHORT).show();
                    return;
                }

                double price;
                try {
                    price = Double.parseDouble(priceStr.replace(",", "."));
                    if (price <= 0) {
                        etPrice.setError("Цена должна быть больше 0");
                        return;
                    }
                } catch (NumberFormatException e) {
                    etPrice.setError("Введите корректную цену");
                    return;
                }

                MenuItem newItem = new MenuItem(name, category, price);
                newItem.setAvailable(available);
                newItem.setDescription(description);

                adminViewModel.addMenuItem(newItem);
                dialog.dismiss();
            });
        });

        dialog.show();
    }

    private void setupCategoryChipsInDialog(ChipGroup chipGroup, List<String> categories) {
        chipGroup.removeAllViews();

        if (categories != null) {
            for (String category : categories) {
                if (category != null && !category.isEmpty() && !"Все".equals(category)) {
                    Chip chip = new Chip(requireContext());
                    chip.setText(category);
                    chip.setCheckable(true);
                    chipGroup.addView(chip);
                }
            }
        }
    }

    private void showEditMenuItemDialog(MenuItem menuItem) {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_edit_menu_item, null);
        builder.setView(dialogView);

        TextInputEditText etName = dialogView.findViewById(R.id.et_name);
        TextInputEditText etPrice = dialogView.findViewById(R.id.et_price);
        ChipGroup chipGroupCategory = dialogView.findViewById(R.id.chip_group_category);
        TextInputEditText etDescription = dialogView.findViewById(R.id.et_description);
        SwitchMaterial switchAvailable = dialogView.findViewById(R.id.switch_available);

        etName.setText(menuItem.getName());
        etPrice.setText(String.valueOf(menuItem.getPrice()));
        etDescription.setText(menuItem.getDescription());
        switchAvailable.setChecked(menuItem.isAvailable());

        adminViewModel.getAllCategories().observe(getViewLifecycleOwner(), categories -> {
            setupCategoryChipsInDialog(chipGroupCategory, categories, menuItem.getCategory());
        });

        builder.setTitle("Редактировать блюдо")
                .setPositiveButton("Сохранить", null)
                .setNegativeButton("Отмена", null)
                .setNeutralButton("Удалить", (dialog, which) -> showDeleteMenuItemConfirmation(menuItem));

        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(dialogInterface -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String name = etName.getText().toString().trim();
                String priceStr = etPrice.getText().toString().trim();
                String description = etDescription.getText().toString().trim();
                boolean available = switchAvailable.isChecked();

                int selectedChipId = chipGroupCategory.getCheckedChipId();
                String category = null;
                if (selectedChipId != View.NO_ID) {
                    Chip selectedChip = dialogView.findViewById(selectedChipId);
                    category = selectedChip.getText().toString();
                }

                if (name.isEmpty()) {
                    etName.setError("Введите название блюда");
                    return;
                }

                if (category == null || category.isEmpty()) {
                    Toast.makeText(requireContext(), "Выберите категорию", Toast.LENGTH_SHORT).show();
                    return;
                }

                double price;
                try {
                    price = Double.parseDouble(priceStr.replace(",", "."));
                    if (price <= 0) {
                        etPrice.setError("Цена должна быть больше 0");
                        return;
                    }
                } catch (NumberFormatException e) {
                    etPrice.setError("Введите корректную цену");
                    return;
                }

                menuItem.setName(name);
                menuItem.setCategory(category);
                menuItem.setPrice(price);
                menuItem.setAvailable(available);
                menuItem.setDescription(description);

                adminViewModel.updateMenuItem(menuItem);
                dialog.dismiss();
            });
        });

        dialog.show();
    }

    private void setupCategoryChipsInDialog(ChipGroup chipGroup, List<String> categories, String selectedCategory) {
        chipGroup.removeAllViews();

        if (categories != null) {
            for (String category : categories) {
                if (category != null && !category.isEmpty() && !"Все".equals(category)) {
                    Chip chip = new Chip(requireContext());
                    chip.setText(category);
                    chip.setCheckable(true);

                    if (category.equals(selectedCategory)) {
                        chip.setChecked(true);
                    }

                    chipGroup.addView(chip);
                }
            }
        }
    }

    private void showDeleteMenuItemConfirmation(MenuItem menuItem) {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext());
        builder.setTitle("Удаление блюда")
                .setMessage("Вы уверены, что хотите удалить блюдо \"" + menuItem.getName() + "\"?")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    adminViewModel.deleteMenuItem(menuItem.getId());
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void showErrorDialog(String title, String message) {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext());
        builder.setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }
}