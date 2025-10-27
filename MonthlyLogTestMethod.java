// Test method to add to FirebaseRepository for debugging monthly log issues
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
