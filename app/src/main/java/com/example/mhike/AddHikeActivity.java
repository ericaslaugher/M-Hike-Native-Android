package com.example.mhike;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.util.Calendar;
import java.util.Locale;

public class AddHikeActivity extends AppCompatActivity {


    private TextInputLayout layoutName, layoutLocation, layoutDate, layoutLength, layoutDifficulty;
    private TextInputEditText inputName, inputLocation, inputDate, inputLength, inputDescription, inputTransport, inputEstTime;
    private AutoCompleteTextView inputDifficulty;
    private RadioGroup radioGroupParking;
    private RadioButton radioYes, radioNo;
    private MaterialButton btnSave;


    private Button btnAddCoverPhoto;
    private ImageView imageCoverPreview;
    private String currentCoverImagePath = null;
    private ActivityResultLauncher<Intent> coverImagePickerLauncher;


    private DatabaseHelper dbHelper;
    private String selectedDate = "";

    private int hikeIdToEdit = -1;
    private Hike existingHike = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_hike);

        dbHelper = new DatabaseHelper(this);

        Toolbar toolbar = findViewById(R.id.toolbar_add_hike);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }


        layoutName = findViewById(R.id.hike_name_layout);
        inputName = findViewById(R.id.hike_name_input);
        layoutLocation = findViewById(R.id.hike_location_layout);
        inputLocation = findViewById(R.id.hike_location_input);
        layoutDate = findViewById(R.id.hike_date_layout);
        inputDate = findViewById(R.id.hike_date_input);
        radioGroupParking = findViewById(R.id.radio_group_parking);
        radioYes = findViewById(R.id.radio_yes);
        radioNo = findViewById(R.id.radio_no);
        layoutLength = findViewById(R.id.hike_length_layout);
        inputLength = findViewById(R.id.hike_length_input);
        layoutDifficulty = findViewById(R.id.hike_difficulty_layout);
        inputDifficulty = findViewById(R.id.hike_difficulty_input);
        inputDescription = findViewById(R.id.hike_description_input);
        inputTransport = findViewById(R.id.hike_transport_input);
        inputEstTime = findViewById(R.id.hike_est_time_input);
        btnSave = findViewById(R.id.save_hike_button);


        btnAddCoverPhoto = findViewById(R.id.btn_add_cover_photo);
        imageCoverPreview = findViewById(R.id.image_view_cover_preview);


        inputDate.setOnClickListener(v -> showDatePickerDialog());
        setupDifficultyDropdown();


        initCoverImagePicker();
        btnAddCoverPhoto.setOnClickListener(v -> openCoverImagePicker());



        hikeIdToEdit = getIntent().getIntExtra("HIKE_ID_TO_EDIT", -1);
        if (hikeIdToEdit != -1) {
            getSupportActionBar().setTitle("Sửa chuyến đi");
            btnSave.setText("Cập nhật");
            loadHikeData();
        } else {
            getSupportActionBar().setTitle("Thêm chuyến đi mới");
            btnSave.setText("Lưu");
        }

        btnSave.setOnClickListener(v -> saveHike());
    }


    private void initCoverImagePicker() {
        coverImagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        if (imageUri != null) {

                            getContentResolver().takePersistableUriPermission(imageUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            currentCoverImagePath = imageUri.toString();


                            Glide.with(this).load(imageUri).into(imageCoverPreview);
                            imageCoverPreview.setVisibility(View.VISIBLE);
                        }
                    }
                }
        );
    }


    private void openCoverImagePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        coverImagePickerLauncher.launch(intent);
    }


    private void loadHikeData() {
        existingHike = dbHelper.getHikeById(hikeIdToEdit);
        if (existingHike != null) {
            inputName.setText(existingHike.getName());
            inputLocation.setText(existingHike.getLocation());
            selectedDate = existingHike.getHikeDate();
            inputDate.setText(selectedDate);
            inputLength.setText(String.valueOf(existingHike.getLength()));
            inputDifficulty.setText(existingHike.getDifficulty(), false);
            if (existingHike.isParkingAvailable()) {
                radioYes.setChecked(true);
            } else {
                radioNo.setChecked(true);
            }
            inputDescription.setText(existingHike.getDescription());
            inputTransport.setText(existingHike.getTransport());
            inputEstTime.setText(existingHike.getEstTime());


            currentCoverImagePath = existingHike.getCoverImagePath();
            if (currentCoverImagePath != null && !currentCoverImagePath.isEmpty()) {
                imageCoverPreview.setVisibility(View.VISIBLE);
                Glide.with(this).load(Uri.parse(currentCoverImagePath)).into(imageCoverPreview);
            }

        }
    }

    private void setupDifficultyDropdown() {
        String[] difficultyLevels = new String[]{"Dễ", "Trung bình", "Khó"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                difficultyLevels
        );
        inputDifficulty.setAdapter(adapter);
    }

    private void showDatePickerDialog() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year1, monthOfYear, dayOfMonth) -> {
            selectedDate = String.format(Locale.getDefault(), "%02d/%02d/%d", dayOfMonth, (monthOfYear + 1), year1);
            inputDate.setText(selectedDate);
            layoutDate.setError(null);
        }, year, month, day);
        datePickerDialog.show();
    }

    private boolean validateForm() {

        boolean isValid = true;
        String requiredError = "Trường này là bắt buộc";
        if (inputName.getText().toString().trim().isEmpty()) {
            layoutName.setError(requiredError);
            isValid = false;
        } else {
            layoutName.setError(null);
        }
        if (inputLocation.getText().toString().trim().isEmpty()) {
            layoutLocation.setError(requiredError);
            isValid = false;
        } else {
            layoutLocation.setError(null);
        }
        if (selectedDate.isEmpty()) {
            layoutDate.setError(requiredError);
            isValid = false;
        } else {
            layoutDate.setError(null);
        }
        if (radioGroupParking.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Vui lòng chọn bãi đỗ xe", Toast.LENGTH_SHORT).show();
            isValid = false;
        }
        if (inputLength.getText().toString().trim().isEmpty()) {
            layoutLength.setError(requiredError);
            isValid = false;
        } else {
            try {
                Double.parseDouble(inputLength.getText().toString());
                layoutLength.setError(null);
            } catch (NumberFormatException e) {
                layoutLength.setError("Vui lòng nhập số hợp lệ");
                isValid = false;
            }
        }
        if (inputDifficulty.getText().toString().isEmpty()) {
            layoutDifficulty.setError(requiredError);
            isValid = false;
        } else {
            layoutDifficulty.setError(null);
        }
        return isValid;
    }


    private void saveHike() {
        if (!validateForm()) {
            Toast.makeText(this, "Một số thông tin bắt buộc bị thiếu", Toast.LENGTH_SHORT).show();
            return;
        }

        String name = inputName.getText().toString().trim();
        String location = inputLocation.getText().toString().trim();
        String date = selectedDate;
        boolean parkingAvailable = radioYes.isChecked();
        double length = Double.parseDouble(inputLength.getText().toString());
        String difficulty = inputDifficulty.getText().toString();
        String description = inputDescription.getText().toString().trim();
        String transport = inputTransport.getText().toString().trim();
        String estTime = inputEstTime.getText().toString().trim();


        if (existingHike != null) {
            Hike updatedHike = new Hike(
                    hikeIdToEdit, name, location, date, parkingAvailable, length,
                    difficulty, description, transport, estTime,
                    currentCoverImagePath
            );
            int rowsAffected = dbHelper.updateHike(updatedHike);
            if (rowsAffected > 0) {
                Toast.makeText(this, "Đã cập nhật chuyến đi!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Cập nhật thất bại!", Toast.LENGTH_SHORT).show();
            }

        } else {
            Hike newHike = new Hike(
                    -1, name, location, date, parkingAvailable, length,
                    difficulty, description, transport, estTime,
                    currentCoverImagePath // <<< THAM SỐ MỚI
            );
            long id = dbHelper.addHike(newHike);
            if (id != -1) {
                Toast.makeText(this, "Đã thêm chuyến đi mới!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Thêm mới thất bại!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}