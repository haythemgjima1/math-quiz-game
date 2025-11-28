package com.example.mathquiz.onboarding;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.mathquiz.R;

/**
 * Fragment for each onboarding page
 */
public class OnboardPageFragment extends Fragment {
    private static final String ARG_PAGE = "page";
    private static final String ARG_LISTENER = "listener";
    
    private int pageNumber;
    private OnboardPagerAdapter.OnboardDataListener listener;
    
    private ImageView ivPageImage;
    private TextView tvPrompt;
    private EditText etInput;
    
    public static OnboardPageFragment newInstance(int page, OnboardPagerAdapter.OnboardDataListener listener) {
        OnboardPageFragment fragment = new OnboardPageFragment();
        fragment.pageNumber = page;
        fragment.listener = listener;
        return fragment;
    }
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_onboard_page, container, false);
        
        ivPageImage = view.findViewById(R.id.ivPageImage);
        tvPrompt = view.findViewById(R.id.tvPrompt);
        etInput = view.findViewById(R.id.etInput);
        
        setupPage();
        
        return view;
    }
    
    private void setupPage() {
        switch (pageNumber) {
            case 0:
                ivPageImage.setImageResource(R.drawable.first_name);
                tvPrompt.setText("What's your first name?");
                etInput.setHint("Enter your first name");
                etInput.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                    
                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                        if (listener != null) {
                            listener.onFirstNameChanged(s.toString().trim());
                        }
                    }
                    
                    @Override
                    public void afterTextChanged(Editable s) {}
                });
                break;
            
            case 1:
                ivPageImage.setImageResource(R.drawable.last_name);
                tvPrompt.setText("What's your last name?");
                etInput.setHint("Enter your last name");
                etInput.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                    
                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                        if (listener != null) {
                            listener.onLastNameChanged(s.toString().trim());
                        }
                    }
                    
                    @Override
                    public void afterTextChanged(Editable s) {}
                });
                break;
            
            case 2:
                ivPageImage.setImageResource(R.drawable.age);
                tvPrompt.setText("How old are you?");
                etInput.setHint("Enter your age");
                etInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
                etInput.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                    
                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                        if (listener != null) {
                            try {
                                int age = Integer.parseInt(s.toString().trim());
                                listener.onAgeChanged(age);
                            } catch (NumberFormatException e) {
                                listener.onAgeChanged(0);
                            }
                        }
                    }
                    
                    @Override
                    public void afterTextChanged(Editable s) {}
                });
                break;
            
            default:
                break;
        }
    }
}
