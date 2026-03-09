package com.example.restworks.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.lifecycle.LiveData;
import com.example.restworks.data.entity.OrderItem;
import java.util.List;

@Dao
public interface OrderItemDao {

    @Query("DELETE FROM order_items")
    void deleteAll();

    // Получение всех позиций для заказа
    @Query("SELECT * FROM order_items WHERE order_id = :orderId")
    LiveData<List<OrderItem>> getItemsForOrder(int orderId);

    // Получение позиции по ID
    @Query("SELECT * FROM order_items WHERE id = :itemId")
    LiveData<OrderItem> getOrderItemById(int itemId);

    // Получение общей суммы для заказа
    @Query("SELECT SUM(quantity * price) FROM order_items WHERE order_id = :orderId")
    LiveData<Double> getOrderTotal(int orderId);

    // Получение количества позиций в заказе
    @Query("SELECT COUNT(*) FROM order_items WHERE order_id = :orderId")
    LiveData<Integer> getItemsCount(int orderId);

    // Получение общего количества проданных единиц блюда
    @Query("SELECT SUM(quantity) FROM order_items WHERE menu_item_id = :menuItemId")
    LiveData<Integer> getTotalSoldQuantity(int menuItemId);

    // Получение популярных блюд (для MenuItemDao)
    @Query("SELECT menu_item_id, menu_item_name, SUM(quantity) as total_quantity " +
            "FROM order_items GROUP BY menu_item_id ORDER BY total_quantity DESC")
    LiveData<List<PopularMenuItem>> getPopularItems();

    // Обновление количества
    @Query("UPDATE order_items SET quantity = :quantity WHERE id = :itemId")
    void updateQuantity(int itemId, int quantity);

    // Обновление примечаний
    @Query("UPDATE order_items SET notes = :notes WHERE id = :itemId")
    void updateNotes(int itemId, String notes);

    // Удаление всех позиций заказа
    @Query("DELETE FROM order_items WHERE order_id = :orderId")
    void deleteItemsForOrder(int orderId);

    // Вставка новой позиции
    @Insert
    long insert(OrderItem orderItem);

    // Вставка нескольких позиций
    @Insert
    void insertAll(List<OrderItem> orderItems);

    // Обновление позиции
    @Update
    void update(OrderItem orderItem);

    // Удаление позиции
    @Delete
    void delete(OrderItem orderItem);

    // Вспомогательный класс для популярных блюд
    class PopularMenuItem {
        public int menu_item_id;
        public String menu_item_name;
        public int total_quantity;
    }
}