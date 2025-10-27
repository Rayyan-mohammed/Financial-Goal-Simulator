package com.example.financialgoalsimulator.utils;

public class AdvancedFinancialCalculator {
    
    /**
     * Calculate future value with inflation adjustment
     */
    public static double calculateInflationAdjustedAmount(double currentAmount, double inflationRate, int years) {
        return currentAmount * Math.pow(1 + (inflationRate / 100), years);
    }
    
    /**
     * Calculate present value (reverse of inflation)
     */
    public static double calculatePresentValue(double futureAmount, double inflationRate, int years) {
        return futureAmount / Math.pow(1 + (inflationRate / 100), years);
    }
    
    /**
     * Calculate compound interest for investments
     */
    public static double calculateCompoundInterest(double principal, double annualRate, int compoundingFrequency, int years) {
        double rate = annualRate / 100.0;
        return principal * Math.pow(1 + (rate / compoundingFrequency), compoundingFrequency * years);
    }
    
    /**
     * Calculate monthly SIP (Systematic Investment Plan) amount needed for a target
     */
    public static double calculateSipAmount(double targetAmount, double annualReturn, int months) {
        double monthlyRate = (annualReturn / 100.0) / 12.0;
        if (monthlyRate == 0) {
            return targetAmount / months;
        }
        return targetAmount * monthlyRate / (Math.pow(1 + monthlyRate, months) - 1);
    }
    
    /**
     * Calculate target amount achievable with monthly SIP
     */
    public static double calculateSipTargetAmount(double monthlyAmount, double annualReturn, int months) {
        double monthlyRate = (annualReturn / 100.0) / 12.0;
        if (monthlyRate == 0) {
            return monthlyAmount * months;
        }
        return monthlyAmount * ((Math.pow(1 + monthlyRate, months) - 1) / monthlyRate);
    }
    
    /**
     * Calculate emergency fund recommendation
     */
    public static EmergencyFundRecommendation calculateEmergencyFund(double monthlyExpenses, EmploymentType employmentType, boolean hasDependent) {
        int baseMonths = 6; // Standard recommendation
        
        // Adjust based on employment type
        switch (employmentType) {
            case GOVERNMENT:
                baseMonths = 3;
                break;
            case PRIVATE_PERMANENT:
                baseMonths = 6;
                break;
            case PRIVATE_CONTRACT:
            case FREELANCE:
                baseMonths = 12;
                break;
            case BUSINESS_OWNER:
                baseMonths = 9;
                break;
        }
        
        // Adjust for dependents
        if (hasDependent) {
            baseMonths += 3;
        }
        
        double recommendedAmount = monthlyExpenses * baseMonths;
        return new EmergencyFundRecommendation(recommendedAmount, baseMonths, 
            "Based on your employment type and family situation");
    }
    
    /**
     * Calculate optimal asset allocation based on age
     */
    public static AssetAllocation calculateAssetAllocation(int age, RiskTolerance riskTolerance) {
        // Rule of thumb: Equity percentage = 100 - age
        int baseEquityPercentage = Math.max(20, Math.min(80, 100 - age));
        
        // Adjust based on risk tolerance
        switch (riskTolerance) {
            case CONSERVATIVE:
                baseEquityPercentage = Math.max(10, baseEquityPercentage - 20);
                break;
            case MODERATE:
                // Keep base percentage
                break;
            case AGGRESSIVE:
                baseEquityPercentage = Math.min(90, baseEquityPercentage + 20);
                break;
        }
        
        int debtPercentage = 100 - baseEquityPercentage;
        
        return new AssetAllocation(baseEquityPercentage, debtPercentage);
    }
    
    /**
     * Calculate tax savings with 80C investments
     */
    public static TaxSavings calculate80CSavings(double annualIncome, double currentInvestment) {
        double maxLimit = 150000; // 80C limit
        double taxSlab = calculateTaxSlab(annualIncome);
        
        double eligibleAmount = Math.min(currentInvestment, maxLimit);
        double taxSaved = eligibleAmount * (taxSlab / 100.0);
        double additionalInvestment = Math.max(0, maxLimit - currentInvestment);
        double additionalSavings = additionalInvestment * (taxSlab / 100.0);
        
        return new TaxSavings(taxSaved, additionalInvestment, additionalSavings, taxSlab);
    }
    
    private static double calculateTaxSlab(double annualIncome) {
        if (annualIncome <= 250000) return 0;
        if (annualIncome <= 500000) return 5;
        if (annualIncome <= 1000000) return 20;
        return 30;
    }
    
    /**
     * Calculate retirement corpus needed
     */
    public static RetirementPlan calculateRetirementCorpus(int currentAge, int retirementAge, 
            double currentMonthlyExpenses, double inflationRate, double expectedReturn) {
        
        int yearsToRetirement = retirementAge - currentAge;
        int yearsInRetirement = 85 - retirementAge; // Assuming life expectancy of 85
        
        // Calculate future monthly expenses at retirement
        double futureMonthlyExpenses = calculateInflationAdjustedAmount(
            currentMonthlyExpenses, inflationRate, yearsToRetirement);
        
        // Calculate corpus needed at retirement (25x annual expenses rule)
        double annualExpensesAtRetirement = futureMonthlyExpenses * 12;
        double corpusNeeded = annualExpensesAtRetirement * 25;
        
        // Calculate monthly SIP needed
        double monthlySipNeeded = calculateSipAmount(corpusNeeded, expectedReturn, yearsToRetirement * 12);
        
        return new RetirementPlan(corpusNeeded, monthlySipNeeded, futureMonthlyExpenses, 
            yearsToRetirement, annualExpensesAtRetirement);
    }
    
    // Enum definitions
    public enum EmploymentType {
        GOVERNMENT, PRIVATE_PERMANENT, PRIVATE_CONTRACT, FREELANCE, BUSINESS_OWNER
    }
    
    public enum RiskTolerance {
        CONSERVATIVE, MODERATE, AGGRESSIVE
    }
    
    // Result classes
    public static class EmergencyFundRecommendation {
        public final double recommendedAmount;
        public final int months;
        public final String reasoning;
        
        public EmergencyFundRecommendation(double amount, int months, String reasoning) {
            this.recommendedAmount = amount;
            this.months = months;
            this.reasoning = reasoning;
        }
    }
    
    public static class AssetAllocation {
        public final int equityPercentage;
        public final int debtPercentage;
        
        public AssetAllocation(int equity, int debt) {
            this.equityPercentage = equity;
            this.debtPercentage = debt;
        }
    }
    
    public static class TaxSavings {
        public final double currentTaxSaved;
        public final double additionalInvestmentPossible;
        public final double additionalTaxSavings;
        public final double taxSlab;
        
        public TaxSavings(double currentSaved, double additionalInvestment, 
                         double additionalSavings, double taxSlab) {
            this.currentTaxSaved = currentSaved;
            this.additionalInvestmentPossible = additionalInvestment;
            this.additionalTaxSavings = additionalSavings;
            this.taxSlab = taxSlab;
        }
    }
    
    public static class RetirementPlan {
        public final double corpusNeeded;
        public final double monthlySipNeeded;
        public final double futureMonthlyExpenses;
        public final int yearsToRetirement;
        public final double annualExpensesAtRetirement;
        
        public RetirementPlan(double corpus, double monthlySip, double futureExpenses, 
                             int years, double annualExpenses) {
            this.corpusNeeded = corpus;
            this.monthlySipNeeded = monthlySip;
            this.futureMonthlyExpenses = futureExpenses;
            this.yearsToRetirement = years;
            this.annualExpensesAtRetirement = annualExpenses;
        }
    }
}
