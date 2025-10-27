package com.example.financialgoalsimulator;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import com.example.financialgoalsimulator.repository.FirebaseRepository;
import com.example.financialgoalsimulator.utils.AdvancedFinancialCalculator;
import com.google.firebase.auth.FirebaseAuth;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.android.material.card.MaterialCardView;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FinancialDashboardActivity extends AppCompatActivity {

    TextView tvDashboardSummary, tvEmergencyFund, tvRetirementPlan, tvTaxSavings, tvAssetAllocation;
    PieChart chartAssetAllocation, chartGoalsOverview;
    BarChart chartMonthlyProgress;
    MaterialCardView cardEmergencyFund, cardRetirement, cardTaxSavings;
    
    FirebaseRepository repository;
    FirebaseAuth auth;
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_financial_dashboard);

        // Initialize Firebase
        auth = FirebaseAuth.getInstance();
        repository = new FirebaseRepository();
        
        initializeViews();
        setupToolbar();
        loadDashboardData();
    }
    
    private void initializeViews() {
        tvDashboardSummary = findViewById(R.id.tvDashboardSummary);
        tvEmergencyFund = findViewById(R.id.tvEmergencyFund);
        tvRetirementPlan = findViewById(R.id.tvRetirementPlan);
        tvTaxSavings = findViewById(R.id.tvTaxSavings);
        tvAssetAllocation = findViewById(R.id.tvAssetAllocation);
        
        chartAssetAllocation = findViewById(R.id.chartAssetAllocation);
        chartGoalsOverview = findViewById(R.id.chartGoalsOverview);
        chartMonthlyProgress = findViewById(R.id.chartMonthlyProgress);
        
        cardEmergencyFund = findViewById(R.id.cardEmergencyFund);
        cardRetirement = findViewById(R.id.cardRetirement);
        cardTaxSavings = findViewById(R.id.cardTaxSavings);
    }
    
    private void setupToolbar() {
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Financial Dashboard");
    }
    
    private void loadDashboardData() {
        repository.getGoalsLiveData().observe(this, new Observer<List<Goal>>() {
            @Override
            public void onChanged(List<Goal> goals) {
                updateDashboard(goals);
            }
        });
        // Load initial data
        repository.loadGoals();
    }
    
    private void updateDashboard(List<Goal> goals) {
        // Calculate overall statistics
        double totalGoalAmount = 0;
        double totalSavedAmount = 0;
        int activeGoals = 0;
        int completedGoals = 0;
        
        for (Goal goal : goals) {
            totalGoalAmount += goal.getGoalCost();
            totalSavedAmount += goal.getCurrentSaved();
            
            if ("COMPLETED".equals(goal.getStatus())) {
                completedGoals++;
            } else {
                activeGoals++;
            }
        }
        
        // Update summary
        StringBuilder summary = new StringBuilder();
        summary.append("📊 Portfolio Overview\n\n");
        summary.append("Total Goals: ").append(goals.size()).append("\n");
        summary.append("Active: ").append(activeGoals).append(" | Completed: ").append(completedGoals).append("\n");
        summary.append("Total Target: ").append(currencyFormat.format(totalGoalAmount)).append("\n");
        summary.append("Total Saved: ").append(currencyFormat.format(totalSavedAmount)).append("\n");
        
        if (totalGoalAmount > 0) {
            double overallProgress = (totalSavedAmount / totalGoalAmount) * 100;
            summary.append("Overall Progress: ").append(String.format("%.1f", overallProgress)).append("%");
        }
        
        tvDashboardSummary.setText(summary.toString());
        
        // Update financial recommendations
        updateEmergencyFundRecommendation();
        updateRetirementPlan();
        updateTaxSavingsAnalysis();
        updateAssetAllocation();
        
        // Update charts
        setupGoalsOverviewChart(goals);
        setupAssetAllocationChart();
        setupMonthlyProgressChart(goals);
    }
    
    private void updateEmergencyFundRecommendation() {
        // Assume average monthly expenses (this could be user input)
        double monthlyExpenses = 50000; // ₹50,000 assumed
        
        AdvancedFinancialCalculator.EmergencyFundRecommendation recommendation = 
            AdvancedFinancialCalculator.calculateEmergencyFund(
                monthlyExpenses,
                AdvancedFinancialCalculator.EmploymentType.PRIVATE_PERMANENT,
                false
            );
        
        StringBuilder emergencyText = new StringBuilder();
        emergencyText.append("🛡️ Emergency Fund Recommendation\n\n");
        emergencyText.append("Recommended Amount: ").append(currencyFormat.format(recommendation.recommendedAmount)).append("\n");
        emergencyText.append("Coverage: ").append(recommendation.months).append(" months of expenses\n");
        emergencyText.append("Monthly Expenses: ").append(currencyFormat.format(monthlyExpenses)).append("\n\n");
        emergencyText.append("💡 ").append(recommendation.reasoning);
        
        tvEmergencyFund.setText(emergencyText.toString());
    }
    
    private void updateRetirementPlan() {
        int currentAge = 30; // This could be user input
        int retirementAge = 60;
        double currentMonthlyExpenses = 50000;
        double inflationRate = 6.0;
        double expectedReturn = 12.0;
        
        AdvancedFinancialCalculator.RetirementPlan plan = 
            AdvancedFinancialCalculator.calculateRetirementCorpus(
                currentAge, retirementAge, currentMonthlyExpenses, inflationRate, expectedReturn
            );
        
        StringBuilder retirementText = new StringBuilder();
        retirementText.append("🏖️ Retirement Planning\n\n");
        retirementText.append("Years to Retirement: ").append(plan.yearsToRetirement).append("\n");
        retirementText.append("Corpus Needed: ").append(currencyFormat.format(plan.corpusNeeded)).append("\n");
        retirementText.append("Monthly SIP Required: ").append(currencyFormat.format(plan.monthlySipNeeded)).append("\n");
        retirementText.append("Future Monthly Expenses: ").append(currencyFormat.format(plan.futureMonthlyExpenses)).append("\n\n");
        retirementText.append("💡 Based on 25x annual expenses rule with ").append(String.format("%.0f", expectedReturn)).append("% returns");
        
        tvRetirementPlan.setText(retirementText.toString());
    }
    
    private void updateTaxSavingsAnalysis() {
        double annualIncome = 800000; // ₹8 lakhs assumed
        double currentInvestment = 100000; // ₹1 lakh current 80C investment
        
        AdvancedFinancialCalculator.TaxSavings taxSavings = 
            AdvancedFinancialCalculator.calculate80CSavings(annualIncome, currentInvestment);
        
        StringBuilder taxText = new StringBuilder();
        taxText.append("💰 Tax Optimization (80C)\n\n");
        taxText.append("Annual Income: ").append(currencyFormat.format(annualIncome)).append("\n");
        taxText.append("Tax Slab: ").append(String.format("%.0f", taxSavings.taxSlab)).append("%\n");
        taxText.append("Current Investment: ").append(currencyFormat.format(currentInvestment)).append("\n");
        taxText.append("Current Tax Saved: ").append(currencyFormat.format(taxSavings.currentTaxSaved)).append("\n\n");
        taxText.append("Additional Investment Possible: ").append(currencyFormat.format(taxSavings.additionalInvestmentPossible)).append("\n");
        taxText.append("Additional Tax Savings: ").append(currencyFormat.format(taxSavings.additionalTaxSavings));
        
        tvTaxSavings.setText(taxText.toString());
    }
    
    private void updateAssetAllocation() {
        int age = 30; // This could be user input
        AdvancedFinancialCalculator.AssetAllocation allocation = 
            AdvancedFinancialCalculator.calculateAssetAllocation(age, 
                AdvancedFinancialCalculator.RiskTolerance.MODERATE);
        
        StringBuilder allocationText = new StringBuilder();
        allocationText.append("📈 Recommended Asset Allocation\n\n");
        allocationText.append("Age-based Strategy (").append(age).append(" years)\n");
        allocationText.append("Equity: ").append(allocation.equityPercentage).append("%\n");
        allocationText.append("Debt: ").append(allocation.debtPercentage).append("%\n\n");
        allocationText.append("💡 Moderate risk tolerance assumed\n");
        allocationText.append("Rebalance quarterly for optimal returns");
        
        tvAssetAllocation.setText(allocationText.toString());
    }
    
    private void setupGoalsOverviewChart(List<Goal> goals) {
        if (goals.isEmpty()) return;
        
        ArrayList<PieEntry> entries = new ArrayList<>();
        
        for (Goal goal : goals) {
            double progress = 0;
            if (goal.getDownPaymentTarget() > 0) {
                progress = (goal.getCurrentSaved() / goal.getDownPaymentTarget()) * 100;
            }
            entries.add(new PieEntry((float) progress, goal.getName()));
        }
        
        PieDataSet dataSet = new PieDataSet(entries, "Goals Progress");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextSize(12f);
        
        PieData pieData = new PieData(dataSet);
        chartGoalsOverview.setData(pieData);
        chartGoalsOverview.getDescription().setEnabled(false);
        chartGoalsOverview.setDrawHoleEnabled(true);
        chartGoalsOverview.setHoleRadius(40f);
        chartGoalsOverview.setTransparentCircleRadius(50f);
        chartGoalsOverview.animateY(1000);
        chartGoalsOverview.invalidate();
    }
    
    private void setupAssetAllocationChart() {
        AdvancedFinancialCalculator.AssetAllocation allocation = 
            AdvancedFinancialCalculator.calculateAssetAllocation(30, 
                AdvancedFinancialCalculator.RiskTolerance.MODERATE);
        
        ArrayList<PieEntry> entries = new ArrayList<>();
        entries.add(new PieEntry(allocation.equityPercentage, "Equity"));
        entries.add(new PieEntry(allocation.debtPercentage, "Debt"));
        
        PieDataSet dataSet = new PieDataSet(entries, "Asset Allocation");
        dataSet.setColors(new int[]{android.graphics.Color.rgb(76, 175, 80), android.graphics.Color.rgb(33, 150, 243)});
        dataSet.setValueTextSize(14f);
        dataSet.setValueTextColor(android.graphics.Color.WHITE);
        
        PieData pieData = new PieData(dataSet);
        chartAssetAllocation.setData(pieData);
        chartAssetAllocation.getDescription().setEnabled(false);
        chartAssetAllocation.setDrawHoleEnabled(true);
        chartAssetAllocation.setHoleRadius(30f);
        chartAssetAllocation.setTransparentCircleRadius(40f);
        chartAssetAllocation.animateY(1000);
        chartAssetAllocation.invalidate();
    }
    
    private void setupMonthlyProgressChart(List<Goal> goals) {
        ArrayList<BarEntry> entries = new ArrayList<>();
        
        // Show progress for last 6 months (simplified)
        for (int i = 0; i < Math.min(6, goals.size()); i++) {
            Goal goal = goals.get(i);
            double progress = 0;
            if (goal.getDownPaymentTarget() > 0) {
                progress = (goal.getCurrentSaved() / goal.getDownPaymentTarget()) * 100;
            }
            entries.add(new BarEntry(i, (float) progress));
        }
        
        BarDataSet dataSet = new BarDataSet(entries, "Monthly Progress %");
        dataSet.setColor(android.graphics.Color.rgb(76, 175, 80));
        dataSet.setValueTextSize(12f);
        
        BarData barData = new BarData(dataSet);
        chartMonthlyProgress.setData(barData);
        chartMonthlyProgress.getDescription().setEnabled(false);
        chartMonthlyProgress.setDrawGridBackground(false);
        chartMonthlyProgress.animateY(1000);
        chartMonthlyProgress.invalidate();
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
