package com.maya.exampreppro;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class AdminPanelActivity extends AppCompatActivity {

    private Spinner spinnerCategory, spinnerExam;
    private EditText etQuestion, etOptionA, etOptionB, etOptionC, etOptionD, etCorrectAnswer, etSolution, etBulkQuestions, etSetId;
    private Button btnUpload, btnBulkUpload;
    private TextView tvSelectedInfo;
    private DatabaseReference mQuestionsDatabase, mExamsDatabase;
    private List<String> examNamesList = new ArrayList<>();
    private ArrayAdapter<String> examAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_panel);

        mQuestionsDatabase = FirebaseDatabase.getInstance().getReference("Questions");
        mExamsDatabase = FirebaseDatabase.getInstance().getReference("ExamInfo");

        tvSelectedInfo = findViewById(R.id.tvSelectedInfo);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerExam = findViewById(R.id.spinnerExam);
        etQuestion = findViewById(R.id.etQuestion);
        etOptionA = findViewById(R.id.etOptionA);
        etOptionB = findViewById(R.id.etOptionB);
        etOptionC = findViewById(R.id.etOptionC);
        etOptionD = findViewById(R.id.etOptionD);
        etCorrectAnswer = findViewById(R.id.etCorrectAnswer);
        etSolution = findViewById(R.id.etSolution);
        etBulkQuestions = findViewById(R.id.etBulkQuestions);
        etSetId = findViewById(R.id.etSetId);
        btnUpload = findViewById(R.id.btnUpload);
        btnBulkUpload = findViewById(R.id.btnBulkUpload);

        // Setup Category Spinner
        String[] categories = {"10th", "12th", "Graduation"};
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        // Setup Exam Spinner
        examAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, examNamesList);
        examAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerExam.setAdapter(examAdapter);

        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                fetchExamsForCategory(categories[position]);
                updateSelectedInfo();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        spinnerExam.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateSelectedInfo();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnUpload.setOnClickListener(v -> uploadQuestion());
        btnBulkUpload.setOnClickListener(v -> uploadBulkQuestions());
    }

    private void updateSelectedInfo() {
        String category = spinnerCategory.getSelectedItem() != null ? spinnerCategory.getSelectedItem().toString() : "None";
        String exam = spinnerExam.getSelectedItem() != null ? spinnerExam.getSelectedItem().toString() : "None";
        tvSelectedInfo.setText("Category: " + category + " | Exam: " + exam);
    }

    private void fetchExamsForCategory(String category) {
        mExamsDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                examNamesList.clear();
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    ExamInfo exam = postSnapshot.getValue(ExamInfo.class);
                    if (exam != null && category.equals(exam.getCategory())) {
                        examNamesList.add(exam.getName());
                    }
                }
                if (examNamesList.isEmpty()) {
                    examNamesList.add("No Exams Found");
                }
                examAdapter.notifyDataSetChanged();
                updateSelectedInfo();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(AdminPanelActivity.this, "Failed to load exams", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void uploadQuestion() {
        String category = spinnerCategory.getSelectedItem().toString();
        String exam = spinnerExam.getSelectedItem() != null ? spinnerExam.getSelectedItem().toString() : "";
        String setId = etSetId.getText().toString().trim();
        String questionText = etQuestion.getText().toString().trim();
        String a = etOptionA.getText().toString().trim();
        String b = etOptionB.getText().toString().trim();
        String c = etOptionC.getText().toString().trim();
        String d = etOptionD.getText().toString().trim();
        String correctStr = etCorrectAnswer.getText().toString().trim();
        String solution = etSolution.getText().toString().trim();

        if (exam.isEmpty() || exam.equals("No Exams Found") || questionText.isEmpty() || correctStr.isEmpty() || setId.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields including Set ID", Toast.LENGTH_SHORT).show();
            return;
        }

        int correctAnswer;
        try {
            correctAnswer = Integer.parseInt(correctStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Correct answer must be 1, 2, 3, or 4", Toast.LENGTH_SHORT).show();
            return;
        }

        // Sanitize exam name and setId for Firebase path
        String sanitizedExam = exam.replaceAll("[.#$\\[\\]/]", "_");
        String sanitizedSetId = setId.replaceAll("[.#$\\[\\]/]", "_");

        String questionId = mQuestionsDatabase.child(sanitizedExam).child(sanitizedSetId).push().getKey();
        Question question = new Question(category, exam, setId, "", questionText, a, b, c, d, correctAnswer, solution);

        if (questionId != null) {
            mQuestionsDatabase.child(sanitizedExam).child(sanitizedSetId).child(questionId).setValue(question)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(AdminPanelActivity.this, "Question Uploaded!", Toast.LENGTH_SHORT).show();
                        clearFields();
                    })
                    .addOnFailureListener(e -> Toast.makeText(AdminPanelActivity.this, "Upload Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        }
    }

    private void uploadBulkQuestions() {
        String jsonInput = etBulkQuestions.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();
        String exam = spinnerExam.getSelectedItem() != null ? spinnerExam.getSelectedItem().toString() : "";
        String setId = etSetId.getText().toString().trim();

        if (exam.isEmpty() || exam.equals("No Exams Found") || setId.isEmpty()) {
            Toast.makeText(this, "Please select an exam and enter Set ID", Toast.LENGTH_SHORT).show();
            return;
        }

        if (jsonInput.isEmpty()) {
            Toast.makeText(this, "Please paste JSON data", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Gson gson = new Gson();
            Type listType = new TypeToken<ArrayList<Question>>() {}.getType();
            List<Question> questions = gson.fromJson(jsonInput, listType);

            if (questions != null && !questions.isEmpty()) {
                String sanitizedExam = exam.replaceAll("[.#$\\[\\]/]", "_");
                String sanitizedSetId = setId.replaceAll("[.#$\\[\\]/]", "_");
                DatabaseReference setRef = mQuestionsDatabase.child(sanitizedExam).child(sanitizedSetId);

                for (Question q : questions) {
                    q.setCategory(category);
                    q.setExam(exam);
                    q.setSetId(setId);
                    q.setSubject(""); 
                    
                    String id = setRef.push().getKey();
                    if (id != null) {
                        setRef.child(id).setValue(q);
                    }
                }
                Toast.makeText(this, "Bulk Upload Successful!", Toast.LENGTH_SHORT).show();
                etBulkQuestions.setText("");
            } else {
                Toast.makeText(this, "No valid questions found in JSON", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Invalid JSON format", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearFields() {
        etQuestion.setText("");
        etOptionA.setText("");
        etOptionB.setText("");
        etOptionC.setText("");
        etOptionD.setText("");
        etCorrectAnswer.setText("");
        etSolution.setText("");
    }
}
