package com.example.restworks.data;

import android.content.Context;
import android.util.Log;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import com.example.restworks.data.dao.*;
import com.example.restworks.data.entity.*;
import com.example.restworks.utils.Converters;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {
        User.class,
        Table.class,
        MenuItem.class,
        Order.class,
        OrderItem.class,
        Bill.class
}, version = 1, exportSchema = false)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {

    public abstract UserDao userDao();
    public abstract TableDao tableDao();
    public abstract MenuItemDao menuItemDao();
    public abstract OrderDao orderDao();
    public abstract OrderItemDao orderItemDao();
    public abstract BillDao billDao();

    private static volatile AppDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    private static final String TAG = "AppDatabase";
    private static boolean isInitialized = false;

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "restoworks_database"
                            )
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    /**
     * Инициализация базы данных тестовыми данными (только один раз за жизнь приложения)
     */
    public static synchronized void initializeDatabase(Context context) {
        // Если уже инициализировали в этой сессии, пропускаем
        if (isInitialized) {
            Log.d(TAG, "База данных уже инициализирована в этой сессии");
            return;
        }

        databaseWriteExecutor.execute(() -> {
            AppDatabase db = getInstance(context);

            Log.d(TAG, "Проверка наличия данных в базе...");

            try {
                // Проверяем наличие пользователей
                List<User> users = db.userDao().getAllUsers().getValue();
                int userCount = users != null ? users.size() : 0;

                Log.d(TAG, "Найдено пользователей: " + userCount);

                // Если пользователей нет - заполняем тестовыми данными
                if (userCount == 0) {
                    Log.d(TAG, "База данных пуста, заполняем тестовыми данными...");

                    // Добавляем тестовых пользователей
                    List<User> sampleUsers = DataGenerator.generateSampleUsers();
                    if (sampleUsers != null && !sampleUsers.isEmpty()) {
                        for (User user : sampleUsers) {
                            long id = db.userDao().insert(user);
                            Log.d(TAG, "Добавлен пользователь: " + user.getUsername() + " с ID: " + id);
                        }
                    }

                    // Добавляем тестовые столы
                    List<Table> sampleTables = DataGenerator.generateSampleTables();
                    if (sampleTables != null && !sampleTables.isEmpty()) {
                        for (Table table : sampleTables) {
                            long id = db.tableDao().insert(table);
                            Log.d(TAG, "Добавлен стол: №" + table.getNumber() + " с ID: " + id);
                        }
                    }

                    // Добавляем тестовое меню
                    List<MenuItem> sampleMenu = DataGenerator.generateSampleMenu();
                    if (sampleMenu != null && !sampleMenu.isEmpty()) {
                        for (MenuItem item : sampleMenu) {
                            long id = db.menuItemDao().insert(item);
                            Log.d(TAG, "Добавлено блюдо: " + item.getName() + " с ID: " + id);
                        }
                    }

                    Log.d(TAG, "Заполнение базы данных завершено");
                } else {
                    Log.d(TAG, "База данных уже содержит данные, пропускаем инициализацию");
                }

                // Помечаем, что инициализация выполнена
                isInitialized = true;

            } catch (Exception e) {
                Log.e(TAG, "Ошибка при инициализации базы данных", e);
            }
        });
    }

    /**
     * Очистка базы данных (только для отладки!)
     */
    public static void clearDatabase(Context context) {
        databaseWriteExecutor.execute(() -> {
            AppDatabase db = getInstance(context);

            Log.d(TAG, "Очистка базы данных...");

            db.userDao().deleteAll();
            db.tableDao().deleteAll();
            db.menuItemDao().deleteAll();
            db.orderDao().deleteAll();
            db.orderItemDao().deleteAll();
            db.billDao().deleteAll();

            Log.d(TAG, "База данных очищена");

            // Сбрасываем флаг инициализации
            isInitialized = false;
        });
    }
}