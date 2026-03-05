package com.example.restworks.data.entity;

import androidx.room.Embedded;
import androidx.room.Relation;
import java.util.List;

public class OrderWithItems {

    @Embedded
    public Order order;

    @Relation(
            parentColumn = "id",
            entityColumn = "order_id"
    )
    public List<OrderItem> items;

    public double getTotalAmount() {
        if (items == null) return 0;
        double total = 0;
        for (OrderItem item : items) {
            total += item.getTotalPrice();
        }
        return total;
    }

    public int getItemsCount() {
        return items != null ? items.size() : 0;
    }

    public int getTotalQuantity() {
        if (items == null) return 0;
        int total = 0;
        for (OrderItem item : items) {
            total += item.getQuantity();
        }
        return total;
    }
}