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
import com.example.restworks.ui.adapter.PopularItemAdapter;
import com.example.restworks.ui.viewmodel.StatisticsViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class StatisticsFragment extends BaseFragment {

    private StatisticsViewModel viewModel;

    // UI Components
    private TextView tvDateRange;
    private TextView tvRevenue;
    private TextView tvOrdersCount;
    private TextView tvPaidOrdersCount;
    private TextView tvAverageCheck;
    private TextView tvActiveOrders;
    private TextView tvDraftOrders;
    private TextView tvTotalOrders;
    private RecyclerView recyclerPopularItems;
    private PopularItemAdapter popularItemAdapter;
    private ProgressBar progressBar;
    private TextView tvEmptyPopular;

    private MaterialButton btnToday;
    private MaterialButton btnWeek;
    private MaterialButton btnMonth;
    private MaterialButton btnCustom;
    private MaterialButton btnRefresh;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_statistics, container, false);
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
        tvDateRange = view.findViewById(R.id.tv_date_range);
        tvRevenue = view.findViewById(R.id.tv_revenue);
        tvOrdersCount = view.findViewById(R.id.tv_orders_count);
        tvPaidOrdersCount = view.findViewById(R.id.tv_paid_orders_count);
        tvAverageCheck = view.findViewById(R.id.tv_average_check);
        tvActiveOrders = view.findViewById(R.id.tv_active_orders);
        tvDraftOrders = view.findViewById(R.id.tv_draft_orders);
        tvTotalOrders = view.findViewById(R.id.tv_total_orders);
        recyclerPopularItems = view.findViewById(R.id.recycler_popular_items);
        progressBar = view.findViewById(R.id.progress_bar);
        tvEmptyPopular = view.findViewById(R.id.tv_empty_popular);

        btnToday = view.findViewById(R.id.btn_today);
        btnWeek = view.findViewById(R.id.btn_week);
        btnMonth = view.findViewById(R.id.btn_month);
        btnCustom = view.findViewById(R.id.btn_custom);
        btnRefresh = view.findViewById(R.id.btn_refresh);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(requireActivity()).get(StatisticsViewModel.class);

        viewModel.getStatisticsData().observe(getViewLifecycleOwner(), data -> {
            if (data != null) {
                updateStatistics(data);
            }
        });

        viewModel.getPopularItems().observe(getViewLifecycleOwner(), items -> {
            if (items != null && !items.isEmpty()) {
                recyclerPopularItems.setVisibility(View.VISIBLE);
                tvEmptyPopular.setVisibility(View.GONE);
                popularItemAdapter.submitList(items);
            } else {
                recyclerPopularItems.setVisibility(View.GONE);
                tvEmptyPopular.setVisibility(View.VISIBLE);
            }
        });

        viewModel.getSelectedDateRange().observe(getViewLifecycleOwner(), range -> {
            if (range != null) {
                tvDateRange.setText(range.getTitle() + " (" + range.getFormattedRange() + ")");
            }
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            if (isLoading) {
                btnRefresh.setEnabled(false);
            } else {
                btnRefresh.setEnabled(true);
            }
        });

        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupRecyclerView() {
        popularItemAdapter = new PopularItemAdapter();
        recyclerPopularItems.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerPopularItems.setAdapter(popularItemAdapter);
    }

    private void setupListeners() {
        btnToday.setOnClickListener(v -> {
            updateFilterButtons(btnToday);
            viewModel.setTodayRange();
        });

        btnWeek.setOnClickListener(v -> {
            updateFilterButtons(btnWeek);
            viewModel.setWeekRange();
        });

        btnMonth.setOnClickListener(v -> {
            updateFilterButtons(btnMonth);
            viewModel.setMonthRange();
        });

        btnCustom.setOnClickListener(v -> {
            updateFilterButtons(btnCustom);
            showDateRangePicker();
        });

        btnRefresh.setOnClickListener(v -> {
            viewModel.refreshStatistics();
        });
    }

    private void updateFilterButtons(MaterialButton activeButton) {
        btnToday.setChecked(false);
        btnWeek.setChecked(false);
        btnMonth.setChecked(false);
        btnCustom.setChecked(false);

        activeButton.setChecked(true);
    }

    private void showDateRangePicker() {
        MaterialDatePicker<Long> startPicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Выберите начальную дату")
                .build();

        startPicker.addOnPositiveButtonClickListener(selection -> {
            Date startDate = new Date(selection);

            MaterialDatePicker<Long> endPicker = MaterialDatePicker.Builder.datePicker()
                    .setTitleText("Выберите конечную дату")
                    .build();

            endPicker.addOnPositiveButtonClickListener(endSelection -> {
                Date endDate = new Date(endSelection);
                if (endDate.before(startDate)) {
                    Toast.makeText(requireContext(),
                            "Конечная дата не может быть раньше начальной",
                            Toast.LENGTH_SHORT).show();
                } else {
                    viewModel.setCustomRange(startDate, endDate);
                }
            });

            endPicker.show(getParentFragmentManager(), "END_DATE_PICKER");
        });

        startPicker.show(getParentFragmentManager(), "START_DATE_PICKER");
    }

    private void updateStatistics(StatisticsViewModel.StatisticsData data) {
        // Основные показатели
        tvRevenue.setText(String.format("%.2f ₽", data.getRevenue()));
        tvOrdersCount.setText(String.valueOf(data.getOrdersCount()));
        tvPaidOrdersCount.setText(String.valueOf(data.getPaidOrdersCount()));
        tvAverageCheck.setText(String.format("%.2f ₽", data.getAverageCheck()));

        // Дополнительная статистика
        tvActiveOrders.setText(String.valueOf(data.getActiveOrders()));
        tvDraftOrders.setText(String.valueOf(data.getDraftOrders()));
        tvTotalOrders.setText(String.valueOf(data.getTotalOrders()));
    }

    private void loadData() {
        viewModel.loadStatistics();
    }
}