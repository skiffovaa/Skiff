package com.example.skiff;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class RequestDetailActivity extends AppCompatActivity {

    private TextView tvClientName, tvPhone, tvModel, tvProblem, tvType, tvDate, tvStatus;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_request_detail);

        dbHelper = new DatabaseHelper(this);

        initViews();
        loadRequestDetails();
    }

    private void initViews() {
        tvClientName = findViewById(R.id.tvClientName);
        tvPhone = findViewById(R.id.tvPhone);
        tvModel = findViewById(R.id.tvModel);
        tvProblem = findViewById(R.id.tvProblem);
        tvType = findViewById(R.id.tvType);
        tvDate = findViewById(R.id.tvDate);
        tvStatus = findViewById(R.id.tvStatus);
    }

    private void loadRequestDetails() {
        int requestId = getIntent().getIntExtra("request_id", -1);

        if (requestId != -1) {
            new Thread(() -> {
                // Здесь должен быть код для загрузки деталей заявки из базы данных
                // Пока просто установим заглушку
                runOnUiThread(() -> {
                    tvClientName.setText("Детали заявки #" + requestId);
                    tvPhone.setText("Телефон: ...");
                    tvModel.setText("Модель: ...");
                    tvProblem.setText("Проблема: ...");
                    tvType.setText("Тип: ...");
                    tvDate.setText("Дата: ...");
                    tvStatus.setText("Статус: ...");
                });
            }).start();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}