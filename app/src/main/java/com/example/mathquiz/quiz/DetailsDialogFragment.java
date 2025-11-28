package com.example.mathquiz.quiz;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import com.example.mathquiz.R;

/**
 * Dialog fragment for showing question explanation/details
 */
public class DetailsDialogFragment extends DialogFragment {
    private static final String ARG_QUESTION = "question";
    private static final String ARG_EXPLANATION = "explanation";
    
    public static DetailsDialogFragment newInstance(String question, String explanation) {
        DetailsDialogFragment fragment = new DetailsDialogFragment();
        Bundle args = new Bundle();
        args.putString(ARG_QUESTION, question);
        args.putString(ARG_EXPLANATION, explanation);
        fragment.setArguments(args);
        return fragment;
    }
    
    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_details, null);
        
        TextView tvQuestion = view.findViewById(R.id.tvDialogQuestion);
        TextView tvExplanation = view.findViewById(R.id.tvDialogExplanation);
        
        if (getArguments() != null) {
            tvQuestion.setText(getArguments().getString(ARG_QUESTION));
            tvExplanation.setText(getArguments().getString(ARG_EXPLANATION));
        }
        
        return new AlertDialog.Builder(requireContext())
            .setTitle("Explanation")
            .setView(view)
            .setPositiveButton("OK", null)
            .create();
    }
}
