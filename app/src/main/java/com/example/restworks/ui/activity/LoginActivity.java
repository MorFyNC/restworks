package com.example.restworks.ui.activity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.restworks.R;
import com.example.restworks.ui.viewmodel.LoginViewModel;
import com.example.restworks.utils.SharedPrefsManager;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsername;
    private EditText etPassword;
    private Button btnLogin;
    private ProgressBar progressBar;

    private LoginViewModel loginViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        initViews();
        setupViewModel();
        setupListeners();
    }

    private void initViews() {
        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        progressBar = findViewById(R.id.progress_bar);
    }

    private void setupViewModel() {
        loginViewModel = new ViewModelProvider(this).get(LoginViewModel.class);

        loginViewModel.getLoginState().observe(this, loginState -> {
            if (loginState instanceof LoginViewModel.LoginState.Loading) {
                showLoading(true);
            } else if (loginState instanceof LoginViewModel.LoginState.Success) {
                showLoading(false);
                LoginViewModel.LoginState.Success success =
                        (LoginViewModel.LoginState.Success) loginState;

                // Сохраняем данные пользователя
                SharedPrefsManager.getInstance(this).saveUser(
                        success.user.getId(),
                        success.user.getFullName(),
                        success.user.getRole()
                );

                // Переходим на главный экран
                startActivity(MainActivity.createIntent(this));
                finish();

            } else if (loginState instanceof LoginViewModel.LoginState.Error) {
                showLoading(false);
                LoginViewModel.LoginState.Error error =
                        (LoginViewModel.LoginState.Error) loginState;
                Toast.makeText(this, error.message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupListeners() {
        btnLogin.setOnClickListener(v -> attemptLogin());
    }

    private void attemptLogin() {
        // Сброс ошибок
        etUsername.setError(null);
        etPassword.setError(null);

        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        boolean cancel = false;
        View focusView = null;

        // Проверка пароля
        if (TextUtils.isEmpty(password)) {
            etPassword.setError(getString(R.string.error_field_required));
            focusView = etPassword;
            cancel = true;
        }

        // Проверка логина
        if (TextUtils.isEmpty(username)) {
            etUsername.setError(getString(R.string.error_field_required));
            focusView = etUsername;
            cancel = true;
        }

        if (cancel) {
            focusView.requestFocus();
        } else {
            loginViewModel.login(username, password);
        }
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!show);
        etUsername.setEnabled(!show);
        etPassword.setEnabled(!show);
    }

    // Статический метод для создания Intent
    public static Intent createIntent(Context context) {
        return new Intent(context, LoginActivity.class);
    }
}