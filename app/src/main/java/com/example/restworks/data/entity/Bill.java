package com.example.restworks.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;
import androidx.room.Ignore;
import java.util.Date;

@Entity(tableName = "bills")
public class Bill {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    private int id;

    @ColumnInfo(name = "order_id")
    private int orderId;

    @ColumnInfo(name = "total_amount")
    private double totalAmount;

    @ColumnInfo(name = "discount")
    private double discount;

    @ColumnInfo(name = "final_amount")
    private double finalAmount;

    @ColumnInfo(name = "payment_method")
    private String paymentMethod; // "cash", "card", "split"

    @ColumnInfo(name = "payment_status")
    private String paymentStatus; // "pending", "paid", "refunded"

    @ColumnInfo(name = "paid_at")
    private Date paidAt;

    @ColumnInfo(name = "waiter_id")
    private int waiterId;

    @ColumnInfo(name = "notes")
    private String notes;

    @ColumnInfo(name = "created_at")
    private Date createdAt;

    @ColumnInfo(name = "updated_at")
    private Date updatedAt;

    // Конструктор по умолчанию (обязателен для Room)
    public Bill() {
        this.paymentStatus = "pending";
        this.discount = 0.0;
        this.createdAt = new Date();
        this.updatedAt = new Date();
    }

    // Конструктор с основными полями
    @Ignore
    public Bill(int orderId, double totalAmount, int waiterId) {
        this.orderId = orderId;
        this.totalAmount = totalAmount;
        this.waiterId = waiterId;
        this.paymentStatus = "pending";
        this.discount = 0.0;
        this.finalAmount = totalAmount;
        this.createdAt = new Date();
        this.updatedAt = new Date();
    }

    // Полный конструктор
    @Ignore
    public Bill(int orderId, double totalAmount, double discount, int waiterId, String notes) {
        this.orderId = orderId;
        this.totalAmount = totalAmount;
        this.discount = discount;
        this.waiterId = waiterId;
        this.notes = notes;
        this.paymentStatus = "pending";
        calculateFinalAmount();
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

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
        calculateFinalAmount();
    }

    public double getDiscount() {
        return discount;
    }

    public void setDiscount(double discount) {
        this.discount = discount;
        calculateFinalAmount();
    }

    public double getFinalAmount() {
        return finalAmount;
    }

    public void setFinalAmount(double finalAmount) {
        this.finalAmount = finalAmount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public Date getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(Date paidAt) {
        this.paidAt = paidAt;
    }

    public int getWaiterId() {
        return waiterId;
    }

    public void setWaiterId(int waiterId) {
        this.waiterId = waiterId;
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

    // Вспомогательные методы
    private void calculateFinalAmount() {
        this.finalAmount = totalAmount - discount;
        if (finalAmount < 0) {
            this.finalAmount = 0;
        }
    }

    public void applyDiscount(double discount) {
        this.discount = discount;
        calculateFinalAmount();
        this.updatedAt = new Date();
    }

    public void markAsPaid(String paymentMethod) {
        this.paymentMethod = paymentMethod;
        this.paymentStatus = "paid";
        this.paidAt = new Date();
        this.updatedAt = new Date();
    }

    public void markAsRefunded() {
        this.paymentStatus = "refunded";
        this.updatedAt = new Date();
    }

    public boolean isPaid() {
        return "paid".equals(paymentStatus);
    }

    public boolean isPending() {
        return "pending".equals(paymentStatus);
    }

    @Override
    public String toString() {
        return "Bill #" + id + " - Order: " + orderId +
                ", Amount: " + finalAmount + " (" + paymentStatus + ")";
    }
}