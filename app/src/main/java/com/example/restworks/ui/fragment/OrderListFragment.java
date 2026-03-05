package com.example.restworks.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.restworks.R;
import com.example.restworks.ui.adapter.OrderAdapter;
import com.example.restworks.ui.viewmodel.OrderListViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class OrderListFragment extends BaseFragment {

    private OrderListViewModel viewModel;
    private RecyclerView recyclerView;
    private OrderAdapter adapter;
    private FloatingActionButton fabAdd;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_order_list, container, false);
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
        recyclerView = view.findViewById(R.id.recycler_orders);
        fabAdd = view.findViewById(R.id.fab_add_order);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(OrderListViewModel.class);

        viewModel.getAllOrders().observe(getViewLifecycleOwner(), orders -> {
            if (adapter != null) {
                adapter.submitList(orders);
            }
        });
    }

    private void setupRecyclerView() {
        adapter = new OrderAdapter(order -> {
            Bundle bundle = new Bundle();
            bundle.putInt("orderId", order.getId());
            navController.navigate(R.id.paymentFragment, bundle);
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);
    }

    private void setupListeners() {
        fabAdd.setOnClickListener(v -> {
            navController.navigate(R.id.orderFragment);
        });
    }

    private void loadData() {
        viewModel.refreshOrders();
    }
}