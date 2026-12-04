package edu.lakshaned.presencemeapp;

import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.widget.ArrayAdapter;
import android.widget.Spinner;

import android.app.TimePickerDialog;
import android.widget.Button;
import android.widget.Toast;
import java.util.Calendar;
import java.util.Locale;
import android.util.Log;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.widget.ImageView;
import android.graphics.Bitmap;

public class CreateNewQrActivity extends AppCompatActivity {

    private Button btnStartTime, btnEndTime, btnQrExpiry;

    private Spinner spinnerBatch;
    private Spinner spinnerAcademicYear;
    private Spinner spinnerSemester;

    private String authToken;
    private String startTime;
    private String endTime;
    private String qrExpiryTime;

    private final ExecutorService executorService =
            Executors.newSingleThreadExecutor();

    private static final String BASE_URL =
            "http://192.168.1.3:8080";

    private String lecturerCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_create_new_qr);

        spinnerBatch = findViewById(R.id.spinnerBatch);
        spinnerAcademicYear = findViewById(R.id.spinnerAcademicYear);
        spinnerSemester = findViewById(R.id.spinnerSemester);

        loadBatches();
        loadAcademicYears();

        spinnerAcademicYear.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            android.view.View view,
                            int position,
                            long id
                    ) {
                        String selectedYear = parent.getItemAtPosition(position).toString();
                        loadSemesters(selectedYear);
                    }

                    @Override
                    public void onNothingSelected(android.widget.AdapterView<?> parent) {
                    }
                }
        );


        // Get logged-in user details
        SharedPreferences preferences =
                getSharedPreferences("PresentMePrefs", MODE_PRIVATE);

        String userId = preferences.getString("userId", null);
        String role = preferences.getString("role", null);
        authToken = preferences.getString("token", null);

        String firstName = preferences.getString("firstName", null);
        String lastName = preferences.getString("lastName", null);

        if (userId != null && "LECTURER".equals(role)) {

            executorService.execute(() -> getLecturerCode(userId));

        } else {

            Toast.makeText(
                    this,
                    "Lecturer information not found",
                    Toast.LENGTH_SHORT
            ).show();
        }

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );

        btnStartTime = findViewById(R.id.btnStartTime);
        btnEndTime = findViewById(R.id.btnEndTime);
        btnQrExpiry = findViewById(R.id.btnQrExpiry);
        Button btnGenerateQR = findViewById(R.id.btnGenerateQR);
        ImageView ivQrCode = findViewById(R.id.ivQrCode);

        btnStartTime.setOnClickListener(v -> showTimePicker(btnStartTime, 1));

        btnEndTime.setOnClickListener(v -> showTimePicker(btnEndTime, 2));

        btnQrExpiry.setOnClickListener(v -> showTimePicker(btnQrExpiry, 3));

        btnGenerateQR.setOnClickListener(v -> {
            Toast.makeText(this, "Generate QR clicked", Toast.LENGTH_SHORT).show();
        });

    }

    private void loadSemesters(String academicYear) {

        executorService.execute(() -> {

            HttpURLConnection connection = null;

            try {
                String encodedYear = java.net.URLEncoder.encode(
                        academicYear, "UTF-8"
                );

                URL url = new URL(
                        BASE_URL + "/api/lecturers/me/semesters?academicYear=" + encodedYear
                );

                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setRequestProperty("Authorization", "Bearer " + authToken);
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                int responseCode = connection.getResponseCode();

                if (responseCode == HttpURLConnection.HTTP_OK) {

                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(connection.getInputStream())
                    );

                    StringBuilder response = new StringBuilder();
                    String line;

                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }

                    reader.close();

                    org.json.JSONArray semesters =
                            new org.json.JSONArray(response.toString());

                    java.util.ArrayList<String> semesterList =
                            new java.util.ArrayList<>();

                    for (int i = 0; i < semesters.length(); i++) {
                        semesterList.add("Semester " + semesters.getInt(i));
                    }

                    runOnUiThread(() -> {

                        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                this,
                                android.R.layout.simple_spinner_item,
                                semesterList
                        );

                        adapter.setDropDownViewResource(
                                android.R.layout.simple_spinner_dropdown_item
                        );

                        spinnerSemester.setAdapter(adapter);
                    });

                } else {
                    Log.e("SEMESTER_API", "Response Code: " + responseCode);
                }

            } catch (Exception e) {
                Log.e("SEMESTER_API", "Error: " + e.getMessage());

            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }
    private void loadAcademicYears() {

        executorService.execute(() -> {

            HttpURLConnection connection = null;

            try {
                URL url = new URL(BASE_URL + "/api/lecturers/me/academic-years");

                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setRequestProperty("Authorization", "Bearer " + authToken);
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                int responseCode = connection.getResponseCode();

                if (responseCode == HttpURLConnection.HTTP_OK) {

                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(connection.getInputStream())
                    );

                    StringBuilder response = new StringBuilder();
                    String line;

                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }

                    reader.close();

                    org.json.JSONArray years =
                            new org.json.JSONArray(response.toString());

                    java.util.ArrayList<String> yearList =
                            new java.util.ArrayList<>();

                    for (int i = 0; i < years.length(); i++) {
                        yearList.add(years.getString(i));
                    }

                    runOnUiThread(() -> {

                        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                this,
                                android.R.layout.simple_spinner_item,
                                yearList
                        );

                        adapter.setDropDownViewResource(
                                android.R.layout.simple_spinner_dropdown_item
                        );

                        spinnerAcademicYear.setAdapter(adapter);
                    });

                } else {
                    Log.e("ACADEMIC_YEAR_API", "Response Code: " + responseCode);
                }

            } catch (Exception e) {
                Log.e("ACADEMIC_YEAR_API", "Error: " + e.getMessage());

            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }


    private void getLecturerCode(String userId) {

        HttpURLConnection connection = null;

        try {

            URL url = new URL(
                    BASE_URL + "/api/lecturers/me"
            );

            connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("GET");
            connection.setRequestMethod("GET");
            connection.setRequestProperty(
                    "Authorization",
                    "Bearer " + authToken
            );
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(10000);

            int responseCode = connection.getResponseCode();

            if (responseCode == HttpURLConnection.HTTP_OK) {

                InputStream inputStream = connection.getInputStream();

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(inputStream)
                );

                StringBuilder response = new StringBuilder();

                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();

                JSONObject jsonResponse =
                        new JSONObject(response.toString());

                lecturerCode = jsonResponse.optString("lecturerCode");

                Log.d("LECTURER_API", "Lecturer Code: " + lecturerCode);

            } else {

                Log.e("LECTURER_API", "Response Code: " + responseCode);

            }

        } catch (Exception e) {

            Log.e("LECTURER_API", "Error: " + e.getMessage());

        } finally {

            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private void loadBatches() {

        executorService.execute(() -> {

            HttpURLConnection connection = null;

            try {
                URL url = new URL(BASE_URL + "/api/lecturers/me/batches");

                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setRequestProperty("Authorization", "Bearer " + authToken);
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                int responseCode = connection.getResponseCode();

                if (responseCode == HttpURLConnection.HTTP_OK) {

                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(connection.getInputStream())
                    );

                    StringBuilder response = new StringBuilder();
                    String line;

                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }

                    reader.close();

                    org.json.JSONArray batches = new org.json.JSONArray(response.toString());

                    java.util.ArrayList<String> batchList = new java.util.ArrayList<>();

                    for (int i = 0; i < batches.length(); i++) {
                        JSONObject batch = batches.getJSONObject(i);
                        batchList.add(batch.getString("batchId"));
                    }

                    runOnUiThread(() -> {

                        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                this,
                                android.R.layout.simple_spinner_item,
                                batchList
                        );

                        adapter.setDropDownViewResource(
                                android.R.layout.simple_spinner_dropdown_item
                        );

                        spinnerBatch.setAdapter(adapter);
                    });

                } else {
                    Log.e("BATCH_API", "Response Code: " + responseCode);
                }

            } catch (Exception e) {
                Log.e("BATCH_API", "Error: " + e.getMessage());

            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }
    private void showTimePicker(Button button, int type) {

        Calendar calendar = Calendar.getInstance();

        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, selectedHour, selectedMinute) -> {

                    String formattedTime = String.format(
                            Locale.getDefault(),
                            "%02d:%02d %s",
                            (selectedHour % 12 == 0) ? 12 : selectedHour % 12,
                            selectedMinute,
                            selectedHour >= 12 ? "PM" : "AM"
                    );

                    button.setText(formattedTime);

                    String time24 = String.format(
                            Locale.getDefault(),
                            "%02d:%02d",
                            selectedHour,
                            selectedMinute
                    );

                    if (type == 1) {
                        startTime = time24;
                    } else if (type == 2) {
                        endTime = time24;
                    } else {
                        qrExpiryTime = time24;
                    }

                },
                hour,
                minute,
                false
        );

        timePickerDialog.show();
    }
}