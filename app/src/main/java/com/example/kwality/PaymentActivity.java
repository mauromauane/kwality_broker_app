package com.example.kwality;


import android.graphics.Canvas;
import android.graphics.pdf.PdfDocument;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ViewFlipper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kwality.model.PolicyDetailsResponse;
import com.google.android.gms.location.FusedLocationProviderClient;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;
import java.util.Random;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class PaymentActivity extends AppCompatActivity {
    private ViewFlipper formSteps;
    private int stepIndex = 0;

    private Button btnAnterior, btnProximo, btnExportPdf;
    PolicyDetailsResponse policy;



    private ImageView stepIcon1, stepIcon2, stepIcon3;
    private TextView repaymentAmountLabel,repaymentPeriodLabel,policyNumberLabel,policyInsuredLabel,policyStartDateLabel,policyEndDateLabel,policyFrequencyLabel;
    private TextView repaymentAmountLabelConf,repaymentPeriodLabelConf,policyNumberLabelConf,paymentMethodConf,mobileNumberConf;
    private EditText inputMobileNumber;
    private TextView paidAmountLabel;
    private TextView paymentPeriod;
    private TextView paymentMethodProof;
    private TextView paymentDateProof;
    private TextView transactionIDProof;
    private TextView paymentStatus;
    private TextView insuredProof;
    private TextView policyNumberProof;
    private TextView paymentFrequencyProof;
    private TextView expiryDateProof;
    TextView tvTotalTaxAmount;

    EditText inputDataFim;
    Spinner spinnerMetodoPagamento;

    private TextView tvProofTaxa,tvTaxaAmount,
            tvProofTotalPago,
            tvProofMetodo,
            tvProofData,
            tvProofTxnId,
            tvProofReference,
            tvProofStartDate,
            tvProofEndDate;

    private final OkHttpClient httpClient = new OkHttpClient();
    FrameLayout loader;
    private View scrollProof;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.payment_layout);
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);

        policy = (PolicyDetailsResponse) getIntent().getSerializableExtra("policy_data");
        loader = findViewById(R.id.loaderOverlay_);

        stepIcon1 = findViewById(R.id.stepIcon1);
        stepIcon2 = findViewById(R.id.stepIcon3);
        stepIcon3 = findViewById(R.id.stepIcon4);


        repaymentAmountLabel = findViewById(R.id.repaymentAmountLabel);
        repaymentPeriodLabel = findViewById(R.id.repaymentPeriodLabel);
        inputMobileNumber = findViewById(R.id.inputMobileNumber);
        policyNumberLabel = findViewById(R.id.policyNumberLabel);
        policyInsuredLabel = findViewById(R.id.policyInsuredLabel);
        policyStartDateLabel = findViewById(R.id.policyStartDateLabel);
        policyEndDateLabel = findViewById(R.id.policyEndDateLabel);
        policyFrequencyLabel = findViewById(R.id.policyFrequencyLabel);

        repaymentAmountLabelConf = findViewById(R.id.repaymentAmountLabelConf);
        repaymentPeriodLabelConf = findViewById(R.id.repaymentPeriodLabelConf);
        policyNumberLabelConf = findViewById(R.id.policyNumberLabelConf);
        policyNumberLabelConf = findViewById(R.id.policyNumberLabelConf);
        paymentMethodConf = findViewById(R.id.paymentMethodConf);
        mobileNumberConf = findViewById(R.id.mobileNumberConf);


        paidAmountLabel = findViewById(R.id.paidAmountLabel);
        paymentPeriod = findViewById(R.id.paymentPeriod);
        paymentMethodProof = findViewById(R.id.paymentMethodProof);
        paymentDateProof = findViewById(R.id.paymentDateProof);
        transactionIDProof = findViewById(R.id.transactionIDProof);
        paymentStatus = findViewById(R.id.paymentStatus);
        insuredProof = findViewById(R.id.insuredProof);
        policyNumberProof = findViewById(R.id.policyNumberProof);
        paymentFrequencyProof = findViewById(R.id.paymentFrequencyProof);
        expiryDateProof = findViewById(R.id.expiryDateProof);
        scrollProof = findViewById(R.id.scrollProof);

        if (policy != null) {

            String amountCCY = formatValue(policy.getAmount())+" "+policy.getCurrency();
            String repaymentPeriod = policy.getStartDate()+" a "+policy.getEndDate();
            repaymentAmountLabel.setText(amountCCY);
            repaymentPeriodLabel.setText(repaymentPeriod);
            policyNumberLabel.setText(policy.getPolicyNumber());
            policyInsuredLabel.setText(policy.getInsuredPerson().getFullName());
            policyStartDateLabel.setText(policy.getStartDate());
            policyEndDateLabel.setText(policy.getEndDate());
            policyFrequencyLabel.setText(policy.getFrequencyName());

        }

        String inputMobileNumberText = inputMobileNumber.getText().toString();

        formSteps = findViewById(R.id.formSteps);
        btnAnterior = findViewById(R.id.btnAnterior);
        btnProximo = findViewById(R.id.btnProximo);
        btnExportPdf = findViewById(R.id.btnExportPdf);


        // Navigate backwards
        btnAnterior.setOnClickListener(v -> {
            if (stepIndex > 0) {
                stepIndex--;
                formSteps.setDisplayedChild(stepIndex);
                updateStepIndicator();
            }
        });

        // Navigate forwards
        btnProximo.setOnClickListener(v -> {
            // Before showing the Confirmação screen, fill in the labels
            if (stepIndex == 0) {
                preencherConfirmacao();
                stepIndex++;
                formSteps.setDisplayedChild(stepIndex);
                updateStepIndicator();
                return;
            }
            if(stepIndex == 1){
                populateProofStep() ;
                return;
            }
            // Advance if there are more steps
            if (stepIndex < formSteps.getChildCount() - 1) {
                stepIndex++;
                formSteps.setDisplayedChild(stepIndex);
                updateStepIndicator();
            } else {

                finish();

            }
        });
        updateStepIndicator();


        spinnerMetodoPagamento = findViewById(R.id.spinnerMetodoPagamento_);

        String[] paymentMethods = new String[]{"MPESA", "EMOLA", "MKESH"};

        ArrayAdapter<String> paymentAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                paymentMethods
        );

        paymentAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMetodoPagamento.setAdapter(paymentAdapter);



    }


    private void preencherConfirmacao() {

        repaymentAmountLabelConf.setText(repaymentAmountLabel.getText());
        repaymentPeriodLabelConf.setText(repaymentPeriodLabel.getText());
        policyNumberLabelConf.setText(policy.getPolicyNumber());
        paymentMethodConf.setText(spinnerMetodoPagamento.getSelectedItem().toString());
        mobileNumberConf.setText( inputMobileNumber.getText().toString());
    }




    private void updateStepIndicator() {
        // array para facilitar
        ImageView[] icons = {stepIcon1, stepIcon2, stepIcon3};
        int lastIndex = icons.length - 1;

        for (int i = 0; i < icons.length; i++) {
            if (i <= stepIndex) {
                // passos concluídos ou atual: círculo verde + check
                icons[i].setBackgroundResource(R.drawable.circle_green);
                icons[i].setImageResource(R.drawable.ic_baseline_check_24);
            } else {
                // passos futuros: círculo cinza + ícone padrão
                icons[i].setBackgroundResource(R.drawable.circle_gray);
                // se quiser trocar o src por outro ícone, faça aqui;
                // por simplicidade mantemos o mesmo:
                icons[i].setImageResource(R.drawable.ic_baseline_check_24);
            }
        }
        btnAnterior.setVisibility((stepIndex == 0 || stepIndex == lastIndex)
                ? View.GONE : View.VISIBLE);

        // change “Próximo” → “Concluir”
        btnProximo.setText(stepIndex == lastIndex ? "Concluir" : "Próximo");

        // only show Export button on the very last screen
        btnExportPdf.setVisibility(stepIndex == lastIndex
                ? View.VISIBLE : View.GONE);
    }

    private void populateProofStep() {

        JSONObject payload = new JSONObject();
        try {

            payload.put("paymentIds", new JSONArray().put(3));
            payload.put("amount", "1800.00");
            payload.put("mobileNumber", "258"+inputMobileNumber.getText().toString());
            payload.put("policeNumber", policy.getPolicyNumber());
            payload.put("paymentMethod", paymentMethodConf.getText());

            System.out.println(payload.toString());

        } catch (JSONException e) {
            e.printStackTrace();
        }

        // show a loader if you have one
        loader.setVisibility(View.VISIBLE);

        paidAmountLabel.setText(repaymentAmountLabel.getText());
        paymentPeriod.setText(repaymentPeriodLabelConf.getText());
        paymentMethodProof.setText(paymentMethodConf.getText());
        paymentStatus.setText("Submetido");
        insuredProof.setText(policy.getPolicyNumber());
        policyNumberProof.setText(policy.getInsuredPerson().getFullName());
        paymentFrequencyProof.setText(policyFrequencyLabel.getText());
        expiryDateProof.setText(policy.getEndDate());


        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        paymentDateProof.setText(sdf.format(new Date()));
        transactionIDProof.setText(IdGenerator.randomAlphanumeric(10));

        postProofData(payload, new Callback() {
            @Override
            public void onFailure(@NotNull Call call, @NotNull IOException e) {
                runOnUiThread(() -> {
                   // showLoading(false);
                    loader.setVisibility(View.GONE);
                    stepIndex++;
                    formSteps.setDisplayedChild(stepIndex);
                    updateStepIndicator();
                });
            }

            @Override
            public void onResponse(@NotNull Call call, @NotNull Response response)
                    throws IOException {
                runOnUiThread(() -> {
                    loader.setVisibility(View.GONE);
                    System.out.println(response);
                    if (response.isSuccessful()) {
                        // advance to step 2
                        stepIndex++;
                        formSteps.setDisplayedChild(stepIndex);
                        updateStepIndicator();


                    } else {
                        Toast.makeText(PaymentActivity.this,
                                "Server error: " + response.code(),
                                Toast.LENGTH_LONG).show();
                    }
                });
            }
        });





    }


    private void exportProofToPdf() {
        // 1) Measure & layout the view
        int specW = View.MeasureSpec.makeMeasureSpec(
                scrollProof.getWidth(), View.MeasureSpec.EXACTLY);
        int specH = View.MeasureSpec.makeMeasureSpec(
                0, View.MeasureSpec.UNSPECIFIED);
        scrollProof.measure(specW, specH);
        scrollProof.layout(0, 0,
                scrollProof.getMeasuredWidth(),
                scrollProof.getMeasuredHeight());

        // 2) Create the PDF document
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(
                scrollProof.getMeasuredWidth(),
                scrollProof.getMeasuredHeight(),
                1
        ).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        // 3) Draw the view onto the PDF page
        scrollProof.draw(canvas);
        document.finishPage(page);

        // 4) Write the PDF to a file
        String filename = "comprovativo.pdf";
        File file = new File(getExternalFilesDir(null), filename);
        try (FileOutputStream out = new FileOutputStream(file)) {
            document.writeTo(out);
            Toast.makeText(this,
                    "PDF salvo em:\n" + file.getAbsolutePath(),
                    Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this,
                    "Erro ao gerar PDF: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        } finally {
            document.close();
        }
    }




    private void postProofData(JSONObject payload, Callback cb) {
        RequestBody body = RequestBody.create(
                payload.toString(),
                MediaType.get("application/json; charset=utf-8")
        );
        Request request = new Request.Builder()
                .url("http://35.223.215.217:8080/insurance/api/v1/payments/submit")  // <-- your URL here
                .post(body)
                .build();

        httpClient.newCall(request).enqueue(cb);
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

    public static String formatValue(BigDecimal valor) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(new Locale("pt", "BR"));
        symbols.setDecimalSeparator(',');
        symbols.setGroupingSeparator('.');

        DecimalFormat format = new DecimalFormat("#,##0.00", symbols);

        return format.format(valor);
    }


}

class IdGenerator {
    private static final String ALPHANUM = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
            + "abcdefghijklmnopqrstuvwxyz"
            + "0123456789";
    private static final SecureRandom rnd = new SecureRandom();

    public static String randomAlphanumeric(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int idx = rnd.nextInt(ALPHANUM.length());
            sb.append(ALPHANUM.charAt(idx));
        }
        return sb.toString();
    }
}


