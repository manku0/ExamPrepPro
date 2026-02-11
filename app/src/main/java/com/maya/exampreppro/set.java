package com.maya.exampreppro;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class set extends AppCompatActivity {

    private RecyclerView rvSets;
    private SetAdapter adapter;
    private List<String> setList = new ArrayList<>();
    private Map<String, Integer> setQuestionCounts = new HashMap<>();
    private ProgressBar progressBarSets;
    private String category, examName;
    private DatabaseReference mDatabase;
    private AdView mAdView;
    private InterstitialAd mInterstitialAd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_set);

        category = getIntent().getStringExtra("CATEGORY");
        examName = getIntent().getStringExtra("EXAM_NAME");

        mDatabase = FirebaseDatabase.getInstance().getReference("Questions");

        mAdView = findViewById(R.id.adView);
        AdRequest adRequest = new AdRequest.Builder().build();
        mAdView.loadAd(adRequest);
        
        loadInterstitialAd();

        rvSets = findViewById(R.id.rvSets);
        progressBarSets = findViewById(R.id.progressBarSets);
        rvSets.setLayoutManager(new LinearLayoutManager(this));

        adapter = new SetAdapter(setList, setQuestionCounts, this, category, examName, this);
        rvSets.setAdapter(adapter);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        fetchSets();
    }

    private void loadInterstitialAd() {
        AdRequest adRequest = new AdRequest.Builder().build();
        InterstitialAd.load(this,"ca-app-pub-3518292142929712/7503377343", adRequest,
            new InterstitialAdLoadCallback() {
                @Override
                public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                    mInterstitialAd = interstitialAd;
                }

                @Override
                public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                    mInterstitialAd = null;
                }
            });
    }

    public void showInterstitialAd(Runnable onDismissAction) {
        if (mInterstitialAd != null) {
            mInterstitialAd.setFullScreenContentCallback(new com.google.android.gms.ads.FullScreenContentCallback() {
                @Override
                public void onAdDismissedFullScreenContent() {
                    mInterstitialAd = null;
                    loadInterstitialAd(); // Load next one
                    onDismissAction.run();
                }

                @Override
                public void onAdFailedToShowFullScreenContent(@NonNull com.google.android.gms.ads.AdError adError) {
                    mInterstitialAd = null;
                    onDismissAction.run();
                }
            });
            mInterstitialAd.show(this);
        } else {
            onDismissAction.run();
        }
    }

    private void fetchSets() {
        progressBarSets.setVisibility(View.VISIBLE);
        
        // Sanitize exam name for Firebase path
        String sanitizedExam = examName.replaceAll("[.#$\\[\\]/]", "_");
        
        mDatabase.child(sanitizedExam).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                setQuestionCounts.clear();
                setList.clear();
                
                for (DataSnapshot setSnapshot : snapshot.getChildren()) {
                    String setId = setSnapshot.getKey();
                    if (setId != null) {
                        int questionCount = (int) setSnapshot.getChildrenCount();
                        setQuestionCounts.put(setId, questionCount);
                        setList.add(setId);
                    }
                }

                // Sort the sets in ascending order numerically
                Collections.sort(setList, (s1, s2) -> {
                    try {
                        String n1 = s1.replaceAll("[^0-9]", "");
                        String n2 = s2.replaceAll("[^0-9]", "");
                        if (!n1.isEmpty() && !n2.isEmpty()) {
                            return Integer.compare(Integer.parseInt(n1), Integer.parseInt(n2));
                        }
                    } catch (Exception ignored) {}
                    return s1.compareTo(s2);
                });

                adapter.notifyDataSetChanged();
                progressBarSets.setVisibility(View.GONE);

                if (setList.isEmpty()) {
                    Toast.makeText(set.this, "No sets found for this exam.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressBarSets.setVisibility(View.GONE);
                Toast.makeText(set.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
