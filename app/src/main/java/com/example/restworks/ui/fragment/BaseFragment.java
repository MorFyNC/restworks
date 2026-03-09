package com.example.restworks.ui.fragment;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

public abstract class BaseFragment extends Fragment {

    protected NavController navController;

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Безопасно получаем NavController
        try {
            navController = Navigation.findNavController(view);
        } catch (Exception e) {
            // Если не удалось получить NavController, пробуем найти его через родительский view
            View parent = (View) view.getParent();
            while (parent != null) {
                try {
                    navController = Navigation.findNavController(parent);
                    break;
                } catch (Exception ex) {
                    parent = (View) parent.getParent();
                }
            }
        }
    }

    protected void showToast(String message) {
        if (getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }

    protected void showLongToast(String message) {
        if (getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();
        }
    }

    protected boolean hasNavController() {
        return navController != null;
    }

    protected void safeNavigate(int actionId) {
        if (navController != null) {
            try {
                navController.navigate(actionId);
            } catch (Exception e) {
                showToast("Ошибка навигации: " + e.getMessage());
            }
        } else {
            showToast("Навигация недоступна");
        }
    }

    protected void safeNavigate(int actionId, Bundle args) {
        if (navController != null) {
            try {
                navController.navigate(actionId, args);
            } catch (Exception e) {
                showToast("Ошибка навигации: " + e.getMessage());
            }
        } else {
            showToast("Навигация недоступна");
        }
    }
}