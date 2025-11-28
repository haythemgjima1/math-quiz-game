package com.example.mathquiz.auth;

import android.content.Context;
import android.util.Log;
import androidx.annotation.NonNull;
import com.example.mathquiz.network.RetrofitClient;
import com.example.mathquiz.network.SupabaseAuthApi;
import com.example.mathquiz.network.SupabaseRestApi;
import com.example.mathquiz.model.Profile;
import com.example.mathquiz.util.JsonUtils;
import com.example.mathquiz.util.PrefsManager;
import com.google.gson.JsonObject;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.List;

/**
 * Manager class for handling authentication and token management
 */
public class AuthManager {
    private static final String TAG = "AuthManager";
    
    private final Context context;
    private final PrefsManager prefsManager;
    private final SupabaseAuthApi authApi;
    
    public AuthManager(Context context) {
        this.context = context;
        this.prefsManager = new PrefsManager(context);
        this.authApi = RetrofitClient.getSupabaseAuthClient(context)
            .create(SupabaseAuthApi.class);
    }
    
    /**
     * Sign up a new user
     */
    public void signUp(String email, String password, final AuthCallback callback) {
        JsonObject body = new JsonObject();
        body.addProperty("email", email);
        body.addProperty("password", password);
        
        authApi.signUp(body).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "Sign up response: " + response.body().toString());
                    handleAuthResponse(response.body(), email, callback);
                } else {
                    String error = "Sign up failed";
                    if (response.errorBody() != null) {
                        try {
                            String errorBody = response.errorBody().string();
                            Log.e(TAG, "Sign up error body: " + errorBody);
                            error = errorBody;
                        } catch (Exception e) {
                            Log.e(TAG, "Error reading error body", e);
                        }
                    }
                    Log.e(TAG, "Sign up failed with code: " + response.code());
                    callback.onFailure(error);
                }
            }
            
            @Override
            public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                Log.e(TAG, "Sign up network error", t);
                callback.onFailure("Network error: " + t.getMessage());
            }
        });
    }
    
    /**
     * Sign in an existing user
     */
    public void signIn(String email, String password, final AuthCallback callback) {
        JsonObject body = new JsonObject();
        body.addProperty("email", email);
        body.addProperty("password", password);
        
        authApi.signIn("password", body).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "Sign in response: " + response.body().toString());
                    handleAuthResponse(response.body(), email, callback);
                } else {
                    String error = "Sign in failed";
                    if (response.errorBody() != null) {
                        try {
                            String errorBody = response.errorBody().string();
                            Log.e(TAG, "Sign in error body: " + errorBody);
                            error = errorBody;
                        } catch (Exception e) {
                            Log.e(TAG, "Error reading error body", e);
                        }
                    }
                    Log.e(TAG, "Sign in failed with code: " + response.code());
                    callback.onFailure(error);
                }
            }
            
            @Override
            public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                Log.e(TAG, "Sign in network error", t);
                callback.onFailure("Network error: " + t.getMessage());
            }
        });
    }
    
    /**
     * Refresh access token using refresh token
     */
    public void refreshAccessToken(final TokenRefreshCallback callback) {
        String refreshToken = prefsManager.getRefreshToken();
        if (refreshToken == null) {
            callback.onFailure("No refresh token available");
            return;
        }
        
        JsonObject body = new JsonObject();
        body.addProperty("refresh_token", refreshToken);
        
        authApi.refreshToken("refresh_token", body).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                if (response.isSuccessful() && response.body() != null) {
                    JsonObject data = response.body();
                    String accessToken = JsonUtils.extractValue(data.toString(), "access_token");
                    String newRefreshToken = JsonUtils.extractValue(data.toString(), "refresh_token");
                    
                    if (accessToken != null) {
                        prefsManager.saveTokens(accessToken, newRefreshToken != null ? newRefreshToken : refreshToken);
                        callback.onSuccess(accessToken);
                    } else {
                        callback.onFailure("Invalid token response");
                    }
                } else {
                    callback.onFailure("Token refresh failed");
                }
            }
            
            @Override
            public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                Log.e(TAG, "Token refresh network error", t);
                callback.onFailure("Network error: " + t.getMessage());
            }
        });
    }
    
    /**
     * Handle authentication response and extract tokens
     */
    private void handleAuthResponse(JsonObject response, String email, AuthCallback callback) {
        try {
            Log.d(TAG, "Parsing auth response: " + response.toString());
            
            // Try to extract from nested structure first (Supabase returns data in nested object)
            String accessToken = null;
            String refreshToken = null;
            String userId = null;
            
            // Check if response has a nested object (like "data" or direct fields)
            if (response.has("access_token")) {
                accessToken = response.get("access_token").getAsString();
            }
            if (response.has("refresh_token")) {
                refreshToken = response.get("refresh_token").getAsString();
            }
            
            // Try to extract user data
            if (response.has("user") && response.get("user").isJsonObject()) {
                JsonObject user = response.getAsJsonObject("user");
                if (user.has("id")) {
                    userId = user.get("id").getAsString();
                }
            }
            
            Log.d(TAG, "Extracted - AccessToken: " + (accessToken != null ? "present" : "null") + 
                       ", RefreshToken: " + (refreshToken != null ? "present" : "null") +
                       ", UserId: " + (userId != null ? userId : "null"));
            
            if (accessToken != null && refreshToken != null && userId != null) {
                // Save tokens and user info
                prefsManager.saveTokens(accessToken, refreshToken);
                prefsManager.saveUserId(userId);
                prefsManager.saveUserEmail(email);
                prefsManager.setGuestMode(false);
                
                Log.d(TAG, "Auth success for user: " + userId);
                callback.onSuccess(userId);
            } else {
                String missingFields = "";
                if (accessToken == null) missingFields += "access_token ";
                if (refreshToken == null) missingFields += "refresh_token ";
                if (userId == null) missingFields += "userId ";
                
                String errorMsg = "Missing required fields: " + missingFields;
                Log.e(TAG, errorMsg);
                callback.onFailure(errorMsg);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error parsing auth response", e);
            callback.onFailure("Error parsing response: " + e.getMessage());
        }
    }
    
    /**
     * Create or update user profile in Supabase
     */
    public void saveProfile(String firstName, String lastName, int age, final ProfileCallback callback) {
        String userId = prefsManager.getUserId();
        if (userId == null) {
            Log.e(TAG, "No user ID found when saving profile");
            callback.onFailure("No user ID found");
            return;
        }
        
        Profile profile = new Profile();
        profile.setId(userId);
        profile.setFirstName(firstName);
        profile.setLastName(lastName);
        profile.setAge(age);
        profile.setEmail(prefsManager.getUserEmail());
        
        Log.d(TAG, "Saving profile for user: " + userId);
        
        // Save to local prefs first (so it works even if network fails)
        prefsManager.saveProfile(firstName, lastName, age);
        
        // Save to Supabase
        SupabaseRestApi restApi = RetrofitClient.getSupabaseRestClient(context)
            .create(SupabaseRestApi.class);
        
        // Try to create new profile first (for signup)
        restApi.createProfile(profile).enqueue(new Callback<List<Profile>>() {
            @Override
            public void onResponse(@NonNull Call<List<Profile>> call, @NonNull Response<List<Profile>> response) {
                if (response.isSuccessful()) {
                    Log.d(TAG, "Profile created successfully");
                    callback.onSuccess();
                } else {
                    // If create failed (maybe profile exists), try update
                    Log.d(TAG, "Profile create failed (code: " + response.code() + "), trying update...");
                    restApi.updateProfile("eq." + userId, profile).enqueue(new Callback<List<Profile>>() {
                        @Override
                        public void onResponse(@NonNull Call<List<Profile>> call, @NonNull Response<List<Profile>> response) {
                            if (response.isSuccessful()) {
                                Log.d(TAG, "Profile updated successfully");
                                callback.onSuccess();
                            } else {
                                Log.e(TAG, "Profile update failed with code: " + response.code());
                                // Profile saved locally, so still report success
                                callback.onSuccess();
                            }
                        }
                        
                        @Override
                        public void onFailure(@NonNull Call<List<Profile>> call, @NonNull Throwable t) {
                            Log.e(TAG, "Profile update network error", t);
                            // Profile saved locally, so still report success
                            callback.onSuccess();
                        }
                    });
                }
            }
            
            @Override
            public void onFailure(@NonNull Call<List<Profile>> call, @NonNull Throwable t) {
                Log.e(TAG, "Profile create network error", t);
                // Profile saved locally, so still report success
                callback.onSuccess();
            }
        });
    }
    
    /**
     * Sign out current user
     */
    public void signOut() {
        prefsManager.clearAll();
        RetrofitClient.clearInstances();
    }
    
    /**
     * Load user profile from Supabase database and save locally
     */
    public void loadProfile(final ProfileCallback callback) {
        String userId = prefsManager.getUserId();
        if (userId == null) {
            Log.e(TAG, "No user ID found when loading profile");
            callback.onFailure("No user ID found");
            return;
        }
        
        Log.d(TAG, "Loading profile for user: " + userId);
        
        SupabaseRestApi restApi = RetrofitClient.getSupabaseRestClient(context)
            .create(SupabaseRestApi.class);
        
        restApi.getProfile("eq." + userId, "*").enqueue(new Callback<List<Profile>>() {
            @Override
            public void onResponse(@NonNull Call<List<Profile>> call, @NonNull Response<List<Profile>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    Profile profile = response.body().get(0);
                    Log.d(TAG, "Profile loaded from database");
                    Log.d(TAG, "First name: " + profile.getFirstName());
                    Log.d(TAG, "Last name: " + profile.getLastName());
                    Log.d(TAG, "Age: " + profile.getAge());
                    
                    // Save to local prefs
                    prefsManager.saveProfile(profile.getFirstName(), profile.getLastName(), profile.getAge());
                    callback.onSuccess();
                } else {
                    Log.d(TAG, "No profile found in database (code: " + response.code() + ")");
                    callback.onFailure("No profile found");
                }
            }
            
            @Override
            public void onFailure(@NonNull Call<List<Profile>> call, @NonNull Throwable t) {
                Log.e(TAG, "Profile load network error", t);
                callback.onFailure("Network error: " + t.getMessage());
            }
        });
    }
    
    /**
     * Check if user is logged in
     */
    public boolean isLoggedIn() {
        return prefsManager.isLoggedIn();
    }
    
    /**
     * Callback for authentication operations
     */
    public interface AuthCallback {
        void onSuccess(String userId);
        void onFailure(String error);
    }
    
    /**
      Callback for token refresh
     */
    public interface TokenRefreshCallback {
        void onSuccess(String accessToken);
        void onFailure(String error);
    }
    
    /**
     * Callback for profile operations
     */
    public interface ProfileCallback {
        void onSuccess();
        void onFailure(String error);
    }
}
