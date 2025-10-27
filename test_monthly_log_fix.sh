#!/bin/bash

# Test Monthly Log Fix
echo "========================================"
echo "TESTING MONTHLY LOG FIX"
echo "========================================"
echo "Fix Applied: Removed duplicate setId(int) method from MonthlyLog class"
echo "Issue: Firebase Firestore multiple setter overloads error"
echo ""

SDK_PATH="/mnt/NewVolume/Android/Sdk"
ADB="$SDK_PATH/platform-tools/adb"

echo "🚀 Launching app..."
$ADB shell am start -n com.example.financialgoalsimulator/.MainActivity
sleep 2

echo ""
echo "📱 TESTING INSTRUCTIONS:"
echo "1. In the emulator, navigate to any goal"
echo "2. Click 'Log This Month' button" 
echo "3. Look for SUCCESS messages instead of timeout"
echo ""
echo "✅ Expected behavior:"
echo "   - Button should complete quickly (< 3 seconds)"
echo "   - Should see 'Monthly log saved successfully'"
echo "   - No timeout errors"
echo ""
echo "❌ If still failing:"
echo "   - Check logs below for other Firebase errors"
echo "   - Verify Firebase project configuration"
echo ""

echo "🔍 Monitoring logs (Press Ctrl+C to stop)..."
echo "========================================"

# Monitor specific success/failure patterns
$ADB logcat | grep -E "(Monthly log saved successfully|TIMEOUT|onSuccess|onFailure|Exception|Error)" --line-buffered | while read line; do
    timestamp=$(date '+%H:%M:%S')
    echo "[$timestamp] $line"
done
