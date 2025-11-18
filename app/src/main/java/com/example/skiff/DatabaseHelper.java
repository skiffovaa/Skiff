package com.example.skiff;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "ComputerRepair.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_USERS = "users";
    private static final String TABLE_REQUESTS = "repair_requests";

    private static final String COLUMN_USER_ID = "user_id";
    private static final String COLUMN_EMAIL = "email";
    private static final String COLUMN_PASSWORD = "password";

    private static final String COLUMN_ID = "_id";
    private static final String COLUMN_CLIENT_NAME = "client_name";
    private static final String COLUMN_PHONE = "phone";
    private static final String COLUMN_DEVICE_MODEL = "device_model";
    private static final String COLUMN_PROBLEM_DESCRIPTION = "problem_description";
    private static final String COLUMN_REQUEST_TYPE = "request_type";
    private static final String COLUMN_DATE = "date";
    private static final String COLUMN_TIME = "time";
    private static final String COLUMN_STATUS = "status";
    private static final String COLUMN_COMPLETION_DATE = "completion_date";
    private static final String COLUMN_COMPLETION_TIME = "completion_time";

    private static final String CREATE_TABLE_USERS =
            "CREATE TABLE " + TABLE_USERS + "(" +
                    COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    COLUMN_EMAIL + " TEXT UNIQUE," +
                    COLUMN_PASSWORD + " TEXT" +
                    ")";

    private static final String CREATE_TABLE_REQUESTS =
            "CREATE TABLE " + TABLE_REQUESTS + "(" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    COLUMN_CLIENT_NAME + " TEXT NOT NULL," +
                    COLUMN_PHONE + " TEXT NOT NULL," +
                    COLUMN_DEVICE_MODEL + " TEXT NOT NULL," +
                    COLUMN_PROBLEM_DESCRIPTION + " TEXT NOT NULL," +
                    COLUMN_REQUEST_TYPE + " TEXT NOT NULL," +
                    COLUMN_DATE + " TEXT NOT NULL," +
                    COLUMN_TIME + " TEXT NOT NULL," +
                    COLUMN_STATUS + " TEXT DEFAULT 'В работе'," +
                    COLUMN_COMPLETION_DATE + " TEXT," +
                    COLUMN_COMPLETION_TIME + " TEXT" +
                    ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_REQUESTS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_REQUESTS);
        onCreate(db);
    }

    public boolean registerUser(String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_PASSWORD, password);

        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean checkUserCredentials(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_USER_ID};
        String selection = COLUMN_EMAIL + " = ? AND " + COLUMN_PASSWORD + " = ?";
        String[] selectionArgs = {email, password};

        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();

        return count > 0;
    }

    public long addRequest(Request request) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_CLIENT_NAME, request.getClientName());
        values.put(COLUMN_PHONE, request.getPhone());
        values.put(COLUMN_DEVICE_MODEL, request.getDeviceModel());
        values.put(COLUMN_PROBLEM_DESCRIPTION, request.getProblemDescription());
        values.put(COLUMN_REQUEST_TYPE, request.getRequestType());
        values.put(COLUMN_DATE, request.getDate());
        values.put(COLUMN_TIME, request.getTime());
        values.put(COLUMN_STATUS, request.getStatus());

        return db.insert(TABLE_REQUESTS, null, values);
    }

    public List<Request> getAllRequests() {
        List<Request> requests = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_REQUESTS, null, null, null, null, null,
                COLUMN_DATE + " DESC, " + COLUMN_TIME + " DESC");

        if (cursor.moveToFirst()) {
            do {
                Request request = cursorToRequest(cursor);
                requests.add(request);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return requests;
    }

    public List<Request> getRequestsByType(String type) {
        List<Request> requests = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COLUMN_REQUEST_TYPE + " = ?";
        String[] selectionArgs = {type};

        Cursor cursor = db.query(TABLE_REQUESTS, null, selection, selectionArgs,
                null, null, COLUMN_DATE + " DESC, " + COLUMN_TIME + " DESC");

        if (cursor.moveToFirst()) {
            do {
                Request request = cursorToRequest(cursor);
                requests.add(request);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return requests;
    }

    public List<Request> getRequestsByStatus(String status) {
        List<Request> requests = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COLUMN_STATUS + " = ?";
        String[] selectionArgs = {status};

        Cursor cursor = db.query(TABLE_REQUESTS, null, selection, selectionArgs,
                null, null, COLUMN_DATE + " DESC, " + COLUMN_TIME + " DESC");

        if (cursor.moveToFirst()) {
            do {
                Request request = cursorToRequest(cursor);
                requests.add(request);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return requests;
    }

    public boolean updateRequestStatus(int id, String status, String completionDate, String completionTime) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_STATUS, status);

        if (completionDate != null) {
            values.put(COLUMN_COMPLETION_DATE, completionDate);
        }
        if (completionTime != null) {
            values.put(COLUMN_COMPLETION_TIME, completionTime);
        }

        int rowsAffected = db.update(TABLE_REQUESTS, values,
                COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        return rowsAffected > 0;
    }

    private Request cursorToRequest(Cursor cursor) {
        Request request = new Request();
        request.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
        request.setClientName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CLIENT_NAME)));
        request.setPhone(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE)));
        request.setDeviceModel(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DEVICE_MODEL)));
        request.setProblemDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PROBLEM_DESCRIPTION)));
        request.setRequestType(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_REQUEST_TYPE)));
        request.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)));
        request.setTime(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TIME)));
        request.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS)));
        request.setCompletionDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COMPLETION_DATE)));
        request.setCompletionTime(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COMPLETION_TIME)));
        return request;
    }
}