package com.maya.exampreppro;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class aftergraduation extends AppCompatActivity {

    private RecyclerView rvExamsGraduation;
    private ExamAdapter adapter;
    private List<ExamInfo> examList;
    private DatabaseReference mDatabase;
    private AdView mAdView;
    private SearchView searchView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_aftergraduation);

        mDatabase = FirebaseDatabase.getInstance().getReference("ExamInfo");

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mAdView = findViewById(R.id.adView);
        AdRequest adRequest = new AdRequest.Builder().build();
        mAdView.loadAd(adRequest);

        searchView = findViewById(R.id.searchView);
        rvExamsGraduation = findViewById(R.id.rvExamsGraduation);
        rvExamsGraduation.setLayoutManager(new LinearLayoutManager(this));

        examList = new ArrayList<>();
        adapter = new ExamAdapter(examList, this, "Graduation");
        rvExamsGraduation.setAdapter(adapter);

        fetchExams();

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.filter(newText);
                return true;
            }
        });
    }

    private void fetchExams() {
        mDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                examList.clear();
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    ExamInfo exam = postSnapshot.getValue(ExamInfo.class);
                    if (exam != null && "Graduation".equals(exam.getCategory())) {
                        examList.add(exam);
                    }
                }
                adapter.updateList(examList);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(aftergraduation.this, "Failed to load: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
