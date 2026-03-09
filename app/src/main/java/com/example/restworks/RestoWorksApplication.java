package com.example.restworks;

import android.app.Application;
import android.util.Log;
import com.example.restworks.data.AppDatabase;

public class RestoWorksApplication extends Application {

    private static final String TAG = "RestoWorksApplication";

    @Override
    public void onCreate() {
        super.onCreate();

        Log.d(TAG, "Приложение запущено, инициализация базы данных...");

        // Инициализируем базу данных ТОЛЬКО ОДИН РАЗ при первом запуске
        AppDatabase.initializeDatabase(this);

        Log.d(TAG, "Инициализация базы данных завершена");
    }
}