package HealthPro.com;

import android.os.Bundle;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

public class DeveloperInfoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_developer_info);

        // Find the back arrow by ID
        ImageView ivBack = findViewById(R.id.iv_back);

        // Set click listener to return to Dashboard
        ivBack.setOnClickListener(v -> {
            finish(); // Closes current activity and goes back to previous
        });
    }
}