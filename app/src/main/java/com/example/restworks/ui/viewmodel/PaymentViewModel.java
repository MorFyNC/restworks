package com.example.restworks.ui.viewmodel;

import android.app.Application;
import android.content.Context;
import android.content.DialogInterface;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.restworks.data.entity.Bill;
import com.example.restworks.data.entity.Order;
import com.example.restworks.data.entity.OrderItem;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PaymentViewModel extends AndroidViewModel {

    private MutableLiveData<String> orderInfo = new MutableLiveData<>("");
    private MutableLiveData<Double> totalAmount = new MutableLiveData<>(0.0);
    private MutableLiveData<Double> finalAmount = new MutableLiveData<>(0.0);

    private Order currentOrder;
    private Bill currentBill;
    private double discount = 0.0;

    public PaymentViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<String> getOrderInfo() {
        return orderInfo;
    }

    public LiveData<Double> getTotalAmount() {
        return totalAmount;
    }

    public LiveData<Double> getFinalAmount() {
        return finalAmount;
    }

    public void loadOrderForPayment(int orderId) {
        // Здесь будет загрузка из БД
        // Пока создаем тестовые данные
        currentOrder = new Order(1, 5, 101, "Иван Петров");
        currentOrder.setId(orderId);
        currentOrder.setCustomerName("Алексей");
        currentOrder.setStatus("active");
        currentOrder.setCreatedAt(new Date());

        // Добавляем тестовые позиции
        OrderItem item1 = new OrderItem(1, "Цезарь с курицей", 450.0);
        item1.setQuantity(2);
        currentOrder.addItem(item1);

        OrderItem item2 = new OrderItem(2, "Сок апельсиновый", 180.0);
        item2.setQuantity(3);
        currentOrder.addItem(item2);

        OrderItem item3 = new OrderItem(3, "Тирамису", 320.0);
        item3.setQuantity(1);
        currentOrder.addItem(item3);

        // Создаем счет
        currentBill = new Bill(orderId, currentOrder.getTotalAmount(), 101);

        // Обновляем UI
        updateUI();
    }

    private void updateUI() {
        if (currentOrder == null || currentBill == null) return;

        String orderIdShort = String.valueOf(currentOrder.getId()).length() > 8 ?
                String.valueOf(currentOrder.getId()).substring(0, 8) :
                String.valueOf(currentOrder.getId());

        String info = String.format("Заказ #%s\nСтол %d\nКлиент: %s\nОфициант: %s",
                orderIdShort,
                currentOrder.getTableNumber(),
                currentOrder.getCustomerName() != null ? currentOrder.getCustomerName() : "Не указан",
                currentOrder.getWaiterName()
        );

        orderInfo.setValue(info);
        totalAmount.setValue(currentBill.getTotalAmount());

        // Пересчитываем итоговую сумму с учетом скидки
        double finalAmount = currentBill.getTotalAmount() - discount;
        if (finalAmount < 0) finalAmount = 0;
        this.finalAmount.setValue(finalAmount);
    }

    public void applyDiscount(double discount) {
        if (currentBill == null) return;

        if (discount < 0) {
            return;
        }

        if (discount > currentBill.getTotalAmount()) {
            discount = currentBill.getTotalAmount();
        }

        this.discount = discount;
        currentBill.setDiscount(discount);

        double finalAmount = currentBill.getTotalAmount() - discount;
        if (finalAmount < 0) finalAmount = 0;
        currentBill.setFinalAmount(finalAmount);

        this.finalAmount.setValue(finalAmount);
    }

    public void printBill(Context context) {
        if (currentOrder == null || currentBill == null) return;

        // Формируем текст чека
        StringBuilder billText = new StringBuilder();
        billText.append("=================================\n");
        billText.append("           RestoWorks\n");
        billText.append("        Кафе-ресторан\n");
        billText.append("=================================\n\n");

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
        DecimalFormat df = new DecimalFormat("#,##0.00");

        billText.append("Чек #").append(currentOrder.getId()).append("\n");
        billText.append("Стол: ").append(currentOrder.getTableNumber()).append("\n");
        billText.append("Официант: ").append(currentOrder.getWaiterName()).append("\n");
        billText.append("Дата: ").append(dateFormat.format(new Date())).append("\n\n");

        billText.append("=================================\n");
        billText.append(String.format("%-20s %3s %8s %8s\n", "Наименование", "Кол", "Цена", "Сумма"));
        billText.append("---------------------------------\n");

        if (currentOrder.getItems() != null) {
            for (OrderItem item : currentOrder.getItems()) {
                billText.append(String.format("%-20s %3d %8s %8s\n",
                        truncate(item.getMenuItemName(), 20),
                        item.getQuantity(),
                        df.format(item.getPrice()),
                        df.format(item.getTotalPrice())));
            }
        }

        billText.append("=================================\n");
        billText.append(String.format("%-31s %8s\n", "Итого:", df.format(currentBill.getTotalAmount())));
        billText.append(String.format("%-31s %8s\n", "Скидка:", df.format(currentBill.getDiscount())));
        billText.append(String.format("%-31s %8s\n", "К оплате:", df.format(currentBill.getFinalAmount())));
        billText.append("=================================\n");
        billText.append("Спасибо за посещение!\n");
        billText.append("Ждем Вас снова!\n");

        // Показываем диалог с чеком
        new AlertDialog.Builder(context)
                .setTitle("Предварительный чек")
                .setMessage(billText.toString())
                .setPositiveButton("OK", null)
                .setNeutralButton("Печать", (dialog, which) -> {
                    // Здесь будет вызов принтера
                })
                .show();
    }

    private String truncate(String text, int length) {
        if (text == null) return "";
        if (text.length() <= length) return text;
        return text.substring(0, length - 3) + "...";
    }

    public void processPayment(String paymentMethod, PaymentCallback callback) {
        if (currentOrder == null || currentBill == null) {
            if (callback != null) {
                callback.onError("Заказ не найден");
            }
            return;
        }

        // Здесь будет сохранение в БД
        try {
            // Симуляция обработки платежа
            Thread.sleep(500);

            currentBill.setPaymentMethod(paymentMethod);
            currentBill.setPaymentStatus("paid");
            currentBill.setPaidAt(new Date());

            if (callback != null) {
                callback.onSuccess();
            }
        } catch (Exception e) {
            if (callback != null) {
                callback.onError("Ошибка обработки платежа: " + e.getMessage());
            }
        }
    }

    public interface PaymentCallback {
        void onSuccess();
        void onError(String error);
    }
}