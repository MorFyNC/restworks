package com.example.restworks.data.entity;

import android.util.Log;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;
import androidx.room.Ignore;
import java.util.Date;
import java.util.List;

@Entity(tableName = "orders")
public class Order {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    private int id;

    @ColumnInfo(name = "table_id")
    private int tableId;

    @ColumnInfo(name = "table_number")
    private int tableNumber;

    @ColumnInfo(name = "waiter_id")
    private int waiterId;

    @ColumnInfo(name = "waiter_name")
    private String waiterName;

    @ColumnInfo(name = "customer_name")
    private String customerName;

    @ColumnInfo(name = "status")
    private String status; // "active", "closed", "draft", "cancelled"

    @ColumnInfo(name = "total_amount")
    private double totalAmount;

    @ColumnInfo(name = "notes")
    private String notes;

    @ColumnInfo(name = "created_at")
    private Date createdAt;

    @ColumnInfo(name = "updated_at")
    private Date updatedAt;

    @Ignore
    private List<OrderItem> items; // Не сохраняется в БД, используется для связей

    // Конструктор по умолчанию (обязателен для Room)
    public Order() {
        this.status = "active";
        this.totalAmount = 0.0;
        this.createdAt = new Date();
        this.updatedAt = new Date();
    }

    // Конструктор с основными полями
    @Ignore
    public Order(int tableId, int tableNumber, int waiterId, String waiterName) {
        this.tableId = tableId;
        this.tableNumber = tableNumber;
        this.waiterId = waiterId;
        this.waiterName = waiterName;
        this.status = "active";
        this.totalAmount = 0.0;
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

    public int getTableId() {
        return tableId;
    }

    public void setTableId(int tableId) {
        this.tableId = tableId;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(int tableNumber) {
        this.tableNumber = tableNumber;
    }

    public int getWaiterId() {
        return waiterId;
    }

    public void setWaiterId(int waiterId) {
        this.waiterId = waiterId;
    }

    public String getWaiterName() {
        return waiterName;
    }

    public void setWaiterName(String waiterName) {
        this.waiterName = waiterName;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
        this.updatedAt = new Date();
    }

    public double getTotalAmount() {
        // Если сумма уже установлена, возвращаем её
        if (totalAmount > 0) {
            return totalAmount;
        }

        // Иначе вычисляем из позиций
        if (items != null && !items.isEmpty()) {
            double total = 0.0;
            for (OrderItem item : items) {
                total += item.getTotalPrice();
            }
            return total;
        }
        return 0.0;
    }

    // Сеттер для totalAmount
    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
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

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
        recalculateTotal();
    }

    public void recalculateTotal() {
        if (items != null && !items.isEmpty()) {
            double total = 0.0;
            for (OrderItem item : items) {
                total += item.getTotalPrice();
            }
            this.totalAmount = total;
            Log.d("Order", "Пересчитана сумма: " + total + " из " + items.size() + " позиций");
        } else {
            this.totalAmount = 0.0;
            Log.d("Order", "Нет позиций, сумма = 0");
        }
    }
    public void addItem(OrderItem item) {
        if (items != null) {
            items.add(item);
            recalculateTotal();
        }
    }

    public void removeItem(OrderItem item) {
        if (items != null) {
            items.remove(item);
            recalculateTotal();
        }
    }

    public boolean isActive() {
        return "active".equals(status);
    }

    public boolean isDraft() {
        return "draft".equals(status);
    }

    public boolean isClosed() {
        return "closed".equals(status);
    }

    public String getStatusDisplay() {
        switch (status) {
            case "active": return "Активный";
            case "draft": return "Черновик";
            case "closed": return "Закрыт";
            case "cancelled": return "Отменен";
            default: return "Неизвестно";
        }
    }

    @Override
    public String toString() {
        return "Заказ #" + id + " - Стол " + tableNumber +
                " (" + getStatusDisplay() + ")";
    }
}