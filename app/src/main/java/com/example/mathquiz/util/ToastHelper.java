package com.example.mathquiz.util;

import android.content.Context;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import com.example.mathquiz.R;

/**
 * Custom Toast Helper for beautiful animated toasts
 */
public class ToastHelper {
    
    public static void showSuccess(Context context, String message) {
        showCustomToast(context, message, R.drawable.ic_check_circle, R.drawable.toast_background);
    }
    
    public static void showError(Context context, String message) {
        showCustomToast(context, message, R.drawable.ic_error_circle, R.drawable.toast_error_background);
    }
    
    public static void showInfo(Context context, String message) {
        showCustomToast(context, message, R.drawable.ic_info_circle, R.drawable.toast_background);
    }
    
    private static void showCustomToast(Context context, String message, int iconRes, int backgroundRes) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View layout = inflater.inflate(R.layout.custom_toast, null);
        
        ImageView icon = layout.findViewById(R.id.toast_icon);
        TextView text = layout.findViewById(R.id.toast_message);
        
        icon.setImageResource(iconRes);
        text.setText(message);
        
        // Update background if error
        if (backgroundRes == R.drawable.toast_error_background) {
            layout.setBackgroundResource(R.drawable.toast_error_background);
        }
        
        // Add animation
        Animation animation = AnimationUtils.loadAnimation(context, R.anim.bounce_in);
        layout.startAnimation(animation);
        
        Toast toast = new Toast(context);
        toast.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL, 0, 100);
        toast.setDuration(Toast.LENGTH_SHORT);
        toast.setView(layout);
        toast.show();
    }
}
