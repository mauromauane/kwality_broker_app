package com.example.kwality.controller;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.kwality.LoginActivity;
import com.example.kwality.dao.SettingsDao;
import com.example.kwality.data.AppDatabase;
import com.example.kwality.model.SettingsEntity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LaunchRouterActivity extends AppCompatActivity {

    private final ExecutorService io = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // If you want a splash layout, setContentView(R.layout.activity_splash);

        io.execute(() -> {
            SettingsDao dao = AppDatabase.get(getApplicationContext()).settingsDao();
            SettingsEntity settings = dao.get();

            Class<?> target;

            if (settings == null) {
                target = LoginActivity.class;
            } else if (settings.biometricEnabled) {
                target = BiometricLoginActivity.class;
            } else {
                target = LoginMinActivity.class;
            }

            Class<?> finalTarget = target;
            runOnUiThread(() -> {
                startActivity(new Intent(LaunchRouterActivity.this, finalTarget));
                finish(); // do not return to router
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        io.shutdown();
    }
}