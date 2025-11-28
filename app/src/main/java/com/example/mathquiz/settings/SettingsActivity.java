package com.example.mathquiz.settings;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.NumberPicker;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.mathquiz.R;
import com.example.mathquiz.auth.AuthManager;
import com.example.mathquiz.util.PrefsManager;
import com.example.mathquiz.util.ToastHelper;
import android.content.Intent;
import com.example.mathquiz.MainActivity;

/**
 * Settings activity for profile management
 */
public class SettingsActivity extends AppCompatActivity {
    private static final String TAG = "SettingsActivity";

    private PrefsManager prefsManager;
    private AuthManager authManager;

    private NumberPicker npQuestions;
    private EditText etFirstName;
    private EditText etLastName;
    private EditText etAge;
    private Button btnUpdateProfile;
    private Button btnClearData;
    private Button btnSignOut;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Settings");
        }

        prefsManager = new PrefsManager(this);
        authManager = new AuthManager(this);

        initViews();
        loadQuizPreferences();
        loadProfile();
    }

    private void initViews() {
        npQuestions = findViewById(R.id.npQuestions);
        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etAge = findViewById(R.id.etAge);
        btnUpdateProfile = findViewById(R.id.btnUpdateProfile);
        btnClearData = findViewById(R.id.btnClearData);
        btnSignOut = findViewById(R.id.btnSignOut);

        // Configure number picker
        npQuestions.setMinValue(5);
        npQuestions.setMaxValue(20);
        npQuestions.setWrapSelectorWheel(false);
        npQuestions.setOnValueChangedListener((picker, oldVal, newVal) -> {
            prefsManager.setQuestionsPerSession(newVal);
            ToastHelper.showSuccess(this, "Questions per session: " + newVal);
        });

        btnUpdateProfile.setOnClickListener(v -> updateProfile());
        btnClearData.setOnClickListener(v -> confirmClearData());
        btnSignOut.setOnClickListener(v -> confirmSignOut());

        // Hide sign out if guest
        if (prefsManager.isGuestMode()) {
            btnSignOut.setVisibility(android.view.View.GONE);
        }
    }

    private void loadQuizPreferences() {
        npQuestions.setValue(prefsManager.getQuestionsPerSession());
    }

    private void loadProfile() {
        etFirstName.setText(prefsManager.getFirstName());
        etLastName.setText(prefsManager.getLastName());
        int age = prefsManager.getAge();
        if (age > 0) {
            etAge.setText(String.valueOf(age));
        }
    }

    private void updateProfile() {
        // Get input values
        String firstName = etFirstName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();
        String ageStr = etAge.getText().toString().trim();

        // Validate input
        if (firstName.isEmpty()) {
            ToastHelper.showError(this, "Please enter your first name");
            etFirstName.requestFocus();
            return;
        }

        if (lastName.isEmpty()) {
            ToastHelper.showError(this, "Please enter your last name");
            etLastName.requestFocus();
            return;
        }

        if (ageStr.isEmpty()) {
            ToastHelper.showError(this, "Please enter your age");
            etAge.requestFocus();
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageStr);
        } catch (NumberFormatException e) {
            ToastHelper.showError(this, "Please enter a valid age");
            etAge.requestFocus();
            return;
        }

        if (age < 1 || age > 120) {
            ToastHelper.showError(this, "Please enter a valid age (1-120)");
            etAge.requestFocus();
            return;
        }

        // Save locally
        prefsManager.saveProfile(firstName, lastName, age);

        // Save to database if logged in
        if (prefsManager.isGuestMode()) {
            ToastHelper.showSuccess(this, "Profile updated locally (Guest mode)");
        } else {
            // Update in database
            authManager.saveProfile(firstName, lastName, age, new AuthManager.ProfileCallback() {
                @Override
                public void onSuccess() {
                    runOnUiThread(() -> {
                        ToastHelper.showSuccess(SettingsActivity.this, "Profile updated successfully!");
                        Log.d(TAG, "Profile updated in database");
                    });
                }

                @Override
                public void onFailure(String error) {
                    runOnUiThread(() -> {
                        ToastHelper.showError(SettingsActivity.this, "Failed to update profile: " + error);
                        Log.e(TAG, "Failed to update profile: " + error);
                    });
                }
            });
        }
    }

    private void confirmClearData() {
        new AlertDialog.Builder(this)
                .setTitle("Clear Data")
                .setMessage("Are you sure you want to clear all local data? This will log you out.")
                .setPositiveButton("Clear", (dialog, which) -> clearData())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void clearData() {
        prefsManager.clearAll();
        Toast.makeText(this, "Data cleared", Toast.LENGTH_SHORT).show();
        navigateToWelcome();
    }

    private void confirmSignOut() {
        new AlertDialog.Builder(this)
                .setTitle("Sign Out")
                .setMessage("Are you sure you want to sign out?")
                .setPositiveButton("Sign Out", (dialog, which) -> signOut())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void signOut() {
        authManager.signOut();
        Toast.makeText(this, "Signed out", Toast.LENGTH_SHORT).show();
        navigateToWelcome();
    }

    private void navigateToWelcome() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
