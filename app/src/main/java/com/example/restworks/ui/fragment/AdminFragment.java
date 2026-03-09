package com.example.restworks.ui.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.viewpager2.widget.ViewPager2;
import com.example.restworks.R;
import com.example.restworks.ui.adapter.AdminPagerAdapter;
import com.example.restworks.utils.SharedPrefsManager;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class AdminFragment extends BaseFragment {

    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private AdminPagerAdapter pagerAdapter;
    private SharedPrefsManager prefsManager;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        prefsManager = SharedPrefsManager.getInstance(requireContext());

        // Проверяем права доступа (дополнительная защита)
        if (!checkAdminAccess()) {
            return;
        }

        Log.d("AdminFragment", "AdminFragment создан");

        initViews(view);
        setupViewPager();
        setupTabLayout();
    }

    private boolean checkAdminAccess() {
        String userRole = prefsManager.getUserRole();
        if (userRole == null || !"admin".equals(userRole)) {
            Toast.makeText(requireContext(),
                    "Доступ запрещен. Только для администраторов.",
                    Toast.LENGTH_LONG).show();

            // Возвращаемся на предыдущий экран
            if (navController != null) {
                navController.popBackStack();
            }
            return false;
        }
        return true;
    }

    private void initViews(View view) {
        tabLayout = view.findViewById(R.id.tab_layout);
        viewPager = view.findViewById(R.id.view_pager);
    }

    private void setupViewPager() {
        pagerAdapter = new AdminPagerAdapter(requireActivity());
        viewPager.setAdapter(pagerAdapter);
    }

    private void setupTabLayout() {
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 0:
                    tab.setText("Управление меню");
                    tab.setIcon(R.drawable.ic_menu);
                    break;
                case 1:
                    tab.setText("Управление пользователями");
                    tab.setIcon(R.drawable.ic_user);
                    break;
                case 2:
                    tab.setText("Статистика");
                    tab.setIcon(R.drawable.ic_statistics);
                    break;
            }
        }).attach();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        tabLayout = null;
        viewPager = null;
        pagerAdapter = null;
    }
}