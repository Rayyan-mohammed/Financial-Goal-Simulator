package com.example.financialgoalsimulator.firebase;

import android.util.Log;
import androidx.annotation.NonNull;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.example.financialgoalsimulator.Goal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FirestoreHelper {
    private static final String TAG = "FirestoreHelper";
    private FirebaseFirestore db;
    private static final String COLLECTION_GOALS = "goals";
    private static final String COLLECTION_MONTHLY_LOGS = "monthly_logs";
    
    public interface FirestoreListener<T> {
        void onSuccess(T result);
        void onFailure(String error);
    }
    
    public FirestoreHelper() {
        db = FirebaseFirestore.getInstance();
    }
    
    // Goal operations
    public void saveGoal(Goal goal, String userId, FirestoreListener<String> listener) {
        Map<String, Object> goalData = new HashMap<>();
        goalData.put("id", goal.getId());
        goalData.put("user", userId);
        goalData.put("name", goal.getName());
        goalData.put("goalCost", goal.getGoalCost());
        goalData.put("downPaymentTarget", goal.getDownPaymentTarget());
        goalData.put("monthlyTarget", goal.getMonthlyTarget());
        goalData.put("startDate", goal.getStartDate());
        goalData.put("initialRequiredMonths", goal.getInitialRequiredMonths());
        goalData.put("initialRoundedYears", goal.getInitialRoundedYears());
        goalData.put("initialEstimatedMonths", goal.getInitialEstimatedMonths());
        goalData.put("estimatedSaved", goal.getEstimatedSaved());
        goalData.put("buffer", goal.getBuffer());
        goalData.put("remainingMonths", goal.getRemainingMonths());
        goalData.put("remainingDownpayment", goal.getRemainingDownpayment());
        goalData.put("monthsElapsed", goal.getMonthsElapsed());
        goalData.put("createdAt", System.currentTimeMillis());
        goalData.put("updatedAt", System.currentTimeMillis());
        
        db.collection(COLLECTION_GOALS)
                .document(goal.getId())
                .set(goalData)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Log.d(TAG, "Goal successfully written!");
                        if (listener != null) {
                            listener.onSuccess(goal.getId());
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.w(TAG, "Error writing goal", e);
                        if (listener != null) {
                            listener.onFailure(e.getMessage());
                        }
                    }
                });
    }
    
    public void getUserGoals(String userId, FirestoreListener<List<Goal>> listener) {
        db.collection(COLLECTION_GOALS)
                .whereEqualTo("user", userId)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            List<Goal> goals = new ArrayList<>();
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                Goal goal = documentToGoal(document);
                                if (goal != null) {
                                    goals.add(goal);
                                }
                            }
                            Log.d(TAG, "Retrieved " + goals.size() + " goals");
                            if (listener != null) {
                                listener.onSuccess(goals);
                            }
                        } else {
                            Log.d(TAG, "Error getting goals: ", task.getException());
                            if (listener != null) {
                                String error = task.getException() != null ? 
                                    task.getException().getMessage() : "Failed to retrieve goals";
                                listener.onFailure(error);
                            }
                        }
                    }
                });
    }
    
    public void deleteGoal(String goalId, FirestoreListener<String> listener) {
        db.collection(COLLECTION_GOALS)
                .document(goalId)
                .delete()
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Log.d(TAG, "Goal successfully deleted!");
                        if (listener != null) {
                            listener.onSuccess(goalId);
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.w(TAG, "Error deleting goal", e);
                        if (listener != null) {
                            listener.onFailure(e.getMessage());
                        }
                    }
                });
    }
    
    // Backup all user data
    public void backupUserData(String userId, List<Goal> goals, FirestoreListener<String> listener) {
        Map<String, Object> backupData = new HashMap<>();
        backupData.put("userId", userId);
        backupData.put("goals", goals);
        backupData.put("backupTimestamp", System.currentTimeMillis());
        
        db.collection("backups")
                .document(userId)
                .set(backupData)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Log.d(TAG, "Backup successful!");
                        if (listener != null) {
                            listener.onSuccess("Backup completed successfully");
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.w(TAG, "Backup failed", e);
                        if (listener != null) {
                            listener.onFailure(e.getMessage());
                        }
                    }
                });
    }
    
    private Goal documentToGoal(DocumentSnapshot document) {
        try {
            Goal goal = new Goal();
            goal.setId(document.getString("id"));
            goal.setUserId(document.getString("userId"));
            goal.setName(document.getString("name"));
            goal.setGoalCost(document.getDouble("goalCost"));
            goal.setDownPaymentTarget(document.getDouble("downPaymentTarget"));
            goal.setMonthlyTarget(document.getDouble("monthlyTarget"));
            goal.setStartDate(document.getString("startDate"));
            goal.setInitialRequiredMonths(document.getLong("initialRequiredMonths").intValue());
            goal.setInitialRoundedYears(document.getLong("initialRoundedYears").intValue());
            goal.setInitialEstimatedMonths(document.getLong("initialEstimatedMonths").intValue());
            goal.setEstimatedSaved(document.getDouble("estimatedSaved"));
            goal.setBuffer(document.getDouble("buffer"));
            goal.setRemainingMonths(document.getLong("remainingMonths").intValue());
            goal.setRemainingDownpayment(document.getDouble("remainingDownpayment"));
            goal.setMonthsElapsed(document.getLong("monthsElapsed").intValue());
            return goal;
        } catch (Exception e) {
            Log.e(TAG, "Error converting document to Goal", e);
            return null;
        }
    }
}
