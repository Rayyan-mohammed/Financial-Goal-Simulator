package com.example.financialgoalsimulator;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.financialgoalsimulator.repository.FirebaseRepository;
import com.example.financialgoalsimulator.utils.AdvancedFinancialCalculator;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class CreateGoalActivity extends AppCompatActivity {

    EditText etGoalName, etGoalCost, etDownPayment, etMonthlySaving, etStartDate;
    Button btnCreate;
    FirebaseRepository repository;
    FirebaseAuth auth;
    MaterialCardView cardPreview;
    TextView tvPreview;
    
    private final double INFLATION_RATE = 6.0; // 6% average inflation
    private final double SIP_RETURN_RATE = 12.0; // 12% average SIP returns
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_goal);

        // Initialize Firebase
        auth = FirebaseAuth.getInstance();
        repository = new FirebaseRepository();

        etGoalName = findViewById(R.id.etGoalName);
        etGoalCost = findViewById(R.id.etGoalCost);
        etDownPayment = findViewById(R.id.etDownPayment);
        etMonthlySaving = findViewById(R.id.etMonthlySaving);
        etStartDate = findViewById(R.id.etStartDate);
        btnCreate = findViewById(R.id.btnCreate);
        cardPreview = findViewById(R.id.cardPreview);
        tvPreview = findViewById(R.id.tvPreview);
        
        setupTextWatchers();
        setupDatePicker();
        
        // Set default start date to current date
        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        etStartDate.setText(currentDate);

        btnCreate.setOnClickListener(v -> {
            String name = etGoalName.getText().toString().trim();
            String sCost = etGoalCost.getText().toString().trim();
            String sDown = etDownPayment.getText().toString().trim();
            String sMonthly = etMonthlySaving.getText().toString().trim();
            String start = etStartDate.getText().toString().trim();

            if (name.isEmpty() || sCost.isEmpty() || sDown.isEmpty() || sMonthly.isEmpty() || start.isEmpty()) {
                Utils.showToast(this, "Please fill all fields.");
                return;
            }

            try {
                double cost = Double.parseDouble(sCost);
                double down = Double.parseDouble(sDown);
                double monthly = Double.parseDouble(sMonthly);

                // Validate input ranges
                if (cost <= 0) {
                    Utils.showToast(this, "Goal cost must be greater than 0.");
                    return;
                }
                if (down <= 0 || down >= cost) {
                    Utils.showToast(this, "Down payment must be between 0 and goal cost.");
                    return;
                }
                if (monthly <= 0) {
                    Utils.showToast(this, "Monthly saving must be greater than 0.");
                    return;
                }

                // Validate date format (simple check)
                if (!start.matches("\\d{4}-\\d{2}-\\d{2}")) {
                    Utils.showToast(this, "Start date must be in YYYY-MM-DD format.");
                    return;
                }

            // Calculate exact months needed for downpayment
            double requiredMonthsExact = down / monthly;
            int requiredMonths = (int) Math.ceil(requiredMonthsExact);
            
            // Calculate years for display (keep precision)
            double yearsExact = requiredMonthsExact / 12.0;
            int roundedYears = (int) Math.ceil(yearsExact);
            
            // Use exact required months instead of forcing 12-month increments
            int initialEstimatedMonths = requiredMonths;
            double estimatedSaved = initialEstimatedMonths * monthly;
            double buffer = estimatedSaved - down;

            // Check if user is logged in
            FirebaseUser currentUser = auth.getCurrentUser();
            if (currentUser == null) {
                Utils.showToast(this, "Please log in to create goals.");
                return;
            }

            // Show loading state
            btnCreate.setEnabled(false);
            btnCreate.setText("Creating...");

            // Create goal with Firebase
            Goal g = new Goal(
                currentUser.getUid(), // userId
                name,
                cost,
                down,
                monthly,
                start,
                requiredMonths,
                roundedYears,
                initialEstimatedMonths,
                estimatedSaved,
                buffer
            );

            repository.addGoal(g).thenAccept(goalId -> {
                runOnUiThread(() -> {
                    btnCreate.setEnabled(true);
                    btnCreate.setText("Create Goal");
                    
                    if (goalId != null) {
                        Utils.showToast(this, "Goal created successfully!");
                        finish();
                    } else {
                        Utils.showToast(this, "Failed to create goal. Please try again.");
                    }
                });
            });

            } catch (NumberFormatException e) {
                Utils.showToast(this, "Please enter valid numbers for cost, down payment, and monthly saving.");
            }
        });
    }
    
    private void setupTextWatchers() {
        TextWatcher previewWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            
            @Override
            public void afterTextChanged(Editable s) {
                updatePreview();
            }
        };
        
        etGoalCost.addTextChangedListener(previewWatcher);
        etDownPayment.addTextChangedListener(previewWatcher);
        etMonthlySaving.addTextChangedListener(previewWatcher);
        etStartDate.addTextChangedListener(previewWatcher);
    }
    
    private void setupDatePicker() {
        // Make the EditText non-editable but clickable
        etStartDate.setFocusable(false);
        etStartDate.setClickable(true);
        
        // Find the TextInputLayout for the start date
        com.google.android.material.textfield.TextInputLayout tilStartDate = 
            (com.google.android.material.textfield.TextInputLayout) etStartDate.getParent().getParent();
        
        // Create click listener for date picker
        View.OnClickListener datePickerListener = v -> showDatePicker();
        
        // Set click listeners on both the EditText and the end icon
        etStartDate.setOnClickListener(datePickerListener);
        tilStartDate.setEndIconOnClickListener(datePickerListener);
    }
    
    private void showDatePicker() {
        // Create Material Date Picker
        MaterialDatePicker.Builder<Long> builder = MaterialDatePicker.Builder.datePicker();
        builder.setTitleText("Select Start Date");
        
        // Set default selection to current date if no date is set
        Calendar calendar = Calendar.getInstance();
        if (!etStartDate.getText().toString().trim().isEmpty()) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                Date date = sdf.parse(etStartDate.getText().toString().trim());
                if (date != null) {
                    calendar.setTime(date);
                }
            } catch (Exception e) {
                // Use current date if parsing fails
            }
        }
        builder.setSelection(calendar.getTimeInMillis());
        
        MaterialDatePicker<Long> datePicker = builder.build();
        
        datePicker.addOnPositiveButtonClickListener(selection -> {
            // Format the selected date
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            String selectedDate = sdf.format(new Date(selection));
            etStartDate.setText(selectedDate);
            updatePreview();
        });
        
        datePicker.show(getSupportFragmentManager(), "DATE_PICKER");
    }
    
    private void updatePreview() {
        try {
            String sCost = etGoalCost.getText().toString().trim();
            String sDown = etDownPayment.getText().toString().trim();
            String sMonthly = etMonthlySaving.getText().toString().trim();
            String startDate = etStartDate.getText().toString().trim();
            
            if (sCost.isEmpty() || sDown.isEmpty() || sMonthly.isEmpty() || startDate.isEmpty()) {
                cardPreview.setVisibility(View.GONE);
                return;
            }
            
            double goalCost = Double.parseDouble(sCost);
            double downPayment = Double.parseDouble(sDown);
            double monthlySaving = Double.parseDouble(sMonthly);
            
            if (goalCost <= 0 || downPayment <= 0 || monthlySaving <= 0 || downPayment >= goalCost) {
                cardPreview.setVisibility(View.GONE);
                return;
            }
            
            // Calculate basic timeline
            int monthsNeeded = (int) Math.ceil(downPayment / monthlySaving);
            
            // Calculate completion date based on start date
            String completionDate = "TBD";
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                Date startDateObj = sdf.parse(startDate);
                if (startDateObj != null) {
                    Calendar calendar = Calendar.getInstance();
                    calendar.setTime(startDateObj);
                    calendar.add(Calendar.MONTH, monthsNeeded);
                    completionDate = sdf.format(calendar.getTime());
                }
            } catch (Exception e) {
                // Use TBD if date parsing fails
            }
            
            // Calculate with advanced features
            StringBuilder preview = new StringBuilder();
            
            // Basic timeline with dates
            preview.append("📅 Timeline: ").append(monthsNeeded).append(" months\n")
                   .append("🚀 Start: ").append(startDate).append("\n")
                   .append("🎯 Target Completion: ").append(completionDate).append("\n")
                   .append("💰 Target Amount: ").append(currencyFormat.format(downPayment)).append("\n\n");
            
            // Inflation adjusted goal cost
            double yearsToGoal = monthsNeeded / 12.0;
            double inflationAdjustedCost = AdvancedFinancialCalculator.calculateInflationAdjustedAmount(
                goalCost, INFLATION_RATE, (int) Math.ceil(yearsToGoal));
            preview.append("💰 Inflation Adjusted Goal: ").append(currencyFormat.format(inflationAdjustedCost))
                   .append(" (").append(String.format("%.1f", INFLATION_RATE)).append("% inflation)\n\n");
            
            // SIP alternative calculation
            double sipAmount = AdvancedFinancialCalculator.calculateSipAmount(
                downPayment, SIP_RETURN_RATE, monthsNeeded);
            if (sipAmount < monthlySaving) {
                preview.append("💡 SIP Opportunity: Save only ").append(currencyFormat.format(sipAmount))
                       .append("/month with ").append(String.format("%.0f", SIP_RETURN_RATE))
                       .append("% returns\n   Savings: ").append(currencyFormat.format(monthlySaving - sipAmount))
                       .append("/month\n\n");
            }
            
            // Emergency fund recommendation
            double monthlyExpenses = monthlySaving * 3; // Rough estimate
            AdvancedFinancialCalculator.EmergencyFundRecommendation emergencyFund = 
                AdvancedFinancialCalculator.calculateEmergencyFund(
                    monthlyExpenses, 
                    AdvancedFinancialCalculator.EmploymentType.PRIVATE_PERMANENT, 
                    false);
            
            if (downPayment > emergencyFund.recommendedAmount) {
                preview.append("🛡️ Emergency Fund: Consider keeping ")
                       .append(currencyFormat.format(emergencyFund.recommendedAmount))
                       .append(" (").append(emergencyFund.months).append(" months expenses) separate\n\n");
            }
            
            // Tax savings opportunity
            double annualSavings = monthlySaving * 12;
            AdvancedFinancialCalculator.TaxSavings taxSavings = 
                AdvancedFinancialCalculator.calculate80CSavings(500000, annualSavings); // Assume 5L income
            
            if (taxSavings.additionalTaxSavings > 0) {
                preview.append("💸 Tax Savings: Up to ").append(currencyFormat.format(taxSavings.additionalTaxSavings))
                       .append(" additional savings possible under 80C\n\n");
            }
            
            // Asset allocation suggestion
            AdvancedFinancialCalculator.AssetAllocation allocation = 
                AdvancedFinancialCalculator.calculateAssetAllocation(30, 
                    AdvancedFinancialCalculator.RiskTolerance.MODERATE);
            
            preview.append("📊 Suggested Allocation: ")
                   .append(allocation.equityPercentage).append("% Equity, ")
                   .append(allocation.debtPercentage).append("% Debt");
            
            tvPreview.setText(preview.toString());
            cardPreview.setVisibility(View.VISIBLE);
            
        } catch (NumberFormatException e) {
            cardPreview.setVisibility(View.GONE);
        }
    }
}
