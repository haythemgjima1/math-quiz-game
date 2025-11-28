package com.example.mathquiz.result;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.mathquiz.R;
import com.example.mathquiz.home.MainHomeActivity;
import com.example.mathquiz.quiz.QuizActivity;

/**
 * Result activity showing quiz score and options
 */
public class ResultActivity extends AppCompatActivity {
    public static final String EXTRA_SCORE = "score";
    public static final String EXTRA_TOTAL = "total";
    public static final String EXTRA_PERCENTAGE = "percentage";
    public static final String EXTRA_DIFFICULTY = "difficulty";
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);
        
        int score = getIntent().getIntExtra(EXTRA_SCORE, 0);
        int total = getIntent().getIntExtra(EXTRA_TOTAL, 0);
        int percentage = getIntent().getIntExtra(EXTRA_PERCENTAGE, 0);
        String difficulty = getIntent().getStringExtra(EXTRA_DIFFICULTY);
        
        TextView tvScore = findViewById(R.id.tvScore);
        TextView tvPercentage = findViewById(R.id.tvPercentage);
        TextView tvMessage = findViewById(R.id.tvMessage);
        Button btnRetry = findViewById(R.id.btnRetry);
        Button btnShare = findViewById(R.id.btnShare);
        Button btnHome = findViewById(R.id.btnHome);
        
        tvScore.setText(String.format("%d / %d", score, total));
        tvPercentage.setText(String.format("%d%%", percentage));
        
        // Set message based on performance
        String message;
        if (percentage >= 90) {
            message = "Excellent! 🌟";
        } else if (percentage >= 70) {
            message = "Great job! 👍";
        } else if (percentage >= 50) {
            message = "Good effort! 💪";
        } else {
            message = "Keep practicing! 📚";
        }
        tvMessage.setText(message);
        
        btnRetry.setOnClickListener(v -> retry(difficulty));
        btnShare.setOnClickListener(v -> share(score, total, percentage));
        btnHome.setOnClickListener(v -> goHome());
    }
    
    private void retry(String difficulty) {
        Intent intent = new Intent(this, QuizActivity.class);
        intent.putExtra(QuizActivity.EXTRA_DIFFICULTY, difficulty);
        startActivity(intent);
        finish();
    }
    
    private void share(int score, int total, int percentage) {
        String shareText = String.format("I scored %d/%d (%d%%) on MathQuiz! 🎯", 
            score, total, percentage);
        
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
        startActivity(Intent.createChooser(shareIntent, "Share your score"));
    }
    
    private void goHome() {
        Intent intent = new Intent(this, MainHomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }
    
    @Override
    public void onBackPressed() {
        goHome();
    }
}
