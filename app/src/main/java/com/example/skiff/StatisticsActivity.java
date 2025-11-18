package com.example.skiff;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import com.example.skiff.RequestAdapter;
import com.example.skiff.Request;

// ⚠️ ВАЖНО: Убедитесь, что вы импортировали свой RequestAdapter
import com.example.skiff.RequestAdapter; // <-- ДОБАВЬТЕ ЭТОТ ИМПОРТ!
import com.example.skiff.Request; // <-- И ЭТОТ ТОЖЕ, если еще не импортирован

public class StatisticsActivity extends AppCompatActivity {

    private TextView tvTotalRequests, tvInProgress, tvCompleted;
    private RecyclerView rvActiveRequests, rvCompletedRequests;
    private DatabaseHelper dbHelper;
    private RequestAdapter activeAdapter, completedAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        dbHelper = new DatabaseHelper(this);

        initViews();
        loadStatistics();
    }

    private void initViews() {
        tvTotalRequests = findViewById(R.id.tvTotalRequests);
        tvInProgress = findViewById(R.id.tvInProgress);
        tvCompleted = findViewById(R.id.tvCompleted);

        rvActiveRequests = findViewById(R.id.rvActiveRequests);
        rvCompletedRequests = findViewById(R.id.rvCompletedRequests);

        rvActiveRequests.setLayoutManager(new LinearLayoutManager(this));
        rvCompletedRequests.setLayoutManager(new LinearLayoutManager(this));

        // Если RequestAdapter требует слушателя, передайте null, если не нужно
        activeAdapter = new RequestAdapter(new ArrayList<>(), null);
        completedAdapter = new RequestAdapter(new ArrayList<>(), null);

        rvActiveRequests.setAdapter(activeAdapter);
        rvCompletedRequests.setAdapter(completedAdapter);
    }

    private void loadStatistics() {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<Request> allRequests = dbHelper.getAllRequests();
            List<Request> activeRequests = dbHelper.getRequestsByStatus("В работе");
            List<Request> completedRequests = dbHelper.getRequestsByStatus("Выполнено");

            runOnUiThread(() -> {
                tvTotalRequests.setText(String.valueOf(allRequests.size()));
                tvInProgress.setText(String.valueOf(activeRequests.size()));
                tvCompleted.setText(String.valueOf(completedRequests.size()));

                activeAdapter.updateData(activeRequests);
                completedAdapter.updateData(completedRequests);
            });
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStatistics();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}