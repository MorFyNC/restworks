package com.example.restworks.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import androidx.lifecycle.LiveData;
import com.example.restworks.data.AppDatabase;
import com.example.restworks.data.dao.MenuItemDao;
import com.example.restworks.data.entity.MenuItem;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MenuRepository {

    private MenuItemDao menuItemDao;
    private ExecutorService executorService;
    private Handler mainHandler;
    public LiveData<List<MenuItemDao.PopularMenuItemWithCount>> getPopularMenuItemsWithCount(int limit) {
        return menuItemDao.getPopularMenuItemsWithCount(limit);
    }

    public MenuRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.menuItemDao = db.menuItemDao();
        this.executorService = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    // ============= ПОЛУЧЕНИЕ ДАННЫХ (LiveData) =============

    public LiveData<List<MenuItem>> getAllMenuItems() {
        return menuItemDao.getAllMenuItems();
    }

    public LiveData<List<MenuItem>> getAvailableMenuItems() {
        return menuItemDao.getAvailableMenuItems();
    }

    public LiveData<List<MenuItem>> getUnavailableMenuItems() {
        return menuItemDao.getUnavailableMenuItems();
    }

    public LiveData<MenuItem> getMenuItemById(int itemId) {
        return menuItemDao.getMenuItemById(itemId);
    }

    public LiveData<List<MenuItem>> getMenuItemsByCategory(String category) {
        return menuItemDao.getMenuItemsByCategory(category);
    }

    public LiveData<List<String>> getAllCategories() {
        return menuItemDao.getAllCategories();
    }

    public LiveData<List<MenuItem>> searchMenuItems(String query) {
        return menuItemDao.searchMenuItems(query);
    }

    public LiveData<List<MenuItem>> searchMenuItemsByCategory(String query, String category) {
        return menuItemDao.searchMenuItemsByCategory(query, category);
    }

    public LiveData<List<MenuItem>> getMenuItemsByPriceRange(double minPrice, double maxPrice) {
        return menuItemDao.getMenuItemsByPriceRange(minPrice, maxPrice);
    }

    public LiveData<List<MenuItem>> getPopularMenuItems(int limit) {
        return menuItemDao.getPopularMenuItems(limit);
    }

    // ============= ПОЛУЧЕНИЕ СТАТИСТИКИ (LiveData) =============

    public LiveData<Integer> getCountByCategory(String category) {
        return menuItemDao.getCountByCategory(category);
    }

    public LiveData<Integer> getTotalMenuItemsCount() {
        return menuItemDao.getTotalMenuItemsCount();
    }

    public LiveData<Double> getMinPrice() {
        return menuItemDao.getMinPrice();
    }

    public LiveData<Double> getMaxPrice() {
        return menuItemDao.getMaxPrice();
    }

    public LiveData<Double> getAveragePrice() {
        return menuItemDao.getAveragePrice();
    }

    // ============= ОПЕРАЦИИ С БЛЮДАМИ (с колбэками) =============

    public void insert(MenuItem menuItem, InsertCallback callback) {
        executorService.execute(() -> {
            try {
                // Проверяем, существует ли уже блюдо с таким названием
                int exists = menuItemDao.checkMenuItemExists(menuItem.getName());
                if (exists > 0) {
                    mainHandler.post(() -> callback.onError(
                            "Блюдо с названием \"" + menuItem.getName() + "\" уже существует"));
                    return;
                }

                long id = menuItemDao.insert(menuItem);
                menuItem.setId((int) id);
                mainHandler.post(() -> callback.onSuccess(menuItem));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void insertAll(List<MenuItem> menuItems, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                menuItemDao.insertAll(menuItems);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void update(MenuItem menuItem, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                menuItemDao.update(menuItem);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void updateAll(List<MenuItem> menuItems, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                menuItemDao.updateAll(menuItems);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void delete(MenuItem menuItem, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                menuItemDao.delete(menuItem);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void deleteById(int itemId, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                // Получаем MenuItem по ID и удаляем
                // В реальном приложении нужно использовать LiveData или другой подход
                // Для простоты используем заглушку
                mainHandler.post(() -> callback.onError("Метод не реализован"));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void deleteAll(OperationCallback callback) {
        executorService.execute(() -> {
            try {
                menuItemDao.deleteAll();
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    // ============= ОБНОВЛЕНИЕ СВОЙСТВ =============

    public void updateAvailability(int itemId, boolean available, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                menuItemDao.updateAvailability(itemId, available);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void updatePrice(int itemId, double price, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                menuItemDao.updatePrice(itemId, price);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    // ============= ПРОВЕРКИ =============

    public void checkMenuItemExists(String name, ExistsCallback callback) {
        executorService.execute(() -> {
            try {
                int count = menuItemDao.checkMenuItemExists(name);
                mainHandler.post(() -> callback.onResult(count > 0));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    // ============= ИНИЦИАЛИЗАЦИЯ =============

    public void initializeDefaultMenu(List<MenuItem> defaultMenu, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                menuItemDao.deleteAll();
                menuItemDao.insertAll(defaultMenu);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    // ============= СТАТИСТИКА С КОЛБЭКАМИ (альтернативные методы) =============

    public void getCountByCategory(String category, CountCallback callback) {
        executorService.execute(() -> {
            try {
                // В реальном приложении нужно использовать LiveData
                // Для простоты возвращаем заглушку
                int count = 0;
                mainHandler.post(() -> callback.onSuccess(count));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void getTotalMenuItemsCount(CountCallback callback) {
        executorService.execute(() -> {
            try {
                // В реальном приложении нужно использовать LiveData
                int count = 0;
                mainHandler.post(() -> callback.onSuccess(count));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void getPriceStats(PriceStatsCallback callback) {
        executorService.execute(() -> {
            try {
                PriceStats stats = new PriceStats();

                // В реальном приложении нужно получать данные из LiveData
                stats.minPrice = 0;
                stats.maxPrice = 0;
                stats.averagePrice = 0;

                mainHandler.post(() -> callback.onSuccess(stats));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    // ============= МЕТОДЫ ДЛЯ ПОПУЛЯРНЫХ БЛЮД =============

    /**
     * Получение популярных блюд с детальной информацией (через отдельный запрос)
     */
    public void getPopularMenuItemsDetails(int limit, PopularItemsCallback callback) {
        executorService.execute(() -> {
            try {
                // В реальном приложении нужно сделать сложный запрос
                // Для простоты возвращаем пустой список
                List<PopularItemInfo> popularItems = new java.util.ArrayList<>();
                mainHandler.post(() -> callback.onSuccess(popularItems));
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

    public interface InsertCallback {
        void onSuccess(MenuItem menuItem);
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

    public interface ExistsCallback {
        void onResult(boolean exists);
        void onError(String error);
    }

    public interface SearchCallback {
        void onSuccess(List<MenuItem> items);
        void onError(String error);
    }

    public interface PriceRangeCallback {
        void onSuccess(List<MenuItem> items);
        void onError(String error);
    }

    public interface PopularCallback {
        void onSuccess(List<MenuItem> items);
        void onError(String error);
    }

    public interface PopularItemsCallback {
        void onSuccess(List<PopularItemInfo> items);
        void onError(String error);
    }

    public interface PriceStatsCallback {
        void onSuccess(PriceStats stats);
        void onError(String error);
    }

    // ============= ВСПОМОГАТЕЛЬНЫЕ КЛАССЫ =============

    /**
     * Вспомогательный класс для статистики цен
     */
    public static class PriceStats {
        public double minPrice;
        public double maxPrice;
        public double averagePrice;

        @Override
        public String toString() {
            return "PriceStats{" +
                    "minPrice=" + minPrice +
                    ", maxPrice=" + maxPrice +
                    ", averagePrice=" + averagePrice +
                    '}';
        }
    }

    /**
     * Вспомогательный класс для информации о популярных блюдах
     */
    public static class PopularItemInfo {
        public int menuItemId;
        public String menuItemName;
        public int totalQuantity;
        public double totalRevenue;

        public PopularItemInfo(int menuItemId, String menuItemName, int totalQuantity, double totalRevenue) {
            this.menuItemId = menuItemId;
            this.menuItemName = menuItemName;
            this.totalQuantity = totalQuantity;
            this.totalRevenue = totalRevenue;
        }

        @Override
        public String toString() {
            return menuItemName + " - продано: " + totalQuantity +
                    ", выручка: " + String.format("%.2f", totalRevenue);
        }
    }
}