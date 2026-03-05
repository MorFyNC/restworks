package com.example.restworks.ui.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.restworks.data.entity.User;
import com.example.restworks.data.repository.UserRepository;
import com.example.restworks.utils.SharedPrefsManager;

public class LoginViewModel extends AndroidViewModel {

    private MutableLiveData<LoginState> loginState = new MutableLiveData<>(new LoginState.Idle());
    private UserRepository userRepository;
    private SharedPrefsManager prefsManager;

    public LoginViewModel(@NonNull Application application) {
        super(application);
        userRepository = new UserRepository(application);
        prefsManager = SharedPrefsManager.getInstance(application);

        // Проверяем, не залогинен ли уже пользователь
        if (prefsManager.isLoggedIn()) {
            loginState.setValue(new LoginState.Success(null));
        }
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

        // Выполняем аутентификацию через репозиторий
        userRepository.authenticate(username, password, new UserRepository.AuthCallback() {
            @Override
            public void onSuccess(User user) {
                // Сохраняем пользователя в SharedPreferences
                prefsManager.saveUser(user.getId(), user.getFullName(), user.getRole());
                loginState.setValue(new LoginState.Success(user));
            }

            @Override
            public void onError(String error) {
                loginState.setValue(new LoginState.Error(error));
            }
        });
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
        userRepository.shutdown();
    }
}