package com.example.mathquiz.quiz;

import android.content.Context;
import android.util.Log;
import androidx.annotation.NonNull;
import com.example.mathquiz.BuildConfig;
import com.example.mathquiz.model.Question;
import com.example.mathquiz.network.GeminiApi;
import com.example.mathquiz.network.RetrofitClient;
import com.example.mathquiz.util.JsonUtils;
import com.example.mathquiz.util.PrefsManager;
import com.example.mathquiz.util.PromptBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * Quiz Engine for managing quiz sessions, generating questions, and scoring
 */
public class QuizEngine {
    private static final String TAG = "QuizEngine";

    private final Context context;
    private final PrefsManager prefsManager;
    private final Random random;

    private int totalQuestions;
    private int currentQuestionIndex;
    private int correctAnswers;
    private String difficulty;

    public QuizEngine(Context context) {
        this.context = context;
        this.prefsManager = new PrefsManager(context);
        this.random = new Random();
    }

    /**
     * Start a new quiz session
     */
    public void startSession(String difficulty) {
        this.difficulty = difficulty;
        this.totalQuestions = prefsManager.getQuestionsPerSession();
        this.currentQuestionIndex = 0;
        this.correctAnswers = 0;
    }

    /**
     * Generate question using Gemini or fallback to local
     */
    public void generateQuestion(final QuestionCallback callback) {
        // Always use local for child and operator levels
        if ("child".equalsIgnoreCase(difficulty) || "operator".equalsIgnoreCase(difficulty)) {
            callback.onSuccess(generateLocalQuestion());
            return;
        }

        // Try Gemini for intermediate/advanced
        generateGeminiQuestion(new QuestionCallback() {
            @Override
            public void onSuccess(Question question) {
                callback.onSuccess(question);
            }

            @Override
            public void onFailure(String error) {
                Log.w(TAG, "Gemini failed, falling back to local: " + error);
                callback.onSuccess(generateLocalQuestion());
            }
        });
    }

