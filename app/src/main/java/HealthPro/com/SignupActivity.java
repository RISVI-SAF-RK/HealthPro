package HealthPro.com;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class SignupActivity extends AppCompatActivity {
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private EditText etEmail, etPassword, etUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etUsername = findViewById(R.id.et_username);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        findViewById(R.id.btn_register).setOnClickListener(v -> registerUser());
        findViewById(R.id.tv_login_link).setOnClickListener(v -> finish());
    }

    private void registerUser() {
        String username = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(email) || password.length() < 6) {
            Toast.makeText(this, "Check inputs (Password min 6 chars)", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                saveUserToFirestore(username, email);
            } else {
                Toast.makeText(this, "Registration Failed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveUserToFirestore(String username, String email) {
        String uid = mAuth.getCurrentUser().getUid();
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("name", username);
        userMap.put("email", email);
        userMap.put("goal", "Stay Healthy"); // Default Goal

        db.collection("users").document(uid).set(userMap).addOnSuccessListener(aVoid -> {
            createDefaultWorkouts(uid);
            startActivity(new Intent(SignupActivity.this, MainActivity.class));
            finish();
        });
    }

    private void createDefaultWorkouts(String uid) {
        String[] names = {"Push-Ups", "Yoga", "Running", "Get-Protein"};
        String[] cats = {"Strength", "Flexibility", "Cardio", "Nutrition"};
        for (int i = 0; i < names.length; i++) {
            Map<String, Object> workout = new HashMap<>();
            workout.put("userId", uid);
            workout.put("exerciseName", names[i]);
            workout.put("category", cats[i]);
            workout.put("duration", "15");
            workout.put("timestamp", FieldValue.serverTimestamp());
            db.collection("workouts").add(workout);
        }
    }
}