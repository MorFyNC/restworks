package com.example.restworks.ui.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.restworks.data.entity.Order;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class OrderListViewModel extends AndroidViewModel {

    private MutableLiveData<List<Order>> ordersLiveData = new MutableLiveData<>();
    private List<Order> orderList = new ArrayList<>();

    public OrderListViewModel(@NonNull Application application) {
        super(application);
        loadSampleData();
    }

    public LiveData<List<Order>> getAllOrders() {
        return ordersLiveData;
    }

    public void refreshOrders() {
        ordersLiveData.setValue(orderList);
    }

    private void loadSampleData() {
        // Временные данные для тестирования
        orderList.clear();

        Order order1 = new Order(1, 1, 101, "Иван Петров");
        order1.setId(1);
        order1.setCustomerName("Алексей");
        order1.setStatus("active");
        order1.setCreatedAt(new Date());
        orderList.add(order1);

        Order order2 = new Order(2, 2, 101, "Иван Петров");
        order2.setId(2);
        order2.setCustomerName("Мария");
        order2.setStatus("active");
        order2.setCreatedAt(new Date());
        orderList.add(order2);

        Order order3 = new Order(3, 3, 102, "Елена Смирнова");
        order3.setId(3);
        order3.setCustomerName("Дмитрий");
        order3.setStatus("draft");
        order3.setCreatedAt(new Date());
        orderList.add(order3);

        ordersLiveData.setValue(orderList);
    }
}