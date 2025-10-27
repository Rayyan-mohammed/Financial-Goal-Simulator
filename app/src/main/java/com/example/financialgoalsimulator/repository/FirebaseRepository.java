package com.example.financialgoalsimulator.repository;

import android.util.Log;
import androidx.lifecycle.MutableLiveData;
import com.example.financialgoalsimulator.Goal;
import com.example.financialgoalsimulator.MonthlyLog;
import com.example.financialgoalsimulator.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class FirebaseRepository {
    private static final String TAG = "FirebaseRepository";
    
    private final FirebaseFirestore db;
    private final FirebaseAuth auth;
    private final CollectionReference goalsCollection;
    private final CollectionReference usersCollection;
    private final CollectionReference monthlyLogsCollection;
    
    // LiveData for observing data changes
    private final MutableLiveData<List<Goal>> goalsLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<MonthlyLog>> monthlyLogsLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    public FirebaseRepository() {
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        goalsCollection = db.collection("goals");
        usersCollection = db.collection("users");
        monthlyLogsCollection = db.collection("monthlyLogs");
    }

    // Test Firebase connectivity and permissions
    public void testFirebaseConnection() {
        String userId = getCurrentUserId();
        Log.d(TAG, "Testing Firebase connection for userId: " + userId);
        
        if (userId == null) {
            Log.e(TAG, "Firebase test failed: User not authenticated");
            errorLiveData.postValue("User not authenticated. Please log in again.");
            return;
        }
        
        // Test basic Firestore access
        db.collection("test")
                .document("connection_test")
                .set(java.util.Collections.singletonMap("timestamp", System.currentTimeMillis()))
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Firebase connection test successful");
                    // Delete test document
                    db.collection("test").document("connection_test").delete();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Firebase connection test failed", e);
                    errorLiveData.postValue("Firebase connection error: " + e.getMessage());
                });
    }
    
    // Validate Firebase configuration
    public void validateFirebaseConfiguration() {
        try {
            // Check if Firebase is initialized
            if (db == null) {
                Log.e(TAG, "Firestore instance is null - Firebase not properly initialized");
                errorLiveData.postValue("Firebase not initialized. Please check app configuration.");
                return;
            }
            
            // Check if Auth is working
            if (auth == null) {
                Log.e(TAG, "FirebaseAuth instance is null");
                errorLiveData.postValue("Firebase Authentication not initialized.");
                return;
            }
            
            // Check authentication state
            FirebaseUser currentUser = auth.getCurrentUser();
            if (currentUser == null) {
                Log.w(TAG, "User not authenticated - this is expected on first launch");
                errorLiveData.postValue("Please log in to access your goals.");
                return;
            }
            
            Log.d(TAG, "Firebase configuration validation successful");
            Log.d(TAG, "User authenticated: " + currentUser.getEmail());
            
        } catch (Exception e) {
            Log.e(TAG, "Firebase configuration validation failed", e);
            errorLiveData.postValue("Firebase configuration error: " + e.getMessage());
        }
    }

    // User Management
    public CompletableFuture<Boolean> saveUser(User user) {
        CompletableFuture<Boolean> future = new CompletableFuture<>();
        String userId = getCurrentUserId();
        if (userId == null) {
            future.complete(false);
            return future;
        }

        user.setUid(userId);
        usersCollection.document(userId)
                .set(user)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "User saved successfully");
                    future.complete(true);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error saving user", e);
                    errorLiveData.postValue("Failed to save user: " + e.getMessage());
                    future.complete(false);
                });
        return future;
    }

    public CompletableFuture<User> getUser() {
        CompletableFuture<User> future = new CompletableFuture<>();
        String userId = getCurrentUserId();
        if (userId == null) {
            future.complete(null);
            return future;
        }

        usersCollection.document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        User user = documentSnapshot.toObject(User.class);
                        future.complete(user);
                    } else {
                        future.complete(null);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error getting user", e);
                    errorLiveData.postValue("Failed to get user: " + e.getMessage());
                    future.complete(null);
                });
        return future;
    }

    // Goal Management
    public CompletableFuture<String> addGoal(Goal goal) {
        CompletableFuture<String> future = new CompletableFuture<>();
        String userId = getCurrentUserId();
        if (userId == null) {
            future.complete(null);
            return future;
        }

        goal.setUserId(userId);
        goalsCollection.add(goal)
                .addOnSuccessListener(documentReference -> {
                    String goalId = documentReference.getId();
                    Log.d(TAG, "Goal added with ID: " + goalId);
                    future.complete(goalId);
                    loadGoals(); // Refresh goals list
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error adding goal", e);
                    errorLiveData.postValue("Failed to add goal: " + e.getMessage());
                    future.complete(null);
                });
        return future;
    }

    public void loadGoals() {
        String userId = getCurrentUserId();
        if (userId == null) {
            goalsLiveData.postValue(new ArrayList<>());
            return;
        }

        // Remove orderBy to avoid index issues - we can sort in memory if needed
        Log.d(TAG, "Loading goals for userId: " + userId);
        goalsCollection.whereEqualTo("userId", userId)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Log.e(TAG, "Error loading goals for userId: " + userId, error);
                        errorLiveData.postValue("Failed to load goals: " + error.getMessage());
                        return;
                    }

                    List<Goal> goals = new ArrayList<>();
                    if (value != null) {
                        Log.d(TAG, "Found " + value.size() + " goals for userId: " + userId);
                        for (QueryDocumentSnapshot doc : value) {
                            Goal goal = doc.toObject(Goal.class);
                            goal.setId(doc.getId());
                            goals.add(goal);
                            Log.d(TAG, "Loaded goal: " + goal.getName() + " with ID: " + goal.getId());
                        }
                    } else {
                        Log.d(TAG, "No goals found for userId: " + userId);
                    }
                    goalsLiveData.postValue(goals);
                });
    }

    public CompletableFuture<Goal> getGoal(String goalId) {
        CompletableFuture<Goal> future = new CompletableFuture<>();
        goalsCollection.document(goalId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Goal goal = documentSnapshot.toObject(Goal.class);
                        if (goal != null) {
                            goal.setId(documentSnapshot.getId());
                        }
                        future.complete(goal);
                    } else {
                        future.complete(null);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error getting goal", e);
                    errorLiveData.postValue("Failed to get goal: " + e.getMessage());
                    future.complete(null);
                });
        return future;
    }

    public CompletableFuture<Boolean> updateGoal(Goal goal) {
        CompletableFuture<Boolean> future = new CompletableFuture<>();
        if (goal.getId() == null) {
            future.complete(false);
            return future;
        }

        goalsCollection.document(goal.getId())
                .set(goal)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Goal updated successfully");
                    future.complete(true);
                    loadGoals(); // Refresh goals list
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error updating goal", e);
                    errorLiveData.postValue("Failed to update goal: " + e.getMessage());
                    future.complete(false);
                });
        return future;
    }

    public CompletableFuture<Boolean> deleteGoal(String goalId) {
        CompletableFuture<Boolean> future = new CompletableFuture<>();
        goalsCollection.document(goalId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Goal deleted successfully");
                    future.complete(true);
                    loadGoals(); // Refresh goals list
                    // Also delete related monthly logs
                    deleteMonthlyLogsForGoal(goalId);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error deleting goal", e);
                    errorLiveData.postValue("Failed to delete goal: " + e.getMessage());
                    future.complete(false);
                });
        return future;
    }

    // Monthly Log Management
    public CompletableFuture<String> addMonthlyLog(MonthlyLog monthlyLog) {
        CompletableFuture<String> future = new CompletableFuture<>();
        
        Log.d(TAG, "=== ADD MONTHLY LOG DEBUG START ===");
        
        String userId = getCurrentUserId();
        Log.d(TAG, "Current user ID: " + userId);
        
        if (userId == null) {
            Log.e(TAG, "Cannot add monthly log: User not logged in");
            errorLiveData.postValue("User not authenticated. Please log in again.");
            future.complete(null);
            return future;
        }

        // Validate monthly log data
        Log.d(TAG, "Validating monthly log data...");
        Log.d(TAG, "  GoalID: " + monthlyLog.getGoalId());
        Log.d(TAG, "  Amount: " + monthlyLog.getSaved());
        Log.d(TAG, "  Month: " + monthlyLog.getMonth());
        Log.d(TAG, "  MonthIndex: " + monthlyLog.getMonthIndex());
        
        if (monthlyLog.getGoalId() == null || monthlyLog.getGoalId().isEmpty()) {
            Log.e(TAG, "Cannot add monthly log: Invalid goal ID");
            errorLiveData.postValue("Invalid goal. Please try again.");
            future.complete(null);
            return future;
        }

        if (monthlyLog.getSaved() < 0) {
            Log.e(TAG, "Cannot add monthly log: Negative amount");
            errorLiveData.postValue("Saved amount cannot be negative.");
            future.complete(null);
            return future;
        }

        monthlyLog.setUserId(userId);
        Log.d(TAG, "Monthly log validation passed. UserID set to: " + monthlyLog.getUserId());
        Log.d(TAG, "Adding monthly log for goalId: " + monthlyLog.getGoalId() + ", amount: " + monthlyLog.getSaved());
        
        // Test Firebase connectivity before attempting to save
        testFirebaseConnection();
        
        Log.d(TAG, "🚀 Attempting to save to Firestore collection: monthlyLogs");
        Log.d(TAG, "🔍 Collection reference: " + monthlyLogsCollection.getPath());
        Log.d(TAG, "📝 Document data ready for Firebase:");
        Log.d(TAG, "   - User ID: " + monthlyLog.getUserId());
        Log.d(TAG, "   - Goal ID: " + monthlyLog.getGoalId());
        Log.d(TAG, "   - Amount: " + monthlyLog.getSaved());
        Log.d(TAG, "   - Month: " + monthlyLog.getMonth());
        
        long operationStartTime = System.currentTimeMillis();
        
        monthlyLogsCollection.add(monthlyLog)
                .addOnSuccessListener(documentReference -> {
                    long operationTime = System.currentTimeMillis() - operationStartTime;
                    String logId = documentReference.getId();
                    Log.d(TAG, "✅ SUCCESS: Monthly log added to Firebase in " + operationTime + "ms");
                    Log.d(TAG, "📄 Document ID: " + logId);
                    Log.d(TAG, "📍 Document path: monthlyLogs/" + logId);
                    Log.d(TAG, "🔄 Refreshing monthly logs for goal: " + monthlyLog.getGoalId());
                    
                    future.complete(logId);
                    // Refresh monthly logs for this goal
                    loadMonthlyLogsForGoal(monthlyLog.getGoalId());
                })
                .addOnFailureListener(e -> {
                    long operationTime = System.currentTimeMillis() - operationStartTime;
                    Log.e(TAG, "❌ FAILURE: Error adding monthly log after " + operationTime + "ms");
                    Log.e(TAG, "🎯 Goal ID: " + monthlyLog.getGoalId());
                    Log.e(TAG, "🔥 Error type: " + e.getClass().getSimpleName());
                    Log.e(TAG, "💬 Error message: " + e.getMessage());
                    
                    // Print full stack trace for debugging
                    Log.e(TAG, "📚 Full stack trace:", e);
                    
                    // Check specific error types with enhanced detection
                    String errorMessage = "Failed to log monthly savings";
                    String errorDetails = e.getMessage() != null ? e.getMessage().toLowerCase() : "";
                    String errorClass = e.getClass().getSimpleName();
                    
                    if (errorDetails.contains("permission") || errorDetails.contains("denied") || errorClass.contains("Permission")) {
                        errorMessage = "Permission denied. Firebase security rules may not be properly deployed.";
                        Log.e(TAG, "🚫 PERMISSION ERROR - Check Firebase Console → Firestore → Rules!");
                    } else if (errorDetails.contains("network") || errorDetails.contains("connection") || 
                              errorDetails.contains("unreachable") || errorDetails.contains("timeout") ||
                              errorClass.contains("Network") || errorClass.contains("Connection") ||
                              errorClass.contains("Timeout")) {
                        errorMessage = "Network connection problem. Please check your internet and try again.";
                        Log.e(TAG, "📡 NETWORK/TIMEOUT ERROR - Poor connectivity or Firebase unreachable!");
                    } else if (errorDetails.contains("unavailable") || errorDetails.contains("backend")) {
                        errorMessage = "Firebase service temporarily unavailable. Please try again later.";
                        Log.e(TAG, "🔥 FIREBASE SERVICE ERROR - Backend unavailable!");
                    } else if (errorDetails.contains("quota") || errorDetails.contains("limit")) {
                        errorMessage = "Firebase quota exceeded. Please try again later.";
                        Log.e(TAG, "📊 QUOTA ERROR - Firebase limits reached!");
                    } else if (e.getMessage() != null) {
                        errorMessage = "Error: " + e.getMessage();
                        Log.e(TAG, "❓ UNKNOWN ERROR - " + e.getMessage());
                    } else {
                        errorMessage = "Unknown error occurred. Please try again.";
                        Log.e(TAG, "❓ ERROR WITH NO MESSAGE - " + errorClass);
                    }
                    
                    Log.e(TAG, "📤 Final error message: " + errorMessage);
                    errorLiveData.postValue(errorMessage);
                    future.complete(null);
                });
        
        Log.d(TAG, "=== ADD MONTHLY LOG DEBUG END ===");
        return future;
    }
    
    // Comprehensive test method for monthly log debugging
    public void testMonthlyLogSaving(String goalId, double testAmount) {
        Log.d(TAG, "🧪 === MONTHLY LOG DEBUGGING TEST START ===");
        
        // 1. Check basic prerequisites
        String userId = getCurrentUserId();
        Log.d(TAG, "1️⃣ User ID check: " + (userId != null ? "✅ " + userId : "❌ NULL"));
        
        if (userId == null) {
            Log.e(TAG, "❌ Test failed: No authenticated user");
            return;
        }
        
        // 2. Test Firestore connection
        Log.d(TAG, "2️⃣ Testing basic Firestore connection...");
        testFirebaseConnection();
        
        // 3. Test monthly logs collection access
        Log.d(TAG, "3️⃣ Testing monthly logs collection access...");
        
        // Create minimal test monthly log
        MonthlyLog testLog = new MonthlyLog();
        testLog.setUserId(userId);
        testLog.setGoalId(goalId);
        testLog.setSaved(testAmount);
        testLog.setMonth("2024-10"); // Fixed test month
        testLog.setMonthIndex(1);
        
        Log.d(TAG, "4️⃣ Created test monthly log:");
        Log.d(TAG, "   - UserID: " + testLog.getUserId());
        Log.d(TAG, "   - GoalID: " + testLog.getGoalId());
        Log.d(TAG, "   - Amount: " + testLog.getSaved());
        
        // 4. Try to save with detailed timing
        long startTime = System.currentTimeMillis();
        Log.d(TAG, "5️⃣ Starting Firebase save operation at: " + startTime);
        
        monthlyLogsCollection.add(testLog)
            .addOnSuccessListener(documentReference -> {
                long duration = System.currentTimeMillis() - startTime;
                String docId = documentReference.getId();
                Log.d(TAG, "✅ SUCCESS after " + duration + "ms - Document ID: " + docId);
                
                // Immediately delete the test document
                documentReference.delete()
                    .addOnSuccessListener(aVoid -> Log.d(TAG, "🧹 Test document cleaned up"))
                    .addOnFailureListener(e -> Log.w(TAG, "⚠️ Could not clean up test document", e));
            })
            .addOnFailureListener(e -> {
                long duration = System.currentTimeMillis() - startTime;
                Log.e(TAG, "❌ FAILED after " + duration + "ms");
                Log.e(TAG, "Error class: " + e.getClass().getSimpleName());
                Log.e(TAG, "Error message: " + e.getMessage());
                Log.e(TAG, "Full error:", e);
            });
        
        Log.d(TAG, "6️⃣ Firebase operation initiated, waiting for result...");
        Log.d(TAG, "🧪 === MONTHLY LOG DEBUGGING TEST END ===");
    }

    // Check for existing monthly log for current month to prevent duplicates
    public CompletableFuture<Boolean> hasMonthlyLogForCurrentMonth(String goalId) {
        CompletableFuture<Boolean> future = new CompletableFuture<>();
        String userId = getCurrentUserId();
        if (userId == null) {
            future.complete(false);
            return future;
        }
        
        // Get current month string
        java.text.SimpleDateFormat monthFormat = new java.text.SimpleDateFormat("yyyy-MM", java.util.Locale.getDefault());
        String currentMonth = monthFormat.format(new java.util.Date());
        
        monthlyLogsCollection.whereEqualTo("userId", userId)
                .whereEqualTo("goalId", goalId)
                .whereEqualTo("month", currentMonth)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    boolean hasLog = !queryDocumentSnapshots.isEmpty();
                    Log.d(TAG, "Monthly log exists for " + currentMonth + ": " + hasLog);
                    future.complete(hasLog);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error checking existing monthly log", e);
                    future.complete(false);
                });
        return future;
    }

    public void loadMonthlyLogsForGoal(String goalId) {
        String userId = getCurrentUserId();
        if (userId == null) {
            monthlyLogsLiveData.postValue(new ArrayList<>());
            return;
        }

        monthlyLogsCollection
                .whereEqualTo("userId", userId)
                .whereEqualTo("goalId", goalId)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Log.e(TAG, "Error loading monthly logs", error);
                        errorLiveData.postValue("Failed to load monthly logs: " + error.getMessage());
                        return;
                    }

                    List<MonthlyLog> logs = new ArrayList<>();
                    if (value != null) {
                        for (QueryDocumentSnapshot doc : value) {
                            MonthlyLog log = doc.toObject(MonthlyLog.class);
                            log.setId(doc.getId());
                            logs.add(log);
                        }
                    }
                    monthlyLogsLiveData.postValue(logs);
                });
    }

    private void deleteMonthlyLogsForGoal(String goalId) {
        String userId = getCurrentUserId();
        if (userId == null) return;

        monthlyLogsCollection
                .whereEqualTo("userId", userId)
                .whereEqualTo("goalId", goalId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        doc.getReference().delete();
                    }
                })
                .addOnFailureListener(e -> Log.e(TAG, "Error deleting monthly logs", e));
    }

    // Comprehensive Firebase diagnostics for monthly log issues
    public void runCompleteFirebaseDiagnostics(String goalId) {
        Log.d(TAG, "🔍 === COMPLETE FIREBASE DIAGNOSTICS START ===");
        
        // Step 1: Check authentication
        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser == null) {
            Log.e(TAG, "❌ DIAGNOSTIC FAILED: User not authenticated");
            return;
        }
        
        Log.d(TAG, "✅ Authentication OK - User ID: " + currentUser.getUid());
        Log.d(TAG, "   - Email: " + currentUser.getEmail());
        Log.d(TAG, "   - Email Verified: " + currentUser.isEmailVerified());
        
        // Step 2: Test basic Firestore connectivity
        Log.d(TAG, "🔧 Testing Firestore connectivity...");
        CollectionReference testCollection = db.collection("test");
        
        Map<String, Object> testData = new HashMap<>();
        testData.put("timestamp", new java.util.Date());
        testData.put("userId", currentUser.getUid());
        testData.put("test", "connectivity");
        
        testCollection.add(testData)
                .addOnSuccessListener(documentReference -> {
                    Log.d(TAG, "✅ Firestore connectivity OK - Test doc ID: " + documentReference.getId());
                    
                    // Clean up test document
                    documentReference.delete();
                    
                    // Step 3: Test monthly logs collection specifically
                    testMonthlyLogsCollectionAccess(goalId);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "❌ Firestore connectivity FAILED", e);
                    analyzeFirebaseError(e, "connectivity test");
                });
    }
    
    private void testMonthlyLogsCollectionAccess(String goalId) {
        Log.d(TAG, "🔧 Testing monthlyLogs collection access...");
        
        String userId = getCurrentUserId();
        MonthlyLog testLog = new MonthlyLog(
            userId,
            goalId,
            1.0, // minimal test amount
            1,   // test month index
            "2024-10" // test month
        );
        
        Log.d(TAG, "Creating test monthly log:");
        Log.d(TAG, "  - UserID: " + testLog.getUserId());
        Log.d(TAG, "  - GoalID: " + testLog.getGoalId());
        Log.d(TAG, "  - Collection: monthlyLogs");
        
        monthlyLogsCollection.add(testLog)
                .addOnSuccessListener(documentReference -> {
                    Log.d(TAG, "✅ Monthly logs collection access OK - Doc ID: " + documentReference.getId());
                    
                    // Test reading the document back
                    documentReference.get()
                            .addOnSuccessListener(documentSnapshot -> {
                                if (documentSnapshot.exists()) {
                                    Log.d(TAG, "✅ Monthly log read-back OK");
                                    MonthlyLog retrievedLog = documentSnapshot.toObject(MonthlyLog.class);
                                    if (retrievedLog != null) {
                                        Log.d(TAG, "✅ Monthly log deserialization OK");
                                        Log.d(TAG, "   - Retrieved UserID: " + retrievedLog.getUserId());
                                        Log.d(TAG, "   - Retrieved Amount: " + retrievedLog.getSaved());
                                    } else {
                                        Log.e(TAG, "❌ Monthly log deserialization FAILED");
                                    }
                                } else {
                                    Log.e(TAG, "❌ Monthly log read-back FAILED - Document doesn't exist");
                                }
                                
                                // Clean up test document
                                documentReference.delete()
                                        .addOnSuccessListener(aVoid -> Log.d(TAG, "🧹 Test cleanup complete"))
                                        .addOnFailureListener(e -> Log.w(TAG, "⚠️ Test cleanup failed", e));
                                
                                Log.d(TAG, "🎉 === COMPLETE FIREBASE DIAGNOSTICS END ===");
                            })
                            .addOnFailureListener(e -> {
                                Log.e(TAG, "❌ Monthly log read-back FAILED", e);
                                analyzeFirebaseError(e, "read-back test");
                            });
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "❌ Monthly logs collection access FAILED", e);
                    analyzeFirebaseError(e, "monthly logs collection test");
                });
    }
    
    private void analyzeFirebaseError(Exception e, String operation) {
        Log.e(TAG, "🔍 ANALYZING ERROR for operation: " + operation);
        Log.e(TAG, "   - Error class: " + e.getClass().getSimpleName());
        Log.e(TAG, "   - Error message: " + e.getMessage());
        
        if (e.getMessage() != null) {
            String message = e.getMessage().toLowerCase();
            
            if (message.contains("permission") || message.contains("denied")) {
                Log.e(TAG, "🚫 PERMISSION ERROR DETECTED");
                Log.e(TAG, "   ➤ Check Firebase Console → Firestore Database → Rules");
                Log.e(TAG, "   ➤ Ensure rules allow authenticated users to write to monthlyLogs collection");
            } else if (message.contains("network") || message.contains("timeout")) {
                Log.e(TAG, "🌐 NETWORK ERROR DETECTED");
                Log.e(TAG, "   ➤ Check internet connectivity");
                Log.e(TAG, "   ➤ Check if Firebase project is accessible");
            } else if (message.contains("project") || message.contains("not found")) {
                Log.e(TAG, "⚙️ PROJECT CONFIGURATION ERROR DETECTED");
                Log.e(TAG, "   ➤ Check google-services.json file");
                Log.e(TAG, "   ➤ Verify Firebase project ID matches");
            } else {
                Log.e(TAG, "❓ UNKNOWN ERROR TYPE");
                Log.e(TAG, "   ➤ Review full error details above");
            }
        }
    }

    // Utility methods
    private String getCurrentUserId() {
        FirebaseUser currentUser = auth.getCurrentUser();
        String userId = currentUser != null ? currentUser.getUid() : null;
        Log.d(TAG, "Current userId: " + (userId != null ? userId : "null (not logged in)"));
        return userId;
    }

    public boolean isUserLoggedIn() {
        return getCurrentUserId() != null;
    }

    // LiveData getters
    public MutableLiveData<List<Goal>> getGoalsLiveData() {
        return goalsLiveData;
    }

    public MutableLiveData<List<MonthlyLog>> getMonthlyLogsLiveData() {
        return monthlyLogsLiveData;
    }

    public MutableLiveData<String> getErrorLiveData() {
        return errorLiveData;
    }
    
    // CompletableFuture methods (with desugaring enabled)
    public CompletableFuture<List<MonthlyLog>> getMonthlyLogsForGoal(String goalId) {
        CompletableFuture<List<MonthlyLog>> future = new CompletableFuture<>();
        String userId = getCurrentUserId();
        if (userId == null) {
            future.complete(new ArrayList<>());
            return future;
        }
        
        monthlyLogsCollection.whereEqualTo("userId", userId)
                .whereEqualTo("goalId", goalId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<MonthlyLog> logs = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        MonthlyLog log = doc.toObject(MonthlyLog.class);
                        log.setId(doc.getId());
                        logs.add(log);
                    }
                    future.complete(logs);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error getting monthly logs for goal", e);
                    future.complete(new ArrayList<>());
                });
        return future;
    }

    // Test Firebase monthly log permissions specifically
    public void testMonthlyLogPermissions(String goalId) {
        String userId = getCurrentUserId();
        Log.d(TAG, "Testing monthly log permissions for userId: " + userId + ", goalId: " + goalId);
        
        if (userId == null) {
            Log.e(TAG, "Cannot test monthly log permissions: User not authenticated");
            return;
        }
        
        // Create a test monthly log
        MonthlyLog testLog = new MonthlyLog(
            userId,
            goalId,
            100.0, // test amount
            1,     // test month index
            "2024-10" // test month
        );
        
        Log.d(TAG, "Created test monthly log:");
        Log.d(TAG, "  - UserID: " + testLog.getUserId());
        Log.d(TAG, "  - GoalID: " + testLog.getGoalId());
        Log.d(TAG, "  - Amount: " + testLog.getSaved());
        
        monthlyLogsCollection.add(testLog)
                .addOnSuccessListener(documentReference -> {
                    String testLogId = documentReference.getId();
                    Log.d(TAG, "✅ Monthly log permissions test SUCCESSFUL - Document ID: " + testLogId);
                    
                    // Clean up test document
                    documentReference.delete()
                            .addOnSuccessListener(aVoid -> Log.d(TAG, "Test document cleaned up"))
                            .addOnFailureListener(e -> Log.w(TAG, "Could not clean up test document", e));
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "❌ Monthly log permissions test FAILED", e);
                    Log.e(TAG, "Error details: " + e.getMessage());
                });
    }
}
