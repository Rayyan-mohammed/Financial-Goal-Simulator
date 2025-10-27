package com.example.financialgoalsimulator.utils;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.example.financialgoalsimulator.Goal;
import com.example.financialgoalsimulator.MonthlyLog;
import android.content.Context;
import android.graphics.Color;
import androidx.core.content.ContextCompat;
import com.example.financialgoalsimulator.R;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ChartHelper {

    public static void setupProgressChart(LineChart chart, Goal goal, List<MonthlyLog> monthlyLogs, Context context) {
        // Prepare data entries
        List<Entry> entries = new ArrayList<>();
        
        // Add starting point
        entries.add(new Entry(0f, 0f));
        
        // Add monthly progress
        double cumulativeSavings = 0;
        for (int i = 0; i < monthlyLogs.size(); i++) {
            cumulativeSavings += monthlyLogs.get(i).getSaved();
            entries.add(new Entry(i + 1, (float) cumulativeSavings));
        }
        
        // Add target line data
        List<Entry> targetEntries = new ArrayList<>();
        int totalMonths = goal.getInitialEstimatedMonths();
        for (int i = 0; i <= totalMonths; i++) {
            double targetAmount = i * goal.getMonthlyTarget();
            targetEntries.add(new Entry(i, (float) targetAmount));
        }

        // Create datasets
        LineDataSet actualDataSet = new LineDataSet(entries, "Actual Savings");
        actualDataSet.setColor(ContextCompat.getColor(context, R.color.md_theme_primary));
        actualDataSet.setCircleColor(ContextCompat.getColor(context, R.color.md_theme_primary));
        actualDataSet.setLineWidth(3f);
        actualDataSet.setCircleRadius(5f);
        actualDataSet.setDrawValues(false);
        actualDataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);

        LineDataSet targetDataSet = new LineDataSet(targetEntries, "Target Savings");
        targetDataSet.setColor(ContextCompat.getColor(context, R.color.md_theme_outline));
        targetDataSet.setLineWidth(2f);
        targetDataSet.enableDashedLine(10f, 5f, 0f);
        targetDataSet.setDrawCircles(false);
        targetDataSet.setDrawValues(false);

        // Combine datasets
        LineData lineData = new LineData(actualDataSet, targetDataSet);
        
        // Format chart
        chart.setData(lineData);
        chart.getDescription().setEnabled(false);
        chart.setTouchEnabled(true);
        chart.setDragEnabled(true);
        chart.setScaleEnabled(true);
        chart.setPinchZoom(true);
        
        // Format X axis
        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return "Month " + (int) value;
            }
        });

        // Format Y axis
        YAxis leftAxis = chart.getAxisLeft();
        leftAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
                return formatter.format(value);
            }
        });
        
        YAxis rightAxis = chart.getAxisRight();
        rightAxis.setEnabled(false);

        // Legend
        Legend legend = chart.getLegend();
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.TOP);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        
        chart.animateX(1000);
        chart.invalidate();
    }

    public static void setupGoalDistributionChart(PieChart chart, List<Goal> goals, Context context) {
        List<PieEntry> entries = new ArrayList<>();
        
        for (Goal goal : goals) {
            double progress = 0;
            if (goal.getDownPaymentTarget() > 0) {
                progress = (goal.getCurrentSaved() / goal.getDownPaymentTarget()) * 100;
            }
            entries.add(new PieEntry((float) progress, goal.getName()));
        }

        PieDataSet dataSet = new PieDataSet(entries, "Goals Progress");
        
        // Set colors
        List<Integer> colors = new ArrayList<>();
        colors.add(ContextCompat.getColor(context, R.color.md_theme_primary));
        colors.add(ContextCompat.getColor(context, R.color.md_theme_secondary));
        colors.add(ContextCompat.getColor(context, R.color.md_theme_tertiary));
        colors.add(ContextCompat.getColor(context, R.color.success_green));
        colors.add(ContextCompat.getColor(context, R.color.warning_orange));
        dataSet.setColors(colors);

        dataSet.setValueTextSize(12f);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.format("%.0f%%", value);
            }
        });

        PieData pieData = new PieData(dataSet);
        chart.setData(pieData);
        
        // Format chart
        chart.getDescription().setEnabled(false);
        chart.setDrawHoleEnabled(true);
        chart.setHoleRadius(30f);
        chart.setTransparentCircleRadius(35f);
        chart.setRotationEnabled(true);
        chart.setHighlightPerTapEnabled(true);

        // Legend
        Legend legend = chart.getLegend();
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        legend.setDrawInside(false);

        chart.animateY(1000);
        chart.invalidate();
    }

    public static void setupMonthlyProgressChart(LineChart chart, Goal goal, List<MonthlyLog> monthlyLogs, Context context) {
        List<Entry> monthlyEntries = new ArrayList<>();
        
        for (int i = 0; i < monthlyLogs.size(); i++) {
            MonthlyLog log = monthlyLogs.get(i);
            monthlyEntries.add(new Entry(i + 1, (float) log.getSaved()));
        }

        // Add target line
        List<Entry> targetEntries = new ArrayList<>();
        for (int i = 1; i <= monthlyLogs.size(); i++) {
            targetEntries.add(new Entry(i, (float) goal.getMonthlyTarget()));
        }

        LineDataSet monthlyDataSet = new LineDataSet(monthlyEntries, "Monthly Savings");
        monthlyDataSet.setColor(ContextCompat.getColor(context, R.color.success_green));
        monthlyDataSet.setCircleColor(ContextCompat.getColor(context, R.color.success_green));
        monthlyDataSet.setLineWidth(3f);
        monthlyDataSet.setCircleRadius(6f);
        monthlyDataSet.setDrawValues(true);
        monthlyDataSet.setValueTextSize(10f);
        monthlyDataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);

        LineDataSet targetDataSet = new LineDataSet(targetEntries, "Monthly Target");
        targetDataSet.setColor(ContextCompat.getColor(context, R.color.warning_orange));
        targetDataSet.setLineWidth(2f);
        targetDataSet.enableDashedLine(8f, 5f, 0f);
        targetDataSet.setDrawCircles(false);
        targetDataSet.setDrawValues(false);

        LineData lineData = new LineData(monthlyDataSet, targetDataSet);
        chart.setData(lineData);
        
        setupBasicLineChart(chart);
        chart.invalidate();
    }

    private static void setupBasicLineChart(LineChart chart) {
        chart.getDescription().setEnabled(false);
        chart.setTouchEnabled(true);
        chart.setDragEnabled(true);
        chart.setScaleEnabled(false);
        chart.setPinchZoom(false);

        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        
        YAxis rightAxis = chart.getAxisRight();
        rightAxis.setEnabled(false);

        Legend legend = chart.getLegend();
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.TOP);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        
        chart.animateX(800);
    }
}
