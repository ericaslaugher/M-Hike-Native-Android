package com.example.mhike;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

public class HomeActivity extends AppCompatActivity {

    private TextView textWelcome;
    private MaterialCardView cardManageHikes, cardAboutUs;
    private MaterialButton btnLogout;
    private SharedPreferences sharedPreferences;


    private static final String PREFS_NAME = "MHIKE_PREFS";
    private static final String KEY_IS_LOGGED_IN = "IS_LOGGED_IN";
    private static final String KEY_USERNAME = "USERNAME";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);


        Toolbar toolbar = findViewById(R.id.toolbar_home);
        setSupportActionBar(toolbar);


        textWelcome = findViewById(R.id.home_welcome_text);
        cardManageHikes = findViewById(R.id.card_manage_hikes);
        cardAboutUs = findViewById(R.id.card_about_us);
        btnLogout = findViewById(R.id.btn_logout_home);


        String username = sharedPreferences.getString(KEY_USERNAME, "Người dùng");
        textWelcome.setText("Chào mừng, " + username + "!");


        cardManageHikes.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, MainActivity.class));
        });


        cardAboutUs.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, AboutUsActivity.class));
        });


        btnLogout.setOnClickListener(v -> {
            logoutUser();
        });
    }

    private void logoutUser() {

        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(KEY_IS_LOGGED_IN, false);
        editor.remove(KEY_USERNAME);
        editor.apply();


        Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}