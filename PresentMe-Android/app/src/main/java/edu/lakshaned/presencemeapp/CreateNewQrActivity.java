package edu.lakshaned.presencemeapp;

import android.app.TimePickerDialog;
import android.content.ContentValues;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import android.net.Uri;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;

import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

import java.nio.charset.StandardCharsets;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class CreateNewQrActivity extends AppCompatActivity {

    private static final String TAG = "CREATE_QR";

    private static final String BASE_URL = ApiConfig.BASE_URL;// "http://172.27.88.109:8080";
//            "http://192.168.1.3:8080";

    // SPINNERS
    private Spinner spinnerBatch;
    private Spinner spinnerAcademicYear;
    private Spinner spinnerSemester;
    private Spinner spinnerDegree;
    private Spinner spinnerSubject;

    // BUTTONS
    private Button btnStartTime;
    private Button btnEndTime;
    private Button btnQrExpiry;
    private Button btnGenerateQR;
    private Button btnDownloadQR;

    // QR IMAGE
    private ImageView ivQrCode;

    private Bitmap generatedQrBitmap;

    // AUTHENTICATION
    private String authToken;
    private String lecturerCode;

    // TIME VALUES
    private String startTime;
    private String endTime;
    private String qrExpiryTime;

    private final ExecutorService executorService =
            Executors.newSingleThreadExecutor();

    // DATA LISTS
    private final ArrayList<BatchItem> batchList =
            new ArrayList<>();

    private final ArrayList<DegreeItem> degreeList =
            new ArrayList<>();

    private final ArrayList<SubjectItem> subjectList =
            new ArrayList<>();

    private boolean loadingSemesters = false;


    // =========================================================
    // ON CREATE
    // =========================================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_create_new_qr);

        initializeViews();
        initializeTimeButtons();
        initializeWindowInsets();

        SharedPreferences preferences =
                getSharedPreferences("PresentMePrefs", MODE_PRIVATE);

        authToken = preferences.getString("token", null);

        String userId =
                preferences.getString("userId", null);

        String role =
                preferences.getString("role", null);

        if (authToken == null ||
                userId == null ||
                !"LECTURER".equals(role)) {

            Toast.makeText(
                    this,
                    "Lecturer login information not found",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        initializeSpinnerListeners();

        loadInitialData();

        btnGenerateQR.setOnClickListener(
                v -> generateQRCodeSession()
        );

        btnDownloadQR.setOnClickListener(
                v -> downloadQRCode()
        );
    }


    // =========================================================
    // INITIALIZE VIEWS
    // =========================================================

    private void initializeViews() {

        spinnerBatch = findViewById(R.id.spinnerBatch);
        spinnerAcademicYear = findViewById(R.id.spinnerAcademicYear);
        spinnerSemester = findViewById(R.id.spinnerSemester);
        spinnerDegree = findViewById(R.id.spinnerDegree);
        spinnerSubject = findViewById(R.id.spinnerSubject);

        btnStartTime = findViewById(R.id.btnStartTime);
        btnEndTime = findViewById(R.id.btnEndTime);
        btnQrExpiry = findViewById(R.id.btnQrExpiry);

        btnGenerateQR = findViewById(R.id.btnGenerateQR);
        btnDownloadQR = findViewById(R.id.btnDownloadQR);

        ivQrCode = findViewById(R.id.ivQrCode);

        btnDownloadQR.setVisibility(View.GONE);
    }


    // =========================================================
    // WINDOW INSETS
    // =========================================================

    private void initializeWindowInsets() {

        View mainView = findViewById(R.id.main);

        if (mainView != null) {

            ViewCompat.setOnApplyWindowInsetsListener(
                    mainView,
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
        }
    }


    // =========================================================
    // TIME BUTTONS
    // =========================================================

    private void initializeTimeButtons() {

        btnStartTime.setOnClickListener(
                v -> showTimePicker(btnStartTime, 1)
        );

        btnEndTime.setOnClickListener(
                v -> showTimePicker(btnEndTime, 2)
        );

        btnQrExpiry.setOnClickListener(
                v -> showTimePicker(btnQrExpiry, 3)
        );
    }


    // =========================================================
    // SPINNER LISTENERS
    // =========================================================

    private void initializeSpinnerListeners() {

        spinnerAcademicYear.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id
                    ) {

                        if (position >= 0) {

                            String year =
                                    parent.getItemAtPosition(position).toString();

                            loadSemesters(year);
                        }
                    }

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent
                    ) {
                    }
                }
        );


        spinnerSemester.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id
                    ) {

                        loadSubjects();
                    }

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent
                    ) {
                    }
                }
        );


        spinnerDegree.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id
                    ) {

                        loadSubjects();
                    }

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent
                    ) {
                    }
                }
        );
    }


    // =========================================================
    // LOAD INITIAL DATA
    // =========================================================

    private void loadInitialData() {

        executorService.execute(() -> {

            getLecturerCode();

            runOnUiThread(() -> {

                if (lecturerCode == null ||
                        lecturerCode.isEmpty()) {

                    showToast(
                            "Unable to load lecturer information"
                    );

                    return;
                }

                loadBatches();
                loadAcademicYears();
                loadDegrees();
            });
        });
    }


    // =========================================================
    // COMMON GET REQUEST
    // =========================================================

    private String makeGetRequest(String endpoint)
            throws Exception {

        URL url = new URL(BASE_URL + endpoint);

        HttpURLConnection connection =
                (HttpURLConnection) url.openConnection();

        try {

            connection.setRequestMethod("GET");

            connection.setRequestProperty(
                    "Authorization",
                    "Bearer " + authToken
            );

            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);

            int responseCode = connection.getResponseCode();

            InputStream inputStream =
                    responseCode >= 200 && responseCode < 300
                            ? connection.getInputStream()
                            : connection.getErrorStream();

            String response = readResponse(inputStream);

            if (responseCode != HttpURLConnection.HTTP_OK) {

                throw new Exception(
                        "HTTP " + responseCode + ": " + response
                );
            }

            return response;

        } finally {

            connection.disconnect();
        }
    }


    // =========================================================
    // READ RESPONSE
    // =========================================================

    private String readResponse(InputStream inputStream)
            throws Exception {

        if (inputStream == null) {
            return "";
        }

        BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        inputStream,
                        StandardCharsets.UTF_8
                )
        );

        StringBuilder response = new StringBuilder();

        String line;

        while ((line = reader.readLine()) != null) {

            response.append(line);
        }

        reader.close();

        return response.toString();
    }


    // =========================================================
    // LECTURER INFORMATION
    // =========================================================

    private void getLecturerCode() {

        try {

            String response = makeGetRequest(
                    "/api/lecturers/me"
            );

            JSONObject json = new JSONObject(response);

            lecturerCode = json.optString(
                    "lecturerCode",
                    null
            );

            Log.d(TAG, "Lecturer Code: " + lecturerCode);

        } catch (Exception e) {

            Log.e(TAG, "Lecturer API Error", e);
        }
    }


    // =========================================================
    // LOAD BATCHES
    // =========================================================

    private void loadBatches() {

        executorService.execute(() -> {

            try {

                String response = makeGetRequest(
                        "/api/lecturers/me/batches"
                );

                JSONArray batches = new JSONArray(response);

                ArrayList<BatchItem> items =
                        new ArrayList<>();

                ArrayList<String> names =
                        new ArrayList<>();

                for (int i = 0; i < batches.length(); i++) {

                    JSONObject object =
                            batches.getJSONObject(i);

                    String batchId =
                            object.optString("batchId", "");

                    if (!batchId.isEmpty()) {

                        items.add(new BatchItem(batchId));

                        names.add(batchId);
                    }
                }

                runOnUiThread(() -> {

                    batchList.clear();
                    batchList.addAll(items);

                    ArrayAdapter<String> adapter =
                            createSpinnerAdapter(names);

                    spinnerBatch.setAdapter(adapter);
                });

            } catch (Exception e) {

                Log.e(TAG, "Batch API Error", e);

                showToast("Unable to load batches");
            }
        });
    }


    // =========================================================
    // LOAD ACADEMIC YEARS
    // =========================================================

    private void loadAcademicYears() {

        executorService.execute(() -> {

            try {

                String response = makeGetRequest(
                        "/api/lecturers/me/academic-years"
                );

                JSONArray years = new JSONArray(response);

                ArrayList<String> yearList =
                        new ArrayList<>();

                for (int i = 0; i < years.length(); i++) {

                    yearList.add(years.getString(i));
                }

                runOnUiThread(() -> {

                    ArrayAdapter<String> adapter =
                            createSpinnerAdapter(yearList);

                    spinnerAcademicYear.setAdapter(adapter);
                });

            } catch (Exception e) {

                Log.e(TAG, "Academic Year API Error", e);

                showToast("Unable to load academic years");
            }
        });
    }


    // =========================================================
    // LOAD SEMESTERS
    // =========================================================

    private void loadSemesters(String academicYear) {

        if (academicYear == null ||
                academicYear.isEmpty()) {

            return;
        }

        if (loadingSemesters) {
            return;
        }

        loadingSemesters = true;

        executorService.execute(() -> {

            try {

                String encodedYear = URLEncoder.encode(
                        academicYear,
                        "UTF-8"
                );

                String response = makeGetRequest(
                        "/api/lecturers/me/semesters?academicYear="
                                + encodedYear
                );

                JSONArray semesters = new JSONArray(response);

                ArrayList<String> semesterList =
                        new ArrayList<>();

                for (int i = 0; i < semesters.length(); i++) {

                    semesterList.add(
                            "Semester " + semesters.getInt(i)
                    );
                }

                runOnUiThread(() -> {

                    ArrayAdapter<String> adapter =
                            createSpinnerAdapter(semesterList);

                    spinnerSemester.setAdapter(adapter);

                    loadingSemesters = false;
                });

            } catch (Exception e) {

                Log.e(TAG, "Semester API Error", e);

                runOnUiThread(() -> {

                    loadingSemesters = false;
                });

                showToast("Unable to load semesters");
            }
        });
    }


    // =========================================================
    // LOAD DEGREES
    // =========================================================

    private void loadDegrees() {

        executorService.execute(() -> {

            try {

                String response = makeGetRequest(
                        "/api/lecturers/me/degrees"
                );

                JSONArray degrees = new JSONArray(response);

                ArrayList<DegreeItem> items =
                        new ArrayList<>();

                ArrayList<String> names =
                        new ArrayList<>();

                for (int i = 0; i < degrees.length(); i++) {

                    JSONObject object =
                            degrees.getJSONObject(i);

                    String degreeCode =
                            object.optString("degreeCode", "");

                    String degreeName =
                            object.optString("degreeName", "");

                    if (!degreeCode.isEmpty()) {

                        items.add(
                                new DegreeItem(
                                        degreeCode,
                                        degreeName
                                )
                        );

                        names.add(degreeName);
                    }
                }

                runOnUiThread(() -> {

                    degreeList.clear();
                    degreeList.addAll(items);

                    ArrayAdapter<String> adapter =
                            createSpinnerAdapter(names);

                    spinnerDegree.setAdapter(adapter);
                });

            } catch (Exception e) {

                Log.e(TAG, "Degree API Error", e);

                showToast("Unable to load degrees");
            }
        });
    }


    // =========================================================
    // LOAD SUBJECTS
    // =========================================================

    private void loadSubjects() {

        if (spinnerAcademicYear.getSelectedItem() == null ||
                spinnerSemester.getSelectedItem() == null ||
                spinnerDegree.getSelectedItemPosition() < 0 ||
                spinnerDegree.getSelectedItemPosition() >=
                        degreeList.size()) {

            return;
        }

        String academicYear =
                spinnerAcademicYear.getSelectedItem().toString();

        String semesterText =
                spinnerSemester.getSelectedItem().toString();

        String degreeCode =
                degreeList.get(
                        spinnerDegree.getSelectedItemPosition()
                ).degreeCode;

        try {

            int semesterNo = Integer.parseInt(
                    semesterText.replace("Semester ", "")
            );

            executorService.execute(() -> {

                try {

                    String encodedYear = URLEncoder.encode(
                            academicYear,
                            "UTF-8"
                    );

                    String encodedDegree = URLEncoder.encode(
                            degreeCode,
                            "UTF-8"
                    );

                    String endpoint =
                            "/api/lecturers/me/subjects"
                                    + "?academicYear=" + encodedYear
                                    + "&semesterNo=" + semesterNo
                                    + "&degreeCode=" + encodedDegree;

                    String response = makeGetRequest(endpoint);

                    JSONArray subjects = new JSONArray(response);

                    ArrayList<SubjectItem> items =
                            new ArrayList<>();

                    ArrayList<String> names =
                            new ArrayList<>();

                    for (int i = 0; i < subjects.length(); i++) {

                        JSONObject object =
                                subjects.getJSONObject(i);

                        String subjectCode =
                                object.optString("subjectCode", "");

                        String subjectName =
                                object.optString("subjectName", "");

                        if (!subjectCode.isEmpty()) {

                            items.add(
                                    new SubjectItem(
                                            subjectCode,
                                            subjectName
                                    )
                            );

                            names.add(subjectName);
                        }
                    }

                    runOnUiThread(() -> {

                        subjectList.clear();
                        subjectList.addAll(items);

                        ArrayAdapter<String> adapter =
                                createSpinnerAdapter(names);

                        spinnerSubject.setAdapter(adapter);
                    });

                } catch (Exception e) {

                    Log.e(TAG, "Subject API Error", e);

                    showToast("Unable to load subjects");
                }
            });

        } catch (Exception e) {

            Log.e(TAG, "Subject Selection Error", e);
        }
    }


    // =========================================================
    // CUSTOM SPINNER ADAPTER
    // =========================================================

    private ArrayAdapter<String> createSpinnerAdapter(
            ArrayList<String> values
    ) {

        ArrayAdapter<String> adapter =
                new ArrayAdapter<String>(
                        this,
                        R.layout.spinner_selected_item,
                        values
                ) {

                    @Override
                    public View getDropDownView(
                            int position,
                            View convertView,
                            ViewGroup parent
                    ) {

                        View view = super.getDropDownView(
                                position,
                                convertView,
                                parent
                        );

                        view.setBackgroundColor(
                                android.graphics.Color.WHITE
                        );

                        if (view instanceof TextView) {

                            ((TextView) view).setTextColor(
                                    android.graphics.Color.BLACK
                            );
                        }

                        return view;
                    }
                };

        adapter.setDropDownViewResource(
                R.layout.spinner_dropdown_item
        );

        return adapter;
    }


    // =========================================================
    // TIME PICKER
    // =========================================================

    private void showTimePicker(
            Button button,
            int type
    ) {

        Calendar calendar = Calendar.getInstance();

        int hour = calendar.get(Calendar.HOUR_OF_DAY);

        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog dialog = new TimePickerDialog(
                this,

                (view, selectedHour, selectedMinute) -> {

                    String displayTime = String.format(
                            Locale.getDefault(),
                            "%02d:%02d %s",
                            (selectedHour % 12 == 0)
                                    ? 12 : selectedHour % 12,
                            selectedMinute,
                            selectedHour >= 12 ? "PM" : "AM"
                    );

                    String time24 = String.format(
                            Locale.getDefault(),
                            "%02d:%02d",
                            selectedHour,
                            selectedMinute
                    );

                    button.setText(displayTime);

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

        dialog.show();
    }


    // =========================================================
    // GENERATE QR SESSION
    // =========================================================

    private void generateQRCodeSession() {

        if (spinnerBatch.getSelectedItemPosition() < 0 ||
                spinnerDegree.getSelectedItemPosition() < 0 ||
                spinnerSubject.getSelectedItemPosition() < 0 ||
                spinnerAcademicYear.getSelectedItem() == null ||
                spinnerSemester.getSelectedItem() == null) {

            showToast("Please select all required details");

            return;
        }

        if (startTime == null ||
                endTime == null ||
                qrExpiryTime == null) {

            showToast(
                    "Please select start, end and expiry times"
            );

            return;
        }

        if (spinnerBatch.getSelectedItemPosition() >=
                batchList.size() ||

                spinnerDegree.getSelectedItemPosition() >=
                        degreeList.size() ||

                spinnerSubject.getSelectedItemPosition() >=
                        subjectList.size()) {

            showToast(
                    "Please wait until details finish loading"
            );

            return;
        }

        BatchItem selectedBatch =
                batchList.get(
                        spinnerBatch.getSelectedItemPosition()
                );

        DegreeItem selectedDegree =
                degreeList.get(
                        spinnerDegree.getSelectedItemPosition()
                );

        SubjectItem selectedSubject =
                subjectList.get(
                        spinnerSubject.getSelectedItemPosition()
                );

        try {

            LocalTime start = LocalTime.parse(startTime);

            LocalTime end = LocalTime.parse(endTime);

            if (!end.isAfter(start)) {

                showToast(
                        "End time must be after start time"
                );

                return;
            }

            LocalDateTime expiry = LocalDateTime.of(
                    LocalDate.now(),
                    LocalTime.parse(qrExpiryTime)
            );

            if (!expiry.isAfter(LocalDateTime.now())) {

                expiry = expiry.plusDays(1);
            }

            String expiryDateTime = expiry.format(
                    DateTimeFormatter.ofPattern(
                            "yyyy-MM-dd'T'HH:mm:ss"
                    )
            );

            JSONObject requestBody = new JSONObject();

            requestBody.put(
                    "subjectCode",
                    selectedSubject.subjectCode
            );

            requestBody.put(
                    "lectureStartTime",
                    startTime + ":00"
            );

            requestBody.put(
                    "lectureEndTime",
                    endTime + ":00"
            );

            requestBody.put(
                    "expiresAt",
                    expiryDateTime
            );

            btnGenerateQR.setEnabled(false);

            showToast("Creating QR session...");

            sendCreateQrRequest(
                    requestBody,
                    selectedBatch.batchId,
                    selectedDegree.degreeCode
            );

        } catch (Exception e) {

            Log.e(TAG, "QR Validation Error", e);

            showToast("Invalid time selection");
        }
    }


    // =========================================================
    // GET STUDENT LIST CODE
    // =========================================================

    private String getStudentListCode(
            String batchId,
            String degreeCode
    ) throws Exception {

        String encodedBatch = URLEncoder.encode(
                batchId,
                "UTF-8"
        );

        String encodedDegree = URLEncoder.encode(
                degreeCode,
                "UTF-8"
        );

        String endpoint =
                "/api/lecturers/me/student-list"
                        + "?batchId=" + encodedBatch
                        + "&degreeCode=" + encodedDegree;

        String response = makeGetRequest(endpoint);

        JSONObject json = new JSONObject(response);

        String studentListCode =
                json.optString("studentListCode", "");

        if (studentListCode.isEmpty()) {

            throw new Exception(
                    "Student List Code not found"
            );
        }

        return studentListCode;
    }


    // =========================================================
    // SEND CREATE QR REQUEST
    // =========================================================

    private void sendCreateQrRequest(
            JSONObject requestBody,
            String batchId,
            String degreeCode
    ) {

        executorService.execute(() -> {

            HttpURLConnection connection = null;

            try {

                // GET STUDENT LIST CODE

                String studentListCode =
                        getStudentListCode(
                                batchId,
                                degreeCode
                        );

                Log.d(
                        TAG,
                        "Student List Code: " + studentListCode
                );

                requestBody.put(
                        "studentListCode",
                        studentListCode
                );

                // CREATE QR SESSION

                URL url = new URL(
                        BASE_URL +
                                "/api/lecturers/me/qr-sessions"
                );

                connection =
                        (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");

                connection.setRequestProperty(
                        "Authorization",
                        "Bearer " + authToken
                );

                connection.setRequestProperty(
                        "Content-Type",
                        "application/json"
                );

                connection.setRequestProperty(
                        "Accept",
                        "application/json"
                );

                connection.setDoOutput(true);

                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);

                OutputStream outputStream =
                        connection.getOutputStream();

                outputStream.write(
                        requestBody.toString().getBytes(
                                StandardCharsets.UTF_8
                        )
                );

                outputStream.flush();
                outputStream.close();

                int responseCode =
                        connection.getResponseCode();

                InputStream inputStream =
                        responseCode >= 200 &&
                                responseCode < 300
                                ? connection.getInputStream()
                                : connection.getErrorStream();

                String response = readResponse(inputStream);

                Log.d(TAG, "QR Response: " + response);

                if (responseCode == HttpURLConnection.HTTP_OK ||
                        responseCode == HttpURLConnection.HTTP_CREATED) {

                    JSONObject json =
                            new JSONObject(response);

                    String qrToken =
                            json.optString("qrToken", "");

                    if (qrToken.isEmpty()) {

                        throw new Exception(
                                "QR token was not returned by backend"
                        );
                    }

                    Log.d(
                            TAG,
                            "QR Session ID: " +
                                    json.optString("sessionId")
                    );

                    Log.d(TAG, "QR Token: " + qrToken);

                    Bitmap qrBitmap =
                            generateQrBitmap(qrToken);

                    runOnUiThread(() -> {

                        generatedQrBitmap = qrBitmap;

                        ivQrCode.setImageBitmap(
                                generatedQrBitmap
                        );

                        ivQrCode.setVisibility(View.VISIBLE);

                        btnDownloadQR.setVisibility(
                                View.VISIBLE
                        );

                        btnGenerateQR.setEnabled(true);

                        Toast.makeText(
                                this,
                                "QR Code generated successfully!",
                                Toast.LENGTH_LONG
                        ).show();
                    });

                } else {

                    Log.e(
                            TAG,
                            "QR API Error: " +
                                    responseCode + " " + response
                    );

                    runOnUiThread(() -> {

                        btnGenerateQR.setEnabled(true);

                        Toast.makeText(
                                this,
                                "QR creation failed: HTTP " +
                                        responseCode + "\n" + response,
                                Toast.LENGTH_LONG
                        ).show();
                    });
                }

            } catch (Exception e) {

                Log.e(TAG, "QR Creation Error", e);

                runOnUiThread(() -> {

                    btnGenerateQR.setEnabled(true);

                    Toast.makeText(
                            this,
                            "QR creation failed: " +
                                    e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });

            } finally {

                if (connection != null) {

                    connection.disconnect();
                }
            }
        });
    }


    // =========================================================
    // GENERATE QR BITMAP
    // =========================================================

    private Bitmap generateQrBitmap(
            String qrToken
    ) throws Exception {

        BitMatrix bitMatrix =
                new MultiFormatWriter().encode(
                        qrToken,
                        BarcodeFormat.QR_CODE,
                        600,
                        600
                );

        int width = bitMatrix.getWidth();

        int height = bitMatrix.getHeight();

        Bitmap bitmap = Bitmap.createBitmap(
                width,
                height,
                Bitmap.Config.RGB_565
        );

        for (int x = 0; x < width; x++) {

            for (int y = 0; y < height; y++) {

                bitmap.setPixel(
                        x,
                        y,
                        bitMatrix.get(x, y)
                                ? android.graphics.Color.BLACK
                                : android.graphics.Color.WHITE
                );
            }
        }

        return bitmap;
    }


    // =========================================================
    // DOWNLOAD QR CODE TO GALLERY
    // =========================================================

    private void downloadQRCode() {

        if (generatedQrBitmap == null) {

            showToast(
                    "No QR code available to download"
            );

            return;
        }

        btnDownloadQR.setEnabled(false);

        executorService.execute(() -> {

            Uri imageUri = null;

            try {

                if (Build.VERSION.SDK_INT <
                        Build.VERSION_CODES.Q) {

                    throw new Exception(
                            "Gallery download requires Android 10 or newer"
                    );
                }

                ContentValues values =
                        new ContentValues();

                values.put(
                        MediaStore.Images.Media.DISPLAY_NAME,
                        "PresentMe_QR_" +
                                System.currentTimeMillis() +
                                ".png"
                );

                values.put(
                        MediaStore.Images.Media.MIME_TYPE,
                        "image/png"
                );

                values.put(
                        MediaStore.Images.Media.RELATIVE_PATH,
                        Environment.DIRECTORY_PICTURES +
                                "/PresentMe"
                );

                values.put(
                        MediaStore.Images.Media.IS_PENDING,
                        1
                );

                imageUri = getContentResolver().insert(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                        values
                );

                if (imageUri == null) {

                    throw new Exception(
                            "Unable to create image file"
                    );
                }

                OutputStream outputStream =
                        getContentResolver().openOutputStream(
                                imageUri
                        );

                if (outputStream == null) {

                    throw new Exception(
                            "Unable to open image file"
                    );
                }

                boolean compressed;

                try {

                    compressed = generatedQrBitmap.compress(
                            Bitmap.CompressFormat.PNG,
                            100,
                            outputStream
                    );

                } finally {

                    outputStream.close();
                }

                if (!compressed) {

                    throw new Exception(
                            "Unable to save QR image"
                    );
                }

                ContentValues completedValues =
                        new ContentValues();

                completedValues.put(
                        MediaStore.Images.Media.IS_PENDING,
                        0
                );

                getContentResolver().update(
                        imageUri,
                        completedValues,
                        null,
                        null
                );

                runOnUiThread(() -> {

                    btnDownloadQR.setEnabled(true);

                    Toast.makeText(
                            this,
                            "QR saved to Pictures/PresentMe!",
                            Toast.LENGTH_LONG
                    ).show();
                });

            } catch (Exception e) {

                Log.e(TAG, "QR Download Error", e);

                if (imageUri != null) {

                    getContentResolver().delete(
                            imageUri,
                            null,
                            null
                    );
                }

                runOnUiThread(() -> {

                    btnDownloadQR.setEnabled(true);

                    Toast.makeText(
                            this,
                            "Download failed: " +
                                    e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
            }
        });
    }


    // =========================================================
    // DATA MODELS
    // =========================================================

    private static class BatchItem {

        String batchId;

        BatchItem(String batchId) {

            this.batchId = batchId;
        }
    }


    private static class DegreeItem {

        String degreeCode;
        String degreeName;

        DegreeItem(
                String degreeCode,
                String degreeName
        ) {

            this.degreeCode = degreeCode;
            this.degreeName = degreeName;
        }
    }


    private static class SubjectItem {

        String subjectCode;
        String subjectName;

        SubjectItem(
                String subjectCode,
                String subjectName
        ) {

            this.subjectCode = subjectCode;
            this.subjectName = subjectName;
        }
    }


    // =========================================================
    // TOAST HELPER
    // =========================================================

    private void showToast(String message) {

        runOnUiThread(() -> {

            if (!isFinishing()) {

                Toast.makeText(
                        CreateNewQrActivity.this,
                        message,
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }


    // =========================================================
    // DESTROY
    // =========================================================

    @Override
    protected void onDestroy() {

        super.onDestroy();

        executorService.shutdown();
    }
}