package com.example.restworks.ui.viewmodel;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;

import com.example.restworks.data.entity.Order;
import com.example.restworks.data.entity.OrderItem;
import com.example.restworks.data.entity.MenuItem;
import com.example.restworks.data.entity.OrderWithItems;
import com.example.restworks.data.repository.OrderRepository;
import java.util.ArrayList;
import java.util.List;

public class OrderViewModel extends AndroidViewModel {

    private OrderRepository orderRepository;

    // Текущий заказ
    private MutableLiveData<List<OrderItem>> currentOrderItems = new MutableLiveData<>(new ArrayList<>());
    private MutableLiveData<Double> totalAmount = new MutableLiveData<>(0.0);
    private MutableLiveData<String> currentCustomerName = new MutableLiveData<>("");
    private MutableLiveData<String> currentNotes = new MutableLiveData<>("");

    // Список всех заказов
    private MutableLiveData<List<Order>> allOrders = new MutableLiveData<>(new ArrayList<>());

    // Состояние загрузки
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private MutableLiveData<String> errorMessage = new MutableLiveData<>(null);

    private int currentTableId;
    private int currentTableNumber;
    private int currentWaiterId;
    private String currentWaiterName;
    private int currentOrderId = -1;

    public OrderViewModel(@NonNull Application application) {
        super(application);
        orderRepository = new OrderRepository(application);
        loadAllOrders();
    }

    // ============= ГЕТТЕРЫ =============

    public LiveData<List<OrderItem>> getCurrentOrderItems() {
        return currentOrderItems;
    }

    public LiveData<Double> getTotalAmount() {
        return totalAmount;
    }

    public LiveData<String> getCurrentCustomerName() {
        return currentCustomerName;
    }

    public LiveData<String> getCurrentNotes() {
        return currentNotes;
    }

