package com.example.kwality.controller;



import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.kwality.R;
import com.example.kwality.model.SettingsEntity;
import com.google.android.material.button.MaterialButton;

import java.util.concurrent.Executor;
public class BiometricLoginActivity extends AppCompatActivity {

    private MaterialButton btnBiometric;
    private View loading;
    private TextView tvPolicyValue;
    private EditText etMobile;
    private SettingsStore settingsStore;
    private String mobileNumber;
    private String policyId;



    // Option B: auto-show only once per visit
    private boolean autoPromptShownThisVisit = false;

    // Allow biometrics OR device credentials (PIN/Pattern/Password) as fallback
    private static final int AUTHENTICATORS =
            BiometricManager.Authenticators.BIOMETRIC_STRONG
                    | BiometricManager.Authenticators.DEVICE_CREDENTIAL;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_biometric_login);

        btnBiometric   = findViewById(R.id.btnBiometric);
        loading        = findViewById(R.id.flBiometricLoading);
        tvPolicyValue  = findViewById(R.id.tvPolicyValue);
        etMobile       = findViewById(R.id.etMobile);

        settingsStore = new SettingsStore(this);

        // ⚡ Run DB load in background
        new Thread(() -> {
            SettingsEntity settingsEntity = settingsStore.load();

            if (settingsEntity != null) {
                runOnUiThread(() -> {

                    tvPolicyValue.setText(settingsEntity.policyId);
                    mobileNumber = settingsEntity.savedMobile;
                    policyId = settingsEntity.policyId;

                });
            }
        }).start();

        if (btnBiometric != null) {
            btnBiometric.setOnClickListener(v -> tryBiometric());
        }

        MaterialButton btnAuthMobile = findViewById(R.id.btnAuthMobile);
        btnAuthMobile.setOnClickListener(v -> {
            // TODO: implement mobile-based authentication flow (OTP, SMS, etc.)
        });
    }


    @Override
    protected void onResume() {
        super.onResume();
        if (!autoPromptShownThisVisit) {
            autoPromptShownThisVisit = true;
            // Post to ensure window is ready before showing system dialog
            View root = findViewById(android.R.id.content);
            if (root != null) root.post(this::tryBiometric);
            else tryBiometric();
        }
    }

    // NOTE: If you want a fresh auto-prompt after coming back from background,
    // uncomment below to reset the flag on restart.
    // @Override
    // protected void onRestart() {
    //     super.onRestart();
    //     autoPromptShownThisVisit = false;
    // }

    private void tryBiometric() {
        BiometricManager mgr = BiometricManager.from(this);
        int can = mgr.canAuthenticate(AUTHENTICATORS);

        if (can == BiometricManager.BIOMETRIC_SUCCESS) {
            showBiometricPrompt();
            return;
        }

        switch (can) {
            case BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE:
                Toast.makeText(this, "Dispositivo sem hardware biométrico.", Toast.LENGTH_LONG).show();
                break;
            case BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE:
                Toast.makeText(this, "Hardware biométrico indisponível no momento.", Toast.LENGTH_LONG).show();
                break;
            case BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED:
                // With DEVICE_CREDENTIAL allowed, users must have a screen lock set.
                // Offer to enroll if on Android 11+; otherwise, direct them to set a device credential.
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    Intent enrollIntent = new Intent(Settings.ACTION_BIOMETRIC_ENROLL);
                    enrollIntent.putExtra(Settings.EXTRA_BIOMETRIC_AUTHENTICATORS_ALLOWED, AUTHENTICATORS);
                    startActivity(enrollIntent);
                } else {
                    Toast.makeText(this, "Configure biometria ou um bloqueio de ecrã (PIN/Desenho/Password).", Toast.LENGTH_LONG).show();
                }
                break;
            default:
                Toast.makeText(this, "Biometria não disponível.", Toast.LENGTH_LONG).show();
                break;
        }
    }

    private void showBiometricPrompt() {
        Executor executor = ContextCompat.getMainExecutor(this);

        BiometricPrompt.AuthenticationCallback callback = new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                super.onAuthenticationSucceeded(result);
                if (loading != null) loading.setVisibility(View.VISIBLE);

                // TODO: Validate session with your backend (e.g., exchange nonce/token).
                // Simulate completion (remove after wiring backend):
                runOnUiThread(() -> {
                    if (loading != null) loading.setVisibility(View.GONE);
                    Toast.makeText(BiometricLoginActivity.this, "Autenticado com sucesso!", Toast.LENGTH_SHORT).show();
                    // startActivity(new Intent(BiometricLoginActivity.this, NextActivity.class));
                    // finish();
                });
            }

            @Override
            public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                super.onAuthenticationError(errorCode, errString);
                // With DEVICE_CREDENTIAL enabled, there's no negative button,
                // but user may cancel or system may error out.
                Toast.makeText(BiometricLoginActivity.this, errString, Toast.LENGTH_SHORT).show();
                // Keep autoPromptShownThisVisit = true so we don't re-open immediately.
            }

            @Override
            public void onAuthenticationFailed() {
                super.onAuthenticationFailed();
                Toast.makeText(BiometricLoginActivity.this, "Tentativa não reconhecida. Tente novamente.", Toast.LENGTH_SHORT).show();
            }
        };

        BiometricPrompt prompt = new BiometricPrompt(this, executor, callback);

        BiometricPrompt.PromptInfo info =
                new BiometricPrompt.PromptInfo.Builder()
                        .setTitle(getString(R.string.biometric_title))
                        .setSubtitle(getString(R.string.biometric_subtitle))
                        // IMPORTANT: When using DEVICE_CREDENTIAL, do NOT set a negative button.
                        .setAllowedAuthenticators(AUTHENTICATORS)
                        .build();

        prompt.authenticate(info);
    }
}

