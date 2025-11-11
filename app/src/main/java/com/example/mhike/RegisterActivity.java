package com.example.mhike;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout layoutUsername, layoutPassword, layoutConfirmPassword;
    private TextInputEditText inputUsername, inputPassword, inputConfirmPassword;
    private MaterialButton btnRegister;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = new DatabaseHelper(this);
        Toolbar toolbar = findViewById(R.id.toolbar_register);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        layoutUsername = findViewById(R.id.register_username_layout);
        inputUsername = findViewById(R.id.register_username_input);
        layoutPassword = findViewById(R.id.register_password_layout);
        inputPassword = findViewById(R.id.register_password_input);
        layoutConfirmPassword = findViewById(R.id.register_confirm_password_layout);
        inputConfirmPassword = findViewById(R.id.register_confirm_password_input);
        btnRegister = findViewById(R.id.register_button);

        // Gán sự kiện
        btnRegister.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        String username = inputUsername.getText().toString().trim();
        String password = inputPassword.getText().toString().trim();
        String confirmPassword = inputConfirmPassword.getText().toString().trim();
        boolean valid = true;
        if (username.isEmpty()) {
            layoutUsername.setError("Tên đăng nhập không được để trống");
            valid = false;
        } else {
            layoutUsername.setError(null);
        }

        if (password.isEmpty()) {
            layoutPassword.setError("Mật khẩu không được để trống");
            valid = false;
        } else {
            layoutPassword.setError(null);
        }

        if (!password.equals(confirmPassword)) {
            layoutConfirmPassword.setError("Mật khẩu xác nhận không khớp");
            valid = false;
        } else {
            layoutConfirmPassword.setError(null);
        }

        if (!valid) {
            return;
        }

        long result = dbHelper.addUser(username, password);

        if (result == -1) {

            layoutUsername.setError("Tên đăng nhập đã tồn tại");
            Toast.makeText(this, "Đăng ký thất bại. Vui lòng thử tên khác.", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}