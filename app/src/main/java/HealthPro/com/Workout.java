package HealthPro.com;

public class Workout {
    private String workoutId;
    private String category;
    private String exerciseName;
    private String duration;
    private String userId;
    // 1. Add the boolean field for the CheckBox
    private boolean done;

    public Workout() {} // Required for Firebase

    public Workout(String workoutId, String category, String exerciseName, String duration, String userId, boolean done) {
        this.workoutId = workoutId;
        this.category = category;
        this.exerciseName = exerciseName;
        this.duration = duration;
        this.userId = userId;
        this.done = done;
    }

    // 2. Add Getter and Setter for "done" (This fixes the isDone() error)
    public boolean isDone() {
        return done;
    }

    public void setDone(boolean done) {
        this.done = done;
    }

    // Existing Getters and Setters
    public String getWorkoutId() { return workoutId; }
    public void setWorkoutId(String workoutId) { this.workoutId = workoutId; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getExerciseName() { return exerciseName; }
    public void setExerciseName(String exerciseName) { this.exerciseName = exerciseName; }

    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
}