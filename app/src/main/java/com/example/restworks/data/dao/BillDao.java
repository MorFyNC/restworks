package com.example.restworks.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.lifecycle.LiveData;
import com.example.restworks.data.entity.Bill;
import java.util.Date;
import java.util.List;

@Dao
public interface BillDao {
    @Query("SELECT COALESCE(SUM(final_amount), 0) FROM bills WHERE payment_status = 'paid' AND paid_at BETWEEN :startDate AND :endDate")
    double getRevenueForPeriodSync(Date startDate, Date endDate);

    // Получение счета по ID
    @Query("SELECT * FROM bills WHERE id = :billId")
    LiveData<Bill> getBillById(int billId);

    // Получение счета по ID заказа
    @Query("SELECT * FROM bills WHERE order_id = :orderId")
    LiveData<Bill> getBillByOrderId(int orderId);

    // Получение всех счетов
    @Query("SELECT * FROM bills ORDER BY created_at DESC")
    LiveData<List<Bill>> getAllBills();

    // Получение оплаченных счетов
    @Query("SELECT * FROM bills WHERE payment_status = 'paid' ORDER BY paid_at DESC")
    LiveData<List<Bill>> getPaidBills();

    // Получение неоплаченных счетов
    @Query("SELECT * FROM bills WHERE payment_status = 'pending' ORDER BY created_at DESC")
    LiveData<List<Bill>> getPendingBills();

    // Получение счетов за период
    @Query("SELECT * FROM bills WHERE created_at BETWEEN :startDate AND :endDate ORDER BY created_at DESC")
    LiveData<List<Bill>> getBillsForPeriod(Date startDate, Date endDate);

    // Получение оплаченных счетов за период
    @Query("SELECT * FROM bills WHERE payment_status = 'paid' AND paid_at BETWEEN :startDate AND :endDate ORDER BY paid_at DESC")
    LiveData<List<Bill>> getPaidBillsForPeriod(Date startDate, Date endDate);

    // Получение счетов по методу оплаты
    @Query("SELECT * FROM bills WHERE payment_method = :paymentMethod ORDER BY created_at DESC")
    LiveData<List<Bill>> getBillsByPaymentMethod(String paymentMethod);

    // Получение счетов по официанту
    @Query("SELECT * FROM bills WHERE waiter_id = :waiterId ORDER BY created_at DESC")
    LiveData<List<Bill>> getBillsByWaiter(int waiterId);

    // Получение выручки за период
    @Query("SELECT SUM(final_amount) FROM bills WHERE payment_status = 'paid' AND paid_at BETWEEN :startDate AND :endDate")
    LiveData<Double> getRevenueForPeriod(Date startDate, Date endDate);

    // Получение выручки за сегодня
    @Query("SELECT SUM(final_amount) FROM bills WHERE payment_status = 'paid' AND date(paid_at/1000, 'unixepoch') = date('now')")
    LiveData<Double> getTodayRevenue();

    // Получение выручки по дням за последние N дней
    @Query("SELECT date(paid_at/1000, 'unixepoch') as day, SUM(final_amount) as daily_revenue " +
            "FROM bills WHERE payment_status = 'paid' AND paid_at >= :startDate " +
            "GROUP BY day ORDER BY day DESC")
    LiveData<List<DailyRevenue>> getDailyRevenue(Date startDate);

    // Получение средней суммы счета
    @Query("SELECT AVG(final_amount) FROM bills WHERE payment_status = 'paid'")
    LiveData<Double> getAverageBillAmount();

    // Получение количества счетов за период
    @Query("SELECT COUNT(*) FROM bills WHERE payment_status = 'paid' AND paid_at BETWEEN :startDate AND :endDate")
    LiveData<Integer> getBillsCountForPeriod(Date startDate, Date endDate);

    // Получение максимальной суммы счета
    @Query("SELECT MAX(final_amount) FROM bills WHERE payment_status = 'paid'")
    LiveData<Double> getMaxBillAmount();

    // Получение минимальной суммы счета
    @Query("SELECT MIN(final_amount) FROM bills WHERE payment_status = 'paid'")
    LiveData<Double> getMinBillAmount();

    // Обновление статуса оплаты
    @Query("UPDATE bills SET payment_status = :status, payment_method = :method, paid_at = :paidAt, updated_at = CURRENT_TIMESTAMP WHERE id = :billId")
    void updatePaymentStatus(int billId, String status, String method, Date paidAt);

    // Отметка счета как оплаченного (с параметрами)
    @Query("UPDATE bills SET payment_status = 'paid', payment_method = :paymentMethod, paid_at = :paidAt, updated_at = CURRENT_TIMESTAMP WHERE id = :billId")
    void markAsPaid(int billId, String paymentMethod, Date paidAt);

    // Отметка счета как оплаченного (без параметров - использует текущее время)
    @Query("UPDATE bills SET payment_status = 'paid', paid_at = CURRENT_TIMESTAMP, updated_at = CURRENT_TIMESTAMP WHERE id = :billId")
    void markAsPaid(int billId);

    // Обновление метода оплаты
    @Query("UPDATE bills SET payment_method = :method, updated_at = CURRENT_TIMESTAMP WHERE id = :billId")
    void updatePaymentMethod(int billId, String method);

    // Применение скидки
    @Query("UPDATE bills SET discount = :discount, final_amount = total_amount - :discount, updated_at = CURRENT_TIMESTAMP WHERE id = :billId")
    void applyDiscount(int billId, double discount);

    // Обновление примечаний
    @Query("UPDATE bills SET notes = :notes, updated_at = CURRENT_TIMESTAMP WHERE id = :billId")
    void updateNotes(int billId, String notes);

    // Вставка нового счета
    @Insert
    long insert(Bill bill);

    // Вставка нескольких счетов
    @Insert
    void insertAll(List<Bill> bills);

    // Обновление счета
    @Update
    void update(Bill bill);

    // Удаление счета
    @Delete
    void delete(Bill bill);

    // Удаление всех счетов
    @Query("DELETE FROM bills")
    void deleteAll();

    // Вспомогательный класс для дневной выручки
    class DailyRevenue {
        public String day;
        public double daily_revenue;
    }
}