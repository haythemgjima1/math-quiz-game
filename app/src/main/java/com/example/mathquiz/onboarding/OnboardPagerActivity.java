package com.example.mathquiz.onboarding;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;
import com.example.mathquiz.R;
import com.example.mathquiz.auth.AuthManager;
import com.example.mathquiz.home.MainHomeActivity;
import com.example.mathquiz.util.PrefsManager;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

/**
 * Onboarding pager activity with 3 pages for collecting user profile
 */
public class OnboardPagerActivity extends AppCompatActivity implements OnboardPagerAdapter.OnboardDataListener {
    private ViewPager2 viewPager;
    private TabLayout tabLayout;
    private Button btnNext;
    private Button btnBack;
    
    private PrefsManager prefsManager;
    private AuthManager authManager;
    
    private String firstName = "";
    private String lastName = "";
    private int age = 0;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboard_pager);
        
        prefsManager = new PrefsManager(this);
        authManager = new AuthManager(this);
        
        // Check if already completed
        if (prefsManager.isOnboardingCompleted()) {
            navigateToHome();
            return;
        }
        
        initViews();
        setupViewPager();
    }
    
    private void initViews() {
        viewPager = findViewById(R.id.viewPager);
        tabLayout = findViewById(R.id.tabLayout);
        btnNext = findViewById(R.id.btnNext);
        btnBack = findViewById(R.id.btnBack);
        
        btnNext.setOnClickListener(v -> handleNext());
        btnBack.setOnClickListener(v -> handleBack());
        
        updateButtons();
    }
    
    private void setupViewPager() {
        OnboardPagerAdapter adapter = new OnboardPagerAdapter(this, this);
        viewPager.setAdapter(adapter);
        
        // Link TabLayout with ViewPager2
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            // Optional: customize tab appearance
        }).attach();
        
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                updateButtons();
            }
        });
    }
    
    private void updateButtons() {
        int currentPage = viewPager.getCurrentItem();
        
        btnBack.setVisibility(currentPage == 0 ? android.view.View.GONE : android.view.View.VISIBLE);
        btnNext.setText(currentPage == 2 ? "Finish" : "Next");
    }
    
    private void handleNext() {
        int currentPage = viewPager.getCurrentItem();
        
        // Validate current page
        if (!validateCurrentPage(currentPage)) {
            return;
        }
        
        if (currentPage < 2) {
            viewPager.setCurrentItem(currentPage + 1, true);
        } else {
            finishOnboarding();
        }
    }
    
    private void handleBack() {
        int currentPage = viewPager.getCurrentItem();
        if (currentPage > 0) {
            viewPager.setCurrentItem(currentPage - 1, true);
        }
    }
    
    private boolean validateCurrentPage(int page) {
        switch (page) {
            case 0:
                if (firstName.isEmpty()) {
                    Toast.makeText(this, "Please enter your first name", Toast.LENGTH_SHORT).show();
                    return false;
                }
                break;
            case 1:
                if (lastName.isEmpty()) {
                    Toast.makeText(this, "Please enter your last name", Toast.LENGTH_SHORT).show();
                    return false;
                }
                break;
            case 2:
                if (age < 5 || age > 100) {
                    Toast.makeText(this, "Please enter a valid age (5-100)", Toast.LENGTH_SHORT).show();
                    return false;
                }
                break;
        }
        return true;
    }
    
    private void finishOnboarding() {
        // Save profile locally
        prefsManager.saveProfile(firstName, lastName, age);
        prefsManager.setOnboardingCompleted(true);
        
        // Save to Supabase if logged in
        if (authManager.isLoggedIn()) {
            authManager.saveProfile(firstName, lastName, age, new AuthManager.ProfileCallback() {
                @Override
                public void onSuccess() {
                    runOnUiThread(() -> {
                        Toast.makeText(OnboardPagerActivity.this, "Profile saved!", Toast.LENGTH_SHORT).show();
                        navigateToHome();
                    });
                }
                
                @Override
                public void onFailure(String error) {
                    runOnUiThread(() -> {
                        Toast.makeText(OnboardPagerActivity.this, "Profile saved locally", Toast.LENGTH_SHORT).show();
                        navigateToHome();
                    });
                }
            });
        } else {
            navigateToHome();
        }
    }
    
    private void navigateToHome() {
        Intent intent = new Intent(this, MainHomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
    // OnboardDataListener implementation
    @Override
    public void onFirstNameChanged(String name) {
        this.firstName = name;
    }
    
    @Override
    public void onLastNameChanged(String name) {
        this.lastName = name;
    }
    
    @Override
    public void onAgeChanged(int age) {
        this.age = age;
    }
}
