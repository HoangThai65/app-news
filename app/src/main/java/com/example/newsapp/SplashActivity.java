package com.example.newsapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SplashActivity extends AppCompatActivity {
    private HandlerThread handlerThread;
    private Handler backgroundHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        handlerThread = new HandlerThread("SplashDelayThread");
        handlerThread.start();
        backgroundHandler = new Handler(handlerThread.getLooper());

        backgroundHandler.postDelayed(() -> {
            runOnUiThread(() -> {
                FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

                if (currentUser != null) {
                    Log.d("SplashCheck", "User đã đăng nhập: " + currentUser.getEmail());
                    startActivity(new Intent(SplashActivity.this, MainActivity.class));
                } else {
                    Log.d("SplashCheck", "Chưa đăng nhập");
                    startActivity(new Intent(SplashActivity.this, LoginActivity.class));
                }
                finish();
            });
        }, 2000); // Delay 2 giây
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (handlerThread != null) {
            handlerThread.quitSafely();
        }
    }
}
