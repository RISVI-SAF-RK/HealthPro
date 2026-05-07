package HealthPro.com;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

public class WorkoutDetailsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workout_details);

        // Bind Views
        ImageView ivWorkout = findViewById(R.id.iv_workout_image);
        TextView tvCategory = findViewById(R.id.tv_category);
        TextView tvWorkoutName = findViewById(R.id.tv_workout_name);
        TextView tvStat1 = findViewById(R.id.tv_stat_1);
        TextView tvStat2 = findViewById(R.id.tv_stat_2);
        TextView tvStatusMain = findViewById(R.id.tv_status_main);
        MaterialCardView cardStatusBox = findViewById(R.id.card_status_box);
        MaterialButton btnClose = findViewById(R.id.btn_close);

        // Get Data from MainActivity
        String workoutType = getIntent().getStringExtra("WORKOUT_TYPE");

        if (workoutType != null) {
            tvWorkoutName.setText(workoutType);

            switch (workoutType) {
                case "Yoga":
                    ivWorkout.setImageResource(R.drawable.img_yoga);
                    tvCategory.setText("Category- Flexibility & Relaxation");
                    tvStat1.setText("Duration : 20 Minutes");
                    tvStat2.setText("Time: 6.00 AM TO 6.20 AM");
                    tvStatusMain.setText("26 Days");
                    cardStatusBox.setCardBackgroundColor(Color.parseColor("#63539D"));
                    break;

                case "Push-Ups":
                    ivWorkout.setImageResource(R.drawable.img_pushups);
                    tvCategory.setText("Category- Strength Training");
                    tvStat1.setText("Duration : 15 Minutes");
                    tvStat2.setText("Time: 7.00 AM TO 7.15 AM");
                    tvStatusMain.setText("12 Days");
                    cardStatusBox.setCardBackgroundColor(Color.parseColor("#6E54A3"));
                    break;

                case "Running":
                    ivWorkout.setImageResource(R.drawable.img_running);
                    tvCategory.setText("Category- Cardio & Endurance");
                    tvStat1.setText("Distance : 5 Kilometers");
                    tvStat2.setText("Time: 6.00 PM TO 6.45 PM");
                    tvStatusMain.setText("Goal Met");
                    cardStatusBox.setCardBackgroundColor(Color.parseColor("#4CAF50"));
                    break;

                case "Get-Protein":
                    ivWorkout.setImageResource(R.drawable.img_protein);
                    tvCategory.setText("Category- Nutrition & Diet");
                    tvStat1.setText("Goal : 150g Protein");
                    tvStat2.setText("Daily Intake Tracking");
                    tvStatusMain.setText("Active");
                    cardStatusBox.setCardBackgroundColor(Color.parseColor("#FF9800"));
                    break;
            }
        }

        // Close Button Logic
        btnClose.setOnClickListener(v -> finish());
    }
}