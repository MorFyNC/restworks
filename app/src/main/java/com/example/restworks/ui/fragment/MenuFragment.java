package com.example.restworks.ui.fragment;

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
import com.example.restworks.data.entity.MenuItem;
import com.example.restworks.ui.adapter.MenuItemAdapter;
import com.example.restworks.ui.viewmodel.MenuViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import java.util.List;

public class MenuFragment extends BaseFragment {

    private MenuViewModel viewModel;
    private RecyclerView recyclerView;
    private MenuItemAdapter adapter;
    private ChipGroup chipGroupCategories;
    private ProgressBar progressBar;
    private TextView tvEmptyState;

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
        loadData();
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recycler_menu);
        chipGroupCategories = view.findViewById(R.id.chip_group_categories);
        progressBar = view.findViewById(R.id.progress_bar);
        tvEmptyState = view.findViewById(R.id.tv_empty_state);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(MenuViewModel.class);

        viewModel.getAllMenuItems().observe(getViewLifecycleOwner(), items -> {
            updateMenuItemsList(items);
        });

        viewModel.getAllCategories().observe(getViewLifecycleOwner(), categories -> {
            setupCategoryChips(categories);
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });

        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupCategoryChips(List<String> categories) {
        chipGroupCategories.removeAllViews();

        if (categories != null) {
            for (String category : categories) {
                Chip chip = new Chip(requireContext());
                chip.setText(category);
                chip.setCheckable(true);
                chip.setClickable(true);

                if (category.equals("Все")) {
                    chip.setChecked(true);
                }

                chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    if (isChecked) {
                        filterByCategory(category);
                    }
                });

                chipGroupCategories.addView(chip);
            }
        }
    }

    private void filterByCategory(String category) {
        if ("Все".equals(category)) {
            viewModel.loadMenuItems();
        } else {
            viewModel.filterByCategory(category);
        }
    }

    private void setupRecyclerView() {
        adapter = new MenuItemAdapter(new MenuItemAdapter.OnMenuItemClickListener() {
            @Override
            public void onMenuItemClick(MenuItem menuItem) {
                // Обработка клика по блюду
                Bundle bundle = new Bundle();
                bundle.putInt("menuItemId", menuItem.getId());  // Теперь getId() работает
                bundle.putString("menuItemName", menuItem.getName());
                bundle.putDouble("menuItemPrice", menuItem.getPrice());

                // Здесь можно открыть диалог добавления в заказ
                showAddToOrderDialog(menuItem);
            }

            @Override
            public void onAvailabilityToggle(MenuItem menuItem, boolean isAvailable) {
                // В обычном меню пользователь не может менять доступность
                // Этот метод можно оставить пустым или показать сообщение
                Toast.makeText(requireContext(),
                        "Изменить доступность можно в панели администратора",
                        Toast.LENGTH_SHORT).show();
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);
    }

    private void showAddToOrderDialog(MenuItem menuItem) {
        // Диалог для добавления блюда в заказ
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Добавить в заказ")
                .setMessage("Добавить \"" + menuItem.getName() + "\" в текущий заказ?")
                .setPositiveButton("Добавить", (dialog, which) -> {
                    // Здесь будет логика добавления в заказ
                    Toast.makeText(requireContext(),
                            "Блюдо добавлено в заказ", Toast.LENGTH_SHORT).show();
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
        viewModel.refreshMenu();
    }
}