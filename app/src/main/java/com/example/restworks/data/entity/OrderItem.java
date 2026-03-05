package com.example.restworks.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.Ignore;

@Entity(tableName = "order_items",
        foreignKeys = {
                @ForeignKey(entity = Order.class,
                        parentColumns = "id",
                        childColumns = "order_id",
                        onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = MenuItem.class,
                        parentColumns = "id",
                        childColumns = "menu_item_id",
                        onDelete = ForeignKey.CASCADE)
        },
        indices = {
                @Index(value = "order_id"),
                @Index(value = "menu_item_id"),
                @Index(value = {"order_id", "menu_item_id"}, unique = true)
        })
public class OrderItem {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    private int id;

    @ColumnInfo(name = "order_id")
    private int orderId;

    @ColumnInfo(name = "menu_item_id")
    private int menuItemId;

    @ColumnInfo(name = "menu_item_name")
    private String menuItemName;

    @ColumnInfo(name = "quantity")
    private int quantity;

    @ColumnInfo(name = "price")
    private double price;

    @ColumnInfo(name = "notes")
    private String notes;

    // Конструктор по умолчанию
    public OrderItem() {
        this.quantity = 1;
    }

    // Конструктор с основными полями
    @Ignore
    public OrderItem(int menuItemId, String menuItemName, double price) {
        this.menuItemId = menuItemId;
        this.menuItemName = menuItemName;
        this.price = price;
        this.quantity = 1;
    }

    // Геттеры и сеттеры
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getMenuItemId() {
        return menuItemId;
    }

    public void setMenuItemId(int menuItemId) {
        this.menuItemId = menuItemId;
    }

    public String getMenuItemName() {
        return menuItemName;
    }

    public void setMenuItemName(String menuItemName) {
        this.menuItemName = menuItemName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    // Вспомогательные методы
    public double getTotalPrice() {
        return quantity * price;
    }

    public String getFormattedPrice() {
        return String.format("%.2f руб.", price);
    }

    public String getFormattedTotalPrice() {
        return String.format("%.2f руб.", getTotalPrice());
    }

    @Override
    public String toString() {
        return quantity + " x " + menuItemName + " = " + getFormattedTotalPrice();
    }
}