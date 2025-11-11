package com.example.mhike;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ViewHikeActivity extends AppCompatActivity {


    private ImageView hikeCoverImage;


    private TextView txtName, txtLocation, txtDate, txtParking, txtLength, txtDifficulty, txtDescription, txtTransport, txtEstTime;
    private FloatingActionButton fabAddObservation;
    private int currentHikeId = -1;

    private RecyclerView obsRecyclerView;
    private ObservationAdapter obsAdapter;
    private ArrayList<Observation> observationList;
    private DatabaseHelper dbHelper;

    public static final String EXTRA_HIKE_ID = "HIKE_ID";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_hike);

        dbHelper = new DatabaseHelper(this);
        observationList = new ArrayList<>();

        Toolbar toolbar = findViewById(R.id.toolbar_view_hike);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }


        txtName = findViewById(R.id.txt_view_name);
        txtLocation = findViewById(R.id.txt_view_location);
        txtDate = findViewById(R.id.txt_view_date);
        txtParking = findViewById(R.id.txt_view_parking);
        txtLength = findViewById(R.id.txt_view_length);
        txtDifficulty = findViewById(R.id.txt_view_difficulty);
        txtDescription = findViewById(R.id.txt_view_description);
        txtTransport = findViewById(R.id.txt_view_transport);
        txtEstTime = findViewById(R.id.txt_view_est_time);


        hikeCoverImage = findViewById(R.id.hike_cover_image_view);



        obsRecyclerView = findViewById(R.id.recycler_view_observations); // Đã đúng
        obsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        obsAdapter = new ObservationAdapter(this, observationList); // Đã đúng
        obsRecyclerView.setAdapter(obsAdapter);


        currentHikeId = getIntent().getIntExtra(EXTRA_HIKE_ID, -1);
        if (currentHikeId != -1) {
            loadHikeData(currentHikeId);
            loadObservations(currentHikeId);
        } else {
            Toast.makeText(this, "Lỗi: Không tìm thấy chuyến đi.", Toast.LENGTH_SHORT).show();
            finish();
        }

        fabAddObservation = findViewById(R.id.fab_add_observation);
        fabAddObservation.setOnClickListener(v -> {
            Intent intent = new Intent(ViewHikeActivity.this, AddObservationActivity.class);
            intent.putExtra("HIKE_ID", currentHikeId); // Đã đúng
            startActivity(intent);
        });
    }
    private void loadHikeData(int hikeId) {
        Hike hike = dbHelper.getHikeById(hikeId);
        if (hike != null) {
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle(hike.getName());
            }
            txtName.setText(hike.getName());
            txtLocation.setText(hike.getLocation());
            txtDate.setText("Ngày đi: " + hike.getHikeDate());
            txtParking.setText(hike.isParkingAvailable() ? "Có bãi đỗ xe" : "Không có bãi đỗ xe");
            String lengthString = String.format(Locale.getDefault(), "%.1f km", hike.getLength());
            txtLength.setText("Độ dài: " + lengthString);
            txtDifficulty.setText("Độ khó: " + hike.getDifficulty());
            txtDescription.setText(hike.getDescription());
            txtTransport.setText("Phương tiện: " + (hike.getTransport().isEmpty() ? "N/A" : hike.getTransport()));
            txtEstTime.setText("Thời gian: " + (hike.getEstTime().isEmpty() ? "N/A" : hike.getEstTime()));
            String coverPath = hike.getCoverImagePath();
            if (coverPath != null && !coverPath.isEmpty()) {
                hikeCoverImage.setVisibility(View.VISIBLE);
                Glide.with(this)
                        .load(Uri.parse(coverPath))
                        .into(hikeCoverImage);
            } else {

                hikeCoverImage.setVisibility(View.GONE);
            }

        }
    }

    private void loadObservations(int hikeId) {
        List<Observation> observations = dbHelper.getAllObservations(hikeId);
        observationList.clear();
        observationList.addAll(observations);
        obsAdapter.notifyDataSetChanged();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (currentHikeId != -1) {
            loadObservations(currentHikeId);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}