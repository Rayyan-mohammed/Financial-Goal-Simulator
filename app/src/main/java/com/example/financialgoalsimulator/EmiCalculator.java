package com.example.financialgoalsimulator;

public class EmiCalculator {
    // returns EMI for P, annualRatePercent, N months
    public static double calculateEMI(double P, double annualRatePercent, int N){
        if(N == 0) return 0;
        double R = annualRatePercent / 12.0 / 100.0;
        if(R == 0) return P / N;
        double emi = (P * R * Math.pow(1+R, N)) / (Math.pow(1+R, N) - 1);
        return emi;
    }

    // find minimum tenure (months) such that EMI <= maxEmi, up to maxTenureYears
    public static EmiResult findMinTenureForMaxEmi(double P, double annualRatePercent, double maxEmi, int maxTenureYears){
        int maxMonths = maxTenureYears * 12;
        for(int n=1;n<=maxMonths;n++){
            double e = calculateEMI(P, annualRatePercent, n);
            if(e <= maxEmi) return new EmiResult(n, e);
        }
        return new EmiResult(null, null);
    }
}
