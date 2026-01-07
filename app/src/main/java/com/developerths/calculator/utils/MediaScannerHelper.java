package com.developerths.calculator.utils;

import android.content.Context;
import android.content.Intent;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import java.io.File;

public class MediaScannerHelper {

    /**
     * Scan a single file to update the media store
     */
    public static void scanFile(Context context, String path) {
        if (context == null || path == null) {
            return;
        }

        File file = new File(path);
        if (!file.exists()) {
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10+ - Use MediaScannerConnection
            MediaScannerConnection.scanFile(
                    context.getApplicationContext(),
                    new String[]{path},
                    null,
                    new MediaScannerConnection.OnScanCompletedListener() {
                        @Override
                        public void onScanCompleted(String path, Uri uri) {
                            // File scanned successfully
                        }
                    }
            );
        } else {
            // Below Android 10 - Use broadcast
            Intent mediaScanIntent = new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE);
            Uri contentUri = Uri.fromFile(file);
            mediaScanIntent.setData(contentUri);
            context.sendBroadcast(mediaScanIntent);
        }
    }

    /**
     * Scan multiple files
     */
    public static void scanFiles(Context context, String[] paths) {
        if (context == null || paths == null || paths.length == 0) {
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaScannerConnection.scanFile(
                    context.getApplicationContext(),
                    paths,
                    null,
                    new MediaScannerConnection.OnScanCompletedListener() {
                        @Override
                        public void onScanCompleted(String path, Uri uri) {
                            // Files scanned
                        }
                    }
            );
        } else {
            for (String path : paths) {
                scanFile(context, path);
            }
        }
    }

    /**
     * Scan a directory
     */
    public static void scanDirectory(Context context, String directoryPath) {
        if (context == null || directoryPath == null) {
            return;
        }

        File directory = new File(directoryPath);
        if (!directory.exists() || !directory.isDirectory()) {
            return;
        }

        File[] files = directory.listFiles();
        if (files != null && files.length > 0) {
            String[] paths = new String[files.length];
            for (int i = 0; i < files.length; i++) {
                paths[i] = files[i].getAbsolutePath();
            }
            scanFiles(context, paths);
        }
    }

    /**
     * Request media scan for entire external storage (use sparingly)
     */
    public static void scanExternalStorage(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            Intent intent = new Intent(Intent.ACTION_MEDIA_MOUNTED);
            intent.setData(Uri.parse("file://" +
                    android.os.Environment.getExternalStorageDirectory()));
            context.sendBroadcast(intent);
        }
    }
}