package com.example.newsapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {
    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin;
    private TextView tvSignUp;

    private FirebaseAuth auth;

    @Override
    protected void onStart() {
        super.onStart();
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            // Đã đăng nhập, vào thẳng MainActivity
            startActivity(new Intent(this, MainActivity.class));
            finish();
        }
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Firebase Auth
        auth = FirebaseAuth.getInstance();

        // Views
        etEmail    = findViewById(R.id.email);
        etPassword = findViewById(R.id.password);
        btnLogin   = findViewById(R.id.btnLogin);
        tvSignUp   = findViewById(R.id.tvSignUp);


        // Click Đăng nhập
        btnLogin.setOnClickListener(v -> login());

        // Click Đăng ký
        tvSignUp.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class))
        );
        // click quen mat khau
        TextView tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvForgotPassword.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
            startActivity(intent);
        });
    }

    private void login() {
        String email = etEmail.getText().toString().trim();
        String pass  = etPassword.getText().toString().trim();

        // Validate
        boolean valid = true;
        if (email.isEmpty()) {
            etEmail.setError("Không được để trống email");
            valid = false;
        }
        if (pass.isEmpty()) {
            etPassword.setError("Không được để trống mật khẩu");
            valid = false;
        }
        if (!valid) return;

        // Show ProgressBar

        btnLogin.setEnabled(false);

        // Firebase login
        auth.signInWithEmailAndPassword(email, pass)
                .addOnCompleteListener(task -> {
                    // Hide ProgressBar

                    btnLogin.setEnabled(true);

                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Đăng nhập thành công", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(this, MainActivity.class));
                        finish();
                    } else {
                        String error = task.getException() != null
                                ? task.getException().getMessage()
                                : "Đăng nhập thất bại";
                        Toast.makeText(this, error, Toast.LENGTH_LONG).show();
                    }
                });
    }
}