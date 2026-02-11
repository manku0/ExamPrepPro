package com.maya.exampreppro;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TestActivity extends AppCompatActivity {

    private TextView tvQuestion, tvFeedback, tvSolution, tvTimer, tvQuestionCount;
    private RadioGroup rgOptions;
    private RadioButton rbOptionA, rbOptionB, rbOptionC, rbOptionD;
    private Button btnSubmit, btnNext;
    private CardView cvSolution;
    private ProgressBar progressBar;
    private AdView mAdView;

    private List<Question> questionList = new ArrayList<>();
    private int currentQuestionIndex = 0;
    private int score = 0;
    private String category, examName, setId;
    
    private CountDownTimer countDownTimer;
    private static final long COUNTDOWN_IN_MILLIS = 60000; // 1 minute
    private long timeLeftInMillis;

    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test);

        category = getIntent().getStringExtra("CATEGORY");
        examName = getIntent().getStringExtra("EXAM_NAME");
        setId = getIntent().getStringExtra("SET_ID");

        mDatabase = FirebaseDatabase.getInstance().getReference("Questions");

        tvQuestion = findViewById(R.id.tvQuestion);
        tvFeedback = findViewById(R.id.tvFeedback);
        tvSolution = findViewById(R.id.tvSolution);
        cvSolution = findViewById(R.id.cvSolution);
        tvTimer = findViewById(R.id.tvTimer);
        tvQuestionCount = findViewById(R.id.tvQuestionCount);
        rgOptions = findViewById(R.id.rgOptions);
        rbOptionA = findViewById(R.id.rbOptionA);
        rbOptionB = findViewById(R.id.rbOptionB);
        rbOptionC = findViewById(R.id.rbOptionC);
        rbOptionD = findViewById(R.id.rbOptionD);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnNext = findViewById(R.id.btnNext);
        progressBar = findViewById(R.id.progressBar);

        mAdView = findViewById(R.id.adView);
        AdRequest adRequest = new AdRequest.Builder().build();
        mAdView.loadAd(adRequest);

        fetchQuestionsFromFirebase();

        btnSubmit.setOnClickListener(v -> {
            animateButtonClick(v);
            checkAnswer();
        });
        
        btnNext.setOnClickListener(v -> {
            animateButtonClick(v);
            currentQuestionIndex++;
            if (currentQuestionIndex < questionList.size()) {
                displayQuestion();
            } else {
                showResult();
            }
        });
    }

    private void fetchQuestionsFromFirebase() {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
        
        // Sanitize exam name and setId for Firebase path
        String sanitizedExam = examName.replaceAll("[.#$\\[\\]/]", "_");
        String sanitizedSetId = setId.replaceAll("[.#$\\[\\]/]", "_");
        
        mDatabase.child(sanitizedExam).child(sanitizedSetId).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                questionList.clear();
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    Question q = postSnapshot.getValue(Question.class);
                    if (q != null) {
                        questionList.add(q);
                    }
                }

                if (progressBar != null) progressBar.setVisibility(View.GONE);

                if (questionList.isEmpty()) {
                    Toast.makeText(TestActivity.this, "No questions found for this exam set.", Toast.LENGTH_LONG).show();
                    loadFallbackQuestions();
                } else {
                    displayQuestion();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (progressBar != null) progressBar.setVisibility(View.GONE);
                Toast.makeText(TestActivity.this, "Database Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                loadFallbackQuestions();
            }
        });
    }

    private void loadFallbackQuestions() {
        if ("10th".equals(category)) {
            questionList.add(new Question(category, examName, "DefaultSet", "Science", "What is the chemical symbol for water?", "H2O", "CO2", "O2", "NaCl", 1, "Water is composed of two hydrogen atoms and one oxygen atom (H2O)."));
        } else {
            questionList.add(new Question(category, examName, "DefaultSet", "General Knowledge", "What is the capital of France?", "Berlin", "Madrid", "Paris", "Rome", 3, "Paris is the capital and most populous city of France."));
        }
        displayQuestion();
    }

    private void displayQuestion() {
        if (questionList.isEmpty()) return;
        
        Question currentQuestion = questionList.get(currentQuestionIndex);
        tvQuestion.setText(currentQuestion.getQuestion());
        rbOptionA.setText(currentQuestion.getOptionA());
        rbOptionB.setText(currentQuestion.getOptionB());
        rbOptionC.setText(currentQuestion.getOptionC());
        rbOptionD.setText(currentQuestion.getOptionD());
        
        tvQuestionCount.setText("Question: " + (currentQuestionIndex + 1) + "/" + questionList.size());

        rgOptions.clearCheck();
        tvFeedback.setVisibility(View.GONE);
        cvSolution.setVisibility(View.GONE);
        btnNext.setVisibility(View.GONE);
        btnSubmit.setVisibility(View.VISIBLE);
        
        rbOptionA.setEnabled(true);
        rbOptionB.setEnabled(true);
        rbOptionC.setEnabled(true);
        rbOptionD.setEnabled(true);

        fadeIn(tvQuestion);
        fadeIn(rgOptions);
        
        timeLeftInMillis = COUNTDOWN_IN_MILLIS;
        startCountDown();
    }

    private void startCountDown() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                updateCountDownText();
            }

            @Override
            public void onFinish() {
                timeLeftInMillis = 0;
                updateCountDownText();
                checkAnswer();
            }
        }.start();
    }

    private void updateCountDownText() {
        int minutes = (int) (timeLeftInMillis / 1000) / 60;
        int seconds = (int) (timeLeftInMillis / 1000) % 60;
        String timeFormatted = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
        tvTimer.setText(timeFormatted);

        if (timeLeftInMillis < 10000) {
            tvTimer.setTextColor(Color.RED);
        } else {
            tvTimer.setTextColor(Color.parseColor("#BB86FC"));
        }
    }

    private void checkAnswer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        int selectedId = rgOptions.getCheckedRadioButtonId();
        int selectedAnswerIndex = 0;
        if (selectedId == R.id.rbOptionA) selectedAnswerIndex = 1;
        else if (selectedId == R.id.rbOptionB) selectedAnswerIndex = 2;
        else if (selectedId == R.id.rbOptionC) selectedAnswerIndex = 3;
        else if (selectedId == R.id.rbOptionD) selectedAnswerIndex = 4;

        Question currentQuestion = questionList.get(currentQuestionIndex);
        tvFeedback.setVisibility(View.VISIBLE);
        cvSolution.setVisibility(View.VISIBLE);
        tvSolution.setText("Solution: " + currentQuestion.getSolution());
        
        fadeIn(tvFeedback);
        fadeIn(cvSolution);

        if (selectedAnswerIndex == currentQuestion.getCorrectAnswer()) {
            tvFeedback.setText("CORRECT!");
            tvFeedback.setTextColor(Color.parseColor("#4CAF50"));
            score++;
        } else if (selectedId == -1) {
            tvFeedback.setText("TIME'S UP!");
            tvFeedback.setTextColor(Color.RED);
        } else {
            tvFeedback.setText("WRONG!");
            tvFeedback.setTextColor(Color.parseColor("#F44336"));
        }

        btnSubmit.setVisibility(View.GONE);
        btnNext.setVisibility(View.VISIBLE);
        fadeIn(btnNext);
        
        rbOptionA.setEnabled(false);
        rbOptionB.setEnabled(false);
        rbOptionC.setEnabled(false);
        rbOptionD.setEnabled(false);
    }

    private void showResult() {
        Intent intent = new Intent(TestActivity.this, ResultActivity.class);
        intent.putExtra("SCORE", score);
        intent.putExtra("TOTAL", questionList.size());
        intent.putExtra("EXAM_NAME", examName);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }

    private void fadeIn(View view) {
        Animation fadeIn = new AlphaAnimation(0, 1);
        fadeIn.setDuration(500);
        view.startAnimation(fadeIn);
    }

    private void animateButtonClick(View view) {
        ScaleAnimation scale = new ScaleAnimation(0.95f, 1f, 0.95f, 1f, Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
        scale.setDuration(100);
        view.startAnimation(scale);
    }
}
