package com.example.restworks.ui.viewmodel;

import android.app.Application;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.restworks.data.AppDatabase;
import com.example.restworks.data.dao.BillDao;
import com.example.restworks.data.dao.OrderDao;
import com.example.restworks.data.dao.MenuItemDao;
import com.example.restworks.data.entity.Bill;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class StatisticsViewModel extends AndroidViewModel {

    private OrderDao orderDao;
    private BillDao billDao;
    private MenuItemDao menuItemDao;
    private ExecutorService executorService = Executors.newSingleThreadExecutor();

    private MutableLiveData<StatisticsData> statisticsData = new MutableLiveData<>(new StatisticsData());
    private MutableLiveData<List<PopularItem>> popularItems = new MutableLiveData<>(new ArrayList<>());
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private MutableLiveData<String> errorMessage = new MutableLiveData<>(null);
    private MutableLiveData<DateRange> selectedDateRange = new MutableLiveData<>(new DateRange());

    private static final String TAG = "StatisticsViewModel";

    public StatisticsViewModel(@NonNull Application application) {
        super(application);
        AppDatabase db = AppDatabase.getInstance(application);
        this.orderDao = db.orderDao();
        this.billDao = db.billDao();
        this.menuItemDao = db.menuItemDao();

        // Устанавливаем диапазон по умолчанию (сегодня)
        setTodayRange();
    }

    public LiveData<StatisticsData> getStatisticsData() {
        return statisticsData;
    }

    public LiveData<List<PopularItem>> getPopularItems() {
        return popularItems;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<DateRange> getSelectedDateRange() {
        return selectedDateRange;
    }

    public void setTodayRange() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date start = calendar.getTime();

        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date end = calendar.getTime();

        selectedDateRange.setValue(new DateRange(start, end, "Сегодня"));
        loadStatistics();
    }

    public void setWeekRange() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_WEEK, calendar.getFirstDayOfWeek());
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date start = calendar.getTime();

        calendar.set(Calendar.DAY_OF_WEEK, calendar.getFirstDayOfWeek() + 6);
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date end = calendar.getTime();

        selectedDateRange.setValue(new DateRange(start, end, "Эта неделя"));
        loadStatistics();
    }

    public void setMonthRange() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date start = calendar.getTime();

        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date end = calendar.getTime();

        selectedDateRange.setValue(new DateRange(start, end, "Этот месяц"));
        loadStatistics();
    }

    public void setCustomRange(Date start, Date end) {
        selectedDateRange.setValue(new DateRange(start, end, "Период"));
        loadStatistics();
    }

    public void loadStatistics() {
        DateRange range = selectedDateRange.getValue();
        if (range == null) return;

        isLoading.setValue(true);
        Log.d(TAG, "Загрузка статистики за период: " + range.title +
                " (" + range.getFormattedRange() + ")");

        executorService.execute(() -> {
            try {
                StatisticsData data = new StatisticsData();

                // Получаем выручку из счетов (bills) - только оплаченные
                data.revenue = billDao.getRevenueForPeriodSync(range.start, range.end);
                Log.d(TAG, "Выручка из счетов: " + data.revenue);

                // Получаем количество заказов за период
                data.ordersCount = orderDao.getOrdersCountForPeriodSync(range.start, range.end);
                Log.d(TAG, "Заказов за период: " + data.ordersCount);

                // Получаем количество оплаченных заказов за период
                data.paidOrdersCount = orderDao.getPaidOrdersCountForPeriodSync(range.start, range.end);
                Log.d(TAG, "Оплаченных заказов: " + data.paidOrdersCount);

                // Вычисляем средний чек
                data.averageCheck = data.paidOrdersCount > 0 ? data.revenue / data.paidOrdersCount : 0.0;

                // Текущие показатели
                data.activeOrders = orderDao.getActiveOrdersCountSync();
                data.draftOrders = orderDao.getDraftOrdersCountSync();
                data.totalOrders = orderDao.getTotalOrdersCountSync();

                Log.d(TAG, String.format("ИТОГО: выручка=%.2f, заказы=%d, оплачено=%d, средний чек=%.2f",
                        data.revenue, data.ordersCount, data.paidOrdersCount, data.averageCheck));

                statisticsData.postValue(data);

                // Загружаем популярные блюда
                loadPopularItems(range.start, range.end);

            } catch (Exception e) {
                Log.e(TAG, "Ошибка загрузки статистики", e);
                errorMessage.postValue("Ошибка загрузки статистики: " + e.getMessage());
            } finally {
                isLoading.postValue(false);
            }
        });
    }

    private void loadPopularItems(Date start, Date end) {
        try {
            // Временная заглушка для популярных блюд
            List<PopularItem> items = new ArrayList<>();

            // TODO: Реализовать запрос для популярных блюд
            // Пример запроса:
            // SELECT menu_item_name, SUM(quantity) as total_sold, SUM(quantity * price) as total_revenue
            // FROM order_items
            // WHERE order_id IN (SELECT id FROM orders WHERE created_at BETWEEN :start AND :end)
            // GROUP BY menu_item_id
            // ORDER BY total_sold DESC LIMIT 10

            popularItems.postValue(items);
        } catch (Exception e) {
            Log.e(TAG, "Ошибка загрузки популярных блюд", e);
        }
    }

    public void refreshStatistics() {
        loadStatistics();
    }

    public static class StatisticsData {
        private double revenue;           // Выручка за период
        private int ordersCount;           // Количество заказов за период
        private int paidOrdersCount;       // Количество оплаченных заказов
        private double averageCheck;       // Средний чек
        private int activeOrders;          // Текущие активные заказы
        private int draftOrders;           // Черновики
        private int totalOrders;           // Всего заказов в системе

        public double getRevenue() { return revenue; }
        public void setRevenue(double revenue) { this.revenue = revenue; }

        public int getOrdersCount() { return ordersCount; }
        public void setOrdersCount(int ordersCount) { this.ordersCount = ordersCount; }

        public int getPaidOrdersCount() { return paidOrdersCount; }
        public void setPaidOrdersCount(int paidOrdersCount) { this.paidOrdersCount = paidOrdersCount; }

        public double getAverageCheck() { return averageCheck; }
        public void setAverageCheck(double averageCheck) { this.averageCheck = averageCheck; }

        public int getActiveOrders() { return activeOrders; }
        public void setActiveOrders(int activeOrders) { this.activeOrders = activeOrders; }

        public int getDraftOrders() { return draftOrders; }
        public void setDraftOrders(int draftOrders) { this.draftOrders = draftOrders; }

        public int getTotalOrders() { return totalOrders; }
        public void setTotalOrders(int totalOrders) { this.totalOrders = totalOrders; }
    }

    public static class PopularItem {
        private String name;
        private int quantity;
        private double revenue;

        public PopularItem(String name, int quantity, double revenue) {
            this.name = name;
            this.quantity = quantity;
            this.revenue = revenue;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }

        public double getRevenue() { return revenue; }
        public void setRevenue(double revenue) { this.revenue = revenue; }
    }

    public static class DateRange {
        private Date start;
        private Date end;
        private String title;

        public DateRange() {
            Calendar calendar = Calendar.getInstance();
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            this.start = calendar.getTime();

            calendar.set(Calendar.HOUR_OF_DAY, 23);
            calendar.set(Calendar.MINUTE, 59);
            calendar.set(Calendar.SECOND, 59);
            calendar.set(Calendar.MILLISECOND, 999);
            this.end = calendar.getTime();
            this.title = "Сегодня";
        }

        public DateRange(Date start, Date end, String title) {
            this.start = start;
            this.end = end;
            this.title = title;
        }

        public Date getStart() { return start; }
        public void setStart(Date start) { this.start = start; }

        public Date getEnd() { return end; }
        public void setEnd(Date end) { this.end = end; }

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }

        public String getFormattedRange() {
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
            return dateFormat.format(start) + " - " + dateFormat.format(end);
        }
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executorService.shutdown();
    }
}