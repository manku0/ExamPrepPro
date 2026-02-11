package com.maya.exampreppro;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class Exams extends AppCompatActivity {

    private Spinner spinnerCategory;
    private EditText etExamName, etExamDetail, etTotalQuestions, etLastCutoff;
    private Button btnUploadExam;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exams);

        mDatabase = FirebaseDatabase.getInstance().getReference("ExamInfo");

        spinnerCategory = findViewById(R.id.spinnerCategory);
        etExamName = findViewById(R.id.etExamName);
        etExamDetail = findViewById(R.id.etExamDetail);
        etTotalQuestions = findViewById(R.id.etTotalQuestions);
        etLastCutoff = findViewById(R.id.etLastCutoff);
        btnUploadExam = findViewById(R.id.btnUploadExam);

        String[] categories = {"10th", "12th", "Graduation"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        btnUploadExam.setOnClickListener(v -> uploadExamInfo());
    }

    private void uploadExamInfo() {
        String category = spinnerCategory.getSelectedItem().toString();
        String name = etExamName.getText().toString().trim();
        String detail = etExamDetail.getText().toString().trim();
        String questions = etTotalQuestions.getText().toString().trim();
        String cutoff = etLastCutoff.getText().toString().trim();

        if (name.isEmpty() || detail.isEmpty()) {
            Toast.makeText(this, "Please fill exam name and details", Toast.LENGTH_SHORT).show();
            return;
        }

        String id = mDatabase.push().getKey();
        ExamInfo examInfo = new ExamInfo(category, name, detail, questions, cutoff);

        if (id != null) {
            mDatabase.child(id).setValue(examInfo)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(Exams.this, "Exam Info Uploaded!", Toast.LENGTH_SHORT).show();

                    })
                    .addOnFailureListener(e -> Toast.makeText(Exams.this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        }
    }
}
