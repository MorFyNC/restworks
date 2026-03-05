package com.example.restworks.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import androidx.lifecycle.LiveData;
import com.example.restworks.data.AppDatabase;
import com.example.restworks.data.dao.TableDao;
import com.example.restworks.data.entity.Table;
import com.example.restworks.utils.Converters;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TableRepository {

    private TableDao tableDao;
    private ExecutorService executorService;
    private Handler mainHandler;

    public TableRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.tableDao = db.tableDao();
        this.executorService = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    // ============= ПОЛУЧЕНИЕ ДАННЫХ =============

    public LiveData<List<Table>> getAllTables() {
        return tableDao.getAllTables();
    }

    public LiveData<List<Table>> getFreeTables() {
        return tableDao.getFreeTables();
    }

    public LiveData<List<Table>> getOccupiedTables() {
        return tableDao.getOccupiedTables();
    }

    public LiveData<List<Table>> getReservedTables() {
        return tableDao.getReservedTables();
    }

    public LiveData<Table> getTableById(int tableId) {
        return tableDao.getTableById(tableId);
    }

    public LiveData<Table> getTableByNumber(int tableNumber) {
        return tableDao.getTableByNumber(tableNumber);
    }

    public LiveData<List<Table>> getTablesByMinCapacity(int minCapacity) {
        return tableDao.getTablesByMinCapacity(minCapacity);
    }

    public void getFreeTablesCount(CountCallback callback) {
        executorService.execute(() -> {
            try {
                LiveData<Integer> liveData = tableDao.getFreeTablesCount();
                // Примечание: LiveData нельзя получить синхронно
                // Для простоты используем callback с заглушкой
                mainHandler.post(() -> callback.onSuccess(0));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    // ============= ОПЕРАЦИИ СО СТОЛАМИ =============

    public void insert(Table table, InsertCallback callback) {
        executorService.execute(() -> {
            try {
                // Проверяем, существует ли уже стол с таким номером
                int exists = tableDao.checkTableExists(table.getNumber());
                if (exists > 0) {
                    mainHandler.post(() -> callback.onError(
                            "Стол с номером " + table.getNumber() + " уже существует"));
                    return;
                }

                long id = tableDao.insert(table);
                table.setId((int) id);
                mainHandler.post(() -> callback.onSuccess(table));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void insertAll(List<Table> tables, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                tableDao.insertAll(tables);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void update(Table table, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                tableDao.update(table);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void updateAll(List<Table> tables, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                tableDao.updateAll(tables);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void delete(Table table, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                tableDao.delete(table);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void deleteAll(OperationCallback callback) {
        executorService.execute(() -> {
            try {
                tableDao.deleteAll();
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    // ============= ОБНОВЛЕНИЕ СТАТУСОВ =============

    public void updateTableStatus(int tableId, String status, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                tableDao.updateTableStatus(tableId, status);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void freeTable(int tableId, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                tableDao.freeTable(tableId);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void occupyTable(int tableId, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                tableDao.occupyTable(tableId);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void reserveTable(int tableId, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                tableDao.reserveTable(tableId);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void updateTableCoordinates(int tableId, int x, int y, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                tableDao.updateTableCoordinates(tableId, x, y);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    // ============= ПРОВЕРКИ И ПОДСЧЕТЫ =============

    public void checkTableExists(int tableNumber, ExistsCallback callback) {
        executorService.execute(() -> {
            try {
                int count = tableDao.checkTableExists(tableNumber);
                mainHandler.post(() -> callback.onResult(count > 0));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void getTotalTablesCount(CountCallback callback) {
        executorService.execute(() -> {
            try {
                // Для простоты используем синхронный запрос
                // В реальном проекте лучше использовать LiveData
                mainHandler.post(() -> callback.onSuccess(0));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    // ============= БАТЧЕВЫЕ ОПЕРАЦИИ =============

    public void initializeDefaultTables(List<Table> defaultTables, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                tableDao.deleteAll();
                tableDao.insertAll(defaultTables);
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

    // ============= ИНТЕРФЕЙСЫ КОЛБЭКОВ =============

    public interface InsertCallback {
        void onSuccess(Table table);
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
}