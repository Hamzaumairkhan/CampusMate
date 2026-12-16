package com.example.campusmate;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class MainPagerAdapter extends FragmentStateAdapter {

    public MainPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new HomeDashboardFragment();
            case 1:
                return new AssignmentsFragment();
            case 2:
                return new NotesFragment();
            case 3:
                return new CoursesFragment();
            default:
                return new HomeDashboardFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 4;
    }
}
