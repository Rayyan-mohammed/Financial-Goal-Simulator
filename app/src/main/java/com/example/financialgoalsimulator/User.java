package com.example.financialgoalsimulator;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.IgnoreExtraProperties;

@IgnoreExtraProperties
public class User {
    @DocumentId
    private String uid;
    private String email;
    private String displayName;
    private long createdAt;

    // Default constructor required for Firebase
    public User() {}

    public User(String email, String displayName) {
        this.email = email;
        this.displayName = displayName;
        this.createdAt = System.currentTimeMillis();
    }

    // Getters and setters
    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
