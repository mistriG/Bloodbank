package com.example.bloodbank.adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.bloodbank.fragments.BloodRequestsListFragment;

/**
 * ViewPager adapter for Blood Requests tabs
 */
public class BloodRequestsPagerAdapter extends FragmentStateAdapter {

    public BloodRequestsPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return BloodRequestsListFragment.newInstance(BloodRequestsListFragment.TYPE_ALL);
            case 1:
                return BloodRequestsListFragment.newInstance(BloodRequestsListFragment.TYPE_MY_REQUESTS);
            default:
                return BloodRequestsListFragment.newInstance(BloodRequestsListFragment.TYPE_ALL);
        }
    }

    @Override
    public int getItemCount() {
        return 2; // All Requests and My Requests
    }
}
