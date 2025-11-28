package com.example.mathquiz.quiz;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import com.example.mathquiz.R;
import com.example.mathquiz.model.Question;
import com.example.mathquiz.result.ResultActivity;
import com.example.mathquiz.util.JsonUtils;
import com.example.mathquiz.util.PrefsManager;
import com.example.mathquiz.util.ToastHelper;

/**
 * Quiz activity for displaying questions and collecting answers
 */
public class QuizActivity extends AppCompatActivity {
    private static final String TAG = "QuizActivity";
    public static final String EXTRA_DIFFICULTY = "difficulty";

    private TextView tvProgress;
    private TextView tvQuestion;
    private RadioGroup rgOptions;
    private LinearLayout llNumericInput;
    private EditText etNumericAnswer;
    private LinearLayout llOperatorButtons;
    private Button btnOperatorAdd;
    private Button btnOperatorSubtract;
    private Button btnOperatorMultiply;
    private Button btnOperatorDivide;
    private Button btnSubmit;
    private Button btnDetails;
    private ProgressBar progressBar;

    private QuizEngine quizEngine;
    private PrefsManager prefsManager;
    private Question currentQuestion;
    private String difficulty;
    private boolean questionAnswered = false;
    private String selectedOperator = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        difficulty = getIntent().getStringExtra(EXTRA_DIFFICULTY);
        if (difficulty == null || difficulty.isEmpty()) {
            difficulty = "child";
        }

        prefsManager = new PrefsManager(this);
        quizEngine = new QuizEngine(this);
        quizEngine.startSession(difficulty);

        initViews();
        loadNextQuestion();

