# Financial Goal Simulator

An Android app that helps you plan, simulate, and track your financial goals. Create targets (like saving for a car or education), estimate contributions, visualize progress with charts, calculate EMIs, and keep your data safely backed up with Firebase.

> App ID: `com.example.financialgoalsimulator`

## ✨ Features

- Secure authentication (Firebase Auth)
- Create and manage financial goals (amount, timeline, status)
- Monthly logs to track contributions and progress
- EMI calculator for loans with results summary
- Visual dashboards and charts (MPAndroidChart)
- Cloud backup and restore (Firebase Storage + JSON via Gson)
- Real-time sync and data persistence (Firebase Firestore)
- Crash reporting and analytics (Firebase Crashlytics & Analytics)
- Modern Android patterns: ViewModel + LiveData, DataBinding & ViewBinding, Navigation

## 🧱 Tech Stack

- Android (minSdk 23, targetSdk 34), Java 17
- AndroidX: AppCompat, Material, ConstraintLayout, Navigation
- Architecture: MVVM with Repository pattern
- Firebase BoM: Analytics, Auth, Firestore, Storage, Crashlytics
- Charts: MPAndroidChart
- JSON: Gson
- Gradle Plugin 8.0.2, Android Gradle with Java 17 desugaring

## 📁 Project Structure

```
app/
  src/main/
    AndroidManifest.xml
    java/com/example/financialgoalsimulator/
      MainActivity.java
      LoginActivity.java
      SignupActivity.java
      FinancialDashboardActivity.java
      CreateGoalActivity.java
      GoalDetailActivity.java
      BackupSettingsActivity.java
      EmiCalculator.java
      EmiResult.java
      firebase/
        FirebaseAuthHelper.java
        FirestoreHelper.java
      repository/
        FirebaseRepository.java
        GoalRepository.java
      viewmodel/
        MainViewModel.java
        CreateGoalViewModel.java
        GoalDetailViewModel.java
      utils/
        AdvancedFinancialCalculator.java
        BackupRestoreManager.java
        ChartHelper.java
      models & DAOs
        Goal.java
        GoalDao.java
        MonthlyLog.java
        MonthlyLogDao.java
        User.java
    res/... (layouts, drawables, strings)
```

## 🚀 Getting Started

### Prerequisites
- Android Studio (Giraffe or newer) with JDK 17
- Android SDK 34 installed
- A Firebase project with the following enabled:
  - Authentication (Email/Password)
  - Firestore Database
  - Cloud Storage
  - Crashlytics & Analytics

### Firebase setup
1. In the Firebase Console, add an Android app with package name `com.example.financialgoalsimulator`.
2. Download the `google-services.json` and place it in `app/`.
3. In Firebase Console:
   - Enable Email/Password provider under Authentication.
   - Create a Firestore database (production or test as you prefer).
   - Enable Cloud Storage.
   - Enable Crashlytics and run the app once to start seeing data.
4. Optional (rules and indexes): this repo includes `firestore.rules` and `firestore.indexes.json` at the root if you want to manage them via Firebase CLI.

Note: Do not commit sensitive project credentials. If you prefer, keep `google-services.json` out of version control and use the included `google-services.json.template` as a reference.

### Build & Run
1. Open the project in Android Studio.
2. Let Gradle sync. If you see a JDK error, ensure Studio is using JDK 17.
3. Connect a device or start an emulator (Android 6.0+).
4. Run the `app` configuration.

## 🧭 App Walkthrough

1. Sign up / log in with email and password.
2. Create a financial goal (target amount, deadline, expected monthly contribution).
3. Use the dashboard to view progress and insights; charts show trends and trajectory.
4. Log monthly contributions via Monthly Logs and see your completion percentage update.
5. Use the EMI calculator to estimate loan repayments and plan affordability.
6. Back up your data to Firebase Storage from Backup Settings (and restore when needed).

## 🧩 Key Modules

- Authentication: `firebase/FirebaseAuthHelper.java`
- Data: `firebase/FirestoreHelper.java`, `repository/GoalRepository.java`
- UI Screens: `MainActivity`, `LoginActivity`, `SignupActivity`, `FinancialDashboardActivity`, `CreateGoalActivity`, `GoalDetailActivity`, `BackupSettingsActivity`
- ViewModels: `MainViewModel`, `CreateGoalViewModel`, `GoalDetailViewModel`
- Utilities: `AdvancedFinancialCalculator`, `ChartHelper`, `BackupRestoreManager`
- Models: `Goal`, `MonthlyLog`, `User` (+ simple DAOs for app-side persistence)

## 🔐 Security & Privacy
- Never share API keys or service account credentials in the repo.
- Review and configure Firestore & Storage security rules before going to production.
- Crashlytics data may include device metadata; ensure you have user consent where required.

## 🧪 Troubleshooting
- Gradle sync fails with JDK error: set Android Studio JDK to 17.
- Firebase init issues: confirm `google-services.json` exists in `app/` and package name matches.
- No charts visible: ensure sample data/goals exist and permissions granted for network.
- Crashlytics not reporting: run a debug build once, then a release or explicitly enable crash collection.

## 📚 Developer Docs in Repo
- BUTTON_STUCK_FIX_REPORT.md, MONTHLY_LOG_DEBUG_GUIDE.md, FIREBASE_* guides, TIMEOUT_TROUBLESHOOTING_GUIDE.md and more are included for incident history and operational notes.

## 📄 License
No license specified. If you plan to make this open-source, consider adding a LICENSE file (MIT/Apache-2.0).

## 🙏 Acknowledgements
- [Firebase](https://firebase.google.com/)
- [MPAndroidChart](https://github.com/PhilJay/MPAndroidChart)
- AndroidX & Jetpack libraries
