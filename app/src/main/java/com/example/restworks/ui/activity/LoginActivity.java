package com.example.restworks.ui.activity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.restworks.R;
import com.example.restworks.data.AppDatabase;
import com.example.restworks.data.entity.MenuItem;
import com.example.restworks.data.entity.Table;
import com.example.restworks.data.entity.User;
import com.example.restworks.ui.viewmodel.LoginViewModel;
import com.example.restworks.utils.SharedPrefsManager;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsername;
    private EditText etPassword;
    private Button btnLogin;
    private ProgressBar progressBar;
    private TextView tvDebugInfo;

    private LoginViewModel loginViewModel;
    private ExecutorService executorService = Executors.newSingleThreadExecutor();

    private static final String TAG = "LoginActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        initViews();
        setupViewModel();
        setupListeners();

        // Проверяем, не залогинен ли уже пользователь
        checkIfAlreadyLoggedIn();

        // Просто проверяем статус базы данных (без добавления данных)
        checkDatabaseStatus();
    }

    private void initViews() {
        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        progressBar = findViewById(R.id.progress_bar);
        tvDebugInfo = findViewById(R.id.tv_debug_info);

        if (tvDebugInfo != null) {
            tvDebugInfo.setVisibility(View.GONE);
        }
    }

    private void setupViewModel() {
        loginViewModel = new ViewModelProvider(this).get(LoginViewModel.class);

        loginViewModel.getLoginState().observe(this, loginState -> {
            if (loginState instanceof LoginViewModel.LoginState.Loading) {
                showLoading(true);
                updateDebugInfo("Выполняется вход...");
            } else if (loginState instanceof LoginViewModel.LoginState.Success) {
                showLoading(false);
                LoginViewModel.LoginState.Success success =
                        (LoginViewModel.LoginState.Success) loginState;

                if (success.user != null) {
                    SharedPrefsManager.getInstance(this).saveUser(
                            success.user.getId(),
                            success.user.getFullName(),
                            success.user.getRole()
                    );

                    Toast.makeText(this, "Добро пожаловать, " + success.user.getFullName() + "!",
                            Toast.LENGTH_SHORT).show();

                    startActivity(MainActivity.createIntent(this));
                    finish();
                }

            } else if (loginState instanceof LoginViewModel.LoginState.Error) {
                showLoading(false);
                LoginViewModel.LoginState.Error error =
                        (LoginViewModel.LoginState.Error) loginState;
                Toast.makeText(this, error.message, Toast.LENGTH_LONG).show();
                updateDebugInfo("Ошибка: " + error.message);
            }
        });
    }

    private void setupListeners() {
        btnLogin.setOnClickListener(v -> attemptLogin());

        findViewById(R.id.tv_app_title).setOnClickListener(v -> {
            if (tvDebugInfo != null) {
                if (tvDebugInfo.getVisibility() == View.GONE) {
                    tvDebugInfo.setVisibility(View.VISIBLE);
                    checkDatabaseStatus();
                } else {
                    tvDebugInfo.setVisibility(View.GONE);
                }
            }
        });
    }

    private void checkIfAlreadyLoggedIn() {
        if (SharedPrefsManager.getInstance(this).isLoggedIn()) {
            startActivity(MainActivity.createIntent(this));
            finish();
        }
    }

    private void attemptLogin() {
        etUsername.setError(null);
        etPassword.setError(null);

        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        Log.d(TAG, "Попытка входа: " + username);

        boolean cancel = false;
        View focusView = null;

        if (TextUtils.isEmpty(password)) {
            etPassword.setError(getString(R.string.error_field_required));
            focusView = etPassword;
            cancel = true;
        }

        if (TextUtils.isEmpty(username)) {
            etUsername.setError(getString(R.string.error_field_required));
            focusView = etUsername;
            cancel = true;
        }

        if (cancel) {
            focusView.requestFocus();
        } else {
            showLoading(true);
            updateDebugInfo("Проверка учетных данных...");
            loginViewModel.login(username, password);
        }
    }

    private void checkDatabaseStatus() {
        executorService.execute(() -> {
            try {
                AppDatabase db = AppDatabase.getInstance(this);

                // Просто получаем количество записей, не добавляя ничего
                int userCount = 0;
                int tableCount = 0;
                int menuCount = 0;

                try {
                    List<User> users = db.userDao().getAllUsers().getValue();
                    userCount = users != null ? users.size() : 0;
                } catch (Exception e) {
                    Log.e(TAG, "Ошибка при получении пользователей", e);
                }

                try {
                    List<Table> tables = db.tableDao().getAllTables().getValue();
                    tableCount = tables != null ? tables.size() : 0;
                } catch (Exception e) {
                    Log.e(TAG, "Ошибка при получении столов", e);
                }

                try {
                    List<MenuItem> menuItems = db.menuItemDao().getAllMenuItems().getValue();
                    menuCount = menuItems != null ? menuItems.size() : 0;
                } catch (Exception e) {
                    Log.e(TAG, "Ошибка при получении меню", e);
                }

                int finalUserCount = userCount;
                int finalTableCount = tableCount;
                int finalMenuCount = menuCount;

                runOnUiThread(() -> {
                    String status = String.format(
                            "Статус БД:\n👤 Пользователей: %d\n🪑 Столов: %d\n🍽️ Блюд: %d\n\n" +
                                    "Если данные дублируются, очистите базу в настройках приложения.",
                            finalUserCount, finalTableCount, finalMenuCount
                    );
                    updateDebugInfo(status);

                    Log.d(TAG, "Статус БД: users=" + finalUserCount +
                            ", tables=" + finalTableCount + ", menu=" + finalMenuCount);
                });

            } catch (Exception e) {
                Log.e(TAG, "Ошибка проверки статуса БД", e);
            }
        });
    }

    private void showLoading(boolean show) {
        if (progressBar != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        }
        if (btnLogin != null) {
            btnLogin.setEnabled(!show);
        }
        if (etUsername != null) {
            etUsername.setEnabled(!show);
        }
        if (etPassword != null) {
            etPassword.setEnabled(!show);
        }
    }

    private void updateDebugInfo(String info) {
        if (tvDebugInfo != null) {
            tvDebugInfo.setText(info);
        }
    }

    public static Intent createIntent(Context context) {
        return new Intent(context, LoginActivity.class);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }
}