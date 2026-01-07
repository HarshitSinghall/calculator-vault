package com.developerths.calculator.utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.developerths.calculator.models.MediaFile;
import java.util.ArrayList;
import java.util.List;

public class VaultDatabase extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "vault.db";
    private static final int DATABASE_VERSION = 2;

    // Tables
    private static final String TABLE_MEDIA = "media";
    private static final String TABLE_RECYCLE = "recycle_bin";

    // Common columns
    private static final String COL_ID = "id";
    private static final String COL_NAME = "name";
    private static final String COL_VAULT_PATH = "vault_path";
    private static final String COL_MEDIA_TYPE = "media_type";
    private static final String COL_SIZE = "size";
    private static final String COL_THUMBNAIL = "thumbnail_path";
    private static final String COL_ORIGINAL_PATH = "original_path";
    private static final String COL_DATE_ADDED = "date_added";
    private static final String COL_DATE_MODIFIED = "date_modified";
    private static final String COL_DURATION = "duration";
    private static final String COL_DELETED_DATE = "deleted_date";

    public VaultDatabase(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create media table
        String createMediaTable = "CREATE TABLE " + TABLE_MEDIA + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NAME + " TEXT NOT NULL, " +
                COL_VAULT_PATH + " TEXT NOT NULL, " +
                COL_MEDIA_TYPE + " TEXT NOT NULL, " +
                COL_SIZE + " INTEGER, " +
                COL_THUMBNAIL + " TEXT, " +
                COL_ORIGINAL_PATH + " TEXT, " +
                COL_DATE_ADDED + " INTEGER, " +
                COL_DATE_MODIFIED + " INTEGER, " +
                COL_DURATION + " INTEGER" +
                ")";
        db.execSQL(createMediaTable);

        // Create recycle bin table
        String createRecycleTable = "CREATE TABLE " + TABLE_RECYCLE + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NAME + " TEXT NOT NULL, " +
                COL_VAULT_PATH + " TEXT NOT NULL, " +
                COL_MEDIA_TYPE + " TEXT NOT NULL, " +
                COL_SIZE + " INTEGER, " +
                COL_THUMBNAIL + " TEXT, " +
                COL_ORIGINAL_PATH + " TEXT, " +
                COL_DATE_ADDED + " INTEGER, " +
                COL_DELETED_DATE + " INTEGER, " +
                COL_DURATION + " INTEGER" +
                ")";
        db.execSQL(createRecycleTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MEDIA);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RECYCLE);
        onCreate(db);
    }

    public long addMedia(String name, String vaultPath, String mediaType,
                         long size, String thumbnailPath, String originalPath) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NAME, name);
        values.put(COL_VAULT_PATH, vaultPath);
        values.put(COL_MEDIA_TYPE, mediaType);
        values.put(COL_SIZE, size);
        values.put(COL_THUMBNAIL, thumbnailPath);
        values.put(COL_ORIGINAL_PATH, originalPath);
        values.put(COL_DATE_ADDED, System.currentTimeMillis());
        values.put(COL_DATE_MODIFIED, System.currentTimeMillis());

        long id = db.insert(TABLE_MEDIA, null, values);
        db.close();
        return id;
    }

    public List<MediaFile> getMediaByType(String mediaType) {
        List<MediaFile> mediaList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String selection = COL_MEDIA_TYPE + " = ?";
        String[] selectionArgs = {mediaType};

        Cursor cursor = db.query(TABLE_MEDIA, null, selection, selectionArgs,
                null, null, COL_DATE_ADDED + " DESC");

        if (cursor.moveToFirst()) {
            do {
                MediaFile media = cursorToMediaFile(cursor);
                mediaList.add(media);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return mediaList;
    }

    public List<MediaFile> getAllMedia() {
        List<MediaFile> mediaList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_MEDIA, null, null, null,
                null, null, COL_DATE_ADDED + " DESC");

        if (cursor.moveToFirst()) {
            do {
                MediaFile media = cursorToMediaFile(cursor);
                mediaList.add(media);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return mediaList;
    }

    public MediaFile getMediaById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();

        String selection = COL_ID + " = ?";
        String[] selectionArgs = {String.valueOf(id)};

        Cursor cursor = db.query(TABLE_MEDIA, null, selection, selectionArgs,
                null, null, null);

        MediaFile media = null;
        if (cursor.moveToFirst()) {
            media = cursorToMediaFile(cursor);
        }

        cursor.close();
        db.close();
        return media;
    }

    public int getMediaCountByType(String mediaType) {
        SQLiteDatabase db = this.getReadableDatabase();

        String selection = COL_MEDIA_TYPE + " = ?";
        String[] selectionArgs = {mediaType};

        Cursor cursor = db.query(TABLE_MEDIA, new String[]{"COUNT(*)"},
                selection, selectionArgs, null, null, null);

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();
        db.close();
        return count;
    }

    public void deleteMedia(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_MEDIA, COL_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void moveToRecycleBin(long id) {
        SQLiteDatabase db = this.getWritableDatabase();

        // Get media data
        MediaFile media = getMediaById(id);
        if (media == null) return;

        // Insert into recycle bin
        ContentValues values = new ContentValues();
        values.put(COL_NAME, media.getName());
        values.put(COL_VAULT_PATH, media.getVaultPath());
        values.put(COL_MEDIA_TYPE, media.getType());
        values.put(COL_SIZE, media.getSize());
        values.put(COL_THUMBNAIL, media.getThumbnailPath());
        values.put(COL_ORIGINAL_PATH, media.getOriginalPath());
        values.put(COL_DATE_ADDED, media.getDateAdded());
        values.put(COL_DELETED_DATE, System.currentTimeMillis());

        db.insert(TABLE_RECYCLE, null, values);

        // Delete from media table
        db.delete(TABLE_MEDIA, COL_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    public List<MediaFile> getRecycleBinItems() {
        List<MediaFile> mediaList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_RECYCLE, null, null, null,
                null, null, COL_DELETED_DATE + " DESC");

        if (cursor.moveToFirst()) {
            do {
                MediaFile media = cursorToMediaFile(cursor);
                mediaList.add(media);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return mediaList;
    }

    public int getRecycleBinCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_RECYCLE, new String[]{"COUNT(*)"},
                null, null, null, null, null);

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();
        db.close();
        return count;
    }

    public void restoreFromRecycleBin(long id) {
        SQLiteDatabase db = this.getWritableDatabase();

        // Get from recycle bin
        Cursor cursor = db.query(TABLE_RECYCLE, null, COL_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null);

        if (cursor.moveToFirst()) {
            MediaFile media = cursorToMediaFile(cursor);

            // Insert back to media table
            ContentValues values = new ContentValues();
            values.put(COL_NAME, media.getName());
            values.put(COL_VAULT_PATH, media.getVaultPath());
            values.put(COL_MEDIA_TYPE, media.getType());
            values.put(COL_SIZE, media.getSize());
            values.put(COL_THUMBNAIL, media.getThumbnailPath());
            values.put(COL_ORIGINAL_PATH, media.getOriginalPath());
            values.put(COL_DATE_ADDED, media.getDateAdded());
            values.put(COL_DATE_MODIFIED, System.currentTimeMillis());

            db.insert(TABLE_MEDIA, null, values);
        }

        cursor.close();

        // Delete from recycle bin
        db.delete(TABLE_RECYCLE, COL_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void emptyRecycleBin() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_RECYCLE, null, null);
        db.close();
    }

    private MediaFile cursorToMediaFile(Cursor cursor) {
        int idIndex = cursor.getColumnIndex(COL_ID);
        int nameIndex = cursor.getColumnIndex(COL_NAME);
        int vaultPathIndex = cursor.getColumnIndex(COL_VAULT_PATH);
        int typeIndex = cursor.getColumnIndex(COL_MEDIA_TYPE);
        int sizeIndex = cursor.getColumnIndex(COL_SIZE);
        int thumbnailIndex = cursor.getColumnIndex(COL_THUMBNAIL);
        int originalPathIndex = cursor.getColumnIndex(COL_ORIGINAL_PATH);
        int dateAddedIndex = cursor.getColumnIndex(COL_DATE_ADDED);

        MediaFile media = new MediaFile();
        if (idIndex >= 0) media.setId(cursor.getLong(idIndex));
        if (nameIndex >= 0) media.setName(cursor.getString(nameIndex));
        if (vaultPathIndex >= 0) media.setVaultPath(cursor.getString(vaultPathIndex));
        if (typeIndex >= 0) media.setType(cursor.getString(typeIndex));
        if (sizeIndex >= 0) media.setSize(cursor.getLong(sizeIndex));
        if (thumbnailIndex >= 0) media.setThumbnailPath(cursor.getString(thumbnailIndex));
        if (originalPathIndex >= 0) media.setOriginalPath(cursor.getString(originalPathIndex));
        if (dateAddedIndex >= 0) media.setDateAdded(cursor.getLong(dateAddedIndex));

        return media;
    }
}