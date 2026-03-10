package com.example.restworks.ui.viewmodel;

import android.app.Application;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.restworks.data.entity.Table;
import com.example.restworks.data.repository.TableRepository;
import java.util.ArrayList;
import java.util.List;

public class TableMapViewModel extends AndroidViewModel {

    private TableRepository tableRepository;

    // LiveData для списка столов
    private MutableLiveData<List<Table>> tables = new MutableLiveData<>(new ArrayList<>());

    // Состояние загрузки
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    // Сообщения об ошибках
    private MutableLiveData<String> errorMessage = new MutableLiveData<>(null);

    private static final String TAG = "TableMapViewModel";

    public TableMapViewModel(@NonNull Application application) {
        super(application);
        tableRepository = new TableRepository(application);
        loadTables();
    }

    // ============= ГЕТТЕРЫ =============

    public LiveData<List<Table>> getAllTables() {
        return tables;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    // ============= ЗАГРУЗКА ДАННЫХ =============

    /**
     * Загрузка столов из репозитория
     */
    public void loadTables() {
        isLoading.setValue(true);
        errorMessage.setValue(null);

        Log.d(TAG, "Загрузка столов...");

        tableRepository.getAllTables().observeForever(tableList -> {
            if (tableList != null) {
                Log.d(TAG, "Загружено столов: " + tableList.size());

                // Подсчитываем статусы для логирования
                int free = 0, occupied = 0, reserved = 0;
                for (Table table : tableList) {
                    switch (table.getStatus()) {
                        case "free": free++; break;
                        case "occupied": occupied++; break;
                        case "reserved": reserved++; break;
                    }
                }
                Log.d(TAG, "Статусы: свободных=" + free + ", занятых=" + occupied + ", забронированных=" + reserved);

                tables.setValue(new ArrayList<>(tableList));
            } else {
                Log.e(TAG, "Ошибка загрузки столов: список null");
                tables.setValue(new ArrayList<>());
            }
            isLoading.setValue(false);
        });
    }

    /**
     * Обновление списка столов
     */
    public void refreshTables() {
        loadTables();
    }

    // ============= ОБНОВЛЕНИЕ СТАТУСОВ =============

    /**
     * Обновление статуса стола
     */
    public void updateTableStatus(int tableId, String status) {
        Log.d(TAG, "Обновление статуса стола " + tableId + " на " + status);

        List<Table> currentTables = tables.getValue();
        if (currentTables != null) {
            boolean found = false;
            for (Table table : currentTables) {
                if (table.getId() == tableId) {
                    table.setStatus(status);
                    found = true;
                    break;
                }
            }

            if (found) {
                tables.setValue(new ArrayList<>(currentTables));

                // Сохраняем в БД
                tableRepository.updateTableStatus(tableId, status, new TableRepository.OperationCallback() {
                    @Override
                    public void onSuccess() {
                        Log.d(TAG, "Статус стола " + tableId + " успешно обновлен в БД");
                    }

                    @Override
                    public void onError(String error) {
                        Log.e(TAG, "Ошибка обновления статуса в БД: " + error);
                        errorMessage.setValue("Ошибка обновления статуса: " + error);
                    }
                });
            }
        }
    }

    /**
     * Освобождение стола
     */
    public void freeTable(int tableId) {
        updateTableStatus(tableId, "free");
    }

    /**
     * Занятие стола
     */
    public void occupyTable(int tableId) {
        updateTableStatus(tableId, "occupied");
    }

    /**
     * Бронирование стола
     */
    public void reserveTable(int tableId) {
        updateTableStatus(tableId, "reserved");
    }

    // ============= СТАТИСТИКА =============

    /**
     * Получение количества свободных столов
     */
    public int getFreeTablesCount() {
        List<Table> currentTables = tables.getValue();
        if (currentTables == null) return 0;

        int count = 0;
        for (Table table : currentTables) {
            if ("free".equals(table.getStatus())) {
                count++;
            }
        }
        return count;
    }

    /**
     * Получение количества занятых столов
     */
    public int getOccupiedTablesCount() {
        List<Table> currentTables = tables.getValue();
        if (currentTables == null) return 0;

        int count = 0;
        for (Table table : currentTables) {
            if ("occupied".equals(table.getStatus())) {
                count++;
            }
        }
        return count;
    }

    /**
     * Получение стола по номеру
     */
    public Table getTableByNumber(int tableNumber) {
        List<Table> currentTables = tables.getValue();
        if (currentTables == null) return null;

        for (Table table : currentTables) {
            if (table.getNumber() == tableNumber) {
                return table;
            }
        }
        return null;
    }

    /**
     * Получение стола по ID
     */
    public Table getTableById(int tableId) {
        List<Table> currentTables = tables.getValue();
        if (currentTables == null) return null;

        for (Table table : currentTables) {
            if (table.getId() == tableId) {
                return table;
            }
        }
        return null;
    }

    // ============= ОЧИСТКА =============

    @Override
    protected void onCleared() {
        super.onCleared();
        tableRepository.shutdown();
    }
}