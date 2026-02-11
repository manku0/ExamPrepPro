package com.maya.exampreppro;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;

public class ResultActivity extends AppCompatActivity {

    private TextView tvScore, tvExamName;
    private Button btnShare, btnFinish;
    private int score, total;
    private String examName;
    private AdView mAdView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        score = getIntent().getIntExtra("SCORE", 0);
        total = getIntent().getIntExtra("TOTAL", 0);
        examName = getIntent().getStringExtra("EXAM_NAME");

        tvScore = findViewById(R.id.tvScore);
        tvExamName = findViewById(R.id.tvExamName);
        btnShare = findViewById(R.id.btnShare);
        btnFinish = findViewById(R.id.btnFinish);

        mAdView = findViewById(R.id.adView);
        AdRequest adRequest = new AdRequest.Builder().build();
        mAdView.loadAd(adRequest);

        tvScore.setText(score + "/" + total);
        tvExamName.setText(examName);

        btnShare.setOnClickListener(v -> shareResult());
        btnFinish.setOnClickListener(v -> finish());
    }

    private void shareResult() {
        String shareMessage = "I scored " + score + " out of " + total + " in the " + examName + 
                " Mock Test on Exam Prep Pro App!\n\nDownload the app now and start your preparation: " +
                "https://play.google.com/store/apps/details?id=" + getPackageName();

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, "My Exam Result");
        intent.putExtra(Intent.EXTRA_TEXT, shareMessage);
        startActivity(Intent.createChooser(intent, "Share via"));
    }
}