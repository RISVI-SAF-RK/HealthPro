package HealthPro.com;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;

public class AddWorkoutActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private EditText etExerciseName, etDuration;
    private MaterialAutoCompleteTextView actCategory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_workout);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Bind UI
        actCategory = findViewById(R.id.act_category);
        etExerciseName = findViewById(R.id.et_exercise_name);
        etDuration = findViewById(R.id.et_duration);
        MaterialButton btnSave = findViewById(R.id.btn_save);
        MaterialButton btnClose = findViewById(R.id.btn_close);

        // Setup Dropdown
        String[] categories = {"Strength Exercises", "Cardio", "Flexibility & Relaxation", "Nutrition"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, categories);
        actCategory.setAdapter(adapter);

        // Button Listeners
        btnSave.setOnClickListener(v -> saveWorkoutToFirestore());
        btnClose.setOnClickListener(v -> finish());
    }

    private void saveWorkoutToFirestore() {
        String category = actCategory.getText().toString();
        String exercise = etExerciseName.getText().toString().trim();
        String duration = etDuration.getText().toString().trim();

        // CRITICAL: Get the current user's UID
        String userId = (mAuth.getCurrentUser() != null) ? mAuth.getCurrentUser().getUid() : null;

        // 1. Validation
        if (TextUtils.isEmpty(exercise)) {
            etExerciseName.setError("Exercise name is required");
            return;
        }

        if (TextUtils.isEmpty(category)) {
            Toast.makeText(this, "Please select a category", Toast.LENGTH_SHORT).show();
            return;
        }

        if (userId == null) {
            Toast.makeText(this, "Error: User not authenticated", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show loading state
        Toast.makeText(this, "Saving to Cloud...", Toast.LENGTH_SHORT).show();

        // 2. Prepare Data Map
        HashMap<String, Object> workoutMap = new HashMap<>();
        workoutMap.put("userId", userId); // This MUST match the key used in MainActivity query
        workoutMap.put("category", category);
        workoutMap.put("exerciseName", exercise);
        workoutMap.put("duration", duration);
        workoutMap.put("timestamp", FieldValue.serverTimestamp()); // Use server time for consistent sorting

        // 3. Save to "workouts" collection
        db.collection("workouts")
                .add(workoutMap)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(AddWorkoutActivity.this, "Workout Added!", Toast.LENGTH_SHORT).show();
                    finish(); // Closes screen and triggers real-time update in MainActivity
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(AddWorkoutActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}