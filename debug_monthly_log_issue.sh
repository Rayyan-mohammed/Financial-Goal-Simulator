#!/bin/bash

# Debug Monthly Log Timeout Issue
# This script helps capture logs while reproducing the timeout

echo "========================================"
echo "MONTHLY LOG TIMEOUT DEBUGGING SCRIPT"
echo "========================================"
echo "Date: $(date)"
echo ""

# Set Android SDK path
SDK_PATH="/mnt/NewVolume/Android/Sdk"
ADB="$SDK_PATH/platform-tools/adb"

# Check if emulator is running
echo "Checking emulator status..."
DEVICES=$($ADB devices | grep "device$" | wc -l)
if [ $DEVICES -eq 0 ]; then
    echo "❌ No emulator detected. Please start the emulator first."
    exit 1
fi
echo "✅ Emulator is running"

# Clear logs and start fresh capture
echo ""
echo "Clearing existing logs..."
$ADB logcat -c

echo ""
echo "🔍 Starting log capture..."
echo "   - Filtering for: FinancialGoals, Firebase, MonthlyLog, Network, Timeout"
echo ""
echo "NOW FOLLOW THESE STEPS IN THE EMULATOR:"
echo "1. Open the Financial Goals Simulator app"
echo "2. Navigate to any goal's detail page"
echo "3. Click the 'Log This Month' button"
echo "4. Wait for the timeout to occur"
echo ""
echo "Press Ctrl+C to stop logging when done"
echo "========================================"

# Start comprehensive log capture
$ADB logcat | grep -E "(FinancialGoals|GoalDetail|Firebase|MonthlyLog|Network|Timeout|Exception|Error|com\.example\.financialgoalsimulator)" --line-buffered | while read line; do
    timestamp=$(date '+%H:%M:%S.%3N')
    echo "[$timestamp] $line"
done
