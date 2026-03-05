package com.example.restworks.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import androidx.lifecycle.LiveData;
import com.example.restworks.data.AppDatabase;
import com.example.restworks.data.dao.UserDao;
import com.example.restworks.data.entity.User;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UserRepository {

    private UserDao userDao;
    private ExecutorService executorService;
    private Handler mainHandler;

    public UserRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.userDao = db.userDao();
        this.executorService = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    // Аутентификация
    public void authenticate(String username, String password, AuthCallback callback) {
        executorService.execute(() -> {
            try {
                User user = userDao.authenticate(username, password);

                if (user != null) {
                    // Обновляем время последнего входа
                    userDao.updateLastLogin(user.getId());

                    // Получаем обновленного пользователя
                    User finalUser = user;
                    mainHandler.post(() -> callback.onSuccess(finalUser));
                } else {
                    mainHandler.post(() -> callback.onError("Неверный логин или пароль"));
                }
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    // Получение всех пользователей
    public LiveData<List<User>> getAllUsers() {
        return userDao.getAllUsers();
    }

    // Получение всех активных пользователей
    public LiveData<List<User>> getAllActiveUsers() {
        return userDao.getAllActiveUsers();
    }

    // Получение всех официантов
    public LiveData<List<User>> getAllWaiters() {
        return userDao.getAllWaiters();
    }

    // Получение всех администраторов
    public LiveData<List<User>> getAllAdmins() {
        return userDao.getAllAdmins();
    }

    // Получение пользователя по ID
    public LiveData<User> getUserById(int userId) {
        return userDao.getUserById(userId);
    }

    // Получение пользователя по логину
    public LiveData<User> getUserByUsername(String username) {
        return userDao.getUserByUsername(username);
    }

    // Поиск пользователей
    public LiveData<List<User>> searchUsers(String query) {
        return userDao.searchUsers(query);
    }

    // Добавление пользователя
    public void insert(User user, InsertCallback callback) {
        executorService.execute(() -> {
            try {
                // Проверяем, существует ли уже пользователь с таким логином
                int count = userDao.checkUserExists(user.getUsername());

                if (count > 0) {
                    mainHandler.post(() -> callback.onError(
                            "Пользователь с логином " + user.getUsername() + " уже существует"));
                    return;
                }

                long id = userDao.insert(user);
                user.setId((int) id);

                mainHandler.post(() -> callback.onSuccess(user));

            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    // Обновление пользователя
    public void update(User user, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                userDao.update(user);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    // Удаление пользователя
    public void delete(User user, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                userDao.delete(user);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    // Деактивация пользователя (мягкое удаление)
    public void deactivateUser(int userId, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                userDao.deactivateUser(userId);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    // Активация пользователя
    public void activateUser(int userId, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                userDao.activateUser(userId);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    // Обновление пароля
    public void updatePassword(int userId, String newPassword, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                userDao.updatePassword(userId, newPassword);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    // Получение количества пользователей по роли
    public LiveData<Integer> getCountByRole(String role) {
        return userDao.getCountByRole(role);
    }

    // Получение общего количества активных пользователей
    public LiveData<Integer> getTotalActiveUsers() {
        return userDao.getTotalActiveUsers();
    }

    // Очистка ресурсов
    public void shutdown() {
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }

    // Колбэки
    public interface AuthCallback {
        void onSuccess(User user);
        void onError(String error);
    }

    public interface InsertCallback {
        void onSuccess(User user);
        void onError(String error);
    }

    public interface OperationCallback {
        void onSuccess();
        void onError(String error);
    }
}