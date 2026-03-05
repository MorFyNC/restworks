package com.example.restworks.ui.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.restworks.data.entity.MenuItem;
import com.example.restworks.data.entity.User;
import com.example.restworks.data.repository.MenuRepository;
import com.example.restworks.data.repository.UserRepository;
import java.util.ArrayList;
import java.util.List;

public class AdminViewModel extends AndroidViewModel {

    private UserRepository userRepository;
    private MenuRepository menuRepository;

    private MutableLiveData<List<User>> filteredUsers = new MutableLiveData<>(new ArrayList<>());
    private MutableLiveData<List<MenuItem>> filteredMenuItems = new MutableLiveData<>(new ArrayList<>());
    private MutableLiveData<List<String>> categories = new MutableLiveData<>(new ArrayList<>());
    private MutableLiveData<String> systemLog = new MutableLiveData<>("");
    private MutableLiveData<AdminActionState> actionState = new MutableLiveData<>(new AdminActionState.Idle());

    private MutableLiveData<Integer> totalUsersCount = new MutableLiveData<>(0);
    private MutableLiveData<Integer> totalMenuItemsCount = new MutableLiveData<>(0);

    private String currentUserFilter = "all";
    private String currentMenuCategory = "Все";
    private String currentMenuAvailabilityFilter = "all";

    public AdminViewModel(@NonNull Application application) {
        super(application);
        userRepository = new UserRepository(application);
        menuRepository = new MenuRepository(application);

        loadInitialData();
    }

    private void loadInitialData() {
        loadUsers();
        loadMenuItems(); // Теперь этот метод публичный
        loadCategories();
    }

    public void loadUsers() {
        userRepository.getAllUsers().observeForever(users -> {
            if (users != null) {
                filterUsers(users);
                totalUsersCount.setValue(users.size());
            }
        });
    }

    // ИСПРАВЛЕНО: changed from private to public
    public void loadMenuItems() {
        menuRepository.getAllMenuItems().observeForever(menuItems -> {
            if (menuItems != null) {
                filterMenuItems(menuItems);
                totalMenuItemsCount.setValue(menuItems.size());
            }
        });
    }

    private void loadCategories() {
        menuRepository.getAllCategories().observeForever(cats -> {
            if (cats != null) {
                List<String> allCategories = new ArrayList<>();
                allCategories.add("Все");
                allCategories.addAll(cats);
                categories.setValue(allCategories);
            }
        });
    }

    private void filterUsers(List<User> allUsers) {
        List<User> result = new ArrayList<>();

        switch (currentUserFilter) {
            case "waiters":
                for (User user : allUsers) {
                    if ("waiter".equals(user.getRole())) {
                        result.add(user);
                    }
                }
                break;
            case "admins":
                for (User user : allUsers) {
                    if ("admin".equals(user.getRole())) {
                        result.add(user);
                    }
                }
                break;
            default:
                result.addAll(allUsers);
                break;
        }

        filteredUsers.setValue(result);
    }

    private void filterMenuItems(List<MenuItem> allItems) {
        List<MenuItem> result = new ArrayList<>();

        for (MenuItem item : allItems) {
            boolean categoryMatch = currentMenuCategory.equals("Все") ||
                    currentMenuCategory.equals(item.getCategory());

            boolean availabilityMatch;
            switch (currentMenuAvailabilityFilter) {
                case "available":
                    availabilityMatch = item.isAvailable();
                    break;
                case "unavailable":
                    availabilityMatch = !item.isAvailable();
                    break;
                default:
                    availabilityMatch = true;
                    break;
            }

            if (categoryMatch && availabilityMatch) {
                result.add(item);
            }
        }

        filteredMenuItems.setValue(result);
    }

    // Геттеры
    public LiveData<List<User>> getFilteredUsers(String filter) {
        setUserFilter(filter);
        return filteredUsers;
    }

    public LiveData<List<MenuItem>> getFilteredMenuItems(String category, String availabilityFilter) {
        setMenuFilter(category, availabilityFilter);
        return filteredMenuItems;
    }

    public LiveData<List<String>> getAllCategories() {
        return categories;
    }

    public LiveData<String> getSystemLog() {
        return systemLog;
    }

    public LiveData<AdminActionState> getActionState() {
        return actionState;
    }

    public LiveData<Integer> getTotalUsersCount() {
        return totalUsersCount;
    }

    public LiveData<Integer> getTotalMenuItemsCount() {
        return totalMenuItemsCount;
    }

    // Сеттеры фильтров
    public void setUserFilter(String filter) {
        this.currentUserFilter = filter;
        loadUsers();
    }

    public void setMenuFilter(String category, String availabilityFilter) {
        this.currentMenuCategory = category;
        this.currentMenuAvailabilityFilter = availabilityFilter;
        loadMenuItems(); // Вызываем публичный метод
    }

    // Операции с пользователями
    public void addUser(User user) {
        actionState.setValue(new AdminActionState.Loading("Добавление пользователя..."));

        userRepository.insert(user, new UserRepository.InsertCallback() {
            @Override
            public void onSuccess(User user) {
                addToSystemLog("Добавлен пользователь: " + user.getUsername());
                actionState.setValue(new AdminActionState.Success("Пользователь успешно добавлен"));
            }

            @Override
            public void onError(String error) {
                actionState.setValue(new AdminActionState.Error(error));
            }
        });
    }

    public void updateUser(User user) {
        actionState.setValue(new AdminActionState.Loading("Обновление пользователя..."));

        userRepository.update(user, new UserRepository.OperationCallback() {
            @Override
            public void onSuccess() {
                addToSystemLog("Обновлен пользователь: " + user.getUsername());
                actionState.setValue(new AdminActionState.Success("Пользователь успешно обновлен"));
            }

            @Override
            public void onError(String error) {
                actionState.setValue(new AdminActionState.Error(error));
            }
        });
    }

