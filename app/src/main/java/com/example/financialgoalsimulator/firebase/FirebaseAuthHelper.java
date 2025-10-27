package com.example.financialgoalsimulator.firebase;

import android.app.Activity;
import android.util.Log;
import androidx.annotation.NonNull;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.AuthResult;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;

public class FirebaseAuthHelper {
    private static final String TAG = "FirebaseAuthHelper";
    private FirebaseAuth mAuth;
    private AuthListener authListener;
    
    public interface AuthListener {
        void onAuthSuccess(FirebaseUser user);
        void onAuthFailure(String error);
        void onSignOut();
    }
    
    public FirebaseAuthHelper(AuthListener listener) {
        mAuth = FirebaseAuth.getInstance();
        this.authListener = listener;
    }
    
    public void signUpWithEmail(String email, String password) {
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            Log.d(TAG, "createUserWithEmail:success");
                            FirebaseUser user = mAuth.getCurrentUser();
                            if (authListener != null && user != null) {
                                authListener.onAuthSuccess(user);
                            }
                        } else {
                            Log.w(TAG, "createUserWithEmail:failure", task.getException());
                            if (authListener != null) {
                                String error = task.getException() != null ? 
                                    task.getException().getMessage() : "Authentication failed";
                                authListener.onAuthFailure(error);
                            }
                        }
                    }
                });
    }
    
    public void signInWithEmail(String email, String password) {
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            Log.d(TAG, "signInWithEmail:success");
                            FirebaseUser user = mAuth.getCurrentUser();
                            if (authListener != null && user != null) {
                                authListener.onAuthSuccess(user);
                            }
                        } else {
                            Log.w(TAG, "signInWithEmail:failure", task.getException());
                            if (authListener != null) {
                                String error = task.getException() != null ? 
                                    task.getException().getMessage() : "Authentication failed";
                                authListener.onAuthFailure(error);
                            }
                        }
                    }
                });
    }
    
    public void signOut() {
        mAuth.signOut();
        if (authListener != null) {
            authListener.onSignOut();
        }
    }
    
    public FirebaseUser getCurrentUser() {
        return mAuth.getCurrentUser();
    }
    
    public boolean isUserSignedIn() {
        return getCurrentUser() != null;
    }
    
    public String getCurrentUserId() {
        FirebaseUser user = getCurrentUser();
        return user != null ? user.getUid() : null;
    }
    
    public String getCurrentUserEmail() {
        FirebaseUser user = getCurrentUser();
        return user != null ? user.getEmail() : null;
    }
}
