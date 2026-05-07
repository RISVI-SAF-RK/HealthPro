package HealthPro.com;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Bind UI elements from your XML
        ImageView ivLogo = findViewById(R.id.iv_logo);
        TextView tvAppName = findViewById(R.id.tv_app_name);

        // Start Fade-In Animation (Since alpha is 0 in XML)
        ivLogo.animate().alpha(1f).setDuration(1500); // Fades in over 1.5 seconds
        tvAppName.animate().alpha(1f).setDuration(1500);

        // Wait for 2.5 seconds total, then check login status
        new Handler().postDelayed(() -> {
            if (FirebaseAuth.getInstance().getCurrentUser() != null) {
                // User is logged in -> Go to Dashboard
                startActivity(new Intent(SplashActivity.this, MainActivity.class));
            } else {
                // User not logged in -> Go to Login
                startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            }
            finish(); // Close SplashActivity so user can't go back to it
        }, 2500);
    }
}