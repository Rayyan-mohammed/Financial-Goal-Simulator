#!/bin/bash

# Enhanced Firebase Debugging for Monthly Log Issue
echo "========================================"
echo "FIREBASE CONNECTIVITY TEST"
echo "========================================"

SDK_PATH="/mnt/NewVolume/Android/Sdk"
ADB="$SDK_PATH/platform-tools/adb"

# Test 1: Check if app is installed
echo "🔍 Checking app installation..."
APP_INSTALLED=$($ADB shell pm list packages | grep "com.example.financialgoalsimulator")
if [ -z "$APP_INSTALLED" ]; then
    echo "❌ App not installed. Installing now..."
    cd /home/zeeshan/AndroidStudioProjects/fin3
    ./gradlew assembleDebug
    $ADB install app/build/outputs/apk/debug/app-debug.apk
else
    echo "✅ App is installed: $APP_INSTALLED"
fi

# Test 2: Launch app and trigger diagnostics
echo ""
echo "🔍 Launching app to trigger Firebase diagnostics..."
$ADB shell am start -n com.example.financialgoalsimulator/.MainActivity

# Wait for app to load
sleep 3

echo ""
echo "🔍 Checking current app processes..."
$ADB shell ps | grep financialgoals || echo "App process not found"

# Test 3: Check network connectivity
echo ""
echo "🔍 Testing network connectivity from emulator..."
$ADB shell ping -c 3 8.8.8.8 > /dev/null 2>&1
if [ $? -eq 0 ]; then
    echo "✅ Internet connectivity: OK"
else
    echo "❌ Internet connectivity: FAILED"
fi

# Test 4: Check Firebase connectivity
echo ""
echo "🔍 Testing Firebase connectivity..."
$ADB shell ping -c 3 firestore.googleapis.com > /dev/null 2>&1
if [ $? -eq 0 ]; then
    echo "✅ Firebase connectivity: OK"
else
    echo "❌ Firebase connectivity: FAILED"
fi

echo ""
echo "========================================"
echo "NEXT STEPS:"
echo "1. Run: ./debug_monthly_log_issue.sh"
echo "2. In the emulator, navigate to a goal"
echo "3. Click 'Log This Month'"
echo "4. Watch for error messages in the logs"
echo "========================================"
