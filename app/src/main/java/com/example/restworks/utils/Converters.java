package com.example.restworks.utils;

import androidx.room.TypeConverter;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Конвертеры типов для Room Database
 * Позволяют хранить сложные типы данных в базе SQLite
 */
public class Converters {

    private static final String DATE_FORMAT_ISO = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";
    private static final String DATE_FORMAT_SIMPLE = "yyyy-MM-dd HH:mm:ss";
    private static final TimeZone UTC_TIME_ZONE = TimeZone.getTimeZone("UTC");

    // ============= КОНВЕРТЕРЫ ДЛЯ DATE =============

    /**
     * Конвертирует Date в Long (timestamp) для хранения в базе
     */
    @TypeConverter
    public static Long dateToTimestamp(Date date) {
        return date == null ? null : date.getTime();
    }

    /**
     * Конвертирует Long (timestamp) обратно в Date
     */
    @TypeConverter
    public static Date fromTimestamp(Long timestamp) {
        return timestamp == null ? null : new Date(timestamp);
    }

    /**
     * Конвертирует Date в String (ISO формат)
     */
    @TypeConverter
    public static String dateToString(Date date) {
        if (date == null) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT_ISO, Locale.getDefault());
        sdf.setTimeZone(UTC_TIME_ZONE);
        return sdf.format(date);
    }

    /**
     * Конвертирует String (ISO формат) обратно в Date
     */
    @TypeConverter
    public static Date fromString(String dateString) {
        if (dateString == null || dateString.isEmpty()) {
            return null;
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT_ISO, Locale.getDefault());
            sdf.setTimeZone(UTC_TIME_ZONE);
            return sdf.parse(dateString);
        } catch (ParseException e) {
            // Пробуем другой формат
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT_SIMPLE, Locale.getDefault());
                return sdf.parse(dateString);
            } catch (ParseException ex) {
                ex.printStackTrace();
                return null;
            }
        }
    }

    // ============= КОНВЕРТЕРЫ ДЛЯ BOOLEAN =============

    /**
     * Конвертирует boolean в int для хранения в SQLite
     * (SQLite не имеет нативного типа boolean)
     */
    @TypeConverter
    public static int booleanToInt(Boolean value) {
        return value == null ? 0 : (value ? 1 : 0);
    }

    /**
     * Конвертирует int обратно в boolean
     */
    @TypeConverter
    public static Boolean fromInt(int value) {
        return value == 1;
    }

    // ============= КОНВЕРТЕРЫ ДЛЯ ENUM =============

    /**
     * Конвертирует String в Enum для статуса стола
     */
    @TypeConverter
    public static TableStatus stringToTableStatus(String value) {
        if (value == null) {
            return TableStatus.FREE;
        }
        try {
            return TableStatus.valueOf(value);
        } catch (IllegalArgumentException e) {
            return TableStatus.FREE;
        }
    }

    /**
     * Конвертирует Enum в String
     */
    @TypeConverter
    public static String tableStatusToString(TableStatus status) {
        return status == null ? TableStatus.FREE.name() : status.name();
    }

    /**
     * Конвертирует String в Enum для статуса заказа
     */
    @TypeConverter
    public static OrderStatus stringToOrderStatus(String value) {
        if (value == null) {
            return OrderStatus.DRAFT;
        }
        try {
            return OrderStatus.valueOf(value);
        } catch (IllegalArgumentException e) {
            return OrderStatus.DRAFT;
        }
    }

    /**
     * Конвертирует Enum в String для статуса заказа
     */
    @TypeConverter
    public static String orderStatusToString(OrderStatus status) {
        return status == null ? OrderStatus.DRAFT.name() : status.name();
    }

    /**
     * Конвертирует String в Enum для статуса оплаты
     */
    @TypeConverter
    public static PaymentStatus stringToPaymentStatus(String value) {
        if (value == null) {
            return PaymentStatus.PENDING;
        }
        try {
            return PaymentStatus.valueOf(value);
        } catch (IllegalArgumentException e) {
            return PaymentStatus.PENDING;
        }
    }

    /**
     * Конвертирует Enum в String для статуса оплаты
     */
    @TypeConverter
    public static String paymentStatusToString(PaymentStatus status) {
        return status == null ? PaymentStatus.PENDING.name() : status.name();
    }

    /**
     * Конвертирует String в Enum для роли пользователя
     */
    @TypeConverter
    public static UserRole stringToUserRole(String value) {
        if (value == null) {
            return UserRole.WAITER;
        }
        try {
            return UserRole.valueOf(value);
        } catch (IllegalArgumentException e) {
            return UserRole.WAITER;
        }
    }

    /**
     * Конвертирует Enum в String для роли пользователя
     */
    @TypeConverter
    public static String userRoleToString(UserRole role) {
        return role == null ? UserRole.WAITER.name() : role.name();
    }

    // ============= КОНВЕРТЕРЫ ДЛЯ СПИСКОВ =============

    /**
     * Конвертирует List<Integer> в String для хранения в базе
     */
    @TypeConverter
    public static String integerListToString(List<Integer> list) {
        if (list == null || list.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (Integer i : list) {
            if (sb.length() > 0) {
                sb.append(",");
            }
            sb.append(i);
        }
        return sb.toString();
    }

    /**
     * Конвертирует String обратно в List<Integer>
     */
    @TypeConverter
    public static List<Integer> stringToIntegerList(String data) {
        List<Integer> list = new ArrayList<>();
        if (data == null || data.isEmpty()) {
            return list;
        }
        String[] items = data.split(",");
        for (String item : items) {
            try {
                list.add(Integer.parseInt(item.trim()));
            } catch (NumberFormatException e) {
                // Игнорируем нечисловые значения
            }
        }
        return list;
    }

    /**
     * Конвертирует List<String> в String для хранения в базе
     */
    @TypeConverter
    public static String stringListToString(List<String> list) {
        if (list == null || list.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (String s : list) {
            if (sb.length() > 0) {
                sb.append("|");
            }
            // Экранируем разделитель, если он есть в строке
            sb.append(s.replace("|", "\\|"));
        }
        return sb.toString();
    }

    /**
     * Конвертирует String обратно в List<String>
     */
    @TypeConverter
    public static List<String> stringToStringList(String data) {
        List<String> list = new ArrayList<>();
        if (data == null || data.isEmpty()) {
            return list;
        }
        // Разделяем с учетом экранирования
        String[] items = data.split("(?<!\\\\)\\|");
        for (String item : items) {
            // Убираем экранирование
            list.add(item.replace("\\|", "|"));
        }
        return list;
    }

    // ============= ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ =============

    /**
     * Получить текущую дату в UTC
     */
    public static Date getCurrentUtcDate() {
        return new Date();
    }

    /**
     * Форматировать дату для отображения
     */
    public static String formatDateForDisplay(Date date) {
        if (date == null) {
            return "";
        }
        DateFormat displayFormat = DateFormat.getDateTimeInstance(
                DateFormat.MEDIUM,
                DateFormat.SHORT,
                Locale.getDefault()
        );
        return displayFormat.format(date);
    }

    /**
     * Форматировать дату для отображения только даты
     */
    public static String formatDateOnly(Date date) {
        if (date == null) {
            return "";
        }
        DateFormat displayFormat = DateFormat.getDateInstance(
                DateFormat.MEDIUM,
                Locale.getDefault()
        );
        return displayFormat.format(date);
    }

    /**
     * Форматировать дату для отображения только времени
     */
    public static String formatTimeOnly(Date date) {
        if (date == null) {
            return "";
        }
        DateFormat displayFormat = DateFormat.getTimeInstance(
                DateFormat.SHORT,
                Locale.getDefault()
        );
        return displayFormat.format(date);
    }

    // ============= ENUM КЛАССЫ =============

    /**
     * Статусы столов
     */
    public enum TableStatus {
        FREE("Свободен"),
        OCCUPIED("Занят"),
        RESERVED("Забронирован");

        private final String displayName;

        TableStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Статусы заказов
     */
    public enum OrderStatus {
        DRAFT("Черновик"),
        ACTIVE("Активный"),
        CLOSED("Закрыт"),
        CANCELLED("Отменен");

        private final String displayName;

        OrderStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Статусы оплаты
     */
    public enum PaymentStatus {
        PENDING("Ожидает оплаты"),
        PAID("Оплачен"),
        REFUNDED("Возврат");

        private final String displayName;

        PaymentStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Роли пользователей
     */
    public enum UserRole {
        WAITER("Официант"),
        ADMIN("Администратор");

        private final String displayName;

        UserRole(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Методы оплаты
     */
    public enum PaymentMethod {
        CASH("Наличные"),
        CARD("Банковская карта"),
        SPLIT("Раздельный счет");

        private final String displayName;

        PaymentMethod(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }
}