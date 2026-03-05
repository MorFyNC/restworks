package com.example.restworks.data.dao;

import androidx.room.ColumnInfo;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.RewriteQueriesToDropUnusedColumns;
import androidx.room.Update;
import androidx.lifecycle.LiveData;
import com.example.restworks.data.entity.MenuItem;
import java.util.List;

@Dao
public interface MenuItemDao {

    // Получение всех блюд
    @Query("SELECT * FROM menu_items ORDER BY category, name ASC")
    LiveData<List<MenuItem>> getAllMenuItems();

    // Получение блюда по ID
    @Query("SELECT * FROM menu_items WHERE id = :itemId")
    LiveData<MenuItem> getMenuItemById(int itemId);

    // Получение доступных блюд
    @Query("SELECT * FROM menu_items WHERE available = 1 ORDER BY category, name ASC")
    LiveData<List<MenuItem>> getAvailableMenuItems();

    // Получение недоступных блюд
    @Query("SELECT * FROM menu_items WHERE available = 0 ORDER BY category, name ASC")
    LiveData<List<MenuItem>> getUnavailableMenuItems();

    // Получение блюд по категории
    @Query("SELECT * FROM menu_items WHERE category = :category ORDER BY name ASC")
    LiveData<List<MenuItem>> getMenuItemsByCategory(String category);

    // Получение всех категорий (уникальные значения)
    @Query("SELECT DISTINCT category FROM menu_items ORDER BY category ASC")
    LiveData<List<String>> getAllCategories();

    // Поиск блюд по названию
    @Query("SELECT * FROM menu_items WHERE name LIKE '%' || :query || '%' ORDER BY category, name ASC")
    LiveData<List<MenuItem>> searchMenuItems(String query);

    // Поиск блюд по названию и категории
    @Query("SELECT * FROM menu_items WHERE name LIKE '%' || :query || '%' AND category = :category ORDER BY name ASC")
    LiveData<List<MenuItem>> searchMenuItemsByCategory(String query, String category);

    // Получение блюд в диапазоне цен
    @Query("SELECT * FROM menu_items WHERE price BETWEEN :minPrice AND :maxPrice ORDER BY price ASC")
    LiveData<List<MenuItem>> getMenuItemsByPriceRange(double minPrice, double maxPrice);

    // Получение самых популярных блюд (по количеству заказов)
    // Используем @RewriteQueriesToDropUnusedColumns для игнорирования лишних колонок
    @RewriteQueriesToDropUnusedColumns
    @Query("SELECT mi.*, COUNT(oi.id) as order_count FROM menu_items mi " +
            "LEFT JOIN order_items oi ON mi.id = oi.menu_item_id " +
            "GROUP BY mi.id ORDER BY order_count DESC LIMIT :limit")
    LiveData<List<MenuItem>> getPopularMenuItems(int limit);

    // Альтернативный метод, который возвращает отдельный класс с популярностью
    @Query("SELECT mi.id, mi.name, mi.category, mi.price, mi.available, " +
            "mi.description, mi.image_url, mi.preparation_time, mi.calories, " +
            "mi.is_recommended, mi.created_at, mi.updated_at, " +
            "COUNT(oi.id) as order_count " +
            "FROM menu_items mi " +
            "LEFT JOIN order_items oi ON mi.id = oi.menu_item_id " +
            "GROUP BY mi.id ORDER BY order_count DESC LIMIT :limit")
    LiveData<List<PopularMenuItemWithCount>> getPopularMenuItemsWithCount(int limit);

    // Обновление доступности блюда
    @Query("UPDATE menu_items SET available = :available, updated_at = CURRENT_TIMESTAMP WHERE id = :itemId")
    void updateAvailability(int itemId, boolean available);

    // Обновление цены блюда
    @Query("UPDATE menu_items SET price = :price, updated_at = CURRENT_TIMESTAMP WHERE id = :itemId")
    void updatePrice(int itemId, double price);

    // Вставка нового блюда
    @Insert
    long insert(MenuItem menuItem);

    // Вставка нескольких блюд
    @Insert
    void insertAll(List<MenuItem> menuItems);

    // Обновление блюда
    @Update
    void update(MenuItem menuItem);

    // Обновление нескольких блюд
    @Update
    void updateAll(List<MenuItem> menuItems);

    // Удаление блюда
    @Delete
    void delete(MenuItem menuItem);

    // Удаление всех блюд
    @Query("DELETE FROM menu_items")
    void deleteAll();

    // Проверка существования блюда по названию
    @Query("SELECT COUNT(*) FROM menu_items WHERE name = :name")
    int checkMenuItemExists(String name);

    // Получение количества блюд в категории
    @Query("SELECT COUNT(*) FROM menu_items WHERE category = :category")
    LiveData<Integer> getCountByCategory(String category);

    // Получение общего количества блюд
    @Query("SELECT COUNT(*) FROM menu_items")
    LiveData<Integer> getTotalMenuItemsCount();

    // Получение минимальной цены
    @Query("SELECT MIN(price) FROM menu_items WHERE available = 1")
    LiveData<Double> getMinPrice();

    // Получение максимальной цены
    @Query("SELECT MAX(price) FROM menu_items WHERE available = 1")
    LiveData<Double> getMaxPrice();

    // Получение средней цены
    @Query("SELECT AVG(price) FROM menu_items WHERE available = 1")
    LiveData<Double> getAveragePrice();

    // Вспомогательный класс для популярных блюд с количеством заказов
    class PopularMenuItemWithCount extends MenuItem {
        @ColumnInfo(name = "order_count")
        public int orderCount;
    }
}