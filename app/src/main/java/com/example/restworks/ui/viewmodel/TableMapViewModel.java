package com.example.restworks.ui.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.restworks.data.entity.Table;
import java.util.ArrayList;
import java.util.List;

public class TableMapViewModel extends AndroidViewModel {

    private MutableLiveData<List<Table>> tablesLiveData = new MutableLiveData<>();
    private List<Table> tableList = new ArrayList<>();

    public TableMapViewModel(@NonNull Application application) {
        super(application);
        loadSampleData(); // Временные данные, пока нет БД
    }

    public LiveData<List<Table>> getAllTables() {
        return tablesLiveData;
    }

    public void refreshTables() {
        // Здесь будет загрузка из БД
        // Пока просто обновляем с теми же данными
        tablesLiveData.setValue(tableList);
    }

    public void updateTableStatus(int tableId, String status) {
        for (Table table : tableList) {
            if (table.getId() == tableId) {
                table.setStatus(status);
                break;
            }
        }
        tablesLiveData.setValue(tableList);
    }

    private void loadSampleData() {
        // Временные данные для тестирования
        tableList.clear();

        Table table1 = new Table(1, 4, 50, 50);
        table1.setId(1);
        table1.setStatus("free");
        tableList.add(table1);

        Table table2 = new Table(2, 2, 150, 50);
        table2.setId(2);
        table2.setStatus("occupied");
        tableList.add(table2);

        Table table3 = new Table(3, 6, 250, 50);
        table3.setId(3);
        table3.setStatus("free");
        tableList.add(table3);

        Table table4 = new Table(4, 4, 350, 50);
        table4.setId(4);
        table4.setStatus("reserved");
        tableList.add(table4);

        Table table5 = new Table(5, 2, 50, 150);
        table5.setId(5);
        table5.setStatus("free");
        tableList.add(table5);

        Table table6 = new Table(6, 4, 150, 150);
        table6.setId(6);
        table6.setStatus("occupied");
        tableList.add(table6);

        Table table7 = new Table(7, 4, 250, 150);
        table7.setId(7);
        table7.setStatus("free");
        tableList.add(table7);

        Table table8 = new Table(8, 2, 350, 150);
        table8.setId(8);
        table8.setStatus("free");
        tableList.add(table8);

        tablesLiveData.setValue(tableList);
    }
}