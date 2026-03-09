package com.example.restworks.ui.viewmodel;

import android.app.Application;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.restworks.data.entity.MenuItem;
import com.example.restworks.data.repository.MenuRepository;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MenuViewModel extends AndroidViewModel {

    private MenuRepository menuRepository;
    private MutableLiveData<List<MenuItem>> allMenuItems = new MutableLiveData<>(new ArrayList<>());
    private MutableLiveData<List<String>> allCategories = new MutableLiveData<>(new ArrayList<>());
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private MutableLiveData<String> errorMessage = new MutableLiveData<>(null);

    private List<MenuItem> cachedItems = new ArrayList<>();
    private List<String> cachedCategories = new ArrayList<>();

    private static final String TAG = "MenuViewModel";

    public MenuViewModel(@NonNull Application application) {
        super(application);
        menuRepository = new MenuRepository(application);
        loadMenuItems();
    }

    public LiveData<List<MenuItem>> getAllMenuItems() {
        return allMenuItems;
    }

    public LiveData<List<String>> getAllCategories() {
        return allCategories;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public void loadMenuItems() {
        // Если уже загружены данные, не загружаем снова
        if (!cachedItems.isEmpty()) {
            allMenuItems.setValue(new ArrayList<>(cachedItems));
            return;
        }

        isLoading.setValue(true);

        menuRepository.getAllMenuItems().observeForever(menuItems -> {
            if (menuItems != null) {
                // Сохраняем в кэш
                cachedItems = new ArrayList<>(menuItems);
                allMenuItems.setValue(new ArrayList<>(menuItems));
                Log.d(TAG, "Загружено блюд: " + menuItems.size());

                // Загружаем категории после загрузки меню
                loadCategories();
            } else {
                errorMessage.setValue("Ошибка загрузки меню");
            }
            isLoading.setValue(false);
        });
    }

    private void loadCategories() {
        menuRepository.getAllCategories().observeForever(categories -> {
            if (categories != null) {
                // Удаляем дубликаты и пустые значения
                Set<String> uniqueCategories = new HashSet<>();
                uniqueCategories.add("Все");

                for (String category : categories) {
                    if (category != null && !category.isEmpty()) {
                        uniqueCategories.add(category);
                    }
                }

                cachedCategories = new ArrayList<>(uniqueCategories);
                allCategories.setValue(new ArrayList<>(uniqueCategories));
                Log.d(TAG, "Загружено категорий: " + uniqueCategories.size());
            }
        });
    }

    public void filterByCategory(String category) {
        if (cachedItems.isEmpty()) return;

        if (category == null || "Все".equals(category)) {
            allMenuItems.setValue(new ArrayList<>(cachedItems));
        } else {
            List<MenuItem> filtered = new ArrayList<>();
            for (MenuItem item : cachedItems) {
                if (category.equals(item.getCategory())) {
                    filtered.add(item);
                }
            }
            allMenuItems.setValue(filtered);
        }
    }

    public void refreshMenu() {
        // Очищаем кэш и загружаем заново
        cachedItems.clear();
        cachedCategories.clear();
        loadMenuItems();
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        menuRepository.shutdown();
    }
}