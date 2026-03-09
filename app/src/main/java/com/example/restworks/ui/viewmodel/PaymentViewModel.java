package com.example.restworks.ui.viewmodel;

import android.app.Application;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.restworks.data.entity.Bill;
import com.example.restworks.data.entity.Order;
import com.example.restworks.data.entity.OrderItem;
import com.example.restworks.data.repository.BillRepository;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PaymentViewModel extends AndroidViewModel {

    private MutableLiveData<String> orderInfo = new MutableLiveData<>("");
    private MutableLiveData<Double> totalAmount = new MutableLiveData<>(0.0);
    private MutableLiveData<Double> finalAmount = new MutableLiveData<>(0.0);
    private MutableLiveData<String> errorMessage = new MutableLiveData<>(null);

    private Order currentOrder;
    private Bill currentBill;
    private BillRepository billRepository;
    private double discount = 0.0;
    private ExecutorService executorService = Executors.newSingleThreadExecutor();
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    private static final String TAG = "PaymentViewModel";

    public PaymentViewModel(@NonNull Application application) {
        super(application);
        billRepository = new BillRepository(application);
    }

    public LiveData<String> getOrderInfo() {
        return orderInfo;
    }

    public LiveData<Double> getTotalAmount() {
        return totalAmount;
    }

    public LiveData<Double> getFinalAmount() {
        return finalAmount;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public void setOrder(Order order) {
        this.currentOrder = order;

        if (order != null) {
            Log.d(TAG, "Установлен заказ: #" + order.getId() + ", сумма: " + order.getTotalAmount());

            // Создаем счет в памяти
            currentBill = new Bill(order.getId(), order.getTotalAmount(), order.getWaiterId());
            updateUI(); // Обновляем UI сразу (в главном потоке)

            // Проверяем существование счета в БД в фоне
            checkExistingBill(order.getId());
        } else {
            Log.e(TAG, "setOrder получил null");
            errorMessage.setValue("Ошибка: заказ не найден");
        }
    }

    private void checkExistingBill(int orderId) {
        executorService.execute(() -> {
            try {
                // В реальном приложении здесь нужно использовать синхронный метод
                // Например: Bill existingBill = billRepository.getBillByOrderIdSync(orderId);

                Log.d(TAG, "Проверка существования счета для заказа #" + orderId);

                // Пока пропускаем проверку, так как у нас нет синхронного метода
                // Просто логируем и ничего не делаем

            } catch (Exception e) {
                Log.e(TAG, "Ошибка при проверке счета", e);
                // Не обновляем UI здесь, так как это фоновый поток
            }
        });
    }

    private void updateUI() {
        if (currentOrder == null || currentBill == null) {
            Log.e(TAG, "updateUI: currentOrder или currentBill null");
            return;
        }

        String info = String.format(
                "Заказ #%d\nСтол №%d\nКлиент: %s\nОфициант: %s",
                currentOrder.getId(),
                currentOrder.getTableNumber(),
                currentOrder.getCustomerName() != null ? currentOrder.getCustomerName() : "Не указан",
                currentOrder.getWaiterName()
        );

        orderInfo.setValue(info);

        double total = currentBill.getTotalAmount();
        totalAmount.setValue(total);

        double finalAmountValue = total - discount;
        if (finalAmountValue < 0) finalAmountValue = 0;
        finalAmount.setValue(finalAmountValue);

        Log.d(TAG, "UI обновлен: total=" + total + ", final=" + finalAmountValue);
    }

    public void applyDiscount(double discount) {
        if (currentBill == null) {
            errorMessage.setValue("Счет не найден");
            return;
        }

        if (discount < 0) {
            errorMessage.setValue("Скидка не может быть отрицательной");
            return;
        }

        if (discount > currentBill.getTotalAmount()) {
            errorMessage.setValue("Скидка не может превышать сумму заказа");
            return;
        }

        this.discount = discount;
        currentBill.setDiscount(discount);

        double finalAmountValue = currentBill.getTotalAmount() - discount;
        if (finalAmountValue < 0) finalAmountValue = 0;
        currentBill.setFinalAmount(finalAmountValue);

        this.finalAmount.setValue(finalAmountValue);

        Log.d(TAG, "Применена скидка: " + discount + ", итоговая сумма: " + finalAmountValue);
    }

    public void printBill(Context context) {
        if (currentOrder == null || currentBill == null) {
            errorMessage.setValue("Нет данных для печати чека");
            return;
        }

        StringBuilder billText = new StringBuilder();
        billText.append("=================================\n");
        billText.append("           RestoWorks\n");
        billText.append("        Кафе-ресторан\n");
        billText.append("=================================\n\n");

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
        DecimalFormat df = new DecimalFormat("#,##0.00");

        billText.append("Чек #").append(currentOrder.getId()).append("\n");
        billText.append("Стол: ").append(currentOrder.getTableNumber()).append("\n");
        billText.append("Официант: ").append(currentOrder.getWaiterName()).append("\n");
        billText.append("Клиент: ").append(currentOrder.getCustomerName() != null ?
                currentOrder.getCustomerName() : "Не указан").append("\n");
        billText.append("Дата: ").append(dateFormat.format(new Date())).append("\n\n");

        billText.append("=================================\n");
        billText.append(String.format("%-20s %3s %8s %8s\n", "Наименование", "Кол", "Цена", "Сумма"));
        billText.append("---------------------------------\n");

        if (currentOrder.getItems() != null && !currentOrder.getItems().isEmpty()) {
            for (OrderItem item : currentOrder.getItems()) {
                billText.append(String.format("%-20s %3d %8s %8s\n",
                        truncate(item.getMenuItemName(), 20),
                        item.getQuantity(),
                        df.format(item.getPrice()),
                        df.format(item.getTotalPrice())));
            }
        } else {
            billText.append(String.format("%-20s\n", "Нет позиций"));
        }

        billText.append("=================================\n");
        billText.append(String.format("%-31s %8s\n", "Итого:", df.format(currentBill.getTotalAmount())));
        billText.append(String.format("%-31s %8s\n", "Скидка:", df.format(currentBill.getDiscount())));
        billText.append(String.format("%-31s %8s\n", "К оплате:", df.format(currentBill.getFinalAmount())));
        billText.append("=================================\n");
        billText.append("Спасибо за посещение!\n");
        billText.append("Ждем Вас снова!\n");

        new com.google.android.material.dialog.MaterialAlertDialogBuilder(context)
                .setTitle("Предварительный чек")
                .setMessage(billText.toString())
                .setPositiveButton("OK", null)
                .show();
    }

    private String truncate(String text, int length) {
        if (text == null) return "";
        if (text.length() <= length) return text;
        return text.substring(0, length - 3) + "...";
    }

    public void processPayment(String paymentMethod, PaymentCallback callback) {
        if (currentOrder == null || currentBill == null) {
            if (callback != null) {
                callback.onError("Заказ не найден");
            }
            return;
        }

        Log.d(TAG, "Начало обработки платежа: метод=" + paymentMethod +
                ", сумма=" + currentBill.getFinalAmount());

        executorService.execute(() -> {
            try {
                // Симуляция обработки платежа
                Thread.sleep(1000);

                // Обновляем данные счета
                currentBill.setPaymentMethod(paymentMethod);
                currentBill.setPaymentStatus("paid");
                currentBill.setPaidAt(new Date());

                // Сохраняем счет в базу данных
                if (currentBill.getId() == 0) {
                    // Новый счет
                    Log.d(TAG, "Создание нового счета для заказа #" + currentOrder.getId());

                    // Используем callback для возврата в главный поток
                    billRepository.insert(currentBill, new BillRepository.InsertCallback() {
                        @Override
                        public void onSuccess(Bill bill) {
                            Log.d(TAG, "Счет успешно создан с ID: " + bill.getId());
                            currentBill = bill;

                            // Уведомляем об успехе в главном потоке
                            mainHandler.post(() -> {
                                if (callback != null) {
                                    callback.onSuccess();
                                }
                            });
                        }

                        @Override
                        public void onError(String error) {
                            Log.e(TAG, "Ошибка при создании счета: " + error);
                            mainHandler.post(() -> {
                                if (callback != null) {
                                    callback.onError("Ошибка при создании счета: " + error);
                                }
                            });
                        }
                    });
                } else {
                    // Обновление существующего счета
                    Log.d(TAG, "Обновление счета #" + currentBill.getId());
                    billRepository.updateBill(currentBill, new BillRepository.OperationCallback() {
                        @Override
                        public void onSuccess() {
                            Log.d(TAG, "Счет успешно обновлен");

                            // Уведомляем об успехе в главном потоке
                            mainHandler.post(() -> {
                                if (callback != null) {
                                    callback.onSuccess();
                                }
                            });
                        }

                        @Override
                        public void onError(String error) {
                            Log.e(TAG, "Ошибка при обновлении счета: " + error);
                            mainHandler.post(() -> {
                                if (callback != null) {
                                    callback.onError("Ошибка при обновлении счета: " + error);
                                }
                            });
                        }
                    });
                }

            } catch (Exception e) {
                Log.e(TAG, "Ошибка при оплате", e);
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onError("Ошибка обработки платежа: " + e.getMessage());
                    }
                });
            }
        });
    }

    public interface PaymentCallback {
        void onSuccess();
        void onError(String error);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executorService.shutdown();
        if (billRepository != null) {
            billRepository.shutdown();
        }
    }
}