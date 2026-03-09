package com.example.restworks.data;

import android.util.Log;

import com.example.restworks.data.dao.MenuItemDao;
import com.example.restworks.data.entity.MenuItem;
import com.example.restworks.data.entity.Table;
import com.example.restworks.data.entity.User;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DataGenerator {

    public static List<User> generateSampleUsers() {
        List<User> users = new ArrayList<>();

        // Администратор
        User admin = new User("admin", "admin123", "Администратор", "admin");
        admin.setId(1); // ID будет перезаписан базой, но для ясности оставим
        admin.setEmail("admin@restoworks.com");
        admin.setPhone("+7 (999) 123-45-67");
        users.add(admin);

        // Официанты
        User waiter1 = new User("ivan", "ivan123", "Иван Петров", "waiter");
        waiter1.setEmail("ivan@restoworks.com");
        waiter1.setPhone("+7 (999) 234-56-78");
        users.add(waiter1);

        User waiter2 = new User("elena", "elena123", "Елена Смирнова", "waiter");
        waiter2.setEmail("elena@restoworks.com");
        waiter2.setPhone("+7 (999) 345-67-89");
        users.add(waiter2);

        User waiter3 = new User("alexey", "alexey123", "Алексей Козлов", "waiter");
        waiter3.setEmail("alexey@restoworks.com");
        waiter3.setPhone("+7 (999) 456-78-90");
        users.add(waiter3);

        // Добавим еще одного для теста
        User waiter4 = new User("maria", "maria123", "Мария Иванова", "waiter");
        waiter4.setEmail("maria@restoworks.com");
        waiter4.setPhone("+7 (999) 567-89-01");
        users.add(waiter4);

        System.out.println("DataGenerator: создано " + users.size() + " пользователей");
        return users;
    }

    public static List<Table> generateSampleTables() {
        List<Table> tables = new ArrayList<>();

        // Все столы создаются со статусом "free" по умолчанию
        Table table1 = new Table(1, 4, 50, 50);
        table1.setStatus("free");  // Явно указываем свободный статус
        tables.add(table1);

        Table table2 = new Table(2, 2, 150, 50);
        table2.setStatus("free");
        tables.add(table2);

        Table table3 = new Table(3, 6, 250, 50);
        table3.setStatus("free");
        tables.add(table3);

        Table table4 = new Table(4, 4, 350, 50);
        table4.setStatus("free");
        tables.add(table4);

        Table table5 = new Table(5, 2, 50, 150);
        table5.setStatus("free");
        tables.add(table5);

        Table table6 = new Table(6, 4, 150, 150);
        table6.setStatus("free");
        tables.add(table6);

        Table table7 = new Table(7, 4, 250, 150);
        table7.setStatus("free");
        tables.add(table7);

        Table table8 = new Table(8, 2, 350, 150);
        table8.setStatus("free");
        tables.add(table8);

        return tables;
    }

    /**
     * ПРИНУДИТЕЛЬНОЕ добавление меню в базу данных
     */


    public static List<MenuItem> generateSampleMenu() {
        List<MenuItem> menuItems = new ArrayList<>();

        // Используем Set для отслеживания уникальных названий
        Set<String> itemNames = new HashSet<>();

        // Закуски
        addMenuItemIfUnique(menuItems, itemNames, "Цезарь с курицей", "Закуски", 450.0);
        addMenuItemIfUnique(menuItems, itemNames, "Греческий салат", "Закуски", 380.0);
        addMenuItemIfUnique(menuItems, itemNames, "Брускетта с томатами", "Закуски", 290.0);
        addMenuItemIfUnique(menuItems, itemNames, "Оливье", "Закуски", 320.0);
        addMenuItemIfUnique(menuItems, itemNames, "Селедка под шубой", "Закуски", 350.0);

        // Супы
        addMenuItemIfUnique(menuItems, itemNames, "Борщ", "Супы", 320.0);
        addMenuItemIfUnique(menuItems, itemNames, "Солянка", "Супы", 350.0);
        addMenuItemIfUnique(menuItems, itemNames, "Крем-суп грибной", "Супы", 340.0);
        addMenuItemIfUnique(menuItems, itemNames, "Уха", "Супы", 380.0);
        addMenuItemIfUnique(menuItems, itemNames, "Куриный суп", "Супы", 280.0);

        // Горячее
        addMenuItemIfUnique(menuItems, itemNames, "Стейк Рибай", "Горячее", 1200.0);
        addMenuItemIfUnique(menuItems, itemNames, "Куриная грудка", "Горячее", 550.0);
        addMenuItemIfUnique(menuItems, itemNames, "Лосось на гриле", "Горячее", 890.0);
        addMenuItemIfUnique(menuItems, itemNames, "Паста Карбонара", "Горячее", 480.0);
        addMenuItemIfUnique(menuItems, itemNames, "Свиная отбивная", "Горячее", 520.0);
        addMenuItemIfUnique(menuItems, itemNames, "Утка по-пекински", "Горячее", 950.0);

        // Напитки
        addMenuItemIfUnique(menuItems, itemNames, "Сок апельсиновый", "Напитки", 180.0);
        addMenuItemIfUnique(menuItems, itemNames, "Кофе", "Напитки", 150.0);
        addMenuItemIfUnique(menuItems, itemNames, "Чай", "Напитки", 120.0);
        addMenuItemIfUnique(menuItems, itemNames, "Лимонад", "Напитки", 220.0);
        addMenuItemIfUnique(menuItems, itemNames, "Морс", "Напитки", 200.0);
        addMenuItemIfUnique(menuItems, itemNames, "Кола", "Напитки", 150.0);

        // Десерты
        addMenuItemIfUnique(menuItems, itemNames, "Тирамису", "Десерты", 320.0);
        addMenuItemIfUnique(menuItems, itemNames, "Чизкейк", "Десерты", 290.0);
        addMenuItemIfUnique(menuItems, itemNames, "Шоколадный фондан", "Десерты", 350.0);
        addMenuItemIfUnique(menuItems, itemNames, "Наполеон", "Десерты", 280.0);
        addMenuItemIfUnique(menuItems, itemNames, "Панна котта", "Десерты", 260.0);

        return menuItems;
    }

    private static void addMenuItemIfUnique(List<MenuItem> items, Set<String> names,
                                            String name, String category, double price) {
        if (!names.contains(name)) {
            items.add(new MenuItem(name, category, price));
            names.add(name);
        }
    }
}