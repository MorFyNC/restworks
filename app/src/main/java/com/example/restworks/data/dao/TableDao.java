package com.example.restworks.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.lifecycle.LiveData;
import com.example.restworks.data.entity.Table;
import java.util.List;

@Dao
public interface TableDao {

    // Получение всех столов
    @Query("SELECT * FROM tables ORDER BY number ASC")
    LiveData<List<Table>> getAllTables();

    // Получение стола по ID
    @Query("SELECT * FROM tables WHERE id = :tableId")
    LiveData<Table> getTableById(int tableId);

    // Получение стола по номеру
    @Query("SELECT * FROM tables WHERE number = :tableNumber")
    LiveData<Table> getTableByNumber(int tableNumber);

    // Получение свободных столов
    @Query("SELECT * FROM tables WHERE status = 'free' ORDER BY number ASC")
    LiveData<List<Table>> getFreeTables();

    // Получение занятых столов
    @Query("SELECT * FROM tables WHERE status = 'occupied' ORDER BY number ASC")
    LiveData<List<Table>> getOccupiedTables();

    // Получение забронированных столов
    @Query("SELECT * FROM tables WHERE status = 'reserved' ORDER BY number ASC")
    LiveData<List<Table>> getReservedTables();

    // Получение столов по количеству мест
    @Query("SELECT * FROM tables WHERE capacity >= :minCapacity ORDER BY number ASC")
    LiveData<List<Table>> getTablesByMinCapacity(int minCapacity);

    // Получение количества свободных столов
    @Query("SELECT COUNT(*) FROM tables WHERE status = 'free'")
    LiveData<Integer> getFreeTablesCount();

    // Получение количества занятых столов
    @Query("SELECT COUNT(*) FROM tables WHERE status = 'occupied'")
    LiveData<Integer> getOccupiedTablesCount();

    // Обновление статуса стола
    @Query("UPDATE tables SET status = :status, updated_at = CURRENT_TIMESTAMP WHERE id = :tableId")
    void updateTableStatus(int tableId, String status);

    // Освобождение стола
    @Query("UPDATE tables SET status = 'free', updated_at = CURRENT_TIMESTAMP WHERE id = :tableId")
    void freeTable(int tableId);

    // Занятие стола
    @Query("UPDATE tables SET status = 'occupied', updated_at = CURRENT_TIMESTAMP WHERE id = :tableId")
    void occupyTable(int tableId);

    // Бронирование стола
    @Query("UPDATE tables SET status = 'reserved', updated_at = CURRENT_TIMESTAMP WHERE id = :tableId")
    void reserveTable(int tableId);

    // Обновление координат стола
    @Query("UPDATE tables SET x = :x, y = :y, updated_at = CURRENT_TIMESTAMP WHERE id = :tableId")
    void updateTableCoordinates(int tableId, int x, int y);

    // Поиск столов по диапазону координат
    @Query("SELECT * FROM tables WHERE x BETWEEN :x1 AND :x2 AND y BETWEEN :y1 AND :y2")
    LiveData<List<Table>> getTablesInArea(int x1, int y1, int x2, int y2);

    // Вставка нового стола
    @Insert
    long insert(Table table);

    // Вставка нескольких столов
    @Insert
    void insertAll(List<Table> tables);

    // Обновление стола
    @Update
    void update(Table table);

    // Обновление нескольких столов
    @Update
    void updateAll(List<Table> tables);

    // Удаление стола
    @Delete
    void delete(Table table);

    // Удаление всех столов
    @Query("DELETE FROM tables")
    void deleteAll();

    // Проверка существования стола по номеру
    @Query("SELECT COUNT(*) FROM tables WHERE number = :number")
    int checkTableExists(int number);

    // Получение общего количества столов
    @Query("SELECT COUNT(*) FROM tables")
    LiveData<Integer> getTotalTablesCount();
}