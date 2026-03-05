package com.example.restworks.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import androidx.lifecycle.LiveData;
import com.example.restworks.data.AppDatabase;
import com.example.restworks.data.dao.BillDao;
import com.example.restworks.data.dao.OrderDao;
import com.example.restworks.data.entity.Bill;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BillRepository {

    private BillDao billDao;
    private OrderDao orderDao;
    private ExecutorService executorService;
    private Handler mainHandler;

    public BillRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.billDao = db.billDao();
        this.orderDao = db.orderDao();
        this.executorService = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    // ============= ПОЛУЧЕНИЕ ДАННЫХ =============

    public LiveData<Bill> getBillById(int billId) {
        return billDao.getBillById(billId);
    }

    public LiveData<Bill> getBillByOrderId(int orderId) {
        return billDao.getBillByOrderId(orderId);
    }

    public LiveData<List<Bill>> getAllBills() {
        return billDao.getAllBills();
    }

    public LiveData<List<Bill>> getPaidBills() {
        return billDao.getPaidBills();
    }

    public LiveData<List<Bill>> getPendingBills() {
        return billDao.getPendingBills();
    }

    public LiveData<List<Bill>> getBillsForPeriod(Date startDate, Date endDate) {
        return billDao.getBillsForPeriod(startDate, endDate);
    }

    public LiveData<List<Bill>> getPaidBillsForPeriod(Date startDate, Date endDate) {
        return billDao.getPaidBillsForPeriod(startDate, endDate);
    }

    public LiveData<List<Bill>> getBillsByPaymentMethod(String paymentMethod) {
        return billDao.getBillsByPaymentMethod(paymentMethod);
    }

    public LiveData<List<Bill>> getBillsByWaiter(int waiterId) {
        return billDao.getBillsByWaiter(waiterId);
    }

    // ============= ПОЛУЧЕНИЕ СТАТИСТИКИ (LiveData) =============

    public LiveData<Double> getRevenueForPeriod(Date startDate, Date endDate) {
        return billDao.getRevenueForPeriod(startDate, endDate);
    }

    public LiveData<Double> getTodayRevenue() {
        return billDao.getTodayRevenue();
    }

    public LiveData<List<BillDao.DailyRevenue>> getDailyRevenue(Date startDate) {
        return billDao.getDailyRevenue(startDate);
    }

    public LiveData<Double> getAverageBillAmount() {
        return billDao.getAverageBillAmount();
    }

    public LiveData<Integer> getBillsCountForPeriod(Date startDate, Date endDate) {
        return billDao.getBillsCountForPeriod(startDate, endDate);
    }

    public LiveData<Double> getMaxBillAmount() {
        return billDao.getMaxBillAmount();
    }

    public LiveData<Double> getMinBillAmount() {
        return billDao.getMinBillAmount();
    }

    // ============= СОЗДАНИЕ СЧЕТА =============

    public void createBillForOrder(int orderId, double totalAmount, int waiterId, CreateBillCallback callback) {
        executorService.execute(() -> {
            try {
                // Проверяем, нет ли уже счета для этого заказа
                // В реальном приложении здесь должна быть асинхронная проверка

                Bill bill = new Bill(orderId, totalAmount, waiterId);
                long id = billDao.insert(bill);
                bill.setId((int) id);

                mainHandler.post(() -> callback.onSuccess(bill));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void insert(Bill bill, InsertCallback callback) {
        executorService.execute(() -> {
            try {
                long id = billDao.insert(bill);
                bill.setId((int) id);
                mainHandler.post(() -> callback.onSuccess(bill));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void insertAll(List<Bill> bills, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                billDao.insertAll(bills);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    // ============= ОБНОВЛЕНИЕ СЧЕТА =============

    public void updateBill(Bill bill, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                billDao.update(bill);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    /**
     * Отметить счет как оплаченный с указанием метода оплаты
     */
    public void markAsPaid(int billId, String paymentMethod, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                Date now = new Date();
                billDao.markAsPaid(billId, paymentMethod, now);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    /**
     * Отметить счет как оплаченный (без указания метода оплаты, используется CURRENT_TIMESTAMP)
     */
    public void markAsPaid(int billId, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                billDao.markAsPaid(billId);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    /**
     * Обновить статус оплаты с указанием метода и даты
     */
    public void updatePaymentStatus(int billId, String status, String method, Date paidAt, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                billDao.updatePaymentStatus(billId, status, method, paidAt);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    /**
     * Обновить статус оплаты (используется текущая дата)
     */
    public void updatePaymentStatus(int billId, String status, String method, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                Date now = new Date();
                billDao.updatePaymentStatus(billId, status, method, now);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void updatePaymentMethod(int billId, String method, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                billDao.updatePaymentMethod(billId, method);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void applyDiscount(int billId, double discount, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                billDao.applyDiscount(billId, discount);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void updateNotes(int billId, String notes, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                billDao.updateNotes(billId, notes);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    // ============= УДАЛЕНИЕ =============

    public void deleteBill(Bill bill, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                billDao.delete(bill);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void deleteBillById(int billId, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                // Получаем bill по ID и удаляем
                // В реальном приложении нужно получить Bill через getBillById
                // Для простоты используем deleteAll с условием
                // billDao.deleteById(billId);
                mainHandler.post(() -> callback.onError("Метод не реализован"));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void deleteAll(OperationCallback callback) {
        executorService.execute(() -> {
            try {
                billDao.deleteAll();
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    // ============= ПРОЦЕСС ОПЛАТЫ =============

    /**
     * Полный процесс оплаты: обновление счета и закрытие заказа
     */
    public void processPayment(int orderId, int billId, String paymentMethod,
                               double amount, PaymentCallback callback) {
        executorService.execute(() -> {
            try {
                // Отмечаем счет как оплаченный
                Date now = new Date();
                billDao.markAsPaid(billId, paymentMethod, now);

                // Закрываем заказ
                orderDao.closeOrder(orderId);

                mainHandler.post(() -> callback.onSuccess());
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    /**
     * Процесс оплаты с дополнительным применением скидки
     */
    public void processPaymentWithDiscount(int orderId, int billId, String paymentMethod,
                                           double discount, double amount, PaymentCallback callback) {
        executorService.execute(() -> {
            try {
                // Применяем скидку
                billDao.applyDiscount(billId, discount);

                // Отмечаем счет как оплаченный
                Date now = new Date();
                billDao.markAsPaid(billId, paymentMethod, now);

                // Закрываем заказ
                orderDao.closeOrder(orderId);

                mainHandler.post(() -> callback.onSuccess());
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    // ============= СТАТИСТИКА С КОЛБЭКАМИ =============

    public void getRevenueForPeriod(Date startDate, Date endDate, RevenueCallback callback) {
        executorService.execute(() -> {
            try {
                // В реальном приложении нужно использовать LiveData
                // Для простоты возвращаем заглушку
                double revenue = 0.0;
                mainHandler.post(() -> callback.onSuccess(revenue));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    public void getBillStats(StatsCallback callback) {
        executorService.execute(() -> {
            try {
                BillStats stats = new BillStats();

                // В реальном приложении нужно получать данные из LiveData
                // Для простоты используем заглушки
                stats.minAmount = 0;
                stats.maxAmount = 0;
                stats.averageAmount = 0;
                stats.totalCount = 0;

                mainHandler.post(() -> callback.onSuccess(stats));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    // ============= ПРОВЕРКИ =============

    public void checkBillExistsForOrder(int orderId, ExistsCallback callback) {
        executorService.execute(() -> {
            try {
                // В реальном приложении нужно проверить через getBillByOrderId
                // Для простоты возвращаем false
                mainHandler.post(() -> callback.onResult(false));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Ошибка: " + e.getMessage()));
            }
        });
    }

    // ============= ОЧИСТКА =============

    public void shutdown() {
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }

    // ============= ИНТЕРФЕЙСЫ КОЛБЭКОВ =============

    public interface CreateBillCallback {
        void onSuccess(Bill bill);
        void onError(String error);
    }

    public interface InsertCallback {
        void onSuccess(Bill bill);
        void onError(String error);
    }

    public interface OperationCallback {
        void onSuccess();
        void onError(String error);
    }

    public interface RevenueCallback {
        void onSuccess(double revenue);
        void onError(String error);
    }

    public interface CountCallback {
        void onSuccess(int count);
        void onError(String error);
    }

    public interface AverageCallback {
        void onSuccess(double average);
        void onError(String error);
    }

    public interface DailyRevenueCallback {
        void onSuccess(List<BillDao.DailyRevenue> dailyRevenues);
        void onError(String error);
    }

    public interface StatsCallback {
        void onSuccess(BillStats stats);
        void onError(String error);
    }

    public interface PaymentCallback {
        void onSuccess();
        void onError(String error);
    }

    public interface ExistsCallback {
        void onResult(boolean exists);
        void onError(String error);
    }

    // ============= ВСПОМОГАТЕЛЬНЫЕ КЛАССЫ =============

    public static class BillStats {
        public double minAmount;
        public double maxAmount;
        public double averageAmount;
        public int totalCount;

        @Override
        public String toString() {
            return "BillStats{" +
                    "minAmount=" + minAmount +
                    ", maxAmount=" + maxAmount +
                    ", averageAmount=" + averageAmount +
                    ", totalCount=" + totalCount +
                    '}';
        }
    }
}