package com.example.restworks;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.example.restworks.R;
import com.example.restworks.ui.activity.LoginActivity;
import com.example.restworks.utils.SharedPrefsManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class MainActivity extends AppCompatActivity {

    private NavController navController;
    private BottomNavigationView bottomNavigationView;
    private Toolbar toolbar;
    private AppBarConfiguration appBarConfiguration;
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
        setupNavigation();
        setupToolbar();
    }

    private void setupAdminMenuItem() {
        String userRole = prefsManager.getUserRole();

        // Находим пункт меню админ-панели в BottomNavigationView
        Menu menu = bottomNavigationView.getMenu();
        MenuItem adminItem = menu.findItem(R.id.adminFragment);

        if (adminItem != null) {
            if ("admin".equals(userRole)) {
                // Показываем для администратора
                adminItem.setVisible(true);
                Log.d("ADMIN", "Пункт админ-меню показан");
            } else {
                // Скрываем для обычных пользователей
                adminItem.setVisible(false);
                Log.d("ADMIN", "Пункт админ-меню скрыт");
            }
        }
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        setSupportActionBar(toolbar);

        // Получаем NavController из NavHostFragment
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);

        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();
        }

        // Сразу настраиваем видимость админ-меню
        setupAdminMenuItem();
    }

    private void setupToolbar() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
            getSupportActionBar().setHomeButtonEnabled(false);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Обновляем видимость админ-меню при возвращении на экран
        setupAdminMenuItem();
    }

    private void setupNavigation() {
        if (navController == null) return;

        // Настраиваем AppBarConfiguration
        appBarConfiguration = new AppBarConfiguration.Builder(
                R.id.tableMapFragment,
                R.id.orderListFragment,
                R.id.menuFragment,
                R.id.statisticsFragment,
                R.id.adminFragment
        ).build();

        // Подключаем ActionBar к навигации
        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);

        // Вместо простого setupWithNavController, добавляем слушатель с проверкой
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            // Проверяем доступ к админ-панели
            if (itemId == R.id.adminFragment) {
                String userRole = prefsManager.getUserRole();
                if (userRole == null || !"admin".equals(userRole)) {
                    Toast.makeText(this, "Доступ запрещен. Только для администраторов.", Toast.LENGTH_LONG).show();
                    return false; // Не переходим
                }
            }

            // Для остальных пунктов просто переходим
            return NavigationUI.onNavDestinationSelected(item, navController);
        });

        // Слушаем изменения навигации
        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            Log.d("NAVIGATION", "Текущий фрагмент: " + destination.getLabel());

            // Обновляем выбранный элемент в BottomNavigationView
            if (destination.getId() == R.id.tableMapFragment ||
                    destination.getId() == R.id.orderListFragment ||
                    destination.getId() == R.id.menuFragment ||
                    destination.getId() == R.id.statisticsFragment ||
                    destination.getId() == R.id.adminFragment) {

                bottomNavigationView.setSelectedItemId(destination.getId());
            }

            // Обновляем видимость BottomNavigationView
            if (destination.getId() == R.id.orderFragment ||
                    destination.getId() == R.id.paymentFragment ||
                    destination.getId() == R.id.adminFragment) {
                bottomNavigationView.setVisibility(View.GONE);
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                }
            } else {
                bottomNavigationView.setVisibility(View.VISIBLE);
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setDisplayHomeAsUpEnabled(false);
                }
            }

            // Обновляем заголовок
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle(destination.getLabel());
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);

        MenuItem userItem = menu.findItem(R.id.action_user);

        String userName = prefsManager.getUserName();
        String userRole = prefsManager.getUserRole();

        if (userItem != null && userName != null) {
            userItem.setTitle(userName);
        }

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_logout) {
            showLogoutDialog();
            return true;
        } else if (id == R.id.action_profile) {
            showUserProfile();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void showUserProfile() {
        String userName = prefsManager.getUserName();
        String userRole = prefsManager.getUserRole();
        int userId = prefsManager.getUserId();

        String roleDisplay = "admin".equals(userRole) ? "Администратор" : "Официант";

        @SuppressLint("DefaultLocale") String message = String.format(
                "👤 Имя: %s\n" +
                        "🔑 Роль: %s\n" +
                        "🆔 ID: %d",
                userName != null ? userName : "Неизвестно",
                roleDisplay,
                userId
        );

        new MaterialAlertDialogBuilder(this)
                .setTitle("Профиль пользователя")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        return NavigationUI.navigateUp(navController, appBarConfiguration) || super.onSupportNavigateUp();
    }

    private void showLogoutDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Выход")
                .setMessage("Вы уверены, что хотите выйти?")
                .setPositiveButton("Выйти", (dialog, which) -> {
                    prefsManager.clearUser();
                    startActivity(LoginActivity.createIntent(this));
                    finish();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    public static Intent createIntent(Context context) {
        return new Intent(context, MainActivity.class);
    }
}