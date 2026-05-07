package HealthPro.com;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class WorkoutAdapter extends RecyclerView.Adapter<WorkoutAdapter.WorkoutViewHolder> {
    private List<Workout> workoutList;

    public WorkoutAdapter(List<Workout> workoutList) {
        this.workoutList = workoutList;
    }

    @NonNull
    @Override
    public WorkoutViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_workout, parent, false);
        return new WorkoutViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WorkoutViewHolder holder, int position) {
        Workout workout = workoutList.get(position);

        // Set Data
        holder.tvCategory.setText(workout.getCategory());
        holder.tvName.setText(workout.getExerciseName());
        holder.tvDuration.setText(workout.getDuration() + " Mins");

        // --- CHECKBOX LOGIC ---
        holder.cbDone.setOnCheckedChangeListener(null); // Reset listener to avoid recycling bugs
        holder.cbDone.setChecked(workout.isDone());

        holder.cbDone.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (workout.getWorkoutId() != null) {
                FirebaseFirestore.getInstance().collection("workouts")
                        .document(workout.getWorkoutId())
                        .update("done", isChecked)
                        .addOnFailureListener(e ->
                                Toast.makeText(buttonView.getContext(), "Sync failed", Toast.LENGTH_SHORT).show());
            }
        });

        // --- DELETE BUTTON LOGIC (Clean Deletion) ---
        // Clicking the 'X' will ONLY delete the record. It will NOT trigger the card click navigation.
        holder.ivDelete.setOnClickListener(v -> {
            String docId = workout.getWorkoutId();
            if (docId != null) {
                FirebaseFirestore.getInstance().collection("workouts")
                        .document(docId)
                        .delete()
                        .addOnSuccessListener(aVoid -> {
                            // We don't need to manually remove the item from 'workoutList' here.
                            // The SnapshotListener in MainActivity will see the deletion in
                            // Firestore and update the UI for us instantly.
                            Toast.makeText(v.getContext(), "Workout Deleted", Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(v.getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });

        // --- CARD CLICK LOGIC ---
        // This opens the details screen only if the background of the card is clicked.
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), WorkoutDetailsActivity.class);
            intent.putExtra("WORKOUT_TYPE", workout.getExerciseName());
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return workoutList.size();
    }

    public static class WorkoutViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategory, tvName, tvDuration;
        ImageView ivDelete;
        CheckBox cbDone;

        public WorkoutViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tv_item_category);
            tvName = itemView.findViewById(R.id.tv_item_name);
            tvDuration = itemView.findViewById(R.id.tv_item_duration);
            ivDelete = itemView.findViewById(R.id.iv_delete_workout);
            cbDone = itemView.findViewById(R.id.cb_workout_done);
        }
    }
}