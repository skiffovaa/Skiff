package com.example.skiff;



import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class CreateRequestActivity extends AppCompatActivity {

    private Spinner spRequestType;
    private com.google.android.material.textfield.TextInputEditText etClientName, etPhone, etModel, etProblem;
    private Button btnSelectDate, btnSelectTime, btnSave;
    private TextView tvSelectedDateTime;
    private Calendar selectedDateTime;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_request);

        dbHelper = new DatabaseHelper(this);
        selectedDateTime = Calendar.getInstance();

        initViews();
        setupSpinner();
        setupClickListeners();
    }

    private void initViews() {
        spRequestType = findViewById(R.id.spRequestType);
        etClientName = findViewById(R.id.etClientName);
        etPhone = findViewById(R.id.etPhone);
        etModel = findViewById(R.id.etModel);
        etProblem = findViewById(R.id.etProblem);
        btnSelectDate = findViewById(R.id.btnSelectDate);
        btnSelectTime = findViewById(R.id.btnSelectTime);
        btnSave = findViewById(R.id.btnSave);
        tvSelectedDateTime = findViewById(R.id.tvSelectedDateTime);

        updateDateTimeText();
    }

    private void setupSpinner() {
        String[] requestTypes = {
                "Ремонт компьютера",
                "Установка ПО",
                "Чистка от пыли",
                "Апгрейд комплектующих",
                "Консультация",
                "Другие услуги"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, requestTypes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spRequestType.setAdapter(adapter);
    }

    private void setupClickListeners() {
        btnSelectDate.setOnClickListener(v -> showDatePicker());
        btnSelectTime.setOnClickListener(v -> showTimePicker());
        btnSave.setOnClickListener(v -> saveRequest());
    }

    private void showDatePicker() {
        DatePickerDialog datePicker = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    selectedDateTime.set(Calendar.YEAR, year);
                    selectedDateTime.set(Calendar.MONTH, month);
                    selectedDateTime.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    updateDateTimeText();
                },
                selectedDateTime.get(Calendar.YEAR),
                selectedDateTime.get(Calendar.MONTH),
                selectedDateTime.get(Calendar.DAY_OF_MONTH)
        );
        datePicker.show();
    }

    private void showTimePicker() {
        TimePickerDialog timePicker = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    selectedDateTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    selectedDateTime.set(Calendar.MINUTE, minute);
                    updateDateTimeText();
                },
                selectedDateTime.get(Calendar.HOUR_OF_DAY),
                selectedDateTime.get(Calendar.MINUTE),
                true
        );
        timePicker.show();
    }

    private void updateDateTimeText() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
        tvSelectedDateTime.setText("Выбрано: " + sdf.format(selectedDateTime.getTime()));
    }

    private void saveRequest() {
        String clientName = etClientName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String model = etModel.getText().toString().trim();
        String problem = etProblem.getText().toString().trim();
        String requestType = spRequestType.getSelectedItem().toString();

        if (clientName.isEmpty() || phone.isEmpty() || model.isEmpty() || problem.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

        String date = dateFormat.format(selectedDateTime.getTime());
        String time = timeFormat.format(selectedDateTime.getTime());

        Request request = new Request();
        request.setClientName(clientName);
        request.setPhone(phone);
        request.setDeviceModel(model);
        request.setProblemDescription(problem);
        request.setRequestType(requestType);
        request.setDate(date);
        request.setTime(time);
        request.setStatus("В работе");

        long result = dbHelper.addRequest(request);

        if (result != -1) {
            Toast.makeText(this, "Заявка создана успешно!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Ошибка при создании заявки", Toast.LENGTH_SHORT).show();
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

