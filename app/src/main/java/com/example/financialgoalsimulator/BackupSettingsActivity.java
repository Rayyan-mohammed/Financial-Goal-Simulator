package com.example.financialgoalsimulator;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.financialgoalsimulator.utils.BackupRestoreManager;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class BackupSettingsActivity extends AppCompatActivity {

    TextView tvBackupStatus, tvLastBackupTime, tvAppVersion, tvDataUsage;
    Button btnCreateBackup, btnRestoreBackup, btnExportData, btnImportData, btnCloudSync;
    MaterialCardView cardLocalBackup, cardCloudSync, cardDataManagement;
    
    BackupRestoreManager backupManager;
    String currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_backup_settings);

        initializeViews();
        setupToolbar();
        
        backupManager = new BackupRestoreManager(this);
        
        // Initialize Firebase Auth
        FirebaseAuth auth = FirebaseAuth.getInstance();
        FirebaseUser firebaseUser = auth.getCurrentUser();
        currentUser = firebaseUser != null ? firebaseUser.getEmail() : null;
        
        setupClickListeners();
        updateUI();
    }
    
    private void initializeViews() {
        tvBackupStatus = findViewById(R.id.tvBackupStatus);
        tvLastBackupTime = findViewById(R.id.tvLastBackupTime);
        tvAppVersion = findViewById(R.id.tvAppVersion);
        tvDataUsage = findViewById(R.id.tvDataUsage);
        
        btnCreateBackup = findViewById(R.id.btnCreateBackup);
        btnRestoreBackup = findViewById(R.id.btnRestoreBackup);
        btnExportData = findViewById(R.id.btnExportData);
        btnImportData = findViewById(R.id.btnImportData);
        btnCloudSync = findViewById(R.id.btnCloudSync);
        
        cardLocalBackup = findViewById(R.id.cardLocalBackup);
        cardCloudSync = findViewById(R.id.cardCloudSync);
        cardDataManagement = findViewById(R.id.cardDataManagement);
    }
    
    private void setupToolbar() {
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Backup & Settings");
    }
    
    private void setupClickListeners() {
        btnCreateBackup.setOnClickListener(v -> createBackup());
        btnRestoreBackup.setOnClickListener(v -> showRestoreConfirmation());
        btnExportData.setOnClickListener(v -> exportData());
        btnImportData.setOnClickListener(v -> showImportOptions());
        btnCloudSync.setOnClickListener(v -> showCloudSyncOptions());
    }
    
    private void updateUI() {
        // Check backup status
        boolean hasBackup = backupManager.hasBackup(currentUser);
        long lastBackupTime = backupManager.getLastBackupTime(currentUser);
        
        if (hasBackup && lastBackupTime > 0) {
            tvBackupStatus.setText("✅ Backup Available");
            String backupDate = new SimpleDateFormat("MMM dd, yyyy 'at' HH:mm", Locale.getDefault())
                .format(new Date(lastBackupTime));
            tvLastBackupTime.setText("Last backup: " + backupDate);
            btnRestoreBackup.setEnabled(true);
        } else {
            tvBackupStatus.setText("⚠️ No Backup Found");
            tvLastBackupTime.setText("No backup created yet");
            btnRestoreBackup.setEnabled(false);
        }
        
        // App version and data usage
        tvAppVersion.setText("App Version: 1.0.0 (Build 1)");
        tvDataUsage.setText("Data usage: ~" + calculateDataUsage() + " KB");
        
        // Auto-backup check
        backupManager.autoBackup(currentUser);
    }
    
    private void createBackup() {
        btnCreateBackup.setEnabled(false);
        btnCreateBackup.setText("Creating Backup...");
        
        backupManager.createBackup(currentUser).thenAccept(result -> {
            runOnUiThread(() -> {
                btnCreateBackup.setEnabled(true);
                btnCreateBackup.setText("Create Local Backup");
                
                if (result.success) {
                    Toast.makeText(this, result.message, Toast.LENGTH_LONG).show();
                    updateUI(); // Refresh UI to show new backup status
                } else {
                    new MaterialAlertDialogBuilder(this)
                        .setTitle("Backup Failed")
                        .setMessage(result.message)
                        .setPositiveButton("OK", null)
                        .show();
                }
            });
        });
    }
    
    private void showRestoreConfirmation() {
        new MaterialAlertDialogBuilder(this)
            .setTitle("Restore Backup")
            .setMessage("This will restore your goals and progress from the backup. This action cannot be undone. Continue?")
            .setPositiveButton("Restore", (dialog, which) -> restoreBackup())
            .setNegativeButton("Cancel", null)
            .show();
    }
    
    private void restoreBackup() {
        backupManager.restoreBackup(currentUser).thenAccept(result -> {
            runOnUiThread(() -> {
                if (result.success) {
                    new MaterialAlertDialogBuilder(this)
                        .setTitle("Restore Successful")
                        .setMessage(result.message + "\n\n" + result.details)
                        .setPositiveButton("OK", (dialog, which) -> {
                            // Return to main activity to show restored data
                            Intent intent = new Intent(this, MainActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);
                            finish();
                        })
                        .setCancelable(false)
                        .show();
                } else {
                    new MaterialAlertDialogBuilder(this)
                        .setTitle("Restore Failed")
                        .setMessage(result.message)
                        .setPositiveButton("OK", null)
                        .show();
                }
            });
        });
    }
    
    private void exportData() {
        backupManager.exportToJson(currentUser).thenAccept(exportData -> {
            runOnUiThread(() -> {
                if (exportData != null) {
                    // In a real app, you'd save this to a file or share it
                    // For demonstration, we'll show a dialog with part of the data
                    String preview = exportData.length() > 200 ? 
                        exportData.substring(0, 200) + "..." : exportData;
                    
                    new MaterialAlertDialogBuilder(this)
                        .setTitle("Export Successful")
                        .setMessage("Your data has been exported to JSON format.\n\nPreview:\n" + preview)
                        .setPositiveButton("Share", (dialog, which) -> {
                            Intent shareIntent = new Intent(Intent.ACTION_SEND);
                            shareIntent.setType("text/plain");
                            shareIntent.putExtra(Intent.EXTRA_TEXT, exportData);
                            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Financial Goals Backup");
                            startActivity(Intent.createChooser(shareIntent, "Share Backup Data"));
                        })
                        .setNegativeButton("OK", null)
                        .show();
                } else {
                    Toast.makeText(this, "Export failed. Please try again.", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
    
    private void showImportOptions() {
        new MaterialAlertDialogBuilder(this)
            .setTitle("Import Data")
            .setMessage("Import functionality allows you to restore data from a previously exported JSON file. This feature is designed for advanced users.")
            .setPositiveButton("Continue", (dialog, which) -> {
                // In a real app, you'd open a file picker
                Toast.makeText(this, "File picker integration coming soon!", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
    
    private void showCloudSyncOptions() {
        new MaterialAlertDialogBuilder(this)
            .setTitle("Cloud Sync")
            .setMessage("Cloud synchronization will keep your data synced across multiple devices using Google Drive or Firebase.\n\nThis feature is coming in a future update!")
            .setPositiveButton("Get Notified", (dialog, which) -> {
                Toast.makeText(this, "You'll be notified when cloud sync is available!", Toast.LENGTH_LONG).show();
            })
            .setNegativeButton("OK", null)
            .show();
    }
    
    private String calculateDataUsage() {
        // Simple estimation of data size
        // In a real app, you'd calculate actual database size
        return "50-100";
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
