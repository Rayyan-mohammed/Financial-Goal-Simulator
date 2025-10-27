package com.example.financialgoalsimulator;

import androidx.annotation.NonNull;
import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.IgnoreExtraProperties;
import com.google.firebase.firestore.ServerTimestamp;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

@IgnoreExtraProperties
public class Goal {

    @DocumentId
    private String id;

    // Firebase-compatible fields
    private String userId; // Firebase user ID
    private String name;
    private double goalCost;
    private double downPaymentTarget;
    private double monthlyTarget;
    private double currentSaved;
    private double buffer;
    private String status;
    @ServerTimestamp
    private Date createdAt;
    private String startDate;

    // Goal calculation fields
    private int initialRequiredMonths;
    private int initialRoundedYears;
    private int initialEstimatedMonths;
    private double estimatedSaved;
    private int remainingMonths;
    private double remainingDownpayment;
    private int monthsElapsed;
    private String estimatedCompletion;

    // Default constructor required for Firebase
    public Goal() {
        this.status = "ACTIVE";
    }

    // Constructor for creating goals with all parameters
    public Goal(@NonNull String id, String userId, String name, double goalCost, double downPaymentTarget, double monthlyTarget, String startDate, int initialRequiredMonths, int initialRoundedYears, int initialEstimatedMonths, double estimatedSaved, double buffer) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.goalCost = goalCost;
        this.downPaymentTarget = downPaymentTarget;
        this.monthlyTarget = monthlyTarget;
        this.startDate = startDate;
        this.initialRequiredMonths = initialRequiredMonths;
        this.initialRoundedYears = initialRoundedYears;
        this.initialEstimatedMonths = initialEstimatedMonths;
        this.estimatedSaved = estimatedSaved;
        this.buffer = buffer;

        // Initialize progress tracking fields
        this.remainingMonths = initialEstimatedMonths;
        this.remainingDownpayment = downPaymentTarget;
        this.monthsElapsed = 0;
        this.currentSaved = 0.0;
        this.status = "ACTIVE";
        // createdAt will be set automatically by Firebase with @ServerTimestamp
        this.estimatedCompletion = calculateInitialCompletionDate();
    }

    private String calculateInitialCompletionDate() {
        if (startDate == null || startDate.isEmpty() || monthlyTarget <= 0) {
            return "Unknown";
        }
        try {
            double monthsNeeded = Math.ceil(this.downPaymentTarget / this.monthlyTarget);
            
            // Try yyyy-MM-dd format first (from CreateGoalActivity)
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM", Locale.getDefault());
            Calendar calendar = Calendar.getInstance();
            
            try {
                // Parse as yyyy-MM-dd format
                calendar.setTime(inputFormat.parse(this.startDate));
            } catch (Exception e) {
                // Fallback to yyyy-MM format if needed
                outputFormat.setLenient(true);
                calendar.setTime(outputFormat.parse(this.startDate));
            }
            
            calendar.add(Calendar.MONTH, (int) monthsNeeded);
            return outputFormat.format(calendar.getTime());
        } catch (Exception e) {
            return "Unknown";
        }
    }

    // Constructor for creating new goals
    public Goal(String userId, String name, double goalCost, double downPaymentTarget, 
                double monthlyTarget, String startDate, int initialRequiredMonths, 
                int initialRoundedYears, int initialEstimatedMonths, double estimatedSaved, double buffer) {
        this.userId = userId;
        this.name = name;
        this.goalCost = goalCost;
        this.downPaymentTarget = downPaymentTarget;
        this.monthlyTarget = monthlyTarget;
        this.startDate = startDate;
        this.initialRequiredMonths = initialRequiredMonths;
        this.initialRoundedYears = initialRoundedYears;
        this.initialEstimatedMonths = initialEstimatedMonths;
        this.estimatedSaved = estimatedSaved;
        this.buffer = buffer;
        
        // Initialize progress tracking fields
        this.remainingMonths = initialEstimatedMonths;
        this.remainingDownpayment = downPaymentTarget;
        this.monthsElapsed = 0;
        this.currentSaved = 0.0;
        this.status = "ACTIVE";
        this.estimatedCompletion = calculateInitialCompletionDate();
    }

    // --- Getters and Setters for Firebase ---

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getGoalCost() { return goalCost; }
    public void setGoalCost(double goalCost) { this.goalCost = goalCost; }

    public double getDownPaymentTarget() { return downPaymentTarget; }
    public void setDownPaymentTarget(double downPaymentTarget) { this.downPaymentTarget = downPaymentTarget; }

    public double getMonthlyTarget() { return monthlyTarget; }
    public void setMonthlyTarget(double monthlyTarget) { this.monthlyTarget = monthlyTarget; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getEstimatedCompletion() { return estimatedCompletion; }
    public void setEstimatedCompletion(String estimatedCompletion) { this.estimatedCompletion = estimatedCompletion; }

    public double getCurrentSaved() { return currentSaved; }
    public void setCurrentSaved(double currentSaved) { this.currentSaved = currentSaved; }

    public double getBuffer() { return buffer; }
    public void setBuffer(double buffer) { this.buffer = buffer; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public int getInitialRequiredMonths() { return initialRequiredMonths; }
    public void setInitialRequiredMonths(int initialRequiredMonths) { this.initialRequiredMonths = initialRequiredMonths; }

    public int getInitialRoundedYears() { return initialRoundedYears; }
    public void setInitialRoundedYears(int initialRoundedYears) { this.initialRoundedYears = initialRoundedYears; }

    public int getInitialEstimatedMonths() { return initialEstimatedMonths; }
    public void setInitialEstimatedMonths(int initialEstimatedMonths) { this.initialEstimatedMonths = initialEstimatedMonths; }

    public double getEstimatedSaved() { return estimatedSaved; }
    public void setEstimatedSaved(double estimatedSaved) { this.estimatedSaved = estimatedSaved; }

    public int getRemainingMonths() { return remainingMonths; }
    public void setRemainingMonths(int remainingMonths) { this.remainingMonths = remainingMonths; }

    public double getRemainingDownpayment() { return remainingDownpayment; }
    public void setRemainingDownpayment(double remainingDownpayment) { this.remainingDownpayment = remainingDownpayment; }

    public int getMonthsElapsed() { return monthsElapsed; }
    public void setMonthsElapsed(int monthsElapsed) { this.monthsElapsed = monthsElapsed; }
}