    /**
     * Generate question using Gemini API
     */
    private void generateGeminiQuestion(final QuestionCallback callback) {
        GeminiApi geminiApi = RetrofitClient.getGeminiClient().create(GeminiApi.class);

        String prompt = PromptBuilder.buildQuestionPrompt(difficulty);

        JsonObject requestBody = new JsonObject();
        JsonArray contents = new JsonArray();
        JsonObject content = new JsonObject();
        JsonArray parts = new JsonArray();
        JsonObject part = new JsonObject();
        part.addProperty("text", prompt);
        parts.add(part);
        content.add("parts", parts);
        contents.add(content);
        requestBody.add("contents", contents);

        geminiApi.generateContent("gemini-pro", BuildConfig.GEMINI_API_KEY, requestBody)
                .enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            try {
                                JsonObject responseBody = response.body();
                                String jsonResponse = extractGeminiText(responseBody);

                                if (jsonResponse != null) {
                                    Question question = parseQuestion(jsonResponse);
                                    if (question != null && question.isValid()) {
                                        question.setDifficulty(difficulty);
                                        question.setFromGemini(true);
                                        callback.onSuccess(question);
                                        return;
                                    }
                                }
                            } catch (Exception e) {
                                Log.e(TAG, "Error parsing Gemini response", e);
                            }
                        }
                        callback.onFailure("Invalid response from Gemini");
                    }

                    @Override
                    public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                        Log.e(TAG, "Gemini API call failed", t);
                        callback.onFailure("Network error: " + t.getMessage());
                    }
                });
    }

    /**
     * Extract text from Gemini response
     */
    private String extractGeminiText(JsonObject response) {
        try {
            JsonArray candidates = response.getAsJsonArray("candidates");
            if (candidates != null && candidates.size() > 0) {
                JsonObject candidate = candidates.get(0).getAsJsonObject();
                JsonObject content = candidate.getAsJsonObject("content");
                JsonArray parts = content.getAsJsonArray("parts");
                if (parts != null && parts.size() > 0) {
                    JsonObject part = parts.get(0).getAsJsonObject();
                    String text = part.get("text").getAsString();
                    return PromptBuilder.cleanJsonResponse(text);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error extracting Gemini text", e);
        }
        return null;
    }

    /**
     * Parse JSON string to Question object
     */
    private Question parseQuestion(String json) {
        try {
            Question question = JsonUtils.fromJson(json, Question.class);
            if (question != null && question.isValid()) {
                return question;
            }
        } catch (Exception e) {
            Log.e(TAG, "Error parsing question JSON", e);
        }
        return null;
    }

    /**
     * Generate question locally (fallback)
     */
    private Question generateLocalQuestion() {
        Question question = new Question();
        question.setDifficulty(difficulty);
        question.setFromGemini(false);

        switch (difficulty.toLowerCase()) {
            case "operator":
                generateOperatorQuestion(question);
                break;
            case "child":
                generateRegularChildQuestion(question);
                break;
            case "intermediate":
                generateIntermediateQuestion(question);
                break;
            case "advanced":
                generateAdvancedQuestion(question);
                break;
            default:
                generateRegularChildQuestion(question);
        }

        return question;
    }

    private void generateChildQuestion(Question question) {
        generateRegularChildQuestion(question);
    }

    private void generateOperatorQuestion(Question question) {
        int num1 = random.nextInt(10) + 1;
        int num2 = random.nextInt(10) + 1;
        int operation = random.nextInt(4); // 0=add, 1=subtract, 2=multiply, 3=divide

        int result;
        String correctOperator;
        String questionText;
        String explanation;

        switch (operation) {
            case 0: // Addition
                result = num1 + num2;
                correctOperator = "+";
                questionText = String.format("%d ___ %d = %d", num1, num2, result);
                explanation = String.format("The correct operator is +, because %d + %d = %d", num1, num2, result);
                break;
            case 1: // Subtraction
                if (num1 < num2) {
                    int temp = num1;
                    num1 = num2;
                    num2 = temp;
                }
                result = num1 - num2;
                correctOperator = "-";
                questionText = String.format("%d ___ %d = %d", num1, num2, result);
                explanation = String.format("The correct operator is -, because %d - %d = %d", num1, num2, result);
                break;
            case 2: // Multiplication
                result = num1 * num2;
                correctOperator = "×";
                questionText = String.format("%d ___ %d = %d", num1, num2, result);
                explanation = String.format("The correct operator is ×, because %d × %d = %d", num1, num2, result);
                break;
            default: // Division
                // Ensure it divides evenly
                num2 = random.nextInt(9) + 1; // 1-9
                int quotient = random.nextInt(9) + 1; // 1-9
                num1 = num2 * quotient;
                result = quotient;
                correctOperator = "÷";
                questionText = String.format("%d ___ %d = %d", num1, num2, result);
                explanation = String.format("The correct operator is ÷, because %d ÷ %d = %d", num1, num2, result);
        }

        question.setQuestionText(questionText);
        question.setInputType("operator");
        question.setCorrectAnswer(correctOperator);
        question.setExplanation(explanation);

        // Set operator options
        List<String> options = new ArrayList<>();
        options.add("+");
        options.add("-");
        options.add("×");
        options.add("÷");
        question.setOptions(options);
    }

    private void generateRegularChildQuestion(Question question) {
        int num1 = random.nextInt(10) + 1;
        int num2 = random.nextInt(10) + 1;
        int operation = random.nextInt(3); // 0=add, 1=subtract, 2=multiply

        int correctAnswer;
        String questionText;

        switch (operation) {
            case 0: // Addition
                correctAnswer = num1 + num2;
                questionText = String.format("What is %d + %d?", num1, num2);
                question.setExplanation(String.format("Add %d and %d to get %d", num1, num2, correctAnswer));
                break;
            case 1: // Subtraction
                if (num1 < num2) {
                    int temp = num1;
                    num1 = num2;
                    num2 = temp;
                }
                correctAnswer = num1 - num2;
                questionText = String.format("What is %d - %d?", num1, num2);
                question.setExplanation(String.format("Subtract %d from %d to get %d", num2, num1, correctAnswer));
                break;
            default: // Multiplication
                correctAnswer = num1 * num2;
                questionText = String.format("What is %d × %d?", num1, num2);
                question.setExplanation(String.format("Multiply %d by %d to get %d", num1, num2, correctAnswer));
        }

        question.setQuestionText(questionText);
        question.setInputType("mcq");
        question.setCorrectAnswer(String.valueOf(correctAnswer));

        // Generate options
        List<String> options = new ArrayList<>();
        options.add(String.valueOf(correctAnswer));
        while (options.size() < 4) {
            int wrongAnswer = correctAnswer + random.nextInt(10) - 5;
            if (wrongAnswer > 0 && !options.contains(String.valueOf(wrongAnswer))) {
                options.add(String.valueOf(wrongAnswer));
            }
        }
        java.util.Collections.shuffle(options);
        question.setOptions(options);
    }

    private void generateIntermediateQuestion(Question question) {
        int type = random.nextInt(2);

        if (type == 0) {
            // Division
            int divisor = random.nextInt(9) + 2;
            int quotient = random.nextInt(10) + 1;
            int dividend = divisor * quotient;

            question.setQuestionText(String.format("What is %d ÷ %d?", dividend, divisor));
            question.setCorrectAnswer(String.valueOf(quotient));
            question.setInputType("numeric");
            question.setOptions(null);
            question.setExplanation(String.format("Divide %d by %d to get %d", dividend, divisor, quotient));
        } else {
            // Percentage
            int total = random.nextInt(90) + 10;
            int percent = (random.nextInt(9) + 1) * 10;
            int result = (total * percent) / 100;

            question.setQuestionText(String.format("What is %d%% of %d?", percent, total));
            question.setCorrectAnswer(String.valueOf(result));
            question.setInputType("numeric");
            question.setOptions(null);
            question.setExplanation(String.format("Calculate %d%% of %d: (%d × %d) ÷ 100 = %d",
                    percent, total, total, percent, result));
        }
    }

    private void generateAdvancedQuestion(Question question) {
        // Simple algebra
        int a = random.nextInt(10) + 1;
        int b = random.nextInt(20) + 1;
        int x = random.nextInt(10) + 1;
        int result = a * x + b;

        question.setQuestionText(String.format("If %dx + %d = %d, what is x?", a, b, result));
        question.setCorrectAnswer(String.valueOf(x));
        question.setInputType("numeric");
        question.setOptions(null);
        question.setExplanation(String.format("Solve: %dx + %d = %d\n%dx = %d - %d\n%dx = %d\nx = %d",
                a, b, result, a, result, b, a, result - b, x));
    }

    /**
     * Check if answer is correct
     */
    public boolean checkAnswer(Question question, String userAnswer) {
        if (question == null || userAnswer == null) {
            return false;
        }

        String correctAnswer = question.getCorrectAnswer().trim();
        String trimmedUserAnswer = userAnswer.trim();

        boolean isCorrect = correctAnswer.equalsIgnoreCase(trimmedUserAnswer);

        if (isCorrect) {
            correctAnswers++;
        }

        return isCorrect;
    }

    /**
     * Move to next question
     */
    public void nextQuestion() {
        currentQuestionIndex++;
    }

    /**
     * Check if session is complete
     */
    public boolean isSessionComplete() {
        return currentQuestionIndex >= totalQuestions;
    }

    /**
     * Get current question number (1-based)
     */
    public int getCurrentQuestionNumber() {
        return currentQuestionIndex + 1;
    }

    /**
     * Get total questions
     */
    public int getTotalQuestions() {
        return totalQuestions;
    }

    /**
     * Get score
     */
    public int getScore() {
        return correctAnswers;
    }

    /**
     * Get score percentage
     */
    public int getScorePercentage() {
        if (totalQuestions == 0)
            return 0;
        return (correctAnswers * 100) / totalQuestions;
    }

    /**
     * Callback for question generation
     */
    public interface QuestionCallback {
        void onSuccess(Question question);

        void onFailure(String error);
    }
}
