package com.example.restworks.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;
import androidx.lifecycle.LiveData;
import com.example.restworks.data.entity.Order;
import com.example.restworks.data.entity.OrderWithItems;
import java.util.Date;
import java.util.List;

@Dao
public interface OrderDao {

    @Query("SELECT COUNT(*) FROM orders WHERE created_at BETWEEN :startDate AND :endDate")
    int getOrdersCountForPeriodSync(Date startDate, Date endDate);

    @Query("SELECT COUNT(*) FROM orders WHERE created_at BETWEEN :startDate AND :endDate AND status = 'closed'")
    int getPaidOrdersCountForPeriodSync(Date startDate, Date endDate);

    @Query("SELECT SUM(total_amount) FROM orders WHERE created_at BETWEEN :startDate AND :endDate AND status = 'closed'")
    double getRevenueForPeriodSync(Date startDate, Date endDate);

    @Query("SELECT COUNT(*) FROM orders WHERE status = 'active'")
    int getActiveOrdersCountSync();

    @Query("SELECT COUNT(*) FROM orders WHERE status = 'draft'")
    int getDraftOrdersCountSync();

    @Query("SELECT COUNT(*) FROM orders")
    int getTotalOrdersCountSync();
    @Query("SELECT COUNT(*) FROM orders WHERE created_at BETWEEN :startDate AND :endDate")
    LiveData<Integer> getOrdersCountForPeriod(Date startDate, Date endDate);

    @Query("SELECT COUNT(*) FROM orders WHERE created_at BETWEEN :startDate AND :endDate AND status = 'closed'")
    LiveData<Integer> getPaidOrdersCountForPeriod(Date startDate, Date endDate);

    @Query("SELECT COUNT(*) FROM orders")
    LiveData<Integer> getTotalOrdersCount();

    @Query("SELECT COUNT(*) FROM orders WHERE status = 'draft'")
    LiveData<Integer> getDraftOrdersCount();

    // Получение всех заказов
    @Query("SELECT * FROM orders ORDER BY created_at DESC")
    LiveData<List<Order>> getAllOrders();

    // Получение заказа по ID
    @Query("SELECT * FROM orders WHERE id = :orderId")
    LiveData<Order> getOrderById(int orderId);

    @Query("SELECT * FROM orders WHERE table_number = :tableNumber AND status = 'active' LIMIT 1")
    LiveData<Order> getActiveOrderByTableNumber(int tableNumber);

    // Получение заказа с его позициями
    @Transaction
    @Query("SELECT * FROM orders WHERE id = :orderId")
    LiveData<OrderWithItems> getOrderWithItems(int orderId);

    @Query("DELETE FROM orders")
    void deleteAll();

    // Получение активных заказов
    @Query("SELECT * FROM orders WHERE status = 'active' ORDER BY created_at DESC")
    LiveData<List<Order>> getActiveOrders();

    // Получение заказов-черновиков
    @Query("SELECT * FROM orders WHERE status = 'draft' ORDER BY created_at DESC")
    LiveData<List<Order>> getDraftOrders();

    // Получение закрытых заказов
    @Query("SELECT * FROM orders WHERE status = 'closed' ORDER BY created_at DESC")
    LiveData<List<Order>> getClosedOrders();

    // Получение активного заказа для стола
    @Query("SELECT * FROM orders WHERE table_id = :tableId AND status = 'active' LIMIT 1")
    LiveData<Order> getActiveOrderForTable(int tableId);

    // Получение заказов за период
    @Query("SELECT * FROM orders WHERE created_at BETWEEN :startDate AND :endDate ORDER BY created_at DESC")
    LiveData<List<Order>> getOrdersForPeriod(Date startDate, Date endDate);

    // Получение заказов по официанту
    @Query("SELECT * FROM orders WHERE waiter_id = :waiterId ORDER BY created_at DESC")
    LiveData<List<Order>> getOrdersByWaiter(int waiterId);

    // Получение заказов по статусу
    @Query("SELECT * FROM orders WHERE status = :status ORDER BY created_at DESC")
    LiveData<List<Order>> getOrdersByStatus(String status);

    // Получение количества активных заказов
    @Query("SELECT COUNT(*) FROM orders WHERE status = 'active'")
    LiveData<Integer> getActiveOrdersCount();

    // Получение количества заказов за сегодня
    @Query("SELECT COUNT(*) FROM orders WHERE date(created_at/1000, 'unixepoch') = date('now')")
    LiveData<Integer> getTodayOrdersCount();

    // Получение общей суммы заказов за период
    @Query("SELECT SUM(total_amount) FROM orders WHERE created_at BETWEEN :startDate AND :endDate AND status = 'closed'")
    LiveData<Double> getTotalRevenueForPeriod(Date startDate, Date endDate);

    // Обновление статуса заказа
    @Query("UPDATE orders SET status = :status, updated_at = CURRENT_TIMESTAMP WHERE id = :orderId")
    void updateOrderStatus(int orderId, String status);

    // Закрытие заказа
    @Query("UPDATE orders SET status = 'closed', updated_at = CURRENT_TIMESTAMP WHERE id = :orderId")
    void closeOrder(int orderId);

    // Отмена заказа
    @Query("UPDATE orders SET status = 'cancelled', updated_at = CURRENT_TIMESTAMP WHERE id = :orderId")
    void cancelOrder(int orderId);

    // Обновление имени клиента
    @Query("UPDATE orders SET customer_name = :customerName, updated_at = CURRENT_TIMESTAMP WHERE id = :orderId")
    void updateCustomerName(int orderId, String customerName);

    // Обновление примечаний
    @Query("UPDATE orders SET notes = :notes, updated_at = CURRENT_TIMESTAMP WHERE id = :orderId")
    void updateNotes(int orderId, String notes);

    // Обновление общей суммы
    @Query("UPDATE orders SET total_amount = :totalAmount, updated_at = CURRENT_TIMESTAMP WHERE id = :orderId")
    void updateTotalAmount(int orderId, double totalAmount);

    // Вставка нового заказа
    @Insert
    long insert(Order order);

    // Обновление заказа
    @Update
    void update(Order order);

    // Удаление заказа
    @Delete
    void delete(Order order);

    // Проверка существования активного заказа для стола
    @Query("SELECT COUNT(*) FROM orders WHERE table_id = :tableId AND status = 'active'")
    int hasActiveOrder(int tableId);
}