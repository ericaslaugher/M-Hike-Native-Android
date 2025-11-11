package com.example.mhike;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "mhike.db";

    private static final int DATABASE_VERSION = 5;


    public static final String TABLE_HIKE = "hike";
    public static final String COLUMN_HIKE_ID = "_id";
    public static final String COLUMN_HIKE_NAME = "name";
    public static final String COLUMN_HIKE_LOCATION = "location";
    public static final String COLUMN_HIKE_DATE = "date";
    public static final String COLUMN_HIKE_PARKING = "parking_available";
    public static final String COLUMN_HIKE_LENGTH = "length";
    public static final String COLUMN_HIKE_DIFFICULTY = "difficulty";
    public static final String COLUMN_HIKE_DESCRIPTION = "description";
    public static final String COLUMN_HIKE_TRANSPORT = "transport";
    public static final String COLUMN_HIKE_EST_TIME = "est_time";
    public static final String COLUMN_HIKE_COVER_IMAGE = "cover_image_path";

    public static final String TABLE_OBSERVATION = "observation";
    public static final String COLUMN_OBS_ID = "_id";
    public static final String COLUMN_OBS_NAME = "obs_name";
    public static final String COLUMN_OBS_TIME = "obs_time";
    public static final String COLUMN_OBS_COMMENT = "obs_comment";
    public static final String COLUMN_OBS_HIKE_ID = "hike_id";
    public static final String COLUMN_OBS_IMAGE_PATH = "image_path";


    public static final String TABLE_USER = "user";
    public static final String COLUMN_USER_ID = "_id";
    public static final String COLUMN_USER_NAME = "username";
    public static final String COLUMN_USER_PASSWORD = "password";

    private static final String CREATE_TABLE_HIKE = "CREATE TABLE " + TABLE_HIKE + " (" +
            COLUMN_HIKE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_HIKE_NAME + " TEXT NOT NULL, " +
            COLUMN_HIKE_LOCATION + " TEXT NOT NULL, " +
            COLUMN_HIKE_DATE + " TEXT NOT NULL, " +
            COLUMN_HIKE_PARKING + " INTEGER NOT NULL, " +
            COLUMN_HIKE_LENGTH + " REAL NOT NULL, " +
            COLUMN_HIKE_DIFFICULTY + " TEXT NOT NULL, " +
            COLUMN_HIKE_DESCRIPTION + " TEXT, " +
            COLUMN_HIKE_TRANSPORT + " TEXT, " +
            COLUMN_HIKE_EST_TIME + " TEXT, " +
            COLUMN_HIKE_COVER_IMAGE + " TEXT" +
            ");";

    private static final String CREATE_TABLE_OBSERVATION = "CREATE TABLE " + TABLE_OBSERVATION + " (" +
            COLUMN_OBS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_OBS_NAME + " TEXT NOT NULL, " +
            COLUMN_OBS_TIME + " TEXT NOT NULL, " +
            COLUMN_OBS_COMMENT + " TEXT, " +
            COLUMN_OBS_IMAGE_PATH + " TEXT, " +
            COLUMN_OBS_HIKE_ID + " INTEGER NOT NULL, " +
            "FOREIGN KEY(" + COLUMN_OBS_HIKE_ID + ") REFERENCES " + TABLE_HIKE + "(" + COLUMN_HIKE_ID + ")" +
            ");";

    private static final String CREATE_TABLE_USER = "CREATE TABLE " + TABLE_USER + " (" +
            COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_USER_NAME + " TEXT NOT NULL UNIQUE, " +
            COLUMN_USER_PASSWORD + " TEXT NOT NULL" +
            ");";


    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_HIKE);
        db.execSQL(CREATE_TABLE_OBSERVATION);
        db.execSQL(CREATE_TABLE_USER);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Hàm này sẽ chạy vì version 4 != 5
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_OBSERVATION);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HIKE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER);
        onCreate(db);
    }


    public long addUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_USER_NAME, username);
        cv.put(COLUMN_USER_PASSWORD, password);
        return db.insert(TABLE_USER, null, cv);
    }

    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = { COLUMN_USER_ID };
        String selection = COLUMN_USER_NAME + " = ?" + " AND " + COLUMN_USER_PASSWORD + " = ?";
        String[] selectionArgs = { username, password };
        Cursor cursor = db.query(TABLE_USER, columns, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }

    public long addHike(Hike hike) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_HIKE_NAME, hike.getName());
        cv.put(COLUMN_HIKE_LOCATION, hike.getLocation());
        cv.put(COLUMN_HIKE_DATE, hike.getHikeDate());
        cv.put(COLUMN_HIKE_PARKING, hike.isParkingAvailable() ? 1 : 0);
        cv.put(COLUMN_HIKE_LENGTH, hike.getLength());
        cv.put(COLUMN_HIKE_DIFFICULTY, hike.getDifficulty());
        cv.put(COLUMN_HIKE_DESCRIPTION, hike.getDescription());
        cv.put(COLUMN_HIKE_TRANSPORT, hike.getTransport());
        cv.put(COLUMN_HIKE_EST_TIME, hike.getEstTime());
        cv.put(COLUMN_HIKE_COVER_IMAGE, hike.getCoverImagePath());
        return db.insert(TABLE_HIKE, null, cv);
    }

    public List<Hike> getAllHikes() {
        List<Hike> hikeList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_HIKE, null, null, null, null, null, COLUMN_HIKE_ID + " DESC");
        if (cursor.moveToFirst()) {
            int idCol = cursor.getColumnIndex(COLUMN_HIKE_ID);
            int nameCol = cursor.getColumnIndex(COLUMN_HIKE_NAME);
            int locCol = cursor.getColumnIndex(COLUMN_HIKE_LOCATION);
            int dateCol = cursor.getColumnIndex(COLUMN_HIKE_DATE);
            int parkCol = cursor.getColumnIndex(COLUMN_HIKE_PARKING);
            int lenCol = cursor.getColumnIndex(COLUMN_HIKE_LENGTH);
            int diffCol = cursor.getColumnIndex(COLUMN_HIKE_DIFFICULTY);
            int descCol = cursor.getColumnIndex(COLUMN_HIKE_DESCRIPTION);
            int transCol = cursor.getColumnIndex(COLUMN_HIKE_TRANSPORT);
            int timeCol = cursor.getColumnIndex(COLUMN_HIKE_EST_TIME);
            int coverImageCol = cursor.getColumnIndex(COLUMN_HIKE_COVER_IMAGE);
            do {
                Hike hike = new Hike(
                        cursor.getInt(idCol), cursor.getString(nameCol), cursor.getString(locCol),
                        cursor.getString(dateCol), cursor.getInt(parkCol) == 1, cursor.getDouble(lenCol),
                        cursor.getString(diffCol), cursor.getString(descCol), cursor.getString(transCol),
                        cursor.getString(timeCol),
                        cursor.getString(coverImageCol)
                );
                hikeList.add(hike);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return hikeList;
    }


    public Hike getHikeById(int hikeId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Hike hike = null;
        Cursor cursor = db.query(TABLE_HIKE, null, COLUMN_HIKE_ID + " = ?",
                new String[]{String.valueOf(hikeId)}, null, null, null);
        if (cursor.moveToFirst()) {
            int idCol = cursor.getColumnIndex(COLUMN_HIKE_ID);
            int nameCol = cursor.getColumnIndex(COLUMN_HIKE_NAME);
            int locCol = cursor.getColumnIndex(COLUMN_HIKE_LOCATION);
            int dateCol = cursor.getColumnIndex(COLUMN_HIKE_DATE);
            int parkCol = cursor.getColumnIndex(COLUMN_HIKE_PARKING);
            int lenCol = cursor.getColumnIndex(COLUMN_HIKE_LENGTH);
            int diffCol = cursor.getColumnIndex(COLUMN_HIKE_DIFFICULTY);
            int descCol = cursor.getColumnIndex(COLUMN_HIKE_DESCRIPTION);
            int transCol = cursor.getColumnIndex(COLUMN_HIKE_TRANSPORT);
            int timeCol = cursor.getColumnIndex(COLUMN_HIKE_EST_TIME);
            int coverImageCol = cursor.getColumnIndex(COLUMN_HIKE_COVER_IMAGE);
            hike = new Hike(
                    cursor.getInt(idCol), cursor.getString(nameCol), cursor.getString(locCol),
                    cursor.getString(dateCol), cursor.getInt(parkCol) == 1, cursor.getDouble(lenCol),
                    cursor.getString(diffCol), cursor.getString(descCol), cursor.getString(transCol),
                    cursor.getString(timeCol),
                    cursor.getString(coverImageCol)
            );
        }
        cursor.close();
        return hike;
    }


    public int updateHike(Hike hike) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_HIKE_NAME, hike.getName());
        cv.put(COLUMN_HIKE_LOCATION, hike.getLocation());
        cv.put(COLUMN_HIKE_DATE, hike.getHikeDate());
        cv.put(COLUMN_HIKE_PARKING, hike.isParkingAvailable() ? 1 : 0);
        cv.put(COLUMN_HIKE_LENGTH, hike.getLength());
        cv.put(COLUMN_HIKE_DIFFICULTY, hike.getDifficulty());
        cv.put(COLUMN_HIKE_DESCRIPTION, hike.getDescription());
        cv.put(COLUMN_HIKE_TRANSPORT, hike.getTransport());
        cv.put(COLUMN_HIKE_EST_TIME, hike.getEstTime());
        cv.put(COLUMN_HIKE_COVER_IMAGE, hike.getCoverImagePath());
        return db.update(TABLE_HIKE, cv, COLUMN_HIKE_ID + " = ?",
                new String[]{String.valueOf(hike.getId())});
    }

    public void deleteHike(int hikeId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_OBSERVATION, COLUMN_OBS_HIKE_ID + " = ?", new String[]{String.valueOf(hikeId)});
        db.delete(TABLE_HIKE, COLUMN_HIKE_ID + " = ?", new String[]{String.valueOf(hikeId)});
    }


    public List<Hike> searchHikes(String query) {
        List<Hike> hikeList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COLUMN_HIKE_NAME + " LIKE ?";
        String[] selectionArgs = {"%" + query + "%"};
        Cursor cursor = db.query(TABLE_HIKE, null, selection, selectionArgs, null, null, COLUMN_HIKE_ID + " DESC");
        if (cursor.moveToFirst()) {
            int idCol = cursor.getColumnIndex(COLUMN_HIKE_ID);
            int nameCol = cursor.getColumnIndex(COLUMN_HIKE_NAME);
            int locCol = cursor.getColumnIndex(COLUMN_HIKE_LOCATION);
            int dateCol = cursor.getColumnIndex(COLUMN_HIKE_DATE);
            int parkCol = cursor.getColumnIndex(COLUMN_HIKE_PARKING);
            int lenCol = cursor.getColumnIndex(COLUMN_HIKE_LENGTH);
            int diffCol = cursor.getColumnIndex(COLUMN_HIKE_DIFFICULTY);
            int descCol = cursor.getColumnIndex(COLUMN_HIKE_DESCRIPTION);
            int transCol = cursor.getColumnIndex(COLUMN_HIKE_TRANSPORT);
            int timeCol = cursor.getColumnIndex(COLUMN_HIKE_EST_TIME);
            int coverImageCol = cursor.getColumnIndex(COLUMN_HIKE_COVER_IMAGE);
            do {
                Hike hike = new Hike(
                        cursor.getInt(idCol), cursor.getString(nameCol), cursor.getString(locCol),
                        cursor.getString(dateCol), cursor.getInt(parkCol) == 1, cursor.getDouble(lenCol),
                        cursor.getString(diffCol), cursor.getString(descCol), cursor.getString(transCol),
                        cursor.getString(timeCol),
                        cursor.getString(coverImageCol)
                );
                hikeList.add(hike);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return hikeList;
    }

    public void deleteAllHikes() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_OBSERVATION, null, null);
        db.delete(TABLE_HIKE, null, null);
    }


    public long addObservation(Observation observation) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_OBS_NAME, observation.getObservation());
        cv.put(COLUMN_OBS_TIME, observation.getTime_of_observation());
        cv.put(COLUMN_OBS_COMMENT, observation.getComments());
        cv.put(COLUMN_OBS_HIKE_ID, observation.getHike_id_fk());
        cv.put(COLUMN_OBS_IMAGE_PATH, observation.getImagePath());
        return db.insert(TABLE_OBSERVATION, null, cv);
    }

    public List<Observation> getAllObservations(int hikeId) {
        List<Observation> observationList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COLUMN_OBS_HIKE_ID + " = ?";
        String[] selectionArgs = { String.valueOf(hikeId) };
        String sortOrder = COLUMN_OBS_ID + " DESC";
        Cursor cursor = db.query(
                TABLE_OBSERVATION, null, selection, selectionArgs, null, null, sortOrder
        );
        int idCol = cursor.getColumnIndex(COLUMN_OBS_ID);
        int nameCol = cursor.getColumnIndex(COLUMN_OBS_NAME);
        int timeCol = cursor.getColumnIndex(COLUMN_OBS_TIME);
        int commentCol = cursor.getColumnIndex(COLUMN_OBS_COMMENT);
        int hikeIdCol = cursor.getColumnIndex(COLUMN_OBS_HIKE_ID);
        int imageCol = cursor.getColumnIndex(COLUMN_OBS_IMAGE_PATH);
        if (cursor.moveToFirst()) {
            do {
                Observation obs = new Observation(
                        cursor.getInt(idCol),
                        cursor.getString(nameCol),
                        cursor.getString(timeCol),
                        cursor.getString(commentCol),
                        cursor.getInt(hikeIdCol),
                        cursor.getString(imageCol)
                );
                observationList.add(obs);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return observationList;
    }
}