        // Start background music if sound is enabled
        if (prefsManager.isSoundEnabled()) {
            Intent musicIntent = new Intent(this, com.example.mathquiz.service.MusicService.class);
            startService(musicIntent);
            Log.d(TAG, "Background music service started");
        }
    }

    private void initViews() {
        tvProgress = findViewById(R.id.tvProgress);
        tvQuestion = findViewById(R.id.tvQuestion);
        rgOptions = findViewById(R.id.rgOptions);
        llNumericInput = findViewById(R.id.llNumericInput);
        etNumericAnswer = findViewById(R.id.etNumericAnswer);
        llOperatorButtons = findViewById(R.id.llOperatorButtons);
        btnOperatorAdd = findViewById(R.id.btnOperatorAdd);
        btnOperatorSubtract = findViewById(R.id.btnOperatorSubtract);
        btnOperatorMultiply = findViewById(R.id.btnOperatorMultiply);
        btnOperatorDivide = findViewById(R.id.btnOperatorDivide);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnDetails = findViewById(R.id.btnDetails);
        progressBar = findViewById(R.id.progressBar);

        btnSubmit.setOnClickListener(v -> handleSubmit());

        // Set up operator button click listeners
        View.OnClickListener operatorClickListener = v -> {
            // Reset all operator buttons
            resetOperatorButtons();

            // Highlight selected button
            v.setSelected(true);

            // Store selected operator
            Button clickedButton = (Button) v;
            selectedOperator = clickedButton.getText().toString();
        };

        btnOperatorAdd.setOnClickListener(operatorClickListener);
        btnOperatorSubtract.setOnClickListener(operatorClickListener);
        btnOperatorMultiply.setOnClickListener(operatorClickListener);
        btnOperatorDivide.setOnClickListener(operatorClickListener);
        btnDetails.setOnClickListener(v -> showDetails());
        btnDetails.setEnabled(false);
    }

    private void loadNextQuestion() {
        if (quizEngine.isSessionComplete()) {
            showResults();
            return;
        }

        setLoading(true);
        questionAnswered = false;
        selectedOperator = null; // Reset operator selection
        btnDetails.setEnabled(false);
        btnSubmit.setText("Submit");
        btnSubmit.setEnabled(true);

        tvProgress.setText(String.format("Question %d/%d",
                quizEngine.getCurrentQuestionNumber(),
                quizEngine.getTotalQuestions()));

        quizEngine.generateQuestion(new QuizEngine.QuestionCallback() {
            @Override
            public void onSuccess(Question question) {
                runOnUiThread(() -> {
                    currentQuestion = question;
                    displayQuestion(question);
                    setLoading(false);
                });
            }

            @Override
            public void onFailure(String error) {
                runOnUiThread(() -> {
                    setLoading(false);
                    ToastHelper.showError(QuizActivity.this, "Error generating question: " + error);
                });
            }
        });
    }

    private void displayQuestion(Question question) {
        tvQuestion.setText(question.getQuestionText());

        // Add slide-in animation to question text
        Animation slideIn = AnimationUtils.loadAnimation(this, R.anim.slide_in_left);
        tvQuestion.startAnimation(slideIn);

        if ("mcq".equals(question.getInputType()) && question.getOptions() != null) {
            // Multiple choice
            rgOptions.setVisibility(View.VISIBLE);
            llNumericInput.setVisibility(View.GONE);
            llOperatorButtons.setVisibility(View.GONE);
            rgOptions.removeAllViews();

            for (int i = 0; i < question.getOptions().size(); i++) {
                String option = question.getOptions().get(i);
                RadioButton radioButton = new RadioButton(this);
                radioButton.setText(option);
                radioButton.setTextSize(16);
                radioButton.setPadding(16, 16, 16, 16);
                rgOptions.addView(radioButton);

                // Animate each option with slight delay
                Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in_scale);
                fadeIn.setStartOffset(i * 100);
                radioButton.startAnimation(fadeIn);
            }
        } else if ("operator".equals(question.getInputType())) {
            // Operator selection
            rgOptions.setVisibility(View.GONE);
            llNumericInput.setVisibility(View.GONE);
            llOperatorButtons.setVisibility(View.VISIBLE);
            selectedOperator = null;
            resetOperatorButtons();

            // Animate operator buttons
            Animation slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up);
            llOperatorButtons.startAnimation(slideUp);
        } else {
            // Numeric input
            rgOptions.setVisibility(View.GONE);
            llNumericInput.setVisibility(View.VISIBLE);
            llOperatorButtons.setVisibility(View.GONE);
            etNumericAnswer.setText("");

            // Animate numeric input
            Animation slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up);
            llNumericInput.startAnimation(slideUp);
        }
    }

    private void resetOperatorButtons() {
        btnOperatorAdd.setSelected(false);
        btnOperatorSubtract.setSelected(false);
        btnOperatorMultiply.setSelected(false);
        btnOperatorDivide.setSelected(false);
    }

    private void handleSubmit() {
        if (questionAnswered) {
            // Move to next question
            quizEngine.nextQuestion();
            loadNextQuestion();
            return;
        }

        // Get user answer
        String userAnswer = getUserAnswer();
        if (userAnswer == null || userAnswer.isEmpty()) {
            ToastHelper.showInfo(this, "Please select or enter an answer");
            return;
        }

        // Check answer
        boolean isCorrect = quizEngine.checkAnswer(currentQuestion, userAnswer);

        // Show feedback
        if (isCorrect) {
            ToastHelper.showSuccess(this, "Correct! ✓");
        } else {
            ToastHelper.showError(this, "Incorrect. Correct answer: " + currentQuestion.getCorrectAnswer());
        }

        // Update UI
        questionAnswered = true;
        btnDetails.setEnabled(true);
        btnSubmit.setText("Next");
    }

    private String getUserAnswer() {
        if (rgOptions.getVisibility() == View.VISIBLE) {
            int selectedId = rgOptions.getCheckedRadioButtonId();
            if (selectedId != -1) {
                RadioButton selectedButton = findViewById(selectedId);
                return selectedButton.getText().toString();
            }
        } else if (llOperatorButtons.getVisibility() == View.VISIBLE) {
            return selectedOperator;
        } else {
            return etNumericAnswer.getText().toString().trim();
        }
        return null;
    }

    private void showDetails() {
        if (currentQuestion == null)
            return;

        DetailsDialogFragment dialog = DetailsDialogFragment.newInstance(
                currentQuestion.getQuestionText(),
                currentQuestion.getExplanation());
        dialog.show(getSupportFragmentManager(), "details");
    }

    private void showResults() {
        Intent intent = new Intent(this, ResultActivity.class);
        intent.putExtra(ResultActivity.EXTRA_SCORE, quizEngine.getScore());
        intent.putExtra(ResultActivity.EXTRA_TOTAL, quizEngine.getTotalQuestions());
        intent.putExtra(ResultActivity.EXTRA_PERCENTAGE, quizEngine.getScorePercentage());
        intent.putExtra(ResultActivity.EXTRA_DIFFICULTY, difficulty);
        startActivity(intent);
        finish();
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnSubmit.setEnabled(!loading);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Stop background music service when quiz ends
        Intent musicIntent = new Intent(this, com.example.mathquiz.service.MusicService.class);
        stopService(musicIntent);
        Log.d(TAG, "Background music service stopped");
    }
}
