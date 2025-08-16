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

        // social buttons (inside the inner LinearLayout)
        ibApple    = findViewById(R.id.btnApple);
        ibFacebook = findViewById(R.id.btnFacebook);
        ibGoogle   = findViewById(R.id.btnGoogle);

        // handle Login tap
      /*  btnLogin.setOnClickListener(v -> {
            String email = etLoginEmail.getText().toString().trim();
            String pass  = etLoginPassword.getText() .toString();

          /*  if (email.isEmpty()) {
                etLoginEmail.setError("Email required");
                etLoginEmail.requestFocus();
                return;
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etLoginEmail.setError("Enter a valid email");
                etLoginEmail.requestFocus();
                return;
            }
            if (pass.isEmpty()) {
                etLoginPassword.setError("Password required");
                etLoginPassword.requestFocus();
                return;
            }
            if (pass.length() < 6) {
                etLoginPassword.setError("Min 6 characters");
                etLoginPassword.requestFocus();
                return;
            }
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish(); // close this activity so the user can't return to it
          //  Toast.makeText(this, "Logging in…", Toast.LENGTH_SHORT).show();
        }); */

        btnLogin.setOnClickListener(v -> {
            showLoading(true);
            callPolicyDetailsApi();
        });

        // handle Apple login
        ibApple.setOnClickListener(v -> {
            // TODO: trigger Apple sign-in flow
            Toast.makeText(this, "Sign in with Apple", Toast.LENGTH_SHORT).show();
        });

        // handle Facebook login
        ibFacebook.setOnClickListener(v -> {
            // TODO: trigger Facebook login SDK
            Toast.makeText(this, "Sign in with Facebook", Toast.LENGTH_SHORT).show();
        });

        // handle Google login
        ibGoogle.setOnClickListener(v -> {
            // TODO: trigger Google Sign-In API
            Toast.makeText(this, "Sign in with Google", Toast.LENGTH_SHORT).show();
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
                    String API_URL_BASE = "http://35.223.215.217:8080/insurance/api/v1/policies/details?policyNumber="+policy+"&phoneNumber=258"+mobile;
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
                        PolicyDetailsResponse policyDetailsResponse = gson.fromJson(response.toString(), PolicyDetailsResponse.class);



                        if (policyDetailsResponse.getStatus() == null) {

                            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                            intent.putExtra("policy_data", policyDetailsResponse);
                            startActivity(intent);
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
