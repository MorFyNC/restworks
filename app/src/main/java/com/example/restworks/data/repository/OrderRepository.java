package com.example.restworks.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.lifecycle.LiveData;
import com.example.restworks.data.AppDatabase;
import com.example.restworks.data.dao.OrderDao;
import com.example.restworks.data.dao.OrderItemDao;
import com.example.restworks.data.entity.Order;
import com.example.restworks.data.entity.OrderItem;
import com.example.restworks.data.entity.OrderWithItems;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class OrderRepository {

    private OrderDao orderDao;
    private OrderItemDao orderItemDao;
    private ExecutorService executorService;
    private Handler mainHandler;

    public OrderRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.orderDao = db.orderDao();
        this.orderItemDao = db.orderItemDao();
        this.executorService = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    // ============= ПОЛУЧЕНИЕ ДАННЫХ =============

    public LiveData<List<Order>> getAllOrders() {
        return orderDao.getAllOrders();
    }

    public LiveData<Order> getOrderById(int orderId) {
        return orderDao.getOrderById(orderId);
    }

    public LiveData<OrderWithItems> getOrderWithItems(int orderId) {
        return orderDao.getOrderWithItems(orderId);
    }

    // ============= СОЗДАНИЕ ЗАКАЗА =============

    public void createOrderWithItems(Order order, List<OrderItem> items, CreateOrderCallback callback) {
        executorService.execute(() -> {
            try {
                Log.d("OrderRepository", "Создание заказа для стола " + order.getTableNumber());
                Log.d("OrderRepository", "Количество позиций: " + items.size());

                // Вставляем заказ
                long orderId = orderDao.insert(order);
                Log.d("OrderRepository", "Заказ сохранен с ID: " + orderId);

                // Вставляем позиции
                for (OrderItem item : items) {
                    item.setOrderId((int) orderId);
                    long itemId = orderItemDao.insert(item);
                    Log.d("OrderRepository", "Сохранена позиция: " + item.getMenuItemName() +
                            " (ID: " + itemId + "), количество: " + item.getQuantity() +
                            ", цена: " + item.getPrice());
                }

                // Обновляем общую сумму
                double totalAmount = calculateTotalAmount(items);
                orderDao.updateTotalAmount((int) orderId, totalAmount);
                Log.d("OrderRepository", "Общая сумма заказа: " + totalAmount);

                mainHandler.post(() -> callback.onSuccess((int) orderId));
            } catch (Exception e) {
                Log.e("OrderRepository", "Ошибка сохранения заказа", e);
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public LiveData<Order> getActiveOrderByTableNumber(int tableNumber) {
        return orderDao.getActiveOrderByTableNumber(tableNumber);
    }

    private double calculateTotalAmount(List<OrderItem> items) {
        double total = 0;
        for (OrderItem item : items) {
            total += item.getTotalPrice();
        }
        return total;
    }

    // ============= ОБНОВЛЕНИЕ ЗАКАЗА =============

    public void updateOrder(Order order, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                orderDao.update(order);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void closeOrder(int orderId, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                orderDao.closeOrder(orderId);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    // ============= УДАЛЕНИЕ =============

    public void deleteOrder(Order order, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                // Сначала удаляем все позиции
                orderItemDao.deleteItemsForOrder(order.getId());
                // Затем удаляем сам заказ
                orderDao.delete(order);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    // ============= ОЧИСТКА =============

    public void shutdown() {
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }

    // ============= ИНТЕРФЕЙСЫ =============

    public interface CreateOrderCallback {
        void onSuccess(int orderId);
        void onError(String error);
    }

    public interface OperationCallback {
        void onSuccess();
        void onError(String error);
    }
}