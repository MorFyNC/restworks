package com.example.restworks.ui.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

public class StatisticsViewModel extends AndroidViewModel {

    private MutableLiveData<StatisticsData> statisticsLiveData = new MutableLiveData<>();

    public StatisticsViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<StatisticsData> getStatistics() {
        return statisticsLiveData;
    }

    public void loadStatistics() {
        // Здесь будет загрузка из БД
        // Пока загружаем тестовые данные
        StatisticsData data = new StatisticsData();
        data.setRevenue(45680.50);
        data.setOrdersCount(24);
        data.setAverageOrder(1903.35);

        statisticsLiveData.setValue(data);
    }

    public void loadStatisticsForDate(long date) {
        // Здесь будет загрузка статистики за выбранную дату
        // Пока просто обновляем с теми же данными
        loadStatistics();
    }

    public static class StatisticsData {
        private double revenue;
        private int ordersCount;
        private double averageOrder;

        public double getRevenue() { return revenue; }
        public void setRevenue(double revenue) { this.revenue = revenue; }

        public int getOrdersCount() { return ordersCount; }
        public void setOrdersCount(int ordersCount) { this.ordersCount = ordersCount; }

        public double getAverageOrder() { return averageOrder; }
        public void setAverageOrder(double averageOrder) { this.averageOrder = averageOrder; }
    }
}