package com.example.mathquiz.network;

import android.content.Context;
import com.example.mathquiz.BuildConfig;
import com.example.mathquiz.util.PrefsManager;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import java.util.concurrent.TimeUnit;

/**
 * Retrofit client builder for API calls
 */
public class RetrofitClient {
    private static Retrofit supabaseAuthRetrofit;
    private static Retrofit supabaseRestRetrofit;
    private static Retrofit geminiRetrofit;
    
    /**
     * Get Retrofit instance for Supabase Auth API
     */
    public static Retrofit getSupabaseAuthClient(Context context) {
        if (supabaseAuthRetrofit == null) {
            PrefsManager prefsManager = new PrefsManager(context);
            
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);
            
            OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(new TokenInterceptor(prefsManager, BuildConfig.SUPABASE_ANON_KEY))
                .addInterceptor(logging)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
            
            supabaseAuthRetrofit = new Retrofit.Builder()
                .baseUrl(BuildConfig.SUPABASE_URL + "/auth/v1/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        }
        return supabaseAuthRetrofit;
    }
    
    /**
     * Get Retrofit instance for Supabase REST API
     */
    public static Retrofit getSupabaseRestClient(Context context) {
        if (supabaseRestRetrofit == null) {
            PrefsManager prefsManager = new PrefsManager(context);
            
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);
            
            OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(new TokenInterceptor(prefsManager, BuildConfig.SUPABASE_ANON_KEY))
                .addInterceptor(logging)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
            
            supabaseRestRetrofit = new Retrofit.Builder()
                .baseUrl(BuildConfig.SUPABASE_URL + "/rest/v1/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        }
        return supabaseRestRetrofit;
    }
    
    /**
     * Get Retrofit instance for Gemini API
     */
    public static Retrofit getGeminiClient() {
        if (geminiRetrofit == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);
            
            OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(logging)
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .build();
            
            geminiRetrofit = new Retrofit.Builder()
                .baseUrl("https://generativelanguage.googleapis.com/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        }
        return geminiRetrofit;
    }
    
    /**
     * Clear all Retrofit instances (useful for logout)
     */
    public static void clearInstances() {
        supabaseAuthRetrofit = null;
        supabaseRestRetrofit = null;
        geminiRetrofit = null;
    }
}
