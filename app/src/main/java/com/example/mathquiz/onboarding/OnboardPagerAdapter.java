package com.example.mathquiz.onboarding;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

/**
 * ViewPager2 adapter for onboarding pages
 */
public class OnboardPagerAdapter extends FragmentStateAdapter {
    private final OnboardDataListener listener;
    
    public OnboardPagerAdapter(FragmentActivity activity, OnboardDataListener listener) {
        super(activity);
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return OnboardPageFragment.newInstance(position, listener);
    }
    
    @Override
    public int getItemCount() {
        return 3; // 3 onboarding pages
    }
    
    /**
     * Interface for communicating data from fragments to activity
     */
    public interface OnboardDataListener {
        void onFirstNameChanged(String name);
        void onLastNameChanged(String name);
        void onAgeChanged(int age);
    }
}
