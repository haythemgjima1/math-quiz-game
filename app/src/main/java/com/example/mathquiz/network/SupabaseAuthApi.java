package com.example.mathquiz.network;

import com.google.gson.JsonObject;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.Query;

/**
 * Supabase Authentication API endpoints
 */
public interface SupabaseAuthApi {
    
    /**
     * Sign up a new user
     * POST /auth/v1/signup
     * Body: {"email": "user@example.com", "password": "password"}
     */
    @POST("signup")
    Call<JsonObject> signUp(@Body JsonObject body);
    
    /**
     * Sign in an existing user
     * POST /auth/v1/token?grant_type=password
     * Body: {"email": "user@example.com", "password": "password"}
     */
    @POST("token")
    Call<JsonObject> signIn(
        @Query("grant_type") String grantType,
        @Body JsonObject body
    );
    
    /**
     * Refresh access token
     * POST /auth/v1/token?grant_type=refresh_token
     * Body: {"refresh_token": "..."}
     */
    @POST("token")
    Call<JsonObject> refreshToken(
        @Query("grant_type") String grantType,
        @Body JsonObject body
    );
}
