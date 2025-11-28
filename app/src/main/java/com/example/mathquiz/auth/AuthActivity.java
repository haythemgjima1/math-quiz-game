package com.example.mathquiz.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.mathquiz.R;
import com.example.mathquiz.home.MainHomeActivity;
import com.example.mathquiz.onboarding.OnboardPagerActivity;
import com.example.mathquiz.util.PrefsManager;

/**
 * Activity for user authentication (Sign In / Sign Up)
 */
public class AuthActivity extends AppCompatActivity {
    private static final String TAG = "AuthActivity";
    public static final String EXTRA_IS_SIGNUP = "is_signup";
    
    private ImageView ivAuthImage;
    private EditText etEmail, etPassword;
    private Button btnAuth;
    private TextView tvSwitch, tvTitle;
    private ProgressBar progressBar;
    
    private boolean isSignUpMode = false;
    private AuthManager authManager;
    private PrefsManager prefsManager;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);
        
        authManager = new AuthManager(this);
        prefsManager = new PrefsManager(this);
        
        // Check if we're in sign up or sign in mode
        isSignUpMode = getIntent().getBooleanExtra(EXTRA_IS_SIGNUP, false);
        
        initViews();
        updateUI();
    }
    
    private void initViews() {
        ivAuthImage = findViewById(R.id.ivAuthImage);
        tvTitle = findViewById(R.id.tvAuthTitle);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnAuth = findViewById(R.id.btnAuth);
        tvSwitch = findViewById(R.id.tvSwitch);
        progressBar = findViewById(R.id.progressBar);
        
        btnAuth.setOnClickListener(v -> handleAuth());
        tvSwitch.setOnClickListener(v -> toggleMode());
    }
    
    private void updateUI() {
        if (isSignUpMode) {
            ivAuthImage.setImageResource(R.drawable.sign_up);
            tvTitle.setText("Sign Up");
            btnAuth.setText("Sign Up");
            tvSwitch.setText("Already have an account? Sign In");
        } else {
            ivAuthImage.setImageResource(R.drawable.sign_in);
            tvTitle.setText("Sign In");
            btnAuth.setText("Sign In");
            tvSwitch.setText("Don't have an account? Sign Up");
        }
    }
    
    private void toggleMode() {
        isSignUpMode = !isSignUpMode;
        updateUI();
        clearInputs();
    }
    
    private void clearInputs() {
        etEmail.setText("");
        etPassword.setText("");
        etEmail.setError(null);
        etPassword.setError(null);
    }
    
    private void handleAuth() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        
        // Validation
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return;
        }
        
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Please enter a valid email");
            etEmail.requestFocus();
            return;
        }
        
        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            etPassword.requestFocus();
            return;
        }
        
        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            etPassword.requestFocus();
            return;
        }
        
        // Show progress
        setLoading(true);
        
        if (isSignUpMode) {
            signUp(email, password);
        } else {
            signIn(email, password);
        }
    }
    
    private void signUp(String email, String password) {
        authManager.signUp(email, password, new AuthManager.AuthCallback() {
            @Override
            public void onSuccess(String userId) {
                runOnUiThread(() -> {
                    setLoading(false);
                    Toast.makeText(AuthActivity.this, "Sign up successful!", Toast.LENGTH_SHORT).show();
                    navigateToOnboarding();
                });
            }
            
            @Override
            public void onFailure(String error) {
                runOnUiThread(() -> {
                    setLoading(false);
                    Toast.makeText(AuthActivity.this, "Sign up failed: " + error, Toast.LENGTH_LONG).show();
                });
            }
        });
    }
    
    private void signIn(String email, String password) {
        authManager.signIn(email, password, new AuthManager.AuthCallback() {
            @Override
            public void onSuccess(String userId) {
                // After successful sign in, load profile from database
                authManager.loadProfile(new AuthManager.ProfileCallback() {
                    @Override
                    public void onSuccess() {
                        // Profile loaded successfully from database
                        runOnUiThread(() -> {
                            setLoading(false);
                            
                            // Check if profile has first name, last name, and age
                            if (prefsManager.isProfileComplete()) {
                                // Profile is complete - skip onboarding, go directly to home
                                prefsManager.setOnboardingCompleted(true);
                                Toast.makeText(AuthActivity.this, "Welcome back!", Toast.LENGTH_SHORT).show();
                                navigateToHome();
                            } else {
                                // Profile incomplete - go to onboarding
                                Toast.makeText(AuthActivity.this, "Please complete your profile", Toast.LENGTH_SHORT).show();
                                navigateToOnboarding();
                            }
                        });
                    }
                    
                    @Override
                    public void onFailure(String error) {
                        // No profile in database - user needs to complete onboarding
                        runOnUiThread(() -> {
                            setLoading(false);
                            Toast.makeText(AuthActivity.this, "Welcome! Please complete your profile.", Toast.LENGTH_SHORT).show();
                            navigateToOnboarding();
                        });
                    }
                });
            }
            
            @Override
            public void onFailure(String error) {
                runOnUiThread(() -> {
                    setLoading(false);
                    Toast.makeText(AuthActivity.this, "Sign in failed: " + error, Toast.LENGTH_LONG).show();
                });
            }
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
    
    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnAuth.setEnabled(!loading);
        etEmail.setEnabled(!loading);
        etPassword.setEnabled(!loading);
        tvSwitch.setEnabled(!loading);
    }
}
