package com.example.restworks.ui.fragment;

import androidx.appcompat.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.restworks.R;
import com.example.restworks.data.entity.User;
import com.example.restworks.ui.adapter.UserAdapter;
import com.example.restworks.ui.viewmodel.AdminViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import java.util.List;

public class UserManagementFragment extends BaseFragment {

    // ViewModel
    private AdminViewModel adminViewModel;

    // UI Components
    private RecyclerView recyclerView;
    private UserAdapter userAdapter;
    private FloatingActionButton fabAddUser;
    private ProgressBar progressBar;
    private TextView tvEmptyState;
    private MaterialButton btnFilterWaiters;
    private MaterialButton btnFilterAdmins;
    private MaterialButton btnFilterAll;
    private TextView tvTotalUsers;

    // Состояние фильтра
    private String currentFilter = "all"; // "all", "waiters", "admins"

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_user_management, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupViewModel();
        setupRecyclerView();
        setupListeners();
        loadData();
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recycler_users);
        fabAddUser = view.findViewById(R.id.fab_add_user);
        progressBar = view.findViewById(R.id.progress_bar);
        tvEmptyState = view.findViewById(R.id.tv_empty_state);
        btnFilterWaiters = view.findViewById(R.id.btn_filter_waiters);
        btnFilterAdmins = view.findViewById(R.id.btn_filter_admins);
        btnFilterAll = view.findViewById(R.id.btn_filter_all);
        tvTotalUsers = view.findViewById(R.id.tv_total_users);

        // Устанавливаем начальное состояние кнопок
        updateFilterButtons("all");
    }

    private void setupViewModel() {
        adminViewModel = new ViewModelProvider(requireActivity()).get(AdminViewModel.class);

        // Наблюдаем за списком пользователей
        adminViewModel.getFilteredUsers(currentFilter).observe(getViewLifecycleOwner(), users -> {
            updateUsersList(users);
        });

        // Наблюдаем за состоянием действий
        adminViewModel.getActionState().observe(getViewLifecycleOwner(), state -> {
            if (state instanceof AdminViewModel.AdminActionState.Loading) {
                showLoading(true);
                String message = ((AdminViewModel.AdminActionState.Loading) state).message;
                if (message != null) {
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                }
            } else if (state instanceof AdminViewModel.AdminActionState.Success) {
                showLoading(false);
                String message = ((AdminViewModel.AdminActionState.Success) state).message;
                if (message != null) {
                    Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
                }
            } else if (state instanceof AdminViewModel.AdminActionState.Error) {
                showLoading(false);
                String message = ((AdminViewModel.AdminActionState.Error) state).message;
                if (message != null) {
                    showErrorDialog("Ошибка", message);
                }
            }
        });

        // Наблюдаем за общим количеством пользователей
        adminViewModel.getTotalUsersCount().observe(getViewLifecycleOwner(), count -> {
            tvTotalUsers.setText("Всего: " + count);
        });
    }

    private void setupRecyclerView() {
        userAdapter = new UserAdapter(new UserAdapter.OnUserClickListener() {
            @Override
            public void onUserClick(User user) {
                showEditUserDialog(user);
            }

            @Override
            public void onUserLongClick(User user) {
                showUserOptionsDialog(user);
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(userAdapter);
    }

    private void setupListeners() {
        fabAddUser.setOnClickListener(v -> showAddUserDialog());

        btnFilterAll.setOnClickListener(v -> {
            updateFilterButtons("all");
            currentFilter = "all";
            adminViewModel.setUserFilter("all");
        });

        btnFilterWaiters.setOnClickListener(v -> {
            updateFilterButtons("waiters");
            currentFilter = "waiters";
            adminViewModel.setUserFilter("waiters");
        });

        btnFilterAdmins.setOnClickListener(v -> {
            updateFilterButtons("admins");
            currentFilter = "admins";
            adminViewModel.setUserFilter("admins");
        });
    }

    private void updateFilterButtons(String activeFilter) {
        // Сбрасываем все кнопки
        btnFilterAll.setBackgroundColor(requireContext().getColor(android.R.color.transparent));
        btnFilterWaiters.setBackgroundColor(requireContext().getColor(android.R.color.transparent));
        btnFilterAdmins.setBackgroundColor(requireContext().getColor(android.R.color.transparent));

        // Подсвечиваем активную кнопку
        int activeColor = requireContext().getColor(R.color.primary);
        switch (activeFilter) {
            case "all":
                btnFilterAll.setBackgroundColor(activeColor);
                break;
            case "waiters":
                btnFilterWaiters.setBackgroundColor(activeColor);
                break;
            case "admins":
                btnFilterAdmins.setBackgroundColor(activeColor);
                break;
        }
    }

    private void updateUsersList(List<User> users) {
        if (users == null || users.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            tvEmptyState.setVisibility(View.VISIBLE);
            tvEmptyState.setText("Нет пользователей");
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            tvEmptyState.setVisibility(View.GONE);
            userAdapter.submitList(users);
        }
        showLoading(false);
    }

    private void loadData() {
        showLoading(true);
        adminViewModel.loadUsers();
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    // ============= ДИАЛОГИ =============

    private void showAddUserDialog() {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_user, null);
        builder.setView(dialogView);

        // Инициализация полей
        TextInputEditText etUsername = dialogView.findViewById(R.id.et_username);
        TextInputEditText etPassword = dialogView.findViewById(R.id.et_password);
        TextInputEditText etConfirmPassword = dialogView.findViewById(R.id.et_confirm_password);
        TextInputEditText etFullName = dialogView.findViewById(R.id.et_full_name);
        TextInputEditText etEmail = dialogView.findViewById(R.id.et_email);
        TextInputEditText etPhone = dialogView.findViewById(R.id.et_phone);

        // Заменяем MaterialButtonToggleButton на MaterialButton
        MaterialButton btnRoleWaiter = dialogView.findViewById(R.id.btn_role_waiter);
        MaterialButton btnRoleAdmin = dialogView.findViewById(R.id.btn_role_admin);

        builder.setTitle("Добавить пользователя")
                .setPositiveButton("Сохранить", null)
                .setNegativeButton("Отмена", null);

        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(dialogInterface -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                // Валидация полей
                String username = etUsername.getText().toString().trim();
                String password = etPassword.getText().toString().trim();
                String confirmPassword = etConfirmPassword.getText().toString().trim();
                String fullName = etFullName.getText().toString().trim();
                String email = etEmail.getText().toString().trim();
                String phone = etPhone.getText().toString().trim();

                // Определяем выбранную роль
                String role = btnRoleAdmin.isChecked() ? "admin" : "waiter";

                // Проверка обязательных полей
                if (username.isEmpty()) {
                    etUsername.setError("Введите логин");
                    return;
                }
                if (password.isEmpty()) {
                    etPassword.setError("Введите пароль");
                    return;
                }
                if (password.length() < 4) {
                    etPassword.setError("Пароль должен быть не менее 4 символов");
                    return;
                }
                if (!password.equals(confirmPassword)) {
                    etConfirmPassword.setError("Пароли не совпадают");
                    return;
                }
                if (fullName.isEmpty()) {
                    etFullName.setError("Введите имя");
                    return;
                }

                // Создание пользователя
                User newUser = new User(username, password, fullName, role);
                newUser.setEmail(email.isEmpty() ? null : email);
                newUser.setPhone(phone.isEmpty() ? null : phone);

                adminViewModel.addUser(newUser);
                dialog.dismiss();
            });
        });

        dialog.show();
    }

    private void showEditUserDialog(User user) {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_edit_user, null);
        builder.setView(dialogView);

        // Инициализация полей
        TextInputEditText etFullName = dialogView.findViewById(R.id.et_full_name);
        TextInputEditText etEmail = dialogView.findViewById(R.id.et_email);
        TextInputEditText etPhone = dialogView.findViewById(R.id.et_phone);
        TextInputEditText etNewPassword = dialogView.findViewById(R.id.et_new_password);
        TextInputEditText etConfirmPassword = dialogView.findViewById(R.id.et_confirm_password);

        // Заменяем MaterialButtonToggleButton на MaterialButton
        MaterialButton btnRoleWaiter = dialogView.findViewById(R.id.btn_role_waiter);
        MaterialButton btnRoleAdmin = dialogView.findViewById(R.id.btn_role_admin);
        TextView tvUsername = dialogView.findViewById(R.id.tv_username);

        // Заполнение полей
        tvUsername.setText("Логин: " + user.getUsername());
        etFullName.setText(user.getFullName());
        etEmail.setText(user.getEmail());
        etPhone.setText(user.getPhone());

        // Устанавливаем выбранную роль
        if ("admin".equals(user.getRole())) {
            btnRoleAdmin.setChecked(true);
            btnRoleWaiter.setChecked(false);
        } else {
            btnRoleWaiter.setChecked(true);
            btnRoleAdmin.setChecked(false);
        }

        builder.setTitle("Редактировать пользователя")
                .setPositiveButton("Сохранить", null)
                .setNegativeButton("Отмена", null)
                .setNeutralButton("Удалить", (dialog, which) -> showDeleteUserConfirmation(user));

        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(dialogInterface -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                // Валидация полей
                String fullName = etFullName.getText().toString().trim();
                String email = etEmail.getText().toString().trim();
                String phone = etPhone.getText().toString().trim();
                String newPassword = etNewPassword.getText().toString().trim();
                String confirmPassword = etConfirmPassword.getText().toString().trim();
                String role = btnRoleAdmin.isChecked() ? "admin" : "waiter";

                if (fullName.isEmpty()) {
                    etFullName.setError("Введите имя");
                    return;
                }

                if (!newPassword.isEmpty() && newPassword.length() < 4) {
                    etNewPassword.setError("Пароль должен быть не менее 4 символов");
                    return;
                }

                if (!newPassword.isEmpty() && !newPassword.equals(confirmPassword)) {
                    etConfirmPassword.setError("Пароли не совпадают");
                    return;
                }

                // Обновление пользователя
                user.setFullName(fullName);
                user.setEmail(email.isEmpty() ? null : email);
                user.setPhone(phone.isEmpty() ? null : phone);
                user.setRole(role);

                if (!newPassword.isEmpty()) {
                    user.setPassword(newPassword);
                }

                adminViewModel.updateUser(user);
                dialog.dismiss();
            });
        });

        dialog.show();
    }

    private void showUserOptionsDialog(User user) {
        String[] options = {"Редактировать", "Деактивировать", "Отмена"};

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext());
        builder.setTitle("Действия с пользователем")
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0: // Редактировать
                            showEditUserDialog(user);
                            break;
                        case 1: // Деактивировать
                            showDeactivateUserConfirmation(user);
                            break;
                    }
                })
                .show();
    }

    private void showDeleteUserConfirmation(User user) {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext());
        builder.setTitle("Удаление пользователя")
                .setMessage("Вы уверены, что хотите удалить пользователя " + user.getFullName() + "?")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    adminViewModel.deleteUser(user.getId());
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void showDeactivateUserConfirmation(User user) {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext());
        builder.setTitle("Деактивация пользователя")
                .setMessage("Деактивировать пользователя " + user.getFullName() + "?")
                .setPositiveButton("Деактивировать", (dialog, which) -> {
                    adminViewModel.deactivateUser(user.getId());
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void showErrorDialog(String title, String message) {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext());
        builder.setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }
}