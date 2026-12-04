package edu.lakshaned.presencemeapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class LecturerDashboardActivity extends AppCompatActivity {

    private Button btnGenerateNewQR, btnViewQRHistory, btnLogout;
    private TextView tvWelcome, tvLecturerName, tvLecturerId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_lecturer_dashboard);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (v, insets) -> insets
        );

        // Initialize TextViews
        tvWelcome = findViewById(R.id.tvWelcome);
        tvLecturerName = findViewById(R.id.tvLecturerName);
        tvLecturerId = findViewById(R.id.tvLecturerId);

        // Get logged-in lecturer details
        SharedPreferences preferences =
                getSharedPreferences("PresentMePrefs", MODE_PRIVATE);

        String firstName = preferences.getString("firstName", "");
        String lastName = preferences.getString("lastName", "");
        String lecturerId = preferences.getString("userId", "");

        // Display lecturer details
        tvWelcome.setText("Welcome, Lecturer!");

        String fullName = (firstName + " " + lastName).trim();

        tvLecturerName.setText(
                fullName.isEmpty() ? "Lecturer Name" : fullName
        );

        tvLecturerId.setText("Lecturer ID: " + lecturerId);

        // Initialize Buttons
        btnGenerateNewQR = findViewById(R.id.btnGenerateNewQR);
        btnViewQRHistory = findViewById(R.id.btnViewQRHistory);
        btnLogout = findViewById(R.id.btnLogout);

        // Generate New QR
        btnGenerateNewQR.setOnClickListener(v -> {
            Intent intent = new Intent(
                    LecturerDashboardActivity.this,
                    CreateNewQrActivity.class
            );
            startActivity(intent);
        });

        // View QR History
        btnViewQRHistory.setOnClickListener(v -> {
            Intent intent = new Intent(
                    LecturerDashboardActivity.this,
                    QrHistoryActivity.class
            );
            startActivity(intent);
        });

        // Logout
        btnLogout.setOnClickListener(v -> {
            // Clear saved login details
            preferences.edit().clear().apply();

            Intent intent = new Intent(
                    LecturerDashboardActivity.this,
                    MainActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
        });
    }
}