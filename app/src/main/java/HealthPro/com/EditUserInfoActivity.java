package HealthPro.com;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class EditUserInfoActivity extends AppCompatActivity {

    // 1. Declare Firebase and UI elements
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private EditText etName;
    private MaterialAutoCompleteTextView actGoal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_user_info);

        // 2. Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference("Users");

        // 3. Bind UI Elements
        etName = findViewById(R.id.et_name); // Ensure this ID exists in your XML
        actGoal = findViewById(R.id.act_goal);
        MaterialButton btnSave = findViewById(R.id.btn_save);
        ImageView ivBack = findViewById(R.id.iv_back);

        // Setup Goal Dropdown Menu
        String[] goals = {"Weight Loss", "Muscle Gain", "Endurance", "Flexibility"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, goals);
        actGoal.setAdapter(adapter);

        // Back Arrow Logic
        ivBack.setOnClickListener(v -> finish());

        // 4. Save Button Logic
        btnSave.setOnClickListener(v -> {
            saveProfileToFirebase();
        });
    }

    private void saveProfileToFirebase() {
        String name = etName.getText().toString().trim();
        String goal = actGoal.getText().toString().trim();
        String userId = mAuth.getUid();

        // Basic Validation
        if (TextUtils.isEmpty(name)) {
            etName.setError("Name is required");
            return;
        }

        if (userId == null) {
            Toast.makeText(this, "User not logged in!", Toast.LENGTH_SHORT).show();
            return;
        }

        // 5. Create Data Map
        HashMap<String, Object> userMap = new HashMap<>();
        userMap.put("name", name);
        userMap.put("goal", goal);
        userMap.put("lastUpdated", System.currentTimeMillis());

        // 6. Save to Firebase under Users -> [UID]
        mDatabase.child(userId).setValue(userMap)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(EditUserInfoActivity.this, "Profile Saved Successfully!", Toast.LENGTH_SHORT).show();
                        finish(); // Returns to UserInfoActivity
                    } else {
                        String error = task.getException() != null ? task.getException().getMessage() : "Unknown Error";
                        Toast.makeText(EditUserInfoActivity.this, "Save Failed: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
    }
}