package com.example.restworks.ui.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import com.example.restworks.ui.fragment.MenuManagementFragment;
import com.example.restworks.ui.fragment.UserManagementFragment;
import com.example.restworks.ui.fragment.StatisticsFragment;

public class AdminPagerAdapter extends FragmentStateAdapter {

    public AdminPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new MenuManagementFragment();
            case 1:
                return new UserManagementFragment();
            case 2:
                return new StatisticsFragment();
            default:
                return new MenuManagementFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 3; // Количество вкладок
    }
}