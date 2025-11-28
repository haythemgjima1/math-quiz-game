package com.example.mathquiz.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.mathquiz.R;
import com.example.mathquiz.quiz.QuizActivity;
import com.example.mathquiz.settings.SettingsActivity;
import com.example.mathquiz.util.PrefsManager;
import java.util.Arrays;
import java.util.List;

/**
 * Main home activity showing level selection and navigation
 */
public class MainHomeActivity extends AppCompatActivity implements LevelAdapter.OnLevelClickListener {
    private TextView tvGreeting;
    private RecyclerView rvLevels;
    private Button btnStartPractice;

    private PrefsManager prefsManager;
    private String selectedDifficulty = "";
    private LevelAdapter levelAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_home);

        setSupportActionBar(findViewById(R.id.toolbar));

        prefsManager = new PrefsManager(this);

        initViews();
        setupLevels();
        updateGreeting();
    }

    private void initViews() {
        tvGreeting = findViewById(R.id.tvGreeting);
        rvLevels = findViewById(R.id.rvLevels);
        btnStartPractice = findViewById(R.id.btnStartPractice);

        btnStartPractice.setEnabled(false);
        btnStartPractice.setOnClickListener(v -> startQuiz());
    }

    private void setupLevels() {
        List<LevelItem> levels = Arrays.asList(
                new LevelItem("operator", "Operator Game", "Choose the right operator (+, -, ×, ÷)",
                        R.drawable.ic_level_child),
                new LevelItem("child", "Child", "Simple arithmetic", R.drawable.ic_level_child),
                new LevelItem("intermediate", "Intermediate", "Division, fractions, percentages",
                        R.drawable.ic_level_intermediate),
                new LevelItem("advanced", "Advanced", "Algebra, geometry, calculus", R.drawable.ic_level_advanced));

        levelAdapter = new LevelAdapter(levels, this);
        rvLevels.setLayoutManager(new GridLayoutManager(this, 1));
        rvLevels.setAdapter(levelAdapter);
    }

    private void updateGreeting() {
        String firstName = prefsManager.getFirstName();
        if (firstName != null && !firstName.isEmpty()) {
            tvGreeting.setText("Hello, " + firstName + "!");
        } else {
            tvGreeting.setText("Hello!");
        }
    }

    private void startQuiz() {
        if (!selectedDifficulty.isEmpty()) {
            Intent intent = new Intent(this, QuizActivity.class);
            intent.putExtra(QuizActivity.EXTRA_DIFFICULTY, selectedDifficulty);
            startActivity(intent);
        }
    }

    @Override
    public void onLevelClick(String difficulty) {
        selectedDifficulty = difficulty;
        btnStartPractice.setEnabled(true);
        levelAdapter.setSelectedDifficulty(difficulty);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        } else if (id == R.id.action_about) {
            showAboutDialog();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void showAboutDialog() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("About MathQuiz")
                .setMessage(
                        "MathQuiz v1.0\n\nA math practice app with AI-powered question generation.\n\nBuilt with Java, Supabase, and Gemini AI.")
                .setPositiveButton("OK", null)
                .show();
    }

    /**
     * Level item data class
     */
    public static class LevelItem {
        private final String id;
        private final String title;
        private final String description;
        private final int iconRes;

        public LevelItem(String id, String title, String description, int iconRes) {
            this.id = id;
            this.title = title;
            this.description = description;
            this.iconRes = iconRes;
        }

        public String getId() {
            return id;
        }

        public String getTitle() {
            return title;
        }

        public String getDescription() {
            return description;
        }

        public int getIconRes() {
            return iconRes;
        }
    }
}
