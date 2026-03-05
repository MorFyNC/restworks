package com.example.restworks.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import com.example.restworks.R;
import com.example.restworks.ui.viewmodel.PaymentViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class PaymentFragment extends BaseFragment {

    private PaymentViewModel viewModel;
    private TextView tvOrderInfo;
    private TextView tvTotalAmount;
    private TextView tvFinalAmount;
    private TextInputEditText etDiscount;
    private RadioGroup rgPaymentMethod;
    private MaterialButton btnApplyDiscount;
    private MaterialButton btnPrintBill;
    private MaterialButton btnProcessPayment;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_payment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupViewModel();
        setupListeners();

        if (getArguments() != null) {
            int orderId = getArguments().getInt("orderId", -1);
            if (orderId != -1) {
                viewModel.loadOrderForPayment(orderId);
            }
        }
    }

    private void initViews(View view) {
        tvOrderInfo = view.findViewById(R.id.tv_order_info);
        tvTotalAmount = view.findViewById(R.id.tv_total_amount);
        tvFinalAmount = view.findViewById(R.id.tv_final_amount);
        etDiscount = view.findViewById(R.id.et_discount);
        rgPaymentMethod = view.findViewById(R.id.rg_payment_method);
        btnApplyDiscount = view.findViewById(R.id.btn_apply_discount);
        btnPrintBill = view.findViewById(R.id.btn_print_bill);
        btnProcessPayment = view.findViewById(R.id.btn_process_payment);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(PaymentViewModel.class);

        viewModel.getOrderInfo().observe(getViewLifecycleOwner(), info -> {
            tvOrderInfo.setText(info);
        });

        viewModel.getTotalAmount().observe(getViewLifecycleOwner(), amount -> {
            tvTotalAmount.setText(String.format("%.2f руб.", amount));
        });

        viewModel.getFinalAmount().observe(getViewLifecycleOwner(), amount -> {
            tvFinalAmount.setText(String.format("%.2f руб.", amount));
        });
    }

    private void setupListeners() {
        btnApplyDiscount.setOnClickListener(v -> {
            String discountText = etDiscount.getText().toString();
            if (!discountText.isEmpty()) {
                try {
                    double discount = Double.parseDouble(discountText);
                    viewModel.applyDiscount(discount);
                } catch (NumberFormatException e) {
                    showToast("Введите корректное число");
                }
            }
        });

        btnPrintBill.setOnClickListener(v -> {
            viewModel.printBill(getContext());
        });

        btnProcessPayment.setOnClickListener(v -> {
            int selectedId = rgPaymentMethod.getCheckedRadioButtonId();
            String paymentMethod = "cash";
            if (selectedId == R.id.rb_card) {
                paymentMethod = "card";
            }

            viewModel.processPayment(paymentMethod, new PaymentViewModel.PaymentCallback() {
                @Override
                public void onSuccess() {
                    showToast("Оплата успешно проведена");
                    navController.popBackStack(R.id.tableMapFragment, false);
                }

                @Override
                public void onError(String error) {
                    showToast("Ошибка: " + error);
                }
            });
        });
    }
}