    public void deleteUser(int userId) {
        actionState.setValue(new AdminActionState.Loading("Удаление пользователя..."));

        userRepository.getUserById(userId).observeForever(user -> {
            if (user != null) {
                userRepository.delete(user, new UserRepository.OperationCallback() {
                    @Override
                    public void onSuccess() {
                        addToSystemLog("Удален пользователь: " + user.getUsername());
                        actionState.setValue(new AdminActionState.Success("Пользователь успешно удален"));
                    }

                    @Override
                    public void onError(String error) {
                        actionState.setValue(new AdminActionState.Error(error));
                    }
                });
            }
        });
    }

    public void deactivateUser(int userId) {
        actionState.setValue(new AdminActionState.Loading("Деактивация пользователя..."));

        userRepository.deactivateUser(userId, new UserRepository.OperationCallback() {
            @Override
            public void onSuccess() {
                addToSystemLog("Деактивирован пользователь ID: " + userId);
                actionState.setValue(new AdminActionState.Success("Пользователь деактивирован"));
            }

            @Override
            public void onError(String error) {
                actionState.setValue(new AdminActionState.Error(error));
            }
        });
    }

    // Операции с меню
    public void addMenuItem(MenuItem menuItem) {
        actionState.setValue(new AdminActionState.Loading("Добавление блюда..."));

        menuRepository.insert(menuItem, new MenuRepository.InsertCallback() {
            @Override
            public void onSuccess(MenuItem item) {
                addToSystemLog("Добавлено блюдо: " + item.getName());
                actionState.setValue(new AdminActionState.Success("Блюдо успешно добавлено"));
                // Обновляем список после добавления
                loadMenuItems();
            }

            @Override
            public void onError(String error) {
                actionState.setValue(new AdminActionState.Error(error));
            }
        });
    }

    public void updateMenuItem(MenuItem menuItem) {
        actionState.setValue(new AdminActionState.Loading("Обновление блюда..."));

        menuRepository.update(menuItem, new MenuRepository.OperationCallback() {
            @Override
            public void onSuccess() {
                addToSystemLog("Обновлено блюдо: " + menuItem.getName());
                actionState.setValue(new AdminActionState.Success("Блюдо успешно обновлено"));
                // Обновляем список после обновления
                loadMenuItems();
            }

            @Override
            public void onError(String error) {
                actionState.setValue(new AdminActionState.Error(error));
            }
        });
    }

    public void deleteMenuItem(int itemId) {
        actionState.setValue(new AdminActionState.Loading("Удаление блюда..."));

        menuRepository.getMenuItemById(itemId).observeForever(menuItem -> {
            if (menuItem != null) {
                menuRepository.delete(menuItem, new MenuRepository.OperationCallback() {
                    @Override
                    public void onSuccess() {
                        addToSystemLog("Удалено блюдо: " + menuItem.getName());
                        actionState.setValue(new AdminActionState.Success("Блюдо успешно удалено"));
                        // Обновляем список после удаления
                        loadMenuItems();
                    }

                    @Override
                    public void onError(String error) {
                        actionState.setValue(new AdminActionState.Error(error));
                    }
                });
            }
        });
    }

    public void toggleMenuItemAvailability(int itemId, boolean available) {
        menuRepository.updateAvailability(itemId, available, new MenuRepository.OperationCallback() {
            @Override
            public void onSuccess() {
                String status = available ? "доступно" : "недоступно";
                addToSystemLog("Изменена доступность блюда ID: " + itemId + " -> " + status);
                // Обновляем список после изменения доступности
                loadMenuItems();
            }

            @Override
            public void onError(String error) {
                actionState.setValue(new AdminActionState.Error(error));
            }
        });
    }

    // Системные функции
    private void addToSystemLog(String message) {
        String currentLog = systemLog.getValue();
        String timestamp = new java.text.SimpleDateFormat("HH:mm:ss",
                java.util.Locale.getDefault()).format(new java.util.Date());
        String newEntry = "[" + timestamp + "] " + message + "\n";

        if (currentLog == null || currentLog.isEmpty()) {
            systemLog.setValue(newEntry);
        } else {
            systemLog.setValue(currentLog + newEntry);
        }
    }

    public void refreshSystemLog() {
        StringBuilder log = new StringBuilder();
        log.append("=== СТАТУС СИСТЕМЫ ===\n");
        log.append("Время: ").append(new java.util.Date()).append("\n");
        log.append("Пользователей: ").append(totalUsersCount.getValue()).append("\n");
        log.append("Блюд в меню: ").append(totalMenuItemsCount.getValue()).append("\n");

        Runtime runtime = Runtime.getRuntime();
        long usedMemory = (runtime.totalMemory() - runtime.freeMemory()) / 1024 / 1024;
        long totalMemory = runtime.totalMemory() / 1024 / 1024;
        log.append("Память: ").append(usedMemory).append(" MB / ").append(totalMemory).append(" MB\n");

        addToSystemLog(log.toString());
    }

    public void clearSystemLog() {
        systemLog.setValue("=== СИСТЕМНЫЙ ЛОГ ===\n");
        addToSystemLog("Лог очищен");
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        userRepository.shutdown();
        menuRepository.shutdown();
    }

    // Классы состояний
    public static abstract class AdminActionState {
        public static class Idle extends AdminActionState {}
        public static class Loading extends AdminActionState {
            public final String message;
            public Loading(String message) { this.message = message; }
        }
        public static class Success extends AdminActionState {
            public final String message;
            public Success(String message) { this.message = message; }
        }
        public static class Error extends AdminActionState {
            public final String message;
            public Error(String message) { this.message = message; }
        }
    }
}