package com.example.restworks.data;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import com.example.restworks.data.dao.*;
import com.example.restworks.data.entity.*;
import com.example.restworks.utils.Converters;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {
        User.class,
        Table.class,      // Добавляем Table
        MenuItem.class,
        Order.class,
        OrderItem.class,
        Bill.class
}, version = 1, exportSchema = false)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {

    public abstract UserDao userDao();
    public abstract TableDao tableDao();        // Добавляем TableDao
    public abstract MenuItemDao menuItemDao();
    public abstract OrderDao orderDao();
    public abstract OrderItemDao orderItemDao();
    public abstract BillDao billDao();

    private static volatile AppDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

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

    // Метод для заполнения базы тестовыми данными при первом запуске
    public static void populateDatabase(Context context) {
        databaseWriteExecutor.execute(() -> {
            AppDatabase db = getInstance(context);

            // Проверяем, пуста ли база (упрощенно)
            if (db.userDao().getAllUsers().getValue() == null ||
                    db.userDao().getAllUsers().getValue().isEmpty()) {


            }
        });
    }
}