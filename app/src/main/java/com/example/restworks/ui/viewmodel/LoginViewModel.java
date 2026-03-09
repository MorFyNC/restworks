package com.example.restworks.ui.viewmodel;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.restworks.data.AppDatabase;
import com.example.restworks.data.entity.User;
import com.example.restworks.utils.SharedPrefsManager;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LoginViewModel extends AndroidViewModel {

    private MutableLiveData<LoginState> loginState = new MutableLiveData<>(new LoginState.Idle());
    private ExecutorService executorService = Executors.newSingleThreadExecutor();
    private Handler mainHandler = new Handler(Looper.getMainLooper());
    private SharedPrefsManager prefsManager;

    public LoginViewModel(@NonNull Application application) {
        super(application);
        prefsManager = SharedPrefsManager.getInstance(application);

        // НЕ УСТАНАВЛИВАЕМ Success с null пользователем
        // Просто оставляем состояние Idle
        Log.d("LoginViewModel", "ViewModel создан");
    }

    public LiveData<LoginState> getLoginState() {
        return loginState;
    }

    public void login(String username, String password) {
        // Валидация
        if (username == null || username.trim().isEmpty()) {
            loginState.setValue(new LoginState.Error("Введите логин"));
            return;
        }

        if (password == null || password.trim().isEmpty()) {
            loginState.setValue(new LoginState.Error("Введите пароль"));
            return;
        }

        // Показываем загрузку
        loginState.setValue(new LoginState.Loading());
        Log.d("LoginViewModel", "Попытка входа: " + username);

        // Выполняем аутентификацию в фоновом потоке
        executorService.execute(() -> {
            try {
                AppDatabase db = AppDatabase.getInstance(getApplication());

                // Проверяем, есть ли вообще пользователи
                int userCount = db.userDao().getTotalUsersCountSync();
                Log.d("LoginViewModel", "Всего пользователей в БД: " + userCount);

                // Пытаемся найти пользователя
                User user = db.userDao().authenticate(username, password);

                // Небольшая задержка для видимости
                Thread.sleep(500);

                User finalUser = user;
                mainHandler.post(() -> {
                    if (finalUser != null) {
                        Log.d("LoginViewModel", "Успешный вход: " + finalUser.getUsername());
                        // Сохраняем пользователя в SharedPreferences
                        prefsManager.saveUser(
                                finalUser.getId(),
                                finalUser.getFullName(),
                                finalUser.getRole()
                        );
                        loginState.setValue(new LoginState.Success(finalUser));
                    } else {
                        Log.d("LoginViewModel", "Неудачная попытка входа");
                        loginState.setValue(new LoginState.Error("Неверный логин или пароль"));
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                mainHandler.post(() -> {
                    loginState.setValue(new LoginState.Error("Ошибка подключения: " + e.getMessage()));
                });
            }
        });
    }

    public void checkLoggedInUser() {
        // Проверяем, есть ли сохраненный пользователь
        if (prefsManager.isLoggedIn()) {
            // Получаем ID пользователя из SharedPrefs
            int userId = prefsManager.getUserId();
            String userName = prefsManager.getUserName();
            String userRole = prefsManager.getUserRole();

            if (userId != -1) {
                // Создаем временного пользователя с данными из SharedPrefs
                User savedUser = new User();
                savedUser.setId(userId);
                savedUser.setFullName(userName);
                savedUser.setRole(userRole);

                Log.d("LoginViewModel", "Найден сохраненный пользователь: " + userName);
                loginState.setValue(new LoginState.Success(savedUser));
            }
        }
    }

    public void logout() {
        prefsManager.clearUser();
        loginState.setValue(new LoginState.Idle());
    }

    // Классы состояний для Login
    public static abstract class LoginState {
        public static class Idle extends LoginState {}
        public static class Loading extends LoginState {}
        public static class Success extends LoginState {
            public final User user;
            public Success(User user) { this.user = user; }
        }
        public static class Error extends LoginState {
            public final String message;
            public Error(String message) { this.message = message; }
        }
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executorService.shutdown();
    }
}