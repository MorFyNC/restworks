package com.example.restworks.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import com.example.restworks.R;
import com.example.restworks.ui.viewmodel.StatisticsViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.datepicker.MaterialDatePicker;

public class StatisticsFragment extends BaseFragment {

    private StatisticsViewModel viewModel;
    private TextView tvRevenue;
    private TextView tvOrdersCount;
    private TextView tvAvgOrder;
    private MaterialButton btnDateRange;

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
        setupListeners();
        loadData();
    }

    private void initViews(View view) {
        tvRevenue = view.findViewById(R.id.tv_revenue);
        tvOrdersCount = view.findViewById(R.id.tv_orders_count);
        tvAvgOrder = view.findViewById(R.id.tv_avg_order);
        btnDateRange = view.findViewById(R.id.btn_date_range);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(StatisticsViewModel.class);

        viewModel.getStatistics().observe(getViewLifecycleOwner(), stats -> {
            if (stats != null) {
                tvRevenue.setText(String.format("%.2f руб.", stats.getRevenue()));
                tvOrdersCount.setText(String.valueOf(stats.getOrdersCount()));
                tvAvgOrder.setText(String.format("%.2f руб.", stats.getAverageOrder()));
            }
        });
    }

    private void setupListeners() {
        btnDateRange.setOnClickListener(v -> {
            MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                    .setTitleText("Выберите дату")
                    .build();

            datePicker.addOnPositiveButtonClickListener(selection -> {
                viewModel.loadStatisticsForDate(selection);
            });

            datePicker.show(getParentFragmentManager(), "DATE_PICKER");
        });
    }

    private void loadData() {
        viewModel.loadStatistics();
    }
}