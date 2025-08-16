package com.example.kwality;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Toolbar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kwality.controller.CardAdapter;
import com.example.kwality.controller.InvoiceAdapter;
import com.example.kwality.controller.InvoiceItem;
import com.example.kwality.databinding.ActivityMainBinding;
import com.example.kwality.model.CardItem;
import com.example.kwality.model.PaymentScheduleResponse;
import com.example.kwality.model.PolicyDetailsResponse;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class InvoiceActivity extends AppCompatActivity {

    private RecyclerView rvInvoices;
    private PolicyDetailsResponse policy;
    private LinearLayout progressBar;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.invoice);

        rvInvoices = findViewById(R.id.rvSolicitacoes);
        progressBar = findViewById(R.id.fullScreenLoader);


        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        policy = (PolicyDetailsResponse) getIntent().getSerializableExtra("policy_data");

        showLoading(true);
        callInvoiceApi();




    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            // Finaliza a Activity (voltar)
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void callInvoiceApi() {
        new Thread(() -> {
            try {

                String policyId  = policy.getPolicyNumber();


                    String API_URL_BASE = "http://35.223.215.217:8080/insurance/api/v1/payments/paymentSchedule?policyNumber="+policyId+"&paymentStatus=UNPAID&paymentStatus=PAID";
                                         //  http://35.223.215.217:8080/insurance/api/v1/payments/paymentSchedule?paymentStatus=UNPAID&paymentStatus=ERROR&paymentStatus=PAID&policyNumber=INS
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
                        Type listType = new TypeToken<List<PaymentScheduleResponse>>() {}.getType();
                        List<PaymentScheduleResponse> paymentSchedules = gson.fromJson(response.toString(), listType);


                        System.out.println(paymentSchedules);
                        if (paymentSchedules.size()>0) {
                            List<InvoiceItem> invoiceList = new ArrayList<>();

                            for (PaymentScheduleResponse ps:paymentSchedules) {

                                int iconResId = android.R.drawable.ic_menu_send;
                                InvoiceItem item = new InvoiceItem(ps.getRepaymentMonth()+"/"+ps.getRepaymentYear()+" - "+formatValue(ps.getRepaymentAmount())+" "+policy.getCurrency(),
                                        "Estado : "+ ps.getPaymentStatus(), iconResId);
                                invoiceList.add(item);

                            }

                            setAdapter(invoiceList);


                        } else {
                            Toast.makeText(InvoiceActivity.this, "Sem dívidas", Toast.LENGTH_LONG).show();
                        }


                    });


            } catch (Exception e) {
                e.printStackTrace();
                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(InvoiceActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }


    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        rvInvoices.setVisibility(!show ? View.VISIBLE : View.GONE);
    }

    public void setAdapter(List<InvoiceItem> items){

        InvoiceAdapter adapter = new InvoiceAdapter(items, new InvoiceAdapter.OnInvoiceClickListener() {
            @Override
            public void onItemClick(InvoiceItem item) {

            }

            @Override
            public void onButtonClick(InvoiceItem item) {
                Intent intent = new Intent(InvoiceActivity.this, PaymentActivity.class);
                intent.putExtra("policy_data", policy);
                startActivity(intent);

            }
        });
        rvInvoices.setLayoutManager(new LinearLayoutManager(this));
        rvInvoices.setAdapter(adapter);
        showLoading(false);
    }

    public static String formatValue(BigDecimal valor) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(new Locale("pt", "BR"));
        symbols.setDecimalSeparator(',');
        symbols.setGroupingSeparator('.');

        DecimalFormat format = new DecimalFormat("#,##0.00", symbols);

        return format.format(valor);
    }


}