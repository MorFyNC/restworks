package com.example.restworks.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import com.example.restworks.R;
import com.example.restworks.ui.viewmodel.AdminViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class SystemFragment extends BaseFragment {

    private AdminViewModel adminViewModel;
    private TextView tvSystemLog;
    private MaterialButton btnRefreshLog;
    private MaterialButton btnClearLog;
    private MaterialButton btnBackup;
    private LinearProgressIndicator progressIndicator;
    private TextView tvMemoryInfo;
    private TextView tvDbInfo;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_system, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupViewModel();
        setupListeners();
        loadSystemInfo();
    }

    private void initViews(View view) {
        tvSystemLog = view.findViewById(R.id.tv_system_log);
        btnRefreshLog = view.findViewById(R.id.btn_refresh_log);
        btnClearLog = view.findViewById(R.id.btn_clear_log);
        btnBackup = view.findViewById(R.id.btn_backup);
        progressIndicator = view.findViewById(R.id.progress_indicator);
        tvMemoryInfo = view.findViewById(R.id.tv_memory_info);
        tvDbInfo = view.findViewById(R.id.tv_db_info);
    }

    private void setupViewModel() {
        adminViewModel = new ViewModelProvider(requireActivity()).get(AdminViewModel.class);

        adminViewModel.getSystemLog().observe(getViewLifecycleOwner(), log -> {
            if (tvSystemLog != null) {
                tvSystemLog.setText(log);
            }
        });

        adminViewModel.getActionState().observe(getViewLifecycleOwner(), state -> {
            if (state instanceof AdminViewModel.AdminActionState.Loading) {
                if (progressIndicator != null) {
                    progressIndicator.setVisibility(View.VISIBLE);
                    progressIndicator.setIndeterminate(true);
                }
            } else {
                if (progressIndicator != null) {
                    progressIndicator.setVisibility(View.GONE);
                }
            }

            if (state instanceof AdminViewModel.AdminActionState.Success) {
                String message = ((AdminViewModel.AdminActionState.Success) state).message;
                if (message != null) {
                    showInfoDialog("Успех", message);
                }
            } else if (state instanceof AdminViewModel.AdminActionState.Error) {
                String message = ((AdminViewModel.AdminActionState.Error) state).message;
                if (message != null) {
                    showInfoDialog("Ошибка", message);
                }
            }
        });
    }

    private void setupListeners() {
        btnRefreshLog.setOnClickListener(v -> {
            adminViewModel.refreshSystemLog();
            loadSystemInfo();
        });

        btnClearLog.setOnClickListener(v -> {
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Очистка лога")
                    .setMessage("Вы уверены, что хотите очистить системный лог?")
                    .setPositiveButton("Очистить", (dialog, which) -> {
                        adminViewModel.clearSystemLog();
                    })
                    .setNegativeButton("Отмена", null)
                    .show();
        });

        btnBackup.setOnClickListener(v -> {
            showBackupDialog();
        });
    }

    private void loadSystemInfo() {
        // Информация о памяти
        Runtime runtime = Runtime.getRuntime();
        long usedMemory = (runtime.totalMemory() - runtime.freeMemory()) / 1024 / 1024;
        long totalMemory = runtime.totalMemory() / 1024 / 1024;
        long maxMemory = runtime.maxMemory() / 1024 / 1024;

        String memoryInfo = String.format(Locale.getDefault(),
                "Использовано памяти: %d MB / %d MB (макс: %d MB)",
                usedMemory, totalMemory, maxMemory);

        if (tvMemoryInfo != null) {
            tvMemoryInfo.setText(memoryInfo);
        }

        // Информация о базе данных
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault());
        String dbInfo = "Текущее время: " + sdf.format(new Date()) + "\n" +
                "Статус БД: активна";

        if (tvDbInfo != null) {
            tvDbInfo.setText(dbInfo);
        }
    }

    private void showBackupDialog() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Резервное копирование")
                .setMessage("Создать резервную копию данных?")
                .setPositiveButton("Создать", (dialog, which) -> {
                    if (progressIndicator != null) {
                        progressIndicator.setVisibility(View.VISIBLE);
                    }

                    adminViewModel.createBackup(new AdminViewModel.BackupCallback() {
                        @Override
                        public void onProgress(int progress) {
                            // Обновление прогресса
                        }

                        @Override
                        public void onSuccess(String backupName) {
                            if (progressIndicator != null) {
                                progressIndicator.setVisibility(View.GONE);
                            }
                            showInfoDialog("Успех", "Резервная копия создана:\n" + backupName);
                        }

                        @Override
                        public void onError(String error) {
                            if (progressIndicator != null) {
                                progressIndicator.setVisibility(View.GONE);
                            }
                            showInfoDialog("Ошибка", error);
                        }
                    });
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void showInfoDialog(String title, String message) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }
}