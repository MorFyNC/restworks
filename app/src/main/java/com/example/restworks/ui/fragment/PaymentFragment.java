package com.example.restworks.ui.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import com.example.restworks.R;
import com.example.restworks.data.entity.Order;
import com.example.restworks.data.entity.OrderItem;
import com.example.restworks.ui.viewmodel.OrderViewModel;
import com.example.restworks.ui.viewmodel.PaymentViewModel;
import com.example.restworks.ui.viewmodel.TableMapViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

public class PaymentFragment extends BaseFragment {

    private PaymentViewModel paymentViewModel;
    private OrderViewModel orderViewModel;

    private TextView tvOrderInfo;
    private TextView tvTotalAmount;
    private TextView tvFinalAmount;
    private TextInputEditText etDiscount;
    private RadioGroup rgPaymentMethod;
    private MaterialButton btnApplyDiscount;
    private MaterialButton btnPrintBill;
    private MaterialButton btnProcessPayment;

    private int currentOrderId = -1;
    private static final String TAG = "PaymentFragment";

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
        setupBackPressHandler();

        if (getArguments() != null) {
            currentOrderId = getArguments().getInt("orderId", -1);
            Log.d(TAG, "Получен orderId: " + currentOrderId);

            if (currentOrderId != -1) {
                // Загружаем заказ через OrderViewModel
                orderViewModel.loadOrderById(currentOrderId);
            } else {
                Toast.makeText(requireContext(), "Ошибка: не указан номер заказа", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void setupBackPressHandler() {
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(),
                new androidx.activity.OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        // Спрашиваем подтверждение перед выходом из оплаты
                        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                                .setTitle("Отмена оплаты")
                                .setMessage("Вы уверены, что хотите отменить оплату?")
                                .setPositiveButton("Да", (dialog, which) -> {
                                    navController.popBackStack();
                                })
                                .setNegativeButton("Нет", null)
                                .show();
                    }
                });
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
        paymentViewModel = new ViewModelProvider(requireActivity()).get(PaymentViewModel.class);
        orderViewModel = new ViewModelProvider(requireActivity()).get(OrderViewModel.class);

        // Наблюдаем за заказом из OrderViewModel
        orderViewModel.getCurrentOrderForPayment().observe(getViewLifecycleOwner(), order -> {
            if (order != null) {
                Log.d(TAG, "Получен заказ: #" + order.getId());
                Log.d(TAG, "Сумма заказа из Order: " + order.getTotalAmount());
                Log.d(TAG, "Клиент: " + order.getCustomerName());

                if (order.getItems() != null) {
                    Log.d(TAG, "Позиций в заказе: " + order.getItems().size());
                    for (OrderItem item : order.getItems()) {
                        Log.d(TAG, "  - " + item.getMenuItemName() +
                                " x" + item.getQuantity() +
                                " = " + item.getTotalPrice() + " руб.");
                    }
                }

                displayOrderInfo(order);
                paymentViewModel.setOrder(order);
            } else {
                Log.e(TAG, "Получен null order");
            }
        });

        // Наблюдаем за информацией о заказе из PaymentViewModel
        paymentViewModel.getOrderInfo().observe(getViewLifecycleOwner(), info -> {
            tvOrderInfo.setText(info);
        });

        paymentViewModel.getTotalAmount().observe(getViewLifecycleOwner(), amount -> {
            Log.d(TAG, "Получена сумма из PaymentViewModel: " + amount);
            tvTotalAmount.setText(String.format("%.2f руб.", amount));
        });

        paymentViewModel.getFinalAmount().observe(getViewLifecycleOwner(), amount -> {
            tvFinalAmount.setText(String.format("%.2f руб.", amount));
        });

        paymentViewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayOrderInfo(Order order) {
        String info = String.format(
                "Заказ #%d\nСтол №%d\nКлиент: %s\nОфициант: %s\nПозиций: %d",
                order.getId(),
                order.getTableNumber(),
                order.getCustomerName() != null ? order.getCustomerName() : "Не указан",
                order.getWaiterName(),
                order.getItems() != null ? order.getItems().size() : 0
        );

        tvOrderInfo.setText(info);
    }

    private void setupListeners() {
        btnApplyDiscount.setOnClickListener(v -> {
            String discountText = etDiscount.getText().toString();
            if (!discountText.isEmpty()) {
                try {
                    double discount = Double.parseDouble(discountText);
                    paymentViewModel.applyDiscount(discount);
                } catch (NumberFormatException e) {
                    Toast.makeText(requireContext(), "Введите корректное число", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnPrintBill.setOnClickListener(v -> {
            paymentViewModel.printBill(requireContext());
        });

        btnProcessPayment.setOnClickListener(v -> {
            int selectedId = rgPaymentMethod.getCheckedRadioButtonId();
            String paymentMethod = "cash";
            if (selectedId == R.id.rb_card) {
                paymentMethod = "card";
            }

            showPaymentConfirmationDialog(paymentMethod);
        });
    }

    private void showPaymentConfirmationDialog(String paymentMethod) {
        String methodText = paymentMethod.equals("cash") ? "наличными" : "картой";
        Double amount = paymentViewModel.getFinalAmount().getValue();

        if (amount == null) amount = 0.0;

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext());
        builder.setTitle("Подтверждение оплаты")
                .setMessage(String.format("Оплатить %.2f руб. %s?", amount, methodText))
                .setPositiveButton("Оплатить", (dialog, which) -> {
                    processPayment(paymentMethod);
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void processPayment(String paymentMethod) {
        btnProcessPayment.setEnabled(false);
        btnProcessPayment.setText("Обработка...");

        paymentViewModel.processPayment(paymentMethod, new PaymentViewModel.PaymentCallback() {
            @Override
            public void onSuccess() {
                // Получаем TableMapViewModel и освобождаем стол
                TableMapViewModel tableMapViewModel =
                        new ViewModelProvider(requireActivity()).get(TableMapViewModel.class);

                // Здесь нужно получить номер стола из заказа
                Order currentOrder = orderViewModel.getCurrentOrderForPayment().getValue();
                if (currentOrder != null) {
                    tableMapViewModel.updateTableStatus(currentOrder.getTableId(), "free");
                }

                Toast.makeText(requireContext(),
                        "Заказ #" + currentOrderId + " успешно оплачен", Toast.LENGTH_LONG).show();

                if (currentOrderId != -1) {
                    orderViewModel.closeOrder(currentOrderId, new OrderViewModel.OrderCallback() {
                        @Override
                        public void onSuccess(int orderId) {
                            Log.d("PaymentFragment", "Заказ #" + orderId + " закрыт");
                        }

                        @Override
                        public void onError(Exception e) {
                            Log.e("PaymentFragment", "Ошибка при закрытии заказа", e);
                        }
                    });
                }

                navController.popBackStack();
                btnProcessPayment.setOnClickListener(v -> {
                    int selectedId = rgPaymentMethod.getCheckedRadioButtonId();
                    String paymentMethod = "cash";
                    if (selectedId == R.id.rb_card) {
                        paymentMethod = "card";
                    }

                    paymentViewModel.processPayment(paymentMethod, new PaymentViewModel.PaymentCallback() {
                        @Override
                        public void onSuccess() {
                            showToast("Оплата успешно проведена");

                            // ВАЖНО: Очищаем текущий заказ в OrderViewModel
                            OrderViewModel orderViewModel = new ViewModelProvider(requireActivity()).get(OrderViewModel.class);
                            orderViewModel.clearCurrentOrder();

                            // Возвращаемся на карту столов и очищаем стек
                            navController.popBackStack(R.id.tableMapFragment, false);
                        }

                        @Override
                        public void onError(String error) {
                            showToast("Ошибка: " + error);
                        }
                    });
                });
            }



            @Override
            public void onError(String error) {
                btnProcessPayment.setEnabled(true);
                btnProcessPayment.setText("Провести оплату");
                Toast.makeText(requireContext(), "Ошибка оплаты: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }
}