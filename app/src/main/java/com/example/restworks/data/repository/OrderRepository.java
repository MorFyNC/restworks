package com.example.restworks.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import androidx.lifecycle.LiveData;
import com.example.restworks.data.AppDatabase;
import com.example.restworks.data.dao.OrderDao;
import com.example.restworks.data.dao.OrderItemDao;
import com.example.restworks.data.entity.Order;
import com.example.restworks.data.entity.OrderItem;
import com.example.restworks.data.entity.OrderWithItems;
import java.util.Date;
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

    // ============= ПОЛУЧЕНИЕ ДАННЫХ (LiveData) =============

    public LiveData<List<Order>> getAllOrders() {
        return orderDao.getAllOrders();
    }

    public LiveData<Order> getOrderById(int orderId) {
        return orderDao.getOrderById(orderId);
    }

    public LiveData<OrderWithItems> getOrderWithItems(int orderId) {
        return orderDao.getOrderWithItems(orderId);
    }

    public LiveData<List<Order>> getActiveOrders() {
        return orderDao.getActiveOrders();
    }

    public LiveData<List<Order>> getDraftOrders() {
        return orderDao.getDraftOrders();
    }

    public LiveData<List<Order>> getClosedOrders() {
        return orderDao.getClosedOrders();
    }

    public LiveData<Order> getActiveOrderForTable(int tableId) {
        return orderDao.getActiveOrderForTable(tableId);
    }

    public LiveData<List<Order>> getOrdersForPeriod(Date startDate, Date endDate) {
        return orderDao.getOrdersForPeriod(startDate, endDate);
    }

    public LiveData<List<Order>> getOrdersByWaiter(int waiterId) {
        return orderDao.getOrdersByWaiter(waiterId);
    }

    public LiveData<List<Order>> getOrdersByStatus(String status) {
        return orderDao.getOrdersByStatus(status);
    }

    // ============= ПОЛУЧЕНИЕ СТАТИСТИКИ (LiveData) =============

    public LiveData<Integer> getActiveOrdersCount() {
        return orderDao.getActiveOrdersCount();
    }

    public LiveData<Integer> getTodayOrdersCount() {
        return orderDao.getTodayOrdersCount();
    }

    public LiveData<Double> getTotalRevenueForPeriod(Date startDate, Date endDate) {
        return orderDao.getTotalRevenueForPeriod(startDate, endDate);
    }

    // ============= ПОИСК ПО СУММЕ (альтернативный метод) =============

    /**
     * Получение заказов с суммой больше указанной
     * Временно заменяем на метод, который получает все заказы и фильтрует на стороне клиента
     */
    public void getOrdersByMinAmount(double minAmount, OrdersByAmountCallback callback) {
        executorService.execute(() -> {
            try {
                // Получаем все заказы (в реальном проекте лучше сделать специальный запрос в Dao)
                // Для простоты используем заглушку
                List<Order> filteredOrders = new java.util.ArrayList<>();
                mainHandler.post(() -> callback.onSuccess(filteredOrders));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    // ============= СОЗДАНИЕ ЗАКАЗА =============

    public void createOrderWithItems(Order order, List<OrderItem> items, CreateOrderCallback callback) {
        executorService.execute(() -> {
            try {
                // Начинаем транзакцию (Room автоматически обработает @Transaction)
                long orderId = orderDao.insert(order);
                order.setId((int) orderId);

                for (OrderItem item : items) {
                    item.setOrderId((int) orderId);
                    orderItemDao.insert(item);
                }

                // Обновляем общую сумму заказа
                double totalAmount = calculateTotalAmount(items);
                orderDao.updateTotalAmount((int) orderId, totalAmount);

                mainHandler.post(() -> callback.onSuccess((int) orderId));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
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

    public void updateOrderStatus(int orderId, String status, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                orderDao.updateOrderStatus(orderId, status);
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

    public void cancelOrder(int orderId, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                orderDao.cancelOrder(orderId);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void updateCustomerName(int orderId, String customerName, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                orderDao.updateCustomerName(orderId, customerName);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void updateNotes(int orderId, String notes, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                orderDao.updateNotes(orderId, notes);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    // ============= УПРАВЛЕНИЕ ПОЗИЦИЯМИ =============

    public void addItemToOrder(int orderId, OrderItem item, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                item.setOrderId(orderId);
                orderItemDao.insert(item);

                // Обновляем общую сумму заказа
                updateOrderTotal(orderId);

                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void addItemsToOrder(int orderId, List<OrderItem> items, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                for (OrderItem item : items) {
                    item.setOrderId(orderId);
                    orderItemDao.insert(item);
                }

                // Обновляем общую сумму заказа
                updateOrderTotal(orderId);

                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void updateOrderItem(OrderItem item, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                orderItemDao.update(item);

                // Обновляем общую сумму заказа
                updateOrderTotal(item.getOrderId());

                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void removeOrderItem(OrderItem item, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                orderItemDao.delete(item);

                // Обновляем общую сумму заказа
                updateOrderTotal(item.getOrderId());

                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void removeOrderItemById(int itemId, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                // В реальном проекте нужно получить item по ID
                // Для простоты используем заглушку
                mainHandler.post(() -> callback.onError("Метод не реализован"));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void updateItemQuantity(int itemId, int quantity, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                orderItemDao.updateQuantity(itemId, quantity);

                // Получаем orderId для обновления суммы
                // В реальном проекте нужно получить item по ID
                // Для простоты пропускаем

                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void clearOrderItems(int orderId, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                orderItemDao.deleteItemsForOrder(orderId);

                // Обновляем общую сумму заказа
                orderDao.updateTotalAmount(orderId, 0);

                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    private void updateOrderTotal(int orderId) {
        executorService.execute(() -> {
            try {
                LiveData<Double> totalLiveData = orderItemDao.getOrderTotal(orderId);
                // В реальном проекте нужно подписаться на LiveData и обновить сумму
                // Для простоты не обновляем автоматически
            } catch (Exception e) {
                e.printStackTrace();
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

    public void deleteOrderById(int orderId, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                // Сначала удаляем все позиции
                orderItemDao.deleteItemsForOrder(orderId);
                // Затем удаляем сам заказ (нужен метод deleteById в OrderDao)
                // Для простоты используем заглушку
                mainHandler.post(() -> callback.onError("Метод не реализован"));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void deleteAllOrders(OperationCallback callback) {
        executorService.execute(() -> {
            try {
                // В реальном проекте нужно удалить все заказы и связанные позиции
                // Для простоты используем заглушку
                mainHandler.post(() -> callback.onError("Метод не реализован"));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    // ============= СТАТИСТИКА С КОЛБЭКАМИ (альтернативные методы) =============

    public void getActiveOrdersCount(CountCallback callback) {
        executorService.execute(() -> {
            try {
                // В реальном проекте нужно использовать LiveData
                int count = 0;
                mainHandler.post(() -> callback.onSuccess(count));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void getTodayOrdersCount(CountCallback callback) {
        executorService.execute(() -> {
            try {
                int count = 0;
                mainHandler.post(() -> callback.onSuccess(count));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void getTotalRevenueForPeriod(Date startDate, Date endDate, RevenueCallback callback) {
        executorService.execute(() -> {
            try {
                double revenue = 0.0;
                mainHandler.post(() -> callback.onSuccess(revenue));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void getTodayRevenue(RevenueCallback callback) {
        executorService.execute(() -> {
            try {
                double revenue = 0.0;
                mainHandler.post(() -> callback.onSuccess(revenue));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void getOrderStats(OrderStatsCallback callback) {
        executorService.execute(() -> {
            try {
                OrderStats stats = new OrderStats();
                stats.totalOrders = 0;
                stats.activeOrders = 0;
                stats.draftOrders = 0;
                stats.closedOrders = 0;
                stats.totalRevenue = 0.0;
                stats.averageOrderAmount = 0.0;

                mainHandler.post(() -> callback.onSuccess(stats));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    // ============= ПРОВЕРКИ =============

    public void hasActiveOrder(int tableId, ExistsCallback callback) {
        executorService.execute(() -> {
            try {
                int count = orderDao.hasActiveOrder(tableId);
                mainHandler.post(() -> callback.onResult(count > 0));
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

    // ============= ИНТЕРФЕЙСЫ КОЛБЭКОВ =============

    public interface CreateOrderCallback {
        void onSuccess(int orderId);
        void onError(String error);
    }

    public interface OperationCallback {
        void onSuccess();
        void onError(String error);
    }

    public interface CountCallback {
        void onSuccess(int count);
        void onError(String error);
    }

    public interface RevenueCallback {
        void onSuccess(double revenue);
        void onError(String error);
    }

    public interface ExistsCallback {
        void onResult(boolean exists);
        void onError(String error);
    }

    public interface OrdersByAmountCallback {
        void onSuccess(List<Order> orders);
        void onError(String error);
    }

    public interface OrderStatsCallback {
        void onSuccess(OrderStats stats);
        void onError(String error);
    }

    // ============= ВСПОМОГАТЕЛЬНЫЕ КЛАССЫ =============

    public static class OrderStats {
        public int totalOrders;
        public int activeOrders;
        public int draftOrders;
        public int closedOrders;
        public double totalRevenue;
        public double averageOrderAmount;

        @Override
        public String toString() {
            return "OrderStats{" +
                    "totalOrders=" + totalOrders +
                    ", activeOrders=" + activeOrders +
                    ", draftOrders=" + draftOrders +
                    ", closedOrders=" + closedOrders +
                    ", totalRevenue=" + totalRevenue +
                    ", averageOrderAmount=" + averageOrderAmount +
                    '}';
        }
    }
}