package com.example.restworks.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.restworks.R;
import com.example.restworks.ui.adapter.TableAdapter;
import com.example.restworks.ui.viewmodel.TableMapViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class TableMapFragment extends BaseFragment {

    private TableMapViewModel viewModel;
    private RecyclerView recyclerView;
    private TableAdapter adapter;
    private FloatingActionButton fabRefresh;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_table_map, container, false);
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
        recyclerView = view.findViewById(R.id.recycler_tables);
        fabRefresh = view.findViewById(R.id.fab_refresh);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(TableMapViewModel.class);

        viewModel.getAllTables().observe(getViewLifecycleOwner(), tables -> {
            if (adapter != null) {
                adapter.submitList(tables);
            }
        });
    }

    private void setupRecyclerView() {
        adapter = new TableAdapter(table -> {
            // Обработка клика по столу
            Bundle bundle = new Bundle();
            bundle.putInt("tableId", table.getId());
            bundle.putInt("tableNumber", table.getNumber());
            navController.navigate(R.id.orderFragment, bundle);
        });

        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
        recyclerView.setAdapter(adapter);
    }

    private void setupListeners() {
        fabRefresh.setOnClickListener(v -> loadData());
    }

    private void loadData() {
        viewModel.refreshTables();
    }
}