    public LiveData<List<Order>> getAllOrders() {
        return allOrders;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public int getCurrentTableId() {
        return currentTableId;
    }

    public int getCurrentTableNumber() {
        return currentTableNumber;
    }

    public int getCurrentOrderId() {
        return currentOrderId;
    }

    // ============= ЗАГРУЗКА ДАННЫХ ИЗ БД =============

    /**
     * Загрузка всех заказов из БД
     */
    public void loadAllOrders() {
        isLoading.setValue(true);

        orderRepository.getAllOrders().observeForever(orders -> {
            if (orders != null) {
                allOrders.setValue(orders);
            }
            isLoading.setValue(false);
        });
    }

    // ============= РАБОТА С ТЕКУЩИМ ЗАКАЗОМ =============

    /**
     * Начало нового заказа
     */
    public void startNewOrder(int tableId, int tableNumber, int waiterId, String waiterName) {
        this.currentTableId = tableId;
        this.currentTableNumber = tableNumber;
        this.currentWaiterId = waiterId;
        this.currentWaiterName = waiterName;
        this.currentOrderId = -1;
        this.currentCustomerName.setValue("");
        this.currentNotes.setValue("");
        currentOrderItems.setValue(new ArrayList<>());
        updateTotal();
    }

    /**
     * Добавление блюда в заказ
     */
    public void addItem(MenuItem menuItem) {
        List<OrderItem> items = new ArrayList<>(currentOrderItems.getValue());

        for (OrderItem existing : items) {
            if (existing.getMenuItemId() == menuItem.getId()) {
                existing.setQuantity(existing.getQuantity() + 1);
                currentOrderItems.setValue(items);
                updateTotal();
                return;
            }
        }

        OrderItem newItem = new OrderItem(menuItem.getId(), menuItem.getName(), menuItem.getPrice());
        newItem.setQuantity(1);
        items.add(newItem);

        currentOrderItems.setValue(items);
        updateTotal();
    }

    /**
     * Добавление блюда с указанным количеством
     */
    public void addItemWithQuantity(MenuItem menuItem, int quantity) {
        if (quantity <= 0) return;

        List<OrderItem> items = new ArrayList<>(currentOrderItems.getValue());

        for (OrderItem existing : items) {
            if (existing.getMenuItemId() == menuItem.getId()) {
                existing.setQuantity(existing.getQuantity() + quantity);
                currentOrderItems.setValue(items);
                updateTotal();
                return;
            }
        }

        OrderItem newItem = new OrderItem(menuItem.getId(), menuItem.getName(), menuItem.getPrice());
        newItem.setQuantity(quantity);
        items.add(newItem);

        currentOrderItems.setValue(items);
        updateTotal();
    }

    /**
     * Удаление позиции из заказа
     */
    public void removeItem(OrderItem item) {
        List<OrderItem> items = new ArrayList<>(currentOrderItems.getValue());
        items.remove(item);
        currentOrderItems.setValue(items);
        updateTotal();
    }

    /**
     * Обновление количества позиции
     */
    public void updateItemQuantity(OrderItem item, int newQuantity) {
        if (newQuantity <= 0) {
            removeItem(item);
            return;
        }

        List<OrderItem> items = new ArrayList<>(currentOrderItems.getValue());
        for (OrderItem existing : items) {
            if (existing.getMenuItemId() == item.getMenuItemId()) {
                existing.setQuantity(newQuantity);
                break;
            }
        }
        currentOrderItems.setValue(items);
        updateTotal();
    }

    /**
     * Очистка текущего заказа
     */
    public void clearOrder() {
        currentOrderItems.setValue(new ArrayList<>());
        currentCustomerName.setValue("");
        currentNotes.setValue("");
        updateTotal();
    }

    /**
     * Установка имени клиента
     */
    public void setCustomerName(String name) {
        currentCustomerName.setValue(name);
    }

    /**
     * Установка примечаний
     */
    public void setNotes(String notes) {
        currentNotes.setValue(notes);
    }

    /**
     * Обновление общей суммы
     */
    private void updateTotal() {
        double total = 0.0;
        for (OrderItem item : currentOrderItems.getValue()) {
            total += item.getTotalPrice();
        }
        totalAmount.setValue(total);
    }

    // ============= СОХРАНЕНИЕ И ОБНОВЛЕНИЕ ЗАКАЗОВ =============

    /**
     * Сохранение нового заказа
     */
    public void saveOrder(boolean sendToKitchen, OrderCallback callback) {
        if (currentOrderItems.getValue().isEmpty()) {
            callback.onError(new Exception("Заказ пуст"));
            return;
        }

        String customerName = currentCustomerName.getValue();
        if (customerName == null || customerName.trim().isEmpty()) {
            callback.onError(new Exception("Введите имя клиента"));
            return;
        }

        // Создаем заказ
        Order order = new Order(currentTableId, currentTableNumber, currentWaiterId, currentWaiterName);
        order.setCustomerName(customerName);
        order.setNotes(currentNotes.getValue());
        order.setStatus(sendToKitchen ? "active" : "draft");
        order.setItems(new ArrayList<>(currentOrderItems.getValue()));

        isLoading.setValue(true);

        // Сохраняем через репозиторий
        orderRepository.createOrderWithItems(order, new ArrayList<>(currentOrderItems.getValue()),
                new OrderRepository.CreateOrderCallback() {
                    @Override
                    public void onSuccess(int orderId) {
                        currentOrderId = orderId;
                        loadAllOrders(); // Перезагружаем список заказов
                        isLoading.setValue(false);

                        if (callback != null) {
                            callback.onSuccess(orderId);
                        }
                    }

                    @Override
                    public void onError(String error) {
                        isLoading.setValue(false);
                        errorMessage.setValue(error);

                        if (callback != null) {
                            callback.onError(new Exception(error));
                        }
                    }
                });
    }

    /**
     * Обновление существующего заказа
     */
    public void updateOrder(Order updatedOrder, OrderCallback callback) {
        isLoading.setValue(true);

        orderRepository.updateOrder(updatedOrder, new OrderRepository.OperationCallback() {
            @Override
            public void onSuccess() {
                loadAllOrders(); // Перезагружаем список
                isLoading.setValue(false);

                if (callback != null) {
                    callback.onSuccess(updatedOrder.getId());
                }
            }

            @Override
            public void onError(String error) {
                isLoading.setValue(false);
                errorMessage.setValue(error);

                if (callback != null) {
                    callback.onError(new Exception(error));
                }
            }
        });
    }

    /**
     * Закрытие заказа (оплата)
     */
    public void closeOrder(int orderId, OrderCallback callback) {
        isLoading.setValue(true);

        orderRepository.closeOrder(orderId, new OrderRepository.OperationCallback() {
            @Override
            public void onSuccess() {
                loadAllOrders(); // Перезагружаем список
                isLoading.setValue(false);

                if (callback != null) {
                    callback.onSuccess(orderId);
                }
            }

            @Override
            public void onError(String error) {
                isLoading.setValue(false);
                errorMessage.setValue(error);

                if (callback != null) {
                    callback.onError(new Exception(error));
                }
            }
        });
    }

    /**
     * Удаление заказа
     */
    public void deleteOrder(Order order, OrderCallback callback) {
        isLoading.setValue(true);

        orderRepository.deleteOrder(order, new OrderRepository.OperationCallback() {
            @Override
            public void onSuccess() {
                loadAllOrders(); // Перезагружаем список
                isLoading.setValue(false);

                if (callback != null) {
                    callback.onSuccess(order.getId());
                }
            }

            @Override
            public void onError(String error) {
                isLoading.setValue(false);
                errorMessage.setValue(error);

                if (callback != null) {
                    callback.onError(new Exception(error));
                }
            }
        });
    }

    // ============= РЕДАКТИРОВАНИЕ И ПОВТОРЕНИЕ =============

    /**
     * Загрузка заказа для редактирования
     */
    /**
     * Загрузка заказа для редактирования (используется из списка)
     */
    public void loadOrderForEditing(Order order) {
        this.currentTableId = order.getTableId();
        this.currentTableNumber = order.getTableNumber();
        this.currentWaiterId = order.getWaiterId();
        this.currentWaiterName = order.getWaiterName();
        this.currentOrderId = order.getId();
        this.currentCustomerName.setValue(order.getCustomerName());
        this.currentNotes.setValue(order.getNotes());

        // Копируем позиции
        if (order.getItems() != null && !order.getItems().isEmpty()) {
            List<OrderItem> itemsCopy = new ArrayList<>();
            for (OrderItem item : order.getItems()) {
                OrderItem itemCopy = new OrderItem(
                        item.getMenuItemId(),
                        item.getMenuItemName(),
                        item.getPrice()
                );
                itemCopy.setId(item.getId());
                itemCopy.setQuantity(item.getQuantity());
                itemCopy.setNotes(item.getNotes());
                itemsCopy.add(itemCopy);
            }
            currentOrderItems.setValue(itemsCopy);
        } else {
            currentOrderItems.setValue(new ArrayList<>());
        }
        updateTotal();
    }

    private MutableLiveData<Order> currentOrderForPayment = new MutableLiveData<>();

    public LiveData<Order> getCurrentOrderForPayment() {
        return currentOrderForPayment;
    }

    private MutableLiveData<Order> activeOrderForTable = new MutableLiveData<>();

    /**
     * Получение активного заказа для стола
     */
    /**
     * Упрощенный метод получения активного заказа для стола
     */
    public LiveData<Order> getActiveOrderForTable(int tableNumber) {
        isLoading.setValue(true);
        Log.d("OrderViewModel", "Поиск активного заказа для стола " + tableNumber);

        MutableLiveData<Order> result = new MutableLiveData<>();

        orderRepository.getActiveOrderByTableNumber(tableNumber).observeForever(new androidx.lifecycle.Observer<Order>() {
            @Override
            public void onChanged(Order order) {
                if (order != null) {
                    Log.d("OrderViewModel", "Найден заказ #" + order.getId() + " для стола " + tableNumber);
                    result.setValue(order);
                } else {
                    Log.d("OrderViewModel", "Заказ для стола " + tableNumber + " не найден");
                    result.setValue(null);
                }
                isLoading.setValue(false);

                orderRepository.getActiveOrderByTableNumber(tableNumber).removeObserver(this);
            }
        });

        return result;
    }

    /**
     * Загрузка полных данных заказа для стола
     */
    private void loadFullOrderForTable(int orderId) {
        orderRepository.getOrderWithItems(orderId).observeForever(new androidx.lifecycle.Observer<OrderWithItems>() {
            @Override
            public void onChanged(OrderWithItems orderWithItems) {
                if (orderWithItems != null) {
                    Order order = orderWithItems.order;
                    order.setItems(orderWithItems.items);
                    order.recalculateTotal();

                    Log.d("OrderViewModel", "Загружен полный заказ #" + orderId +
                            " с " + (orderWithItems.items != null ? orderWithItems.items.size() : 0) + " позициями");

                    activeOrderForTable.setValue(order);
                } else {
                    activeOrderForTable.setValue(null);
                }
                isLoading.setValue(false);

                orderRepository.getOrderWithItems(orderId).removeObserver(this);
            }
        });
    }

    /**
     * Загрузка заказа по ID для оплаты
     */
    public void loadOrderById(int orderId) {
        isLoading.setValue(true);
        Log.d("OrderViewModel", "Загрузка заказа #" + orderId + " для оплаты");

        final LiveData<OrderWithItems> liveData = orderRepository.getOrderWithItems(orderId);
        liveData.observeForever(new androidx.lifecycle.Observer<OrderWithItems>() {
            @Override
            public void onChanged(OrderWithItems orderWithItems) {
                if (orderWithItems != null) {
                    Order order = orderWithItems.order;

                    // Важно: устанавливаем позиции
                    if (orderWithItems.items != null && !orderWithItems.items.isEmpty()) {
                        order.setItems(orderWithItems.items);
                        Log.d("OrderViewModel", "Загружено позиций: " + orderWithItems.items.size());

                        // Логируем каждую позицию
                        for (OrderItem item : orderWithItems.items) {
                            Log.d("OrderViewModel", "  - " + item.getMenuItemName() +
                                    " x" + item.getQuantity() +
                                    " = " + item.getTotalPrice() + " руб.");
                        }
                    } else {
                        Log.w("OrderViewModel", "У заказа #" + orderId + " нет позиций!");
                        order.setItems(new ArrayList<>());
                    }

                    // Пересчитываем сумму
                    order.recalculateTotal();

                    Log.d("OrderViewModel", "Заказ #" + orderId + " загружен");
                    Log.d("OrderViewModel", "Сумма заказа: " + order.getTotalAmount());

                    currentOrderForPayment.setValue(order);
                } else {
                    Log.e("OrderViewModel", "Заказ #" + orderId + " не найден");
                    errorMessage.setValue("Заказ не найден");
                }
                isLoading.setValue(false);

                liveData.removeObserver(this);
            }
        });
    }

    /**
     * Повторение заказа (создание копии)
     */
    public void repeatOrder(Order order) {
        this.currentTableId = order.getTableId();
        this.currentTableNumber = order.getTableNumber();
        this.currentWaiterId = order.getWaiterId();
        this.currentWaiterName = order.getWaiterName();
        this.currentOrderId = -1; // Новый заказ
        this.currentCustomerName.setValue(order.getCustomerName());
        this.currentNotes.setValue(order.getNotes());

        // Копируем позиции
        if (order.getItems() != null) {
            List<OrderItem> newItems = new ArrayList<>();
            for (OrderItem item : order.getItems()) {
                OrderItem newItem = new OrderItem(
                        item.getMenuItemId(),
                        item.getMenuItemName(),
                        item.getPrice()
                );
                newItem.setQuantity(item.getQuantity());
                newItem.setNotes(item.getNotes());
                newItems.add(newItem);
            }
            currentOrderItems.setValue(newItems);
        } else {
            currentOrderItems.setValue(new ArrayList<>());
        }
        updateTotal();
    }

    /**
     * Упрощенный метод для начала нового заказа (без указания официанта)
     * Использует данные из SharedPreferences
     */

    // ============= ИНТЕРФЕЙС КОЛБЭКА =============

    public interface OrderCallback {
        void onSuccess(int orderId);
        void onError(Exception e);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        orderRepository.shutdown();
    }
}