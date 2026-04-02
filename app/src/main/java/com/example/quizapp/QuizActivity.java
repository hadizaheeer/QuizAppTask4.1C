package com.example.quizapp;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;

public class QuizActivity extends AppCompatActivity {

    private TextView welcomeText;
    private TextView questionCounterText;
    private TextView questionText;
    private TextView progressText;
    private ProgressBar progressBar;

    private Button optionButton1;
    private Button optionButton2;
    private Button optionButton3;
    private Button optionButton4;
    private Button submitButton;
    private Button nextButton;

    private ArrayList<Question> questionList;
    private int currentQuestionIndex = 0;
    private int selectedAnswerIndex = -1;
    private int score = 0;
    private boolean hasSubmitted = false;
    private String userName;

    private Button[] optionButtons;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        welcomeText = findViewById(R.id.welcomeText);
        questionCounterText = findViewById(R.id.questionCounterText);
        questionText = findViewById(R.id.questionText);
        progressText = findViewById(R.id.progressText);
        progressBar = findViewById(R.id.progressBar);

        optionButton1 = findViewById(R.id.optionButton1);
        optionButton2 = findViewById(R.id.optionButton2);
        optionButton3 = findViewById(R.id.optionButton3);
        optionButton4 = findViewById(R.id.optionButton4);
        submitButton = findViewById(R.id.submitButton);
        nextButton = findViewById(R.id.nextButton);

        optionButtons = new Button[]{optionButton1, optionButton2, optionButton3, optionButton4};

        userName = getIntent().getStringExtra("user_name");
        if (userName == null) {
            userName = "User";
        }

        welcomeText.setText("Welcome " + userName + "!");

        loadQuestions();
        setupOptionClicks();
        displayQuestion();

        submitButton.setOnClickListener(v -> submitAnswer());

        nextButton.setOnClickListener(v -> {
            currentQuestionIndex++;
            if (currentQuestionIndex < questionList.size()) {
                displayQuestion();
            } else {
                Intent intent = new Intent(QuizActivity.this, ResultActivity.class);
                intent.putExtra("user_name", userName);
                intent.putExtra("score", score);
                intent.putExtra("total_questions", questionList.size());
                startActivity(intent);
                finish();
            }
        });
    }

    private void loadQuestions() {
        questionList = new ArrayList<>();

        questionList.add(new Question(
                "What does HTML stand for?",
                new String[]{"Hyper Text Markup Language", "High Tech Modern Language", "Home Tool Markup Language", "Hyperlinks and Text Management Language"},
                0
        ));

        questionList.add(new Question(
                "Which language is primarily used for Android app development?",
                new String[]{"Swift", "Java", "PHP", "Ruby"},
                1
        ));

        questionList.add(new Question(
                "Which component is used to display progress in Android?",
                new String[]{"TextView", "ImageView", "ProgressBar", "ScrollView"},
                2
        ));

        questionList.add(new Question(
                "Which layout arranges views in a single column or row?",
                new String[]{"ConstraintLayout", "LinearLayout", "FrameLayout", "TableLayout"},
                1
        ));

        questionList.add(new Question(
                "What method is called when an Android activity starts?",
                new String[]{"onStop()", "onPause()", "onCreate()", "onDestroy()"},
                2
        ));
    }

    private void setupOptionClicks() {
        for (int i = 0; i < optionButtons.length; i++) {
            int index = i;
            optionButtons[i].setOnClickListener(v -> {
                if (!hasSubmitted) {
                    selectedAnswerIndex = index;
                    resetOptionStyles();
                    optionButtons[index].setBackgroundColor(ContextCompat.getColor(this, R.color.selectedOption));
                    optionButtons[index].setTextColor(Color.BLACK);
                }
            });
        }
    }

    private void displayQuestion() {
        Question currentQuestion = questionList.get(currentQuestionIndex);

        hasSubmitted = false;
        selectedAnswerIndex = -1;

        questionCounterText.setText("Question " + (currentQuestionIndex + 1) + " of " + questionList.size());
        questionText.setText(currentQuestion.getQuestionText());

        String[] options = currentQuestion.getOptions();
        for (int i = 0; i < optionButtons.length; i++) {
            optionButtons[i].setText(options[i]);
            optionButtons[i].setEnabled(true);
        }

        resetOptionStyles();

        submitButton.setEnabled(true);
        nextButton.setEnabled(false);

        int progress = (int) (((double) currentQuestionIndex / questionList.size()) * 100);
        progressBar.setProgress(progress);
        progressText.setText(progress + "% completed");
    }

    private void submitAnswer() {
        if (selectedAnswerIndex == -1) {
            Toast.makeText(this, "Please select an answer", Toast.LENGTH_SHORT).show();
            return;
        }

        if (hasSubmitted) {
            return;
        }

        hasSubmitted = true;
        submitButton.setEnabled(false);
        nextButton.setEnabled(true);

        Question currentQuestion = questionList.get(currentQuestionIndex);
        int correctIndex = currentQuestion.getCorrectAnswerIndex();

        for (Button button : optionButtons) {
            button.setEnabled(false);
        }

        optionButtons[correctIndex].setBackgroundColor(ContextCompat.getColor(this, R.color.correctGreen));
        optionButtons[correctIndex].setTextColor(Color.WHITE);

        if (selectedAnswerIndex != correctIndex) {
            optionButtons[selectedAnswerIndex].setBackgroundColor(ContextCompat.getColor(this, R.color.incorrectRed));
            optionButtons[selectedAnswerIndex].setTextColor(Color.WHITE);
        } else {
            score++;
        }

        int completedProgress = (int) (((double) (currentQuestionIndex + 1) / questionList.size()) * 100);
        progressBar.setProgress(completedProgress);
        progressText.setText(completedProgress + "% completed");
    }

    private void resetOptionStyles() {
        for (Button button : optionButtons) {
            button.setBackgroundColor(ContextCompat.getColor(this, R.color.defaultOption));
            button.setTextColor(Color.BLACK);
        }
    }
}