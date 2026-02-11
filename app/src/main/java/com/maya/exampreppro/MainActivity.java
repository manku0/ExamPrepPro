package com.maya.exampreppro;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;

public class MainActivity extends AppCompatActivity {

    private AdView mAdView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MobileAds.initialize(this, initializationStatus -> {});

        mAdView = findViewById(R.id.adView);
        AdRequest adRequest = new AdRequest.Builder().build();
        mAdView.loadAd(adRequest);

        Button btn10th = findViewById(R.id.btn10th);
        Button btn12th = findViewById(R.id.btn12th);
        Button btnGraduation = findViewById(R.id.btnGraduation);
        TextView btnAdmin = findViewById(R.id.btnAdmin);

        btn10th.setOnClickListener(v -> {
            Intent i = new Intent(MainActivity.this, After10th.class);
            i.putExtra("CATEGORY", "10th");
            startActivity(i);
        });

        btn12th.setOnClickListener(v -> {
            Intent i = new Intent(MainActivity.this, after12th.class);
            i.putExtra("CATEGORY", "12th");
            startActivity(i);
        });

        btnGraduation.setOnClickListener(v -> {
            Intent i = new Intent(MainActivity.this, aftergraduation.class);
            i.putExtra("CATEGORY", "Graduation");
            startActivity(i);
        });

        btnAdmin.setOnClickListener(v -> {
            Intent i = new Intent(MainActivity.this, Adminlogin.class);
            startActivity(i);
        });
    }
}
