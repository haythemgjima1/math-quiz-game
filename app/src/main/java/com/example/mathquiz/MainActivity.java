package com.example.mathquiz;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.example.mathquiz.auth.AuthActivity;
import com.example.mathquiz.home.MainHomeActivity;
import com.example.mathquiz.onboarding.OnboardPagerActivity;
import com.example.mathquiz.util.PrefsManager;

/**
 * Welcome/Splash screen - entry point of the app
 */
public class MainActivity extends AppCompatActivity {
    private PrefsManager prefsManager;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        prefsManager = new PrefsManager(this);
        
        // Check if user is logged in with complete profile
        if (prefsManager.isLoggedIn() && prefsManager.isProfileComplete() && prefsManager.isOnboardingCompleted()) {
            // Logged in user with complete profile - go to home
            navigateToHome();
            return;
        } else if (prefsManager.isGuestMode() && prefsManager.isOnboardingCompleted()) {
            // Guest user who completed onboarding - go to home
            navigateToHome();
            return;
        }
        
        // Show welcome screen for logged out users or users without complete profile
        setContentView(R.layout.activity_welcome);
        setupButtons();
    }
    
    private void setupButtons() {
        Button btnSignIn = findViewById(R.id.btnSignIn);
        Button btnSignUp = findViewById(R.id.btnSignUp);
        Button btnGuest = findViewById(R.id.btnGuest);
        
        btnSignIn.setOnClickListener(v -> {
            Intent intent = new Intent(this, AuthActivity.class);
            intent.putExtra(AuthActivity.EXTRA_IS_SIGNUP, false);
            startActivity(intent);
        });
        
        btnSignUp.setOnClickListener(v -> {
            Intent intent = new Intent(this, AuthActivity.class);
            intent.putExtra(AuthActivity.EXTRA_IS_SIGNUP, true);
            startActivity(intent);
        });
        
        btnGuest.setOnClickListener(v -> {
            prefsManager.setGuestMode(true);
            navigateToOnboarding();
        });
    }
    
    private void navigateToOnboarding() {
        Intent intent = new Intent(this, OnboardPagerActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
    private void navigateToHome() {
        Intent intent = new Intent(this, MainHomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
