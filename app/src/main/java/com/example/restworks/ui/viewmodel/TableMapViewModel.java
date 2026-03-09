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
    private MutableLiveData<List<Table>> tablesLiveData = new MutableLiveData<>(new ArrayList<>());
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    private static final String TAG = "TableMapViewModel";

    public TableMapViewModel(@NonNull Application application) {
        super(application);
        tableRepository = new TableRepository(application);
        loadTablesFromDatabase();
    }

    public LiveData<List<Table>> getAllTables() {
        return tablesLiveData;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    /**
     * Загрузка столов из реальной базы данных
     */
    private void loadTablesFromDatabase() {
        isLoading.setValue(true);
        Log.d(TAG, "Загрузка столов из БД...");

        tableRepository.getAllTables().observeForever(tables -> {
            if (tables != null) {
                Log.d(TAG, "Загружено столов: " + tables.size());

                // Проверяем статусы
                int free = 0, occupied = 0, reserved = 0;
                for (Table table : tables) {
                    switch (table.getStatus()) {
                        case "free": free++; break;
                        case "occupied": occupied++; break;
                        case "reserved": reserved++; break;
                    }
                }
                Log.d(TAG, "Статусы: свободных=" + free + ", занятых=" + occupied +
                        ", забронированных=" + reserved);

                tablesLiveData.setValue(tables);
            } else {
                Log.e(TAG, "Не удалось загрузить столы");
                // Если нет данных, создаем пустой список
                tablesLiveData.setValue(new ArrayList<>());
            }
            isLoading.setValue(false);
        });
    }

    public void refreshTables() {
        // Просто обновляем данные из БД
        loadTablesFromDatabase();
    }

    public void updateTableStatus(int tableId, String status) {
        Log.d(TAG, "Обновление статуса стола " + tableId + " на " + status);

        // Обновляем в репозитории
        tableRepository.updateTableStatus(tableId, status, new TableRepository.OperationCallback() {
            @Override
            public void onSuccess() {
                Log.d(TAG, "Статус стола " + tableId + " успешно обновлен");
                // Перезагружаем данные после обновления
                refreshTables();
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Ошибка обновления статуса: " + error);
            }
        });
    }

    public Table getTableById(int tableId) {
        List<Table> tables = tablesLiveData.getValue();
        if (tables != null) {
            for (Table table : tables) {
                if (table.getId() == tableId) {
                    return table;
                }
            }
        }
        return null;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        tableRepository.shutdown();
    }
}