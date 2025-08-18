package com.example.kwality.controller;

import static com.example.kwality.helper.Constants.BASE_URL;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

import com.example.kwality.MainActivity;
import com.example.kwality.R;
import com.example.kwality.model.PolicyDetailsResponse;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.Gson;


import org.jetbrains.annotations.NotNull;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.concurrent.Executor;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;
import okhttp3.ResponseBody;


public class OtpActivity extends AppCompatActivity {

    private final String OTP_URL = BASE_URL+"v1/otp_auth";
    private SettingsStore settingsStore;
    private View loading;
    private TextInputEditText etOtp;
    private MaterialCheckBox cbEnableBiometric, cbRememberLogin;
    private MaterialButton btnProceed;
    private TextView topLabel;

    private static final int AUTHENTICATORS =
            BiometricManager.Authenticators.BIOMETRIC_STRONG
                    | BiometricManager.Authenticators.DEVICE_CREDENTIAL;
    private String policy_id,mobile,otp_id;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp);

        loading            = findViewById(R.id.flOtpLoading);
        etOtp              = findViewById(R.id.etOtp);
        cbEnableBiometric  = findViewById(R.id.cbEnableBiometric);
        cbRememberLogin    = findViewById(R.id.cbRememberLogin);
        btnProceed         = findViewById(R.id.btnProceed);
        topLabel         = findViewById(R.id.tvSubtitle);

        settingsStore = new SettingsStore(this);
        Intent intent = getIntent();
        if (intent != null) {
             policy_id = intent.getStringExtra("policy_id");
             mobile = intent.getStringExtra("mobile");
             otp_id = intent.getStringExtra("otp_id");


            if (mobile.length() >= 3) {
                String last3 = mobile.substring(mobile.length() - 3);
                System.out.println(last3);
                String topLabelText = topLabel.getText().toString().replace("XXX","******"+last3);
                topLabel.setText(topLabelText);
            }

        }

        cbEnableBiometric.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                tryBiometric();
            }
        });

        btnProceed.setOnClickListener(v -> {
            String otp = etOtp != null ? String.valueOf(etOtp.getText()).trim() : "";
            if (TextUtils.isEmpty(otp) ) {
                Toast.makeText(this, "Introduza o OTP de 6 dígitos.", Toast.LENGTH_SHORT).show();
                return;
            }

            showLoading(true);
            populateData(Integer.parseInt(otp_id),otp,cbEnableBiometric.isChecked(), cbRememberLogin.isChecked());

        });
    }

    private void showLoading(boolean show) {
        if (loading != null) loading.setVisibility(show ? View.VISIBLE : View.GONE);
    }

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
                cbEnableBiometric.setChecked(false);
                break;
            case BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE:
                Toast.makeText(this, "Hardware biométrico indisponível no momento.", Toast.LENGTH_LONG).show();
                cbEnableBiometric.setChecked(false);
                break;
            case BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED:
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    Intent enrollIntent = new Intent(Settings.ACTION_BIOMETRIC_ENROLL);
                    enrollIntent.putExtra(Settings.EXTRA_BIOMETRIC_AUTHENTICATORS_ALLOWED, AUTHENTICATORS);
                    startActivity(enrollIntent);
                } else {
                    Toast.makeText(this, "Configure biometria ou um bloqueio de ecrã (PIN/Desenho/Password).", Toast.LENGTH_LONG).show();
                }
                cbEnableBiometric.setChecked(false);
                break;
            default:
                Toast.makeText(this, "Biometria não disponível.", Toast.LENGTH_LONG).show();
                cbEnableBiometric.setChecked(false);
                break;
        }
    }

    private void showBiometricPrompt() {
        Executor executor = ContextCompat.getMainExecutor(this);

        BiometricPrompt.AuthenticationCallback callback = new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                super.onAuthenticationSucceeded(result);
                Toast.makeText(OtpActivity.this, "Biometria activada.", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                super.onAuthenticationError(errorCode, errString);
                Toast.makeText(OtpActivity.this, errString, Toast.LENGTH_SHORT).show();
                if (cbEnableBiometric.isChecked()) {
                    cbEnableBiometric.setChecked(false);
                }
            }

            @Override
            public void onAuthenticationFailed() {
                super.onAuthenticationFailed();
                Toast.makeText(OtpActivity.this, "Tentativa não reconhecida.", Toast.LENGTH_SHORT).show();
            }
        };

        BiometricPrompt prompt = new BiometricPrompt(this, executor, callback);

        BiometricPrompt.PromptInfo info =
                new BiometricPrompt.PromptInfo.Builder()
                        .setTitle("Activar biometria")
                        .setSubtitle("Use impressão digital ou PIN/Desenho do dispositivo")
                        .setAllowedAuthenticators(AUTHENTICATORS)
                        .build();

        prompt.authenticate(info);
    }

    private void populateData(int authOtpId, String otpCode,
                              boolean biometricEnabled, boolean loginSaved) {

        JSONObject payload = new JSONObject();
        try {
            payload.put("authOtpId", authOtpId);
            payload.put("otpCode", otpCode);
            payload.put("biometricEnabled", biometricEnabled);
            payload.put("loginSaved", loginSaved);

            System.out.println(payload.toString());
        } catch (JSONException e) {
            e.printStackTrace();
        }

        showLoading(true);

        POSTHelper.postData(payload, OTP_URL, new Callback() {

            @Override
            public void onFailure(@NotNull Call call, @NotNull IOException e) {
                runOnUiThread(() -> {
                    showLoading(false);
                    e.printStackTrace();
                    Toast.makeText(OtpActivity.this,
                            "Network error: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
            }

            @Override
            public void onResponse(@NotNull Call call, @NotNull Response response)
                    throws IOException {
                String responseBody = response.body() != null ? response.body().string() : null;
                runOnUiThread(() -> showLoading(false));

                if (response.isSuccessful() && responseBody != null) {
                    try {
                        Gson gson = new Gson();
                        PolicyDetailsResponse policyDetailsResponse =
                                gson.fromJson(responseBody, PolicyDetailsResponse.class);

                        if (policyDetailsResponse != null && policyDetailsResponse.getStatus() == null) {
                            // ⚡ Run DB operations off the main thread
                            new Thread(() -> {
                                try {
                                    settingsStore.setRememberLogin(
                                            cbRememberLogin.isChecked(),
                                            cbEnableBiometric.isChecked(),
                                            mobile,
                                            policy_id
                                    );

                                    // Back to UI for navigation
                                    runOnUiThread(() -> {
                                        Intent intent = new Intent(OtpActivity.this, MainActivity.class);
                                        intent.putExtra("policy_data", policyDetailsResponse);
                                        startActivity(intent);
                                        finish();
                                    });

                                } catch (Exception e) {
                                    e.printStackTrace();
                                    runOnUiThread(() -> Toast.makeText(OtpActivity.this,
                                            "Failed to save settings", Toast.LENGTH_LONG).show());
                                }
                            }).start();

                        } else {
                            runOnUiThread(() -> Toast.makeText(OtpActivity.this,
                                    "Failed to login", Toast.LENGTH_LONG).show());
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        runOnUiThread(() -> Toast.makeText(OtpActivity.this,
                                "Parse error", Toast.LENGTH_LONG).show());
                    }
                } else {
                    runOnUiThread(() -> Toast.makeText(OtpActivity.this,
                            "Server error: " + response.code(),
                            Toast.LENGTH_LONG).show());
                }
            }
        });
    }






}
