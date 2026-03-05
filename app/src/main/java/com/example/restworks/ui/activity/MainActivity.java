package com.example.restworks.ui.activity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.example.restworks.R;
import com.example.restworks.utils.SharedPrefsManager;

public class MainActivity extends AppCompatActivity {

    private NavController navController;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Проверка авторизации
        if (!SharedPrefsManager.getInstance(this).isLoggedIn()) {
            startActivity(LoginActivity.createIntent(this));
            finish();
            return;
        }

        initViews();
        setupNavigation();
    }

    private void initViews() {
        // Используем правильные ID из activity_main.xml
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();
        }
    }

    private void setupNavigation() {
        NavigationUI.setupWithNavController(bottomNavigationView, navController);
    }

    // Статический метод для создания Intent
    public static Intent createIntent(Context context) {
        return new Intent(context, MainActivity.class);
    }
}