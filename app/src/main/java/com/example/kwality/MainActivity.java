package com.example.kwality;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import com.example.kwality.controller.CardAdapter;
import com.example.kwality.model.CardItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kwality.databinding.ActivityMainBinding;
import com.example.kwality.model.PolicyDetailsResponse;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private RecyclerView recyclerView;
    private CardAdapter adapter;
    private List<CardItem> itemList;
    private TextView topNameLabel;
    private TextView policyIdLabel;
    private TextView nextPaymentDate;
    private TextView policyStatusLabel;
    private TextView planNameLabel;
    PolicyDetailsResponse policy;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        topNameLabel  = findViewById(R.id.subtitleLabel);
        policyIdLabel  = findViewById(R.id.policyLabel);
        nextPaymentDate  = findViewById(R.id.repaymentDateLabel);
        policyStatusLabel  = findViewById(R.id.policyStatusLabel);
        planNameLabel  = findViewById(R.id.planNameLabel);

         policy = (PolicyDetailsResponse) getIntent().getSerializableExtra("policy_data");

        if (policy != null) {
            String name = policy.getInsuredPerson().getFullName();
            topNameLabel.setText(name);
            policyIdLabel.setText(policy.getPolicyNumber());
            policyStatusLabel.setText(policy.getPolicyStatus());
            planNameLabel.setText(policy.getSubProductName());
            nextPaymentDate.setText(policy.getEndPaymentDate());
        }






        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));

        itemList = new ArrayList<>();
        itemList.add(new CardItem("Facturas", R.drawable.ic_baseline_newspaper_24));
        itemList.add(new CardItem("Pagamentos", R.drawable.ic_baseline_payment_24));
        itemList.add(new CardItem("Detalhes da Apólice", R.drawable.ic_baseline_details_24));
        itemList.add(new CardItem("Histórico", R.drawable.ic_baseline_history_24));
        itemList.add(new CardItem("Notificações", R.drawable.ic_baseline_notifications_24));
        itemList.add(new CardItem("Configurações", R.drawable.ic_baseline_settings_suggest_24));

        adapter = new CardAdapter(itemList, item -> {
            switch (item.getTitle()) {
                case "Facturas":
                    Intent intent_ = new Intent(MainActivity.this, InvoiceActivity.class);
                    intent_.putExtra("policy_data", policy);
                    startActivity(intent_);
                    break;
                case "Pagamentos":
                    Intent intent = new Intent(MainActivity.this, PaymentActivity.class);
                    intent.putExtra("policy_data", policy);
                    startActivity(intent);
                    break;
                default:
                    Toast.makeText(this, "Clicado: " + item.getTitle(), Toast.LENGTH_SHORT).show();
                    break;
            }
        });




        recyclerView.setAdapter(adapter);

/*
        BottomNavigationView nav = findViewById(R.id.bottom_navigation);

        nav.setOnNavigationItemSelectedListener(item -> {
            Fragment sel;
            switch (item.getItemId()) {
                case R.id.navigation_notifications:
                    sel = new SecondFragment();
                    break;
                case R.id.navigation_dashboard:
                default:
                    sel = new FirstFragment();
                    break;
            }
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.navigation_home, sel)
                    .commit();
            return true;
        }); */
    }

}