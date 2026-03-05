package com.example.restworks.ui.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.restworks.data.entity.Order;
import com.example.restworks.data.entity.OrderItem;
import java.util.ArrayList;
import java.util.List;

public class OrderViewModel extends AndroidViewModel {

    private MutableLiveData<List<OrderItem>> currentOrderItems = new MutableLiveData<>(new ArrayList<>());
    private MutableLiveData<Double> totalAmount = new MutableLiveData<>(0.0);

    private int currentTableId;
    private int currentTableNumber;
    private int currentWaiterId = 1; // Временное значение, потом будет браться из SharedPrefs
    private String currentWaiterName = "Иван Петров"; // Временное значение

    public OrderViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<List<OrderItem>> getCurrentOrderItems() {
        return currentOrderItems;
    }

    public LiveData<Double> getTotalAmount() {
        return totalAmount;
    }

    public void startNewOrder(int tableId, int tableNumber) {
        this.currentTableId = tableId;
        this.currentTableNumber = tableNumber;
        currentOrderItems.setValue(new ArrayList<>());
        updateTotal();
    }

    public void addItem(OrderItem item) {
        List<OrderItem> items = new ArrayList<>(currentOrderItems.getValue());

        // Проверяем, есть ли уже такое блюдо
        for (OrderItem existing : items) {
            if (existing.getMenuItemId() == item.getMenuItemId()) {
                existing.setQuantity(existing.getQuantity() + 1);
                currentOrderItems.setValue(items);
                updateTotal();
                return;
            }
        }

        // Если нет - добавляем новое
        items.add(item);
        currentOrderItems.setValue(items);
        updateTotal();
    }

    public void removeItem(OrderItem item) {
        List<OrderItem> items = new ArrayList<>(currentOrderItems.getValue());
        items.remove(item);
        currentOrderItems.setValue(items);
        updateTotal();
    }

    public void updateItemQuantity(OrderItem item, int quantity) {
        if (quantity <= 0) {
            removeItem(item);
            return;
        }

        List<OrderItem> items = new ArrayList<>(currentOrderItems.getValue());
        for (OrderItem existing : items) {
            if (existing.getMenuItemId() == item.getMenuItemId()) {
                existing.setQuantity(quantity);
                break;
            }
        }
        currentOrderItems.setValue(items);
        updateTotal();
    }

    private void updateTotal() {
        double total = 0.0;
        for (OrderItem item : currentOrderItems.getValue()) {
            total += item.getTotalPrice();
        }
        totalAmount.setValue(total);
    }

    public void saveOrder(boolean sendToKitchen, String customerName, String notes, OrderCallback callback) {
        // Создаем заказ
        Order order = new Order(currentTableId, currentTableNumber, currentWaiterId, currentWaiterName);
        order.setCustomerName(customerName);
        order.setNotes(notes);
        order.setStatus(sendToKitchen ? "active" : "draft");
        order.setItems(new ArrayList<>(currentOrderItems.getValue()));

        // Здесь будет сохранение в БД
        // Пока имитируем успешное сохранение
        try {
            // Симуляция задержки
            Thread.sleep(500);

            // Генерируем ID заказа
            int orderId = (int)(System.currentTimeMillis() % 10000);

            if (callback != null) {
                callback.onSuccess(orderId);
            }
        } catch (Exception e) {
            if (callback != null) {
                callback.onError(e);
            }
        }
    }

    public interface OrderCallback {
        void onSuccess(int orderId);
        void onError(Exception e);
    }
}