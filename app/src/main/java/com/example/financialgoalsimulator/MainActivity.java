package com.example.financialgoalsimulator;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.financialgoalsimulator.databinding.ActivityMainBinding;
import com.example.financialgoalsimulator.repository.FirebaseRepository;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private GoalsAdapter adapter;
    private FirebaseAuth auth;
    private FirebaseRepository repository;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize Firebase
        auth = FirebaseAuth.getInstance();
        repository = new FirebaseRepository();
        
        // Check if user is logged in
        currentUser = auth.getCurrentUser();
        if (currentUser == null) {
            // User not logged in, redirect to login
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setupUI();
        observeViewModel();
        loadGoals();
    }

    private void setupUI() {
        // Setup toolbar
        setSupportActionBar(binding.toolbar);
        
        // Display welcome message with user's email or display name
        String displayName = currentUser.getDisplayName();
        String welcomeText = "Welcome back, " + 
            (displayName != null && !displayName.isEmpty() ? displayName : currentUser.getEmail()) + "!";
        binding.tvWelcome.setText(welcomeText);

        // Setup RecyclerView
        adapter = new GoalsAdapter(new ArrayList<>(), goal -> {
            Intent intent = new Intent(MainActivity.this, GoalDetailActivity.class);
            intent.putExtra("goalId", goal.getId());
            startActivity(intent);
        });
        binding.rvGoals.setLayoutManager(new LinearLayoutManager(this));
        binding.rvGoals.setAdapter(adapter);

        // Setup FAB click listener
        binding.btnCreateGoal.setOnClickListener(v -> {
            startActivity(new Intent(this, CreateGoalActivity.class));
        });
    }

    private void observeViewModel() {
        // Observe goals from Firebase
        repository.getGoalsLiveData().observe(this, goals -> {
            if (goals != null) {
                adapter.setGoals(goals);
                // Show/hide empty state
                if (goals.isEmpty()) {
                    binding.layoutEmptyState.setVisibility(View.VISIBLE);
                    binding.rvGoals.setVisibility(View.GONE);
                } else {
                    binding.layoutEmptyState.setVisibility(View.GONE);
                    binding.rvGoals.setVisibility(View.VISIBLE);
                }
            }
        });

        // Observe errors from Firebase
        repository.getErrorLiveData().observe(this, error -> {
            if (error != null) {
                Snackbar.make(binding.getRoot(), error, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadGoals();
    }

    private void loadGoals() {
        // Validate Firebase configuration
        repository.validateFirebaseConfiguration();
        // Test Firebase connection
        repository.testFirebaseConnection();
        // Load goals
        repository.loadGoals();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_logout) {
            logout();
            return true;
        } else if (id == R.id.action_dashboard) {
            Intent intent = new Intent(this, FinancialDashboardActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_backup) {
            Intent intent = new Intent(this, BackupSettingsActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_profile) {
            // TODO: Implement profile screen
            Snackbar.make(binding.getRoot(), "Profile coming soon!", Snackbar.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void logout() {
        // Firebase logout
        auth.signOut();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
