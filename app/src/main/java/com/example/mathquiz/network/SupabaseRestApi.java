package com.example.mathquiz.network;

import com.example.mathquiz.model.Profile;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Query;

/**
 * Supabase REST API endpoints for profiles table
 */
public interface SupabaseRestApi {

    // ===== PROFILES =====

    /**
     * Create a new profile
     * POST /rest/v1/profiles
     */
    @POST("profiles")
    Call<List<Profile>> createProfile(@Body Profile profile);

    /**
     * Get profile by user ID
     * GET /rest/v1/profiles?id=eq.<user_id>&select=*
     */
    @GET("profiles")
    Call<List<Profile>> getProfile(@Query("id") String userId, @Query("select") String select);

    /**
     * Update profile
     * PATCH /rest/v1/profiles?id=eq.<user_id>
     */
    @PATCH("profiles")
    Call<List<Profile>> updateProfile(@Query("id") String userId, @Body Profile profile);
}
