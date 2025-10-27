package com.example.financialgoalsimulator;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.IgnoreExtraProperties;
import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

@IgnoreExtraProperties
public class MonthlyLog {
    @DocumentId
    private String id;
    private String userId;
    private String goalId;
    private double saved;
    private int monthIndex;
    private String month; // Format: "YYYY-MM"
    @ServerTimestamp
    private Date createdAt;

    // Default constructor required for Firebase
    public MonthlyLog() {}

    // Constructor for creating new monthly logs
    public MonthlyLog(String userId, String goalId, double saved, int monthIndex, String month) {
        this.userId = userId;
        this.goalId = goalId;
        this.saved = saved;
        this.monthIndex = monthIndex;
        this.month = month;
    }

    // --- Getters and Setters for Firebase ---
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getGoalId() { return goalId; }
    public void setGoalId(String goalId) { this.goalId = goalId; }

    public double getSaved() { return saved; }
    public void setSaved(double saved) { this.saved = saved; }

    public int getMonthIndex() { return monthIndex; }
    public void setMonthIndex(int monthIndex) { this.monthIndex = monthIndex; }

    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}

