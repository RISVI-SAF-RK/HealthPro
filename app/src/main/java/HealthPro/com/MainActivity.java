package HealthPro.com;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private WorkoutAdapter adapter;
    private List<Workout> workoutList;
    private ProgressBar progressBar;
    private TextView tvNoData, tvWelcomeName;
    private RecyclerView rvWorkouts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        if (mAuth.getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        rvWorkouts = findViewById(R.id.rv_workouts);
        progressBar = findViewById(R.id.progressBar);
        tvNoData = findViewById(R.id.tv_no_data);
        tvWelcomeName = findViewById(R.id.tv_welcome_name);

        rvWorkouts.setLayoutManager(new LinearLayoutManager(this));
        workoutList = new ArrayList<>();
        adapter = new WorkoutAdapter(workoutList);
        rvWorkouts.setAdapter(adapter);

        findViewById(R.id.iv_menu).setOnClickListener(this::showMenu);
        findViewById(R.id.fab_add).setOnClickListener(v -> startActivity(new Intent(this, AddWorkoutActivity.class)));

        loadWorkouts();
        loadUserName();
    }

    /**
     * FIXED: SAFE REAL-TIME LISTENER
     * Removed .orderBy() to bypass indexing requirements and prevent silent crashes.
     */
    private void loadWorkouts() {
        String uid = mAuth.getUid();
        if (uid == null) return;

        progressBar.setVisibility(View.VISIBLE);

        // We use addSnapshotListener for real-time syncing
        db.collection("workouts")
                .whereEqualTo("userId", uid)
                .addSnapshotListener((value, error) -> {
                    progressBar.setVisibility(View.GONE);

                    if (error != null) {
                        // Log the specific error so you can see if it's a permission or index issue
                        Log.e("FIRESTORE_ERROR", "Listen failed: " + error.getMessage());
                        Toast.makeText(this, "Sync Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (value != null) {
                        workoutList.clear();
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            Workout w = doc.toObject(Workout.class);
                            if (w != null) {
                                w.setWorkoutId(doc.getId());
                                workoutList.add(w);
                            }
                        }

                        tvNoData.setVisibility(workoutList.isEmpty() ? View.VISIBLE : View.GONE);
                        adapter.notifyDataSetChanged();
                    }
                });
    }

    private void showMenu(View v) {
        PopupMenu popup = new PopupMenu(this, v);
        popup.getMenu().add("User Info");
        popup.getMenu().add("Developer Info");
        popup.getMenu().add("Settings");
        popup.getMenu().add("Logout");

        popup.setOnMenuItemClickListener(item -> {
            switch (item.getTitle().toString()) {
                case "User Info": startActivity(new Intent(this, UserInfoActivity.class)); break;
                case "Developer Info": startActivity(new Intent(this, DeveloperInfoActivity.class)); break;
                case "Settings": Toast.makeText(this, "Settings coming soon", Toast.LENGTH_SHORT).show(); break;
                case "Logout": showLogoutDialog(); break;
            }
            return true;
        });
        popup.show();
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this).setTitle("Logout").setMessage("Logout?")
                .setPositiveButton("Yes", (d, w) -> {
                    mAuth.signOut();
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("No", null).show();
    }

    private void loadUserName() {
        String uid = mAuth.getUid();
        if (uid == null) return;

        db.collection("users").document(uid).get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                String name = doc.getString("name");
                tvWelcomeName.setText("Hi, " + (name != null ? name : "User") + "!");
            }
        });
    }
}