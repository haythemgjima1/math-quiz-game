package com.example.mathquiz.network;

import androidx.annotation.NonNull;
import com.example.mathquiz.util.PrefsManager;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;
import java.io.IOException;


public class TokenInterceptor implements Interceptor {
    private final PrefsManager prefsManager;
    private final String apiKey;
    
    public TokenInterceptor(PrefsManager prefsManager, String apiKey) {
        this.prefsManager = prefsManager;
        this.apiKey = apiKey;
    }
    
    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request original = chain.request();
        Request.Builder builder = original.newBuilder();
        
        // Add API key header (for Supabase)
        if (apiKey != null && !apiKey.isEmpty()) {
            builder.addHeader("apikey", apiKey);
        }
        
        // Add Authorization header if access token exists
        String accessToken = prefsManager.getAccessToken();
        if (accessToken != null && !accessToken.isEmpty()) {
            builder.addHeader("Authorization", "Bearer " + accessToken);
        }
        
        // Add Content-Type for POST/PATCH requests
        if ("POST".equals(original.method()) || "PATCH".equals(original.method())) {
            builder.addHeader("Content-Type", "application/json");
        }
        
        // Add Prefer header for Supabase (return representation)
        if (original.url().toString().contains("supabase.co")) {
            builder.addHeader("Prefer", "return=representation");
        }
        
        Request request = builder.build();
        return chain.proceed(request);
    }
}
