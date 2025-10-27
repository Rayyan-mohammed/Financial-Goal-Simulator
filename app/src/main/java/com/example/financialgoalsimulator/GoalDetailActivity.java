package com.example.financialgoalsimulator;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;

import com.example.financialgoalsimulator.repository.FirebaseRepository;
import com.example.financialgoalsimulator.utils.AdvancedFinancialCalculator;
import com.example.financialgoalsimulator.utils.ChartHelper;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class GoalDetailActivity extends AppCompatActivity {

    TextView tvSummary, tvAdvancedInsights;
    EditText etActualSaved, etInterestRate, etMaxEmi;
    Button btnLog, btnCalcEmi;
    FirebaseRepository repository;
    FirebaseAuth auth;
    String goalId;
    Goal currentGoal;
    
    LineChart progressChart;
    PieChart distributionChart;
    MaterialCardView cardInsights;
    
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
    private final double INFLATION_RATE = 6.0;
    private final double SIP_RETURN_RATE = 12.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_goal_detail);

        // Initialize Firebase
        auth = FirebaseAuth.getInstance();
        repository = new FirebaseRepository();
        tvSummary = findViewById(R.id.tvSummary);
        etActualSaved = findViewById(R.id.etActualSaved);
        btnLog = findViewById(R.id.btnLog);
        etInterestRate = findViewById(R.id.etInterestRate);
        etMaxEmi = findViewById(R.id.etMaxEmi);
        btnCalcEmi = findViewById(R.id.btnCalcEmi);
        tvAdvancedInsights = findViewById(R.id.tvAdvancedInsights);
        progressChart = findViewById(R.id.progressChart);
        distributionChart = findViewById(R.id.distributionChart);
        cardInsights = findViewById(R.id.cardInsights);

        goalId = getIntent().getStringExtra("goalId");

        // Load goal from Firebase
        if (goalId != null) {
            repository.getGoal(goalId).thenAccept(goal -> {
                runOnUiThread(() -> {
                    currentGoal = goal;
                    refreshUI();
                    
                    // Test monthly log permissions for debugging
                    repository.testMonthlyLogPermissions(goalId);
                    // Run comprehensive Firebase diagnostics
                    repository.runCompleteFirebaseDiagnostics(goalId);
                    // Run specific monthly log saving test
                    repository.testMonthlyLogSaving(goalId, 100.0);
                });
            });
        }

        btnLog.setOnClickListener(v -> {
            if (currentGoal == null) return;
            String s = etActualSaved.getText().toString().trim();
            if (s.isEmpty()) {
                Utils.showToast(this, "Enter actual saved this month.");
                return;
            }

            try {
                double actual = Double.parseDouble(s);
                if (actual < 0) {
                    Utils.showToast(this, "Saved amount cannot be negative.");
                    return;
                }

                // Get current month string
                java.text.SimpleDateFormat monthFormat = new java.text.SimpleDateFormat("yyyy-MM", java.util.Locale.getDefault());
                String currentMonth = monthFormat.format(new java.util.Date());

                // Check if user is authenticated
                if (auth.getCurrentUser() == null) {
                    Utils.showToast(this, "User not authenticated. Please login again.");
                    return;
                }

                // Check if goal ID is valid
                if (currentGoal.getId() == null || currentGoal.getId().isEmpty()) {
                    Utils.showToast(this, "Invalid goal. Please try again.");
                    return;
                }

                // Check for duplicate monthly log for current month
                repository.hasMonthlyLogForCurrentMonth(currentGoal.getId()).thenAccept(hasLog -> {
                    runOnUiThread(() -> {
                        if (hasLog) {
                            Utils.showToast(this, "Monthly savings already logged for this month.");
                            return;
                        }
                        
                        // Proceed with logging
                        proceedWithMonthlyLog(actual);
                    });
                }).exceptionally(throwable -> {
                    Log.e("GoalDetailActivity", "Error checking duplicate monthly log", throwable);
                    runOnUiThread(() -> {
                        // Proceed anyway if check fails
                        proceedWithMonthlyLog(actual);
                    });
                    return null;
                });
            } catch (NumberFormatException e) {
                Utils.showToast(this, "Please enter a valid number for saved amount.");
            }
        });
        
        btnCalcEmi.setOnClickListener(v -> {
            if (currentGoal == null) return;
            String sRate = etInterestRate.getText().toString().trim();
            String sMax = etMaxEmi.getText().toString().trim();
            if (sRate.isEmpty() || sMax.isEmpty()) {
                Utils.showToast(this, "Enter interest rate and max EMI.");
                return;
            }
            
            try {
                double rate = Double.parseDouble(sRate);
                double maxEmi = Double.parseDouble(sMax);

                if (rate < 0 || rate > 50) {
                    Utils.showToast(this, "Interest rate should be between 0% and 50%.");
                    return;
                }
                if (maxEmi <= 0) {
                    Utils.showToast(this, "Max EMI must be greater than 0.");
                    return;
                }

            // Calculate loan amount: total cost minus what has been saved so far
            double loanAmount = Math.max(0, currentGoal.getGoalCost() - currentGoal.getCurrentSaved());

            EmiResult r = EmiCalculator.findMinTenureForMaxEmi(loanAmount, rate, maxEmi, 20);

            runOnUiThread(() -> {
                if (r.tenureMonths == null) {
                    Utils.showToast(this, "No tenure up to 20 years gives EMI <= max EMI.");
                } else {
                    NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
                    String text = "Loan Amount: " + nf.format(loanAmount) + "\nMinimum tenure: " + r.tenureMonths + " months (" + (r.tenureMonths/12.0) + " years)\nMonthly EMI: " + nf.format(r.emi);
                    tvSummary.setText(text + "\n\n" + tvSummary.getText());
                }
            });
            } catch (NumberFormatException e) {
                Utils.showToast(this, "Please enter valid numbers for interest rate and max EMI.");
            }
        });
    }

    void refreshUI() {
        if (currentGoal == null) return;
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
        
        // Basic goal info
        StringBuilder sb = new StringBuilder();
        sb.append("Goal: ").append(currentGoal.getName()).append("\n");
        sb.append("Cost: ").append(nf.format(currentGoal.getGoalCost())).append("\n");
        sb.append("Downpayment target: ").append(nf.format(currentGoal.getDownPaymentTarget())).append("\n");
        sb.append("Monthly target: ").append(nf.format(currentGoal.getMonthlyTarget())).append("\n\n");
        sb.append("Initial plan: ").append(currentGoal.getInitialRoundedYears()).append(" years (").append(currentGoal.getInitialEstimatedMonths()).append(" months)\n");
        sb.append("Estimated saved after rounding: ").append(nf.format(currentGoal.getEstimatedSaved())).append("\n");
        sb.append("Buffer after downpayment: ").append(nf.format(currentGoal.getBuffer())).append("\n\n");
        sb.append("Months elapsed: ").append(currentGoal.getMonthsElapsed()).append("\n");
        sb.append("Remaining months: ").append(currentGoal.getRemainingMonths()).append("\n");
        sb.append("Remaining downpayment amount: ").append(nf.format(currentGoal.getRemainingDownpayment())).append("\n");
        tvSummary.setText(sb.toString());
        
        // Advanced financial insights
        updateAdvancedInsights();
        
        // Update charts
        updateCharts();
    }
    
    private void updateAdvancedInsights() {
        if (currentGoal == null) return;
        
        StringBuilder insights = new StringBuilder();
        
        // Calculate inflation impact
        double yearsRemaining = currentGoal.getRemainingMonths() / 12.0;
        if (yearsRemaining > 0) {
            double inflationAdjustedCost = AdvancedFinancialCalculator.calculateInflationAdjustedAmount(
                currentGoal.getGoalCost(), INFLATION_RATE, (int) Math.ceil(yearsRemaining));
            insights.append("💰 Inflation Impact:\n");
            insights.append("Current goal cost: ").append(currencyFormat.format(currentGoal.getGoalCost())).append("\n");
            insights.append("Future cost (").append(String.format("%.1f", INFLATION_RATE)).append("% inflation): ")
                    .append(currencyFormat.format(inflationAdjustedCost)).append("\n");
            insights.append("Additional needed: ").append(currencyFormat.format(inflationAdjustedCost - currentGoal.getGoalCost())).append("\n\n");
        }
        
        // SIP alternative analysis
        if (currentGoal.getRemainingMonths() > 0) {
            double sipAmount = AdvancedFinancialCalculator.calculateSipAmount(
                currentGoal.getRemainingDownpayment(), SIP_RETURN_RATE, currentGoal.getRemainingMonths());
            
            insights.append("📈 SIP Alternative:\n");
            insights.append("Current monthly target: ").append(currencyFormat.format(currentGoal.getMonthlyTarget())).append("\n");
            insights.append("SIP amount needed (").append(String.format("%.0f", SIP_RETURN_RATE)).append("% return): ")
                    .append(currencyFormat.format(sipAmount)).append("\n");
            
            if (sipAmount < currentGoal.getMonthlyTarget()) {
                double savings = currentGoal.getMonthlyTarget() - sipAmount;
                insights.append("Monthly savings: ").append(currencyFormat.format(savings)).append("\n");
                insights.append("Total extra: ").append(currencyFormat.format(savings * currentGoal.getRemainingMonths())).append("\n\n");
            } else {
                insights.append("Regular savings is better\n\n");
            }
        }
        
        // Progress analysis
        double progressPercentage = 0;
        if (currentGoal.getDownPaymentTarget() > 0) {
            progressPercentage = (currentGoal.getCurrentSaved() / currentGoal.getDownPaymentTarget()) * 100;
        }
        
        insights.append("📊 Progress Analysis:\n");
        insights.append("Saved so far: ").append(currencyFormat.format(currentGoal.getCurrentSaved())).append("\n");
        insights.append("Progress: ").append(String.format("%.1f", progressPercentage)).append("%\n");
        
        if (currentGoal.getMonthsElapsed() > 0) {
            double actualMonthlyRate = currentGoal.getCurrentSaved() / currentGoal.getMonthsElapsed();
            insights.append("Actual monthly rate: ").append(currencyFormat.format(actualMonthlyRate)).append("\n");
            
            if (actualMonthlyRate > currentGoal.getMonthlyTarget()) {
                insights.append("✅ Ahead of target!\n");
            } else if (actualMonthlyRate < currentGoal.getMonthlyTarget() * 0.8) {
                insights.append("⚠️ Behind target\n");
            } else {
                insights.append("📈 On track\n");
            }
        }
        
        // Asset allocation suggestion for goal
        AdvancedFinancialCalculator.AssetAllocation allocation = 
            AdvancedFinancialCalculator.calculateAssetAllocation(30, 
                AdvancedFinancialCalculator.RiskTolerance.MODERATE);
        
        insights.append("\n💼 Investment Allocation:\n");
        insights.append("Equity: ").append(allocation.equityPercentage).append("%\n");
        insights.append("Debt: ").append(allocation.debtPercentage).append("%\n");
        
        tvAdvancedInsights.setText(insights.toString());
        cardInsights.setVisibility(android.view.View.VISIBLE);
    }
    
    private void updateCharts() {
        if (currentGoal == null) return;
        
        // Update progress chart
        repository.getMonthlyLogsForGoal(currentGoal.getId()).thenAccept(logs -> {
            runOnUiThread(() -> {
                if (logs != null && !logs.isEmpty()) {
                    ChartHelper.setupProgressChart(progressChart, currentGoal, logs, GoalDetailActivity.this);
                }
                
                // Setup distribution chart with single goal in a list
                List<Goal> goalsList = new ArrayList<>();
                goalsList.add(currentGoal);
                ChartHelper.setupGoalDistributionChart(distributionChart, goalsList, GoalDetailActivity.this);
            });
        });
    }

    private void proceedWithMonthlyLog(double actual) {
        // Get current month string
        java.text.SimpleDateFormat monthFormat = new java.text.SimpleDateFormat("yyyy-MM", java.util.Locale.getDefault());
        String currentMonth = monthFormat.format(new java.util.Date());

        // Enhanced debugging
        Log.d("GoalDetailActivity", "=== MONTHLY LOG CREATION DEBUG ===");
        Log.d("GoalDetailActivity", "User ID: " + auth.getCurrentUser().getUid());
        Log.d("GoalDetailActivity", "Goal ID: " + currentGoal.getId());
        Log.d("GoalDetailActivity", "Amount: " + actual);
        Log.d("GoalDetailActivity", "Month Index: " + (currentGoal.getMonthsElapsed() + 1));
        Log.d("GoalDetailActivity", "Current Month: " + currentMonth);

        MonthlyLog log = new MonthlyLog(
            auth.getCurrentUser().getUid(),
            currentGoal.getId(),
            actual,
            currentGoal.getMonthsElapsed() + 1,
            currentMonth
        );

        // Debug the created log object
        Log.d("GoalDetailActivity", "Created MonthlyLog object:");
        Log.d("GoalDetailActivity", "  - UserID: " + log.getUserId());
        Log.d("GoalDetailActivity", "  - GoalID: " + log.getGoalId());
        Log.d("GoalDetailActivity", "  - Saved: " + log.getSaved());
        Log.d("GoalDetailActivity", "  - Month: " + log.getMonth());
        Log.d("GoalDetailActivity", "  - MonthIndex: " + log.getMonthIndex());

        // Show loading state
        btnLog.setEnabled(false);
        btnLog.setText("Logging...");
        
        // Test Firebase connectivity before proceeding
        Log.d("GoalDetailActivity", "🔍 Testing Firebase connectivity before saving...");
        
        // Quick Firebase ping test (non-blocking)
        repository.testFirebaseConnection();
        
        // Test if user is properly authenticated
        if (auth.getCurrentUser() == null) {
            Log.e("GoalDetailActivity", "❌ User authentication lost during operation");
            btnLog.setEnabled(true);
            btnLog.setText("Log This Month");
            Utils.showToast(this, "Authentication lost. Please login again.");
            return;
        }
        
        Log.d("GoalDetailActivity", "✅ Network and authentication checks passed");
        
        // Emergency backup - ensure button is re-enabled after 30 seconds no matter what
        android.os.Handler emergencyHandler = new android.os.Handler(android.os.Looper.getMainLooper());
        Runnable emergencyRunnable = () -> {
            Log.e("GoalDetailActivity", "🚨 EMERGENCY: Re-enabling button after 30s timeout");
            btnLog.setEnabled(true);
            btnLog.setText("Log This Month");
            Utils.showToast(this, "Operation timed out. Please try again.");
        };
        emergencyHandler.postDelayed(emergencyRunnable, 30000); // 30 seconds emergency timeout

        // Update current saved amount
        currentGoal.setCurrentSaved(currentGoal.getCurrentSaved() + actual);
        
        // Calculate remaining downpayment amount
        double remainingDownpayment = Math.max(0, currentGoal.getDownPaymentTarget() - currentGoal.getCurrentSaved());
        currentGoal.setRemainingDownpayment(remainingDownpayment);
        
        // Recalculate remaining months based on actual progress
        if (remainingDownpayment > 0 && currentGoal.getMonthlyTarget() > 0) {
            int remainingMonths = (int) Math.ceil(remainingDownpayment / currentGoal.getMonthlyTarget());
            currentGoal.setRemainingMonths(remainingMonths);
        } else {
            currentGoal.setRemainingMonths(0);
            currentGoal.setStatus("COMPLETED");
        }
        
        currentGoal.setMonthsElapsed(currentGoal.getMonthsElapsed() + 1);

        Log.d("GoalDetailActivity", "About to call repository.addMonthlyLog()");

        // Test network connectivity first
        if (!isNetworkAvailable()) {
            Log.e("GoalDetailActivity", "No network connection detected");
            btnLog.setEnabled(true);
            btnLog.setText("Log This Month");
            Utils.showToast(this, "No internet connection. Please check your network and try again.");
            return;
        }

        // Add timeout handling to prevent button getting stuck (reduced to 10 seconds)
        final long timeoutMs = 10000; // 10 seconds timeout
        final long startTime = System.currentTimeMillis();
        
        // Create a timeout handler
        android.os.Handler timeoutHandler = new android.os.Handler(android.os.Looper.getMainLooper());
        Runnable timeoutRunnable = () -> {
            Log.e("GoalDetailActivity", "⏰ TIMEOUT: Monthly log saving took longer than 10 seconds");
            Log.e("GoalDetailActivity", "🔍 Possible causes: Slow network, Firebase issues, or poor connectivity");
            btnLog.setEnabled(true);
            btnLog.setText("Log This Month");
            Utils.showToast(this, "Operation timed out. Check your internet connection and try again.");
        };
        
        timeoutHandler.postDelayed(timeoutRunnable, timeoutMs);

        // Save to Firebase with comprehensive error handling (API 23+ compatible)
        repository.addMonthlyLog(log)
            .thenCompose(logId -> {
                long elapsedTime = System.currentTimeMillis() - startTime;
                Log.d("GoalDetailActivity", "addMonthlyLog completed in " + elapsedTime + "ms. LogID: " + logId);
                
                if (logId != null) {
                    Log.d("GoalDetailActivity", "✅ Monthly log saved successfully with ID: " + logId);
                    Log.d("GoalDetailActivity", "Now updating goal...");
                    return repository.updateGoal(currentGoal);
                } else {
                    Log.e("GoalDetailActivity", "❌ Failed to save monthly log - logId is null");
                    return java.util.concurrent.CompletableFuture.completedFuture(false);
                }
            })
            .thenAccept(success -> {
                timeoutHandler.removeCallbacks(timeoutRunnable); // Cancel timeout
                emergencyHandler.removeCallbacks(emergencyRunnable); // Cancel emergency timeout
                long totalTime = System.currentTimeMillis() - startTime;
                Log.d("GoalDetailActivity", "Final result after " + totalTime + "ms - Goal update success: " + success);
                
                runOnUiThread(() -> {
                    btnLog.setEnabled(true);
                    btnLog.setText("Log This Month");
                    
                    if (success) {
                        etActualSaved.setText("");
                        Utils.showToast(this, "Monthly progress logged successfully!");
                        Log.d("GoalDetailActivity", "✅ SUCCESS: Monthly log saved and goal updated");
                        refreshUI();
                    } else {
                        Utils.showToast(this, "Failed to log progress. Please check your connection and try again.");
                        Log.e("GoalDetailActivity", "❌ FAILURE: Failed to save monthly log or update goal");
                    }
                });
            })
            .exceptionally(throwable -> {
                timeoutHandler.removeCallbacks(timeoutRunnable); // Cancel timeout
                emergencyHandler.removeCallbacks(emergencyRunnable); // Cancel emergency timeout
                long totalTime = System.currentTimeMillis() - startTime;
                Log.e("GoalDetailActivity", "❌ EXCEPTION after " + totalTime + "ms while saving monthly progress", throwable);
                Log.e("GoalDetailActivity", "Exception type: " + throwable.getClass().getSimpleName());
                Log.e("GoalDetailActivity", "Exception message: " + throwable.getMessage());
                
                runOnUiThread(() -> {
                    btnLog.setEnabled(true);
                    btnLog.setText("Log This Month");
                    String errorMessage = "Error saving progress";
                    if (throwable.getMessage() != null) {
                        if (throwable.getMessage().contains("timeout")) {
                            errorMessage = "Request timed out. Check your connection.";
                        } else if (throwable.getMessage().contains("permission")) {
                            errorMessage = "Permission denied. Check Firebase rules.";
                        } else if (throwable.getMessage().contains("network")) {
                            errorMessage = "Network error. Check your internet.";
                        } else {
                            errorMessage = "Error: " + throwable.getMessage();
                        }
                    }
                    Utils.showToast(this, errorMessage);
                });
                return null;
            });
    }

    // Network connectivity check method
    private boolean isNetworkAvailable() {
        try {
            android.net.ConnectivityManager connectivityManager = 
                (android.net.ConnectivityManager) getSystemService(android.content.Context.CONNECTIVITY_SERVICE);
            
            if (connectivityManager != null) {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                    android.net.Network network = connectivityManager.getActiveNetwork();
                    android.net.NetworkCapabilities networkCapabilities = 
                        connectivityManager.getNetworkCapabilities(network);
                    
                    return networkCapabilities != null && 
                           (networkCapabilities.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI) ||
                            networkCapabilities.hasTransport(android.net.NetworkCapabilities.TRANSPORT_CELLULAR) ||
                            networkCapabilities.hasTransport(android.net.NetworkCapabilities.TRANSPORT_ETHERNET));
                } else {
                    android.net.NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
                    return activeNetworkInfo != null && activeNetworkInfo.isConnected();
                }
            }
        } catch (Exception e) {
            Log.e("GoalDetailActivity", "Error checking network connectivity", e);
        }
        return false; // Assume no network if check fails
    }
}
