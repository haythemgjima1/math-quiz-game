package com.example.mathquiz.util;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * SharedPreferences manager for storing tokens, user settings, and app state
 */
public class PrefsManager {
    private static final String PREF_NAME = "MathQuizPrefs";
    
    // Keys for authentication
    private static final String KEY_ACCESS_TOKEN = "access_token";
    private static final String KEY_REFRESH_TOKEN = "refresh_token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_IS_GUEST = "is_guest";
    
    // Keys for user profile
    private static final String KEY_FIRST_NAME = "first_name";
    private static final String KEY_LAST_NAME = "last_name";
    private static final String KEY_AGE = "age";
    
    // Keys for settings
    private static final String KEY_QUESTIONS_PER_SESSION = "questions_per_session";
    private static final String KEY_OFFLINE_MODE = "offline_mode";
    private static final String KEY_SOUND_ENABLED = "sound_enabled";
    
    // Keys for onboarding
    private static final String KEY_ONBOARDING_COMPLETED = "onboarding_completed";
    
    private final SharedPreferences prefs;
    
    public PrefsManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }
    
    // Authentication methods
    public void saveTokens(String accessToken, String refreshToken) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .apply();
    }
    
    public String getAccessToken() {
        return prefs.getString(KEY_ACCESS_TOKEN, null);
    }
    
    public String getRefreshToken() {
        return prefs.getString(KEY_REFRESH_TOKEN, null);
    }
    
    public void saveUserId(String userId) {
        prefs.edit().putString(KEY_USER_ID, userId).apply();
    }
    
    public String getUserId() {
        return prefs.getString(KEY_USER_ID, null);
    }
    
    public void saveUserEmail(String email) {
        prefs.edit().putString(KEY_USER_EMAIL, email).apply();
    }
    
    public String getUserEmail() {
        return prefs.getString(KEY_USER_EMAIL, null);
    }
    
    public void setGuestMode(boolean isGuest) {
        prefs.edit().putBoolean(KEY_IS_GUEST, isGuest).apply();
    }
    
    public boolean isGuestMode() {
        return prefs.getString(KEY_ACCESS_TOKEN, null) == null || 
               prefs.getBoolean(KEY_IS_GUEST, false);
    }
    
    public boolean isLoggedIn() {
        return prefs.getString(KEY_ACCESS_TOKEN, null) != null && 
               !prefs.getBoolean(KEY_IS_GUEST, false);
    }
    
    // Profile methods
    public void saveProfile(String firstName, String lastName, int age) {
        prefs.edit()
            .putString(KEY_FIRST_NAME, firstName)
            .putString(KEY_LAST_NAME, lastName)
            .putInt(KEY_AGE, age)
            .apply();
    }
    
    public String getFirstName() {
        return prefs.getString(KEY_FIRST_NAME, "");
    }
    
    public String getLastName() {
        return prefs.getString(KEY_LAST_NAME, "");
    }
    
    public int getAge() {
        return prefs.getInt(KEY_AGE, 0);
    }
    
    public boolean isProfileComplete() {
        String firstName = getFirstName();
        String lastName = getLastName();
        int age = getAge();
        
        return firstName != null && !firstName.isEmpty() && 
               lastName != null && !lastName.isEmpty() && 
               age > 0;
    }
    
    // Settings methods
    public void setQuestionsPerSession(int count) {
        prefs.edit().putInt(KEY_QUESTIONS_PER_SESSION, count).apply();
    }
    
    public int getQuestionsPerSession() {
        return prefs.getInt(KEY_QUESTIONS_PER_SESSION, 10); // Default 10 questions
    }
    
    public void setOfflineMode(boolean enabled) {
        prefs.edit().putBoolean(KEY_OFFLINE_MODE, enabled).apply();
    }
    
    public boolean isOfflineMode() {
        return prefs.getBoolean(KEY_OFFLINE_MODE, false);
    }
    
    public void setSoundEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply();
    }
    
    public boolean isSoundEnabled() {
        return prefs.getBoolean(KEY_SOUND_ENABLED, true); // Default enabled
    }
    
    // Onboarding
    public void setOnboardingCompleted(boolean completed) {
        prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, completed).apply();
    }
    
    public boolean isOnboardingCompleted() {
        return prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false);
    }
    
    // Clear data
    public void clearAuth() {
        prefs.edit()
            .remove(KEY_ACCESS_TOKEN)
            .remove(KEY_REFRESH_TOKEN)
            .remove(KEY_USER_ID)
            .remove(KEY_USER_EMAIL)
            .remove(KEY_IS_GUEST)
            .apply();
    }
    
    public void clearAll() {
        prefs.edit().clear().apply();
    }
}
