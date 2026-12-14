package com.example.cs360nagyappproject;

import static android.content.ContentValues.TAG;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class UserBase extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "user.db";
    private static final int VERSION = 1;

    public UserBase(Context context) {
        super(context, DATABASE_NAME, null, VERSION);
    }

    private static final class UserTable {
        private static final String TABLE = "users";
        private static final String COL_ID = "_id";
        private static final String COL_NAME = "Name";
        private static final String COL_PASS = "Password";
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("create table if not exists " + UserTable.TABLE + " (" +
                UserTable.COL_ID + " integer primary key autoincrement, " +
                UserTable.COL_NAME + " text, " +
                UserTable.COL_PASS + " text) ");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion,
                          int newVersion) {
        db.execSQL("drop table if exists " + UserTable.TABLE);
        onCreate(db);
    }

    public void addUser(String user, String pass) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(UserTable.COL_NAME, user);
        values.put(UserTable.COL_PASS, pass);
        db.insert(UserTable.TABLE, null, values);
    }

    public long getUserIdByName(String name) {
        SQLiteDatabase db = this.getReadableDatabase();
        long userId = -1;

        String selection = UserTable.COL_NAME + " = ?";
        String[] selectionArgs = {name};

        Cursor cursor = db.query(
                UserTable.TABLE,
                new String[]{UserTable.COL_ID},
                selection,
                selectionArgs,
                null,
                null,
                null,
                "1"
        );

        if (cursor.moveToFirst()) {
            userId = cursor.getLong(cursor.getColumnIndexOrThrow(UserTable.COL_ID));
        }
        cursor.close();

        return userId;
    }

    public int getLogin(String name, String password) {
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT * FROM " + UserTable.TABLE + " WHERE name = ? AND password = ?";
        Cursor cursor = db.rawQuery(sql, new String[]{name, password});
        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(0);
                String userIn = cursor.getString(1);
                String passIn = cursor.getString(2);
                Log.d(TAG, "User = " + id + ", " + userIn + ", " + passIn);
            } while (cursor.moveToNext());
        }
        try {
            return cursor.getCount();
        } finally {
            cursor.close();
        }
    }
}
