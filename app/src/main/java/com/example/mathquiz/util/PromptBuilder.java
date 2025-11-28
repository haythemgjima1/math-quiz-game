package com.example.mathquiz.util;

import java.util.Locale;

/**
 * Builder class for crafting Gemini AI prompts
 */
public class PromptBuilder {
    
    /**
     * Build prompt for generating a quiz question
     * 
     * @param difficulty "child", "intermediate", or "advanced"
     * @return prompt string for Gemini
     */
    public static String buildQuestionPrompt(String difficulty) {
        StringBuilder prompt = new StringBuilder();
        
        prompt.append("Generate ONE math problem for ")
              .append(difficulty)
              .append(" level. ");
        
        // Add difficulty-specific instructions
        switch (difficulty.toLowerCase()) {
            case "child":
                prompt.append("Use simple addition, subtraction, or multiplication with numbers under 20. ");
                break;
            case "intermediate":
                prompt.append("Use operations like division, fractions, percentages, or multi-step problems. ");
                break;
            case "advanced":
                prompt.append("Use algebra, geometry, calculus, or complex word problems. ");
                break;
        }
        
        prompt.append("\n\nRespond with ONLY valid JSON in this exact format (no extra text):\n");
        prompt.append("{\n");
        prompt.append("  \"question_text\": \"Your question here\",\n");
        prompt.append("  \"input_type\": \"mcq\",\n");
        prompt.append("  \"options\": [\"Option A\", \"Option B\", \"Option C\", \"Option D\"],\n");
        prompt.append("  \"correct_answer\": \"Option B\",\n");
        prompt.append("  \"explanation\": \"Step-by-step explanation of how to solve this problem\"\n");
        prompt.append("}\n\n");
        prompt.append("For numeric answer questions, use:\n");
        prompt.append("{\n");
        prompt.append("  \"question_text\": \"Your question here\",\n");
        prompt.append("  \"input_type\": \"numeric\",\n");
        prompt.append("  \"options\": null,\n");
        prompt.append("  \"correct_answer\": \"42\",\n");
        prompt.append("  \"explanation\": \"Step-by-step explanation\"\n");
        prompt.append("}\n\n");
        prompt.append("IMPORTANT: Return ONLY the JSON object. No markdown, no extra text.");
        
        return prompt.toString();
    }
    
    /**
     * Build prompt for generating an explanation for a given question
     * 
     * @param questionText the question
     * @param correctAnswer the correct answer
     * @return prompt string for Gemini
     */
    public static String buildExplanationPrompt(String questionText, String correctAnswer) {
        return String.format(Locale.US,
            "Explain how to solve this math problem step-by-step:\n\n" +
            "Question: %s\n" +
            "Correct Answer: %s\n\n" +
            "Provide a clear, step-by-step explanation suitable for a student. " +
            "Keep it concise but thorough.",
            questionText, correctAnswer
        );
    }
    
    /**
     * Clean up Gemini response by removing markdown code blocks if present
     */
    public static String cleanJsonResponse(String response) {
        if (response == null) {
            return null;
        }
        
        // Remove markdown code blocks
        String cleaned = response.trim();
        if (cleaned.startsWith("```json")) {
            cleaned = cleaned.substring(7);
        } else if (cleaned.startsWith("```")) {
            cleaned = cleaned.substring(3);
        }
        
        if (cleaned.endsWith("```")) {
            cleaned = cleaned.substring(0, cleaned.length() - 3);
        }
        
        return cleaned.trim();
    }
}
