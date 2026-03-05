package com.example.restworks.utils;

public class Constants {
    // Роли пользователей
    public static final String ROLE_WAITER = "waiter";
    public static final String ROLE_ADMIN = "admin";

    // Статусы столов
    public static final String TABLE_FREE = "free";
    public static final String TABLE_OCCUPIED = "occupied";
    public static final String TABLE_RESERVED = "reserved";

    // Статусы заказов
    public static final String ORDER_DRAFT = "draft";
    public static final String ORDER_ACTIVE = "active";
    public static final String ORDER_CLOSED = "closed";

    // Статусы оплаты
    public static final String PAYMENT_PENDING = "pending";
    public static final String PAYMENT_PAID = "paid";

    // Методы оплаты
    public static final String PAYMENT_CASH = "cash";
    public static final String PAYMENT_CARD = "card";
    public static final String PAYMENT_SPLIT = "split";

    // Категории меню
    public static final String[] MENU_CATEGORIES = {
            "Закуски", "Супы", "Горячее", "Напитки", "Десерты", "Другое"
    };

    // Shared Preferences
    public static final String PREF_NAME = "restoworks_prefs";
    public static final String PREF_USER_ID = "user_id";
    public static final String PREF_USER_NAME = "user_name";
    public static final String PREF_USER_ROLE = "user_role";
}