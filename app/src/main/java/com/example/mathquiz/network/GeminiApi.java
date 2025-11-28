package com.example.mathquiz.network;

import com.google.gson.JsonObject;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.Path;

/**
 * Gemini AI API endpoints
 */
public interface GeminiApi {
    
    
    @POST("v1beta/models/{model}:generateContent")
    Call<JsonObject> generateContent(
        @Path("model") String model,
        @retrofit2.http.Query("key") String apiKey,
        @Body JsonObject body
    );
}
