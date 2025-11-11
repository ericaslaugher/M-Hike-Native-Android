package com.example.mhike;


import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.bumptech.glide.Glide;

import java.util.Calendar;
import java.util.Locale;

public class AddObservationActivity extends AppCompatActivity {


    private TextInputLayout layoutObservation;
    private TextInputEditText editObservation, editComments;
    private Button btnPickDate, btnPickTime, btnSave;
    private TextView textSelectedTime;


    private Button btnAddPhoto;
    private ImageView obsImageView;

    private DatabaseHelper dbHelper;
    private int hikeId;
    private Calendar calendar;


    private String currentImagePath = null;


    private ActivityResultLauncher<Intent> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_observation);

        dbHelper = new DatabaseHelper(this);
        calendar = Calendar.getInstance();


        Intent intent = getIntent();
        hikeId = intent.getIntExtra("HIKE_ID", -1);

        if (hikeId == -1) {
            Toast.makeText(this, "Lỗi: Không nhận được ID chuyến đi", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }


        Toolbar toolbar = findViewById(R.id.toolbar_add_observation);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle("Thêm Quan sát mới");
        }


        layoutObservation = findViewById(R.id.input_layout_observation);
        editObservation = findViewById(R.id.edit_text_observation);
        editComments = findViewById(R.id.edit_text_comments);
        btnPickDate = findViewById(R.id.btn_pick_obs_date);
        btnPickTime = findViewById(R.id.btn_pick_obs_time);
        btnSave = findViewById(R.id.btn_save_observation);
        textSelectedTime = findViewById(R.id.text_view_selected_obs_time);


        btnAddPhoto = findViewById(R.id.btn_add_obs_photo);
        obsImageView = findViewById(R.id.image_view_obs_preview);


        setDefaultDateTime();


        registerImagePicker();


        btnPickDate.setOnClickListener(v -> showDatePickerDialog());
        btnPickTime.setOnClickListener(v -> showTimePickerDialog());
        btnSave.setOnClickListener(v -> saveObservation());


        btnAddPhoto.setOnClickListener(v -> openImagePicker());
    }


    private void registerImagePicker() {
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null && data.getData() != null) {
                            Uri imageUri = data.getData();

                            try {
                                getContentResolver().takePersistableUriPermission(
                                        imageUri,
                                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                                );
                            } catch (SecurityException e) {
                                e.printStackTrace();
                            }


                            currentImagePath = imageUri.toString();

                            Glide.with(this)
                                    .load(imageUri)
                                    .into(obsImageView);
                            obsImageView.setVisibility(View.VISIBLE);
                        }
                    }
                });
    }
    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        imagePickerLauncher.launch(intent);
    }



    private void setDefaultDateTime() {
        updateDateTimeDisplay();
    }

    private void updateDateTimeDisplay() {
        String date = String.format(Locale.getDefault(), "%02d/%02d/%d",
                calendar.get(Calendar.DAY_OF_MONTH),
                calendar.get(Calendar.MONTH) + 1,
                calendar.get(Calendar.YEAR));
        String time = String.format(Locale.getDefault(), "%02d:%02d",
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE));
        textSelectedTime.setText(time + " - " + date);
    }

    private void showDatePickerDialog() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, monthOfYear, dayOfMonth) -> {
                    calendar.set(Calendar.YEAR, year);
                    calendar.set(Calendar.MONTH, monthOfYear);
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    updateDateTimeDisplay();
                },
                calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    private void showTimePickerDialog() {
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    calendar.set(Calendar.MINUTE, minute);
                    updateDateTimeDisplay();
                },
                calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true);
        timePickerDialog.show();
    }

    private boolean validateForm() {
        if (editObservation.getText().toString().trim().isEmpty()) {
            layoutObservation.setError("Thông tin quan sát không được để trống");
            return false;
        } else {
            layoutObservation.setError(null);
            return true;
        }
    }
    private void saveObservation() {
        if (!validateForm()) {
            return;
        }

        String observationText = editObservation.getText().toString().trim();
        String comments = editComments.getText().toString().trim();
        String dateTime = textSelectedTime.getText().toString();
        Observation obs = new Observation(
                -1,
                observationText,
                dateTime,
                comments,
                hikeId,
                currentImagePath
        );


        long id = dbHelper.addObservation(obs);

        if (id != -1) {
            Toast.makeText(this, "Thêm quan sát thành công!", Toast.LENGTH_LONG).show();
            finish();
        } else {
            Toast.makeText(this, "Lỗi: Không thể thêm quan sát.", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}