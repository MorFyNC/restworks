package com.example.restworks.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.lifecycle.LiveData;
import com.example.restworks.data.entity.User;
import java.util.List;

@Dao
public interface UserDao {

    @Query("DELETE FROM users")
    void deleteAll();
    @Query("SELECT COUNT(*) FROM users")
    int getTotalUsersCountSync();
    // Аутентификация пользователя
    @Query("SELECT * FROM users WHERE username = :username AND password = :password AND is_active = 1")
    User authenticate(String username, String password);

    // Получение пользователя по логину
    @Query("SELECT * FROM users WHERE username = :username")
    LiveData<User> getUserByUsername(String username);

    // Получение пользователя по ID
    @Query("SELECT * FROM users WHERE id = :userId")
    LiveData<User> getUserById(int userId);

    // Получение всех пользователей
    @Query("SELECT * FROM users ORDER BY full_name ASC")
    LiveData<List<User>> getAllUsers();

    // Получение всех активных пользователей
    @Query("SELECT * FROM users WHERE is_active = 1 ORDER BY full_name ASC")
    LiveData<List<User>> getAllActiveUsers();

    // Получение всех официантов
    @Query("SELECT * FROM users WHERE role = 'waiter' AND is_active = 1 ORDER BY full_name ASC")
    LiveData<List<User>> getAllWaiters();

    // Получение всех администраторов
    @Query("SELECT * FROM users WHERE role = 'admin' AND is_active = 1 ORDER BY full_name ASC")
    LiveData<List<User>> getAllAdmins();

    // Поиск пользователей по имени
    @Query("SELECT * FROM users WHERE full_name LIKE '%' || :query || '%' OR username LIKE '%' || :query || '%'")
    LiveData<List<User>> searchUsers(String query);

    // Проверка существования пользователя
    @Query("SELECT COUNT(*) FROM users WHERE username = :username")
    int checkUserExists(String username);

    // Вставка нового пользователя
    @Insert
    long insert(User user);

    // Обновление пользователя
    @Update
    void update(User user);

    // Удаление пользователя
    @Delete
    void delete(User user);

    // Мягкое удаление (деактивация)
    @Query("UPDATE users SET is_active = 0, updated_at = CURRENT_TIMESTAMP WHERE id = :userId")
    void deactivateUser(int userId);

    // Активация пользователя
    @Query("UPDATE users SET is_active = 1, updated_at = CURRENT_TIMESTAMP WHERE id = :userId")
    void activateUser(int userId);

    // Обновление пароля
    @Query("UPDATE users SET password = :newPassword, updated_at = CURRENT_TIMESTAMP WHERE id = :userId")
    void updatePassword(int userId, String newPassword);

    // Обновление времени последнего входа
    @Query("UPDATE users SET last_login = CURRENT_TIMESTAMP WHERE id = :userId")
    void updateLastLogin(int userId);

    // Получение количества пользователей по роли
    @Query("SELECT COUNT(*) FROM users WHERE role = :role AND is_active = 1")
    LiveData<Integer> getCountByRole(String role);

    // Получение общего количества активных пользователей
    @Query("SELECT COUNT(*) FROM users WHERE is_active = 1")
    LiveData<Integer> getTotalActiveUsers();
}