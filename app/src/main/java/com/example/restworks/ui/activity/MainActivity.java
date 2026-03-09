package com.example.restworks.ui.activity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.example.restworks.R;
import com.example.restworks.utils.SharedPrefsManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class MainActivity extends AppCompatActivity {

    private NavController navController;
    private BottomNavigationView bottomNavigationView;
    private Toolbar toolbar;
    private SharedPrefsManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefsManager = SharedPrefsManager.getInstance(this);

        // Проверка авторизации
        if (!prefsManager.isLoggedIn()) {
            startActivity(LoginActivity.createIntent(this));
            finish();
            return;
        }

        initViews();
        setupToolbar();
        setupNavigation();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();
        }
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("RestoWorks");
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
        }
    }

    private void setupNavigation() {
        NavigationUI.setupWithNavController(bottomNavigationView, navController);

        // Обновляем заголовок при смене фрагмента
        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle(destination.getLabel());
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Инфлейтим меню с кнопкой выхода
        getMenuInflater().inflate(R.menu.main_menu, menu);

        // Можно добавить имя пользователя в меню
        MenuItem userItem = menu.findItem(R.id.action_user);
        if (userItem != null) {
            String userName = prefsManager.getUserName();
            userItem.setTitle(userName != null ? userName : "Пользователь");
        }

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_logout) {
            showLogoutConfirmationDialog();
            return true;
        } else if (id == R.id.action_profile) {
            // Показать профиль пользователя
            showUserProfile();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void showLogoutConfirmationDialog() {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this);
        builder.setTitle(R.string.confirm_logout)
                .setMessage("Вы уверены, что хотите выйти из аккаунта?")
                .setPositiveButton("Выйти", (dialog, which) -> logout())
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void logout() {
        // Очищаем данные пользователя
        prefsManager.clearUser();

        // Показываем сообщение
        // Toast.makeText(this, "Вы вышли из аккаунта", Toast.LENGTH_SHORT).show();

        // Переходим на экран логина
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void showUserProfile() {
        String userInfo = String.format("Имя: %s\nРоль: %s\nID: %d",
                prefsManager.getUserName(),
                prefsManager.getUserRole(),
                prefsManager.getUserId());

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this);
        builder.setTitle("Профиль пользователя")
                .setMessage(userInfo)
                .setPositiveButton("OK", null)
                .show();
    }

    // Статический метод для создания Intent
    public static Intent createIntent(Context context) {
        return new Intent(context, MainActivity.class);
    }
}