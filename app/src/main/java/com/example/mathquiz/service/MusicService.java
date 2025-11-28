package com.example.mathquiz.service;

import android.app.Service;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.IBinder;
import android.util.Log;
import androidx.annotation.Nullable;
import com.example.mathquiz.R;

/**
 * Background music service for quiz sessions
 * Plays looping background music during quiz gameplay
 */
public class MusicService extends Service {
    private static final String TAG = "MusicService";
    private MediaPlayer mediaPlayer;
    private boolean isPaused = false;

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "MusicService created");

        try {
            // Initialize MediaPlayer with background music
            mediaPlayer = MediaPlayer.create(this, R.raw.background_music);

            if (mediaPlayer != null) {
                mediaPlayer.setLooping(true); // Loop the music continuously
                mediaPlayer.setVolume(0.5f, 0.5f); // Set volume to 50%
                Log.d(TAG, "MediaPlayer initialized successfully");
            } else {
                Log.e(TAG, "Failed to create MediaPlayer");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error initializing MediaPlayer: " + e.getMessage());
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "MusicService started");

        if (mediaPlayer != null && !mediaPlayer.isPlaying()) {
            try {
                mediaPlayer.start();
                isPaused = false;
                Log.d(TAG, "Music playback started");
            } catch (Exception e) {
                Log.e(TAG, "Error starting music: " + e.getMessage());
            }
        }

        // If service is killed, restart it with the last intent
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "MusicService destroyed");

        // Stop and release MediaPlayer resources
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
                mediaPlayer.release();
                mediaPlayer = null;
                Log.d(TAG, "MediaPlayer released");
            } catch (Exception e) {
                Log.e(TAG, "Error releasing MediaPlayer: " + e.getMessage());
            }
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        // This is an unbound service, return null
        return null;
    }

    public void pauseMusic() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            isPaused = true;
            Log.d(TAG, "Music paused");
        }
    }

    
    public void resumeMusic() {
        if (mediaPlayer != null && isPaused) {
            mediaPlayer.start();
            isPaused = false;
            Log.d(TAG, "Music resumed");
        }
    }

    
    public void stopMusic() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.stop();
            try {
                mediaPlayer.prepare(); // Prepare for next playback
            } catch (Exception e) {
                Log.e(TAG, "Error preparing MediaPlayer: " + e.getMessage());
            }
            Log.d(TAG, "Music stopped");
        }
    }
}
