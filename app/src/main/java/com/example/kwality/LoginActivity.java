package com.example.kwality;


import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kwality.R;
import com.example.kwality.controller.BiometricLoginActivity;
import com.example.kwality.controller.LoginOTPResponse;
import com.example.kwality.controller.OtpActivity;
import com.example.kwality.model.PolicyDetailsResponse;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.Gson;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText mobileNumber;
    private TextInputEditText policyId;
    private Button btnLogin;
    private MaterialButton ibApple, ibFacebook, ibGoogle;
    private FrameLayout flLoadingOverlay;
    private ProgressBar pbLogin;

    private static final String TAG = "LoginActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_card);

        // find views
        mobileNumber    = findViewById(R.id.mobileNumber);
        policyId = findViewById(R.id.policyId);
        btnLogin        = findViewById(R.id.btnLogin);
        flLoadingOverlay = findViewById(R.id.flLoadingOverlay);

        btnLogin.setOnClickListener(v -> {
            showLoading(true);
            callPolicyDetailsApi();

          //  Intent intent = new Intent(LoginActivity.this, OtpActivity.class);
           // intent.putExtra("policy_data", policyDetailsResponse);*
           // startActivity(intent);
        });


    }

    private void showLoading(boolean show) {
        flLoadingOverlay.setVisibility(show ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!show);
    }

    private void callPolicyDetailsApi() {
        new Thread(() -> {
            try {

                String mobile = mobileNumber.getText().toString().trim();
                String policy  = policyId.getText() .toString();

                if(mobile.isEmpty()){

                }
                else if(policy.isEmpty())
                {

                }
                else {
                    String API_URL_BASE = "http://35.223.215.217:8080/insurance/api/v1/login?policyNumber="+policy+"&phoneNumber=258"+mobile;
                    URL url = new URL(API_URL_BASE);
                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                    connection.setRequestMethod("GET");

                    int responseCode = connection.getResponseCode();
                    StringBuilder response = new StringBuilder();

                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(connection.getInputStream())
                    );

                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }

                    reader.close();

                    // Handle result on UI thread
                    new Handler(Looper.getMainLooper()).post(() -> {
                        showLoading(false);

                        Gson gson = new Gson();
                        LoginOTPResponse loginOTPResponse = gson.fromJson(response.toString(), LoginOTPResponse.class);


                        if (loginOTPResponse != null) {
                            if(loginOTPResponse.getAuthOtpIid()>0) {
                                Intent intent = new Intent(LoginActivity.this, OtpActivity.class);
                                intent.putExtra("policy_id", policy);
                                intent.putExtra("mobile", mobile);
                                intent.putExtra("otp_id", String.valueOf(loginOTPResponse.getAuthOtpIid()));
                                startActivity(intent);
                            }
                            else{
                                Toast.makeText(LoginActivity.this, "Invalid OTP ", Toast.LENGTH_LONG).show();
                            }
                        } else {
                            Toast.makeText(LoginActivity.this, "User not found ", Toast.LENGTH_LONG).show();
                        }


                    });
                }

            } catch (Exception e) {
                e.printStackTrace();
                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(LoginActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }
}
