package com.example.skiff;


import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity implements RequestAdapter.OnItemClickListener {

    private TextView tvDateTime;
    private Button btnCreateRepair, btnStatistics, btnLogout;
    private Spinner spSortRepair, spSortOther;
    private RecyclerView rvRepairRequests, rvOtherRequests;
    private androidx.cardview.widget.CardView emptyRepairView, emptyOtherView;
    private DatabaseHelper dbHelper;
    private Handler timeHandler;
    private SharedPreferences sharedPreferences;
    private RequestAdapter repairAdapter, otherAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sharedPreferences = getSharedPreferences("user_prefs", MODE_PRIVATE);
        dbHelper = new DatabaseHelper(this);

        initViews();
        setupSpinners();
        setupClickListeners();
        startTimeUpdates();
        loadRequests();
    }

    private void initViews() {
        tvDateTime = findViewById(R.id.tvDateTime);
        btnCreateRepair = findViewById(R.id.btnCreateRequest);
        btnStatistics = findViewById(R.id.btnStatistics);
        btnLogout = findViewById(R.id.btnLogout);
        spSortRepair = findViewById(R.id.spSortRepair);
        spSortOther = findViewById(R.id.spSortOther);

        rvRepairRequests = findViewById(R.id.rvRepairRequests);
        rvOtherRequests = findViewById(R.id.rvOtherRequests);
        emptyRepairView = findViewById(R.id.emptyRepairView);
        emptyOtherView = findViewById(R.id.emptyOtherView);

        rvRepairRequests.setLayoutManager(new LinearLayoutManager(this));
        rvOtherRequests.setLayoutManager(new LinearLayoutManager(this));

        repairAdapter = new RequestAdapter(new ArrayList<>(), this);
        otherAdapter = new RequestAdapter(new ArrayList<>(), this);

        rvRepairRequests.setAdapter(repairAdapter);
        rvOtherRequests.setAdapter(otherAdapter);
    }

    private void setupSpinners() {
        String[] sortOptions = {"По дате (новые)", "По дате (старые)", "По имени А-Я", "По имени Я-А", "По статусу"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, sortOptions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spSortRepair.setAdapter(adapter);
        spSortOther.setAdapter(adapter);

        spSortRepair.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                sortRequests("repair", position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        spSortOther.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                sortRequests("other", position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupClickListeners() {
        btnCreateRepair.setOnClickListener(v -> {
            Intent intent = new Intent(this, CreateRequestActivity.class);
            startActivity(intent);
        });

        btnStatistics.setOnClickListener(v -> {
            Intent intent = new Intent(this, StatisticsActivity.class);
            startActivity(intent);
        });

        btnLogout.setOnClickListener(v -> logoutUser());
    }

    private void startTimeUpdates() {
        timeHandler = new Handler();
        timeHandler.post(new Runnable() {
            @Override
            public void run() {
                updateDateTime();
                timeHandler.postDelayed(this, 1000);
            }
        });
    }

    private void updateDateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault());
        String currentDateTime = sdf.format(new Date());         tvDateTime.setText(currentDateTime);     }          private void loadRequests() {         Executors.newSingleThreadExecutor().execute(() -> {             List<Request> repairRequests = dbHelper.getRequestsByType("Ремонт компьютера");             List<Request> otherRequests = dbHelper.getRequestsByType("Другие услуги");                          runOnUiThread(() -> {                 repairAdapter.updateData(repairRequests);                 otherAdapter.updateData(otherRequests);                                  emptyRepairView.setVisibility(repairRequests.isEmpty() ? View.VISIBLE : View.GONE);                 emptyOtherView.setVisibility(otherRequests.isEmpty() ? View.VISIBLE : View.GONE);             });         });     }          private void sortRequests(String type, int sortBy) {         Executors.newSingleThreadExecutor().execute(() -> {             List<Request> requests = type.equals("repair") ?                  dbHelper.getRequestsByType("Ремонт компьютера") :                  dbHelper.getRequestsByType("Другие услуги");                          switch (sortBy) {                 case 0:                     Collections.sort(requests, (r1, r2) -> compareDates(r2.getDate(), r1.getDate()));                     break;                 case 1:                     Collections.sort(requests, (r1, r2) -> compareDates(r1.getDate(), r2.getDate()));                     break;                 case 2:                     Collections.sort(requests, (r1, r2) -> r1.getClientName().compareToIgnoreCase(r2.getClientName()));                     break;                 case 3:                     Collections.sort(requests, (r1, r2) -> r2.getClientName().compareToIgnoreCase(r1.getClientName()));                     break;                 case 4:                     Collections.sort(requests, (r1, r2) -> r1.getStatus().compareToIgnoreCase(r2.getStatus()));                     break;             }                          runOnUiThread(() -> {                 if (type.equals("repair")) {                     repairAdapter.updateData(requests);                     emptyRepairView.setVisibility(requests.isEmpty() ? View.VISIBLE : View.GONE);                 } else {                     otherAdapter.updateData(requests);                     emptyOtherView.setVisibility(requests.isEmpty() ? View.VISIBLE : View.GONE);                 }             });         });     }          private int compareDates(String date1, String date2) {         try {             SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());             Date d1 = sdf.parse(date1);             Date d2 = sdf.parse(date2);             return d1.compareTo(d2);         } catch (Exception e) {             return 0;         }     }          private void logoutUser() {         SharedPreferences.Editor editor = sharedPreferences.edit();         editor.putBoolean("is_logged_in", false);         editor.remove("user_email");         editor.apply();                  Intent intent = new Intent(this, LoginActivity.class);         startActivity(intent);         finish();     }          @Override     public void onItemClick(Request request) {         Intent intent = new Intent(this, RequestDetailActivity.class);         intent.putExtra("request_id", request.getId());         startActivity(intent);     }          @Override     public void onStatusClick(Request request) {         String newStatus = request.getStatus().equals("В работе") ? "Выполнено" : "В работе";                  Executors.newSingleThreadExecutor().execute(() -> {             if (newStatus.equals("Выполнено")) {                 SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());                 SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());                 String completionDate = dateFormat.format(new Date());                 String completionTime = timeFormat.format(new Date());                                  dbHelper.updateRequestStatus(request.
            getId(), newStatus, completionDate, completionTime);
    } else {
        dbHelper.updateRequestStatus(request.getId(), newStatus, null, null);
    }

        runOnUiThread(() -> {
            loadRequests();
            Toast.makeText(MainActivity.this, "Статус обновлен", Toast.LENGTH_SHORT).show();
        });
    });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRequests();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timeHandler != null) {
            timeHandler.removeCallbacksAndMessages(null);
        }
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}
