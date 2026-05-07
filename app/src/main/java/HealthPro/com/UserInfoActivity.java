package HealthPro.com;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class UserInfoActivity extends AppCompatActivity {
    private TextView tvName, tvEmail, tvGoal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_info);

        tvName = findViewById(R.id.tv_name);
        tvEmail = findViewById(R.id.tv_email); // Make sure this ID exists in your XML
        tvGoal = findViewById(R.id.tv_goal);

        loadData();
        findViewById(R.id.iv_back).setOnClickListener(v -> finish());
    }

    private void loadData() {
        String uid = FirebaseAuth.getInstance().getUid();
        FirebaseFirestore.getInstance().collection("users").document(uid).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        tvName.setText(doc.getString("name"));
                        tvEmail.setText(doc.getString("email"));
                        tvGoal.setText("Goal: " + doc.getString("goal"));
                    }
                }).addOnFailureListener(e -> Toast.makeText(this, "Error", Toast.LENGTH_SHORT).show());
    }
}