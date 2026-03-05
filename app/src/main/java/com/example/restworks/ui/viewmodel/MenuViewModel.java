package com.example.restworks.ui.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.restworks.data.entity.MenuItem;
import com.example.restworks.data.repository.MenuRepository;
import java.util.ArrayList;
import java.util.List;

public class MenuViewModel extends AndroidViewModel {

    private MenuRepository menuRepository;
    private MutableLiveData<List<MenuItem>> allMenuItems = new MutableLiveData<>(new ArrayList<>());
    private MutableLiveData<List<String>> allCategories = new MutableLiveData<>(new ArrayList<>());
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private MutableLiveData<String> errorMessage = new MutableLiveData<>(null);

    public MenuViewModel(@NonNull Application application) {
        super(application);
        menuRepository = new MenuRepository(application);
        loadMenuItems();
        loadCategories();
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
        isLoading.setValue(true);

        menuRepository.getAllMenuItems().observeForever(menuItems -> {
            if (menuItems != null) {
                allMenuItems.setValue(menuItems);
            }
            isLoading.setValue(false);
        });
    }

    public void loadCategories() {
        menuRepository.getAllCategories().observeForever(categories -> {
            if (categories != null) {
                List<String> categoryList = new ArrayList<>();
                categoryList.add("Все");
                categoryList.addAll(categories);
                allCategories.setValue(categoryList);
            }
        });
    }

    public void filterByCategory(String category) {
        if (category == null || category.isEmpty() || "Все".equals(category)) {
            loadMenuItems();
        } else {
            menuRepository.getMenuItemsByCategory(category).observeForever(menuItems -> {
                if (menuItems != null) {
                    allMenuItems.setValue(menuItems);
                }
            });
        }
    }

    public void searchMenuItems(String query) {
        if (query == null || query.trim().isEmpty()) {
            loadMenuItems();
        } else {
            menuRepository.searchMenuItems(query).observeForever(menuItems -> {
                if (menuItems != null) {
                    allMenuItems.setValue(menuItems);
                }
            });
        }
    }

    public void refreshMenu() {
        loadMenuItems();
        loadCategories();
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        menuRepository.shutdown();
    }
}