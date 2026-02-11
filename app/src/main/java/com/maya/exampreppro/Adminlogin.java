package com.maya.exampreppro;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Adminlogin extends AppCompatActivity {

    private EditText editTextUserId;
    private EditText editTextPassword;
    private Button buttonLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_adminlogin);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        editTextUserId = findViewById(R.id.editTextUserId);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonLogin = findViewById(R.id.buttonLogin);

        buttonLogin.setOnClickListener(v -> {
            String userId = editTextUserId.getText().toString().trim();
            String password = editTextPassword.getText().toString().trim();

            if (TextUtils.isEmpty(userId) || TextUtils.isEmpty(password)) {
                Toast.makeText(Adminlogin.this, "Please enter all fields", Toast.LENGTH_SHORT).show();
            } else if (userId.equals("admin") && password.equals("password")) {
                Toast.makeText(Adminlogin.this, "Login Successful", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(Adminlogin.this, AdminPanelActivity.class);
                startActivity(intent);
            } else if (userId.equals("admin") && password.equals("admin")) {
                Toast.makeText(Adminlogin.this, "Login Successful", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(Adminlogin.this, Exams.class);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(Adminlogin.this, "Invalid credentials", Toast.LENGTH_SHORT).show();
            }
        });
    }
}