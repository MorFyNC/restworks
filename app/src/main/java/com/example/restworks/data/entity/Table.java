package com.example.restworks.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;
import androidx.room.Ignore;
import java.util.Date;

@Entity(tableName = "tables")
public class Table {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    private int id;

    @ColumnInfo(name = "number")
    private int number;

    @ColumnInfo(name = "capacity")
    private int capacity;

    @ColumnInfo(name = "status")
    private String status; // "free", "occupied", "reserved"

    @ColumnInfo(name = "x")
    private int x; // координата X на карте зала

    @ColumnInfo(name = "y")
    private int y; // координата Y на карте зала

    @ColumnInfo(name = "shape")
    private String shape; // "circle", "square", "rectangle" - форма стола на карте

    @ColumnInfo(name = "width")
    private int width; // ширина стола на карте (для прямоугольника)

    @ColumnInfo(name = "height")
    private int height; // высота стола на карте (для прямоугольника)

    @ColumnInfo(name = "description")
    private String description; // описание стола (например, "у окна", "VIP")

    @ColumnInfo(name = "min_guests")
    private int minGuests; // минимальное количество гостей

    @ColumnInfo(name = "max_guests")
    private int maxGuests; // максимальное количество гостей

    @ColumnInfo(name = "is_active")
    private boolean isActive; // активен ли стол

    @ColumnInfo(name = "created_at")
    private Date createdAt;

    @ColumnInfo(name = "updated_at")
    private Date updatedAt;

    // Конструктор по умолчанию (обязателен для Room)
    public Table() {
        this.status = "free";
        this.shape = "square";
        this.width = 80;
        this.height = 60;
        this.isActive = true;
        this.minGuests = 1;
        this.maxGuests = this.capacity;
        this.createdAt = new Date();
        this.updatedAt = new Date();
    }

    // Конструктор с основными полями
    @Ignore
    public Table(int number, int capacity, int x, int y) {
        this.number = number;
        this.capacity = capacity;
        this.status = "free";
        this.x = x;
        this.y = y;
        this.shape = "square";
        this.width = 80;
        this.height = 60;
        this.isActive = true;
        this.minGuests = 1;
        this.maxGuests = capacity;
        this.createdAt = new Date();
        this.updatedAt = new Date();
    }

    // Полный конструктор
    @Ignore
    public Table(int number, int capacity, int x, int y, String shape, int width, int height, String description) {
        this.number = number;
        this.capacity = capacity;
        this.status = "free";
        this.x = x;
        this.y = y;
        this.shape = shape;
        this.width = width;
        this.height = height;
        this.description = description;
        this.isActive = true;
        this.minGuests = 1;
        this.maxGuests = capacity;
        this.createdAt = new Date();
        this.updatedAt = new Date();
    }

    // Геттеры и сеттеры
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
        this.maxGuests = capacity;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
        this.updatedAt = new Date();
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public String getShape() {
        return shape;
    }

    public void setShape(String shape) {
        this.shape = shape;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getMinGuests() {
        return minGuests;
    }

    public void setMinGuests(int minGuests) {
        this.minGuests = minGuests;
    }

    public int getMaxGuests() {
        return maxGuests;
    }

    public void setMaxGuests(int maxGuests) {
        this.maxGuests = maxGuests;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Вспомогательные методы
    public boolean isFree() {
        return "free".equals(status);
    }

    public boolean isOccupied() {
        return "occupied".equals(status);
    }

    public boolean isReserved() {
        return "reserved".equals(status);
    }

    public String getStatusDisplay() {
        switch (status) {
            case "free": return "Свободен";
            case "occupied": return "Занят";
            case "reserved": return "Забронирован";
            default: return "Неизвестно";
        }
    }

    public int getStatusColor() {
        switch (status) {
            case "free": return android.R.color.holo_green_light;
            case "occupied": return android.R.color.holo_red_light;
            case "reserved": return android.R.color.holo_orange_light;
            default: return android.R.color.darker_gray;
        }
    }

    public boolean canAccommodate(int guests) {
        return guests >= minGuests && guests <= maxGuests;
    }

    public String getFormattedCapacity() {
        if (minGuests == maxGuests) {
            return minGuests + " мест";
        } else {
            return minGuests + "-" + maxGuests + " мест";
        }
    }

    @Override
    public String toString() {
        return "Стол №" + number + " (" + getFormattedCapacity() + ") - " + getStatusDisplay();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Table table = (Table) obj;
        return id == table.id;
    }

    @Override
    public int hashCode() {
        return id;
    }
}