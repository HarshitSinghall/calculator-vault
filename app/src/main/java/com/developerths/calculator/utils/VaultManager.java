package com.developerths.calculator.utils;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.util.Log;
import com.developerths.calculator.models.MediaFile;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class VaultManager {

    private static final String TAG = "VaultManager";
    private Context context;
    private VaultDatabase database;
    private File vaultDir;
    private File metadataFile;
    private Gson gson;

    public interface VaultCallback {
        void onSuccess();
        void onError(String error);
    }

    public VaultManager(Context context) {
        this.context = context;
        this.database = new VaultDatabase(context);
        this.gson = new Gson();
        initializeVaultDirectory();
    }

    private void initializeVaultDirectory() {
        // Use app's private directory - no permissions needed
        vaultDir = new File(context.getFilesDir(), "vault");
        if (!vaultDir.exists()) {
            vaultDir.mkdirs();
        }

        new File(vaultDir, "images").mkdirs();
        new File(vaultDir, "videos").mkdirs();
        new File(vaultDir, "audio").mkdirs();
        new File(vaultDir, "documents").mkdirs();

        metadataFile = new File(context.getFilesDir(), "vault_metadata.json");

        // Create .nomedia to hide from gallery
        try {
            new File(vaultDir, ".nomedia").createNewFile();
        } catch (Exception e) {
            Log.e(TAG, "Error creating .nomedia file", e);
        }
    }

    /**
     * Hide media files - Move from gallery to vault
     */
    public void hideMedia(List<MediaFile> mediaFiles, VaultCallback callback) {
        new Thread(() -> {
            try {
                int successCount = 0;
                int failCount = 0;

                for (MediaFile mediaFile : mediaFiles) {
                    try {
                        hideFile(mediaFile);
                        successCount++;
                    } catch (Exception e) {
                        Log.e(TAG, "Failed to hide file: " + mediaFile.getName(), e);
                        failCount++;
                    }
                }

                final int success = successCount;
                final int fail = failCount;

                if (successCount > 0) {
                    callback.onSuccess();
                } else {
                    callback.onError("All files failed to hide");
                }

            } catch (Exception e) {
                Log.e(TAG, "Error hiding media", e);
                callback.onError(e.getMessage());
            }
        }).start();
    }

    /**
     * Hide media from URIs (for photo picker)
     */
    public void hideMediaFromUris(List<Uri> uris, String mediaType, VaultCallback callback) {
        new Thread(() -> {
            try {
                for (Uri uri : uris) {
                    hideFileFromUri(uri, mediaType);
                }
                callback.onSuccess();
            } catch (Exception e) {
                Log.e(TAG, "Error hiding media from URIs", e);
                callback.onError(e.getMessage());
            }
        }).start();
    }

    /**
     * Hide single file - MAIN LOGIC
     */
    private void hideFile(MediaFile mediaFile) throws Exception {
        File sourceFile = new File(mediaFile.getPath());
        if (!sourceFile.exists()) {
            throw new Exception("Source file does not exist: " + mediaFile.getPath());
        }

        // Generate unique filename
        String uniqueFileName = System.currentTimeMillis() + "_" + mediaFile.getName();
        String mediaTypeFolder = getMediaTypeFolder(mediaFile.getType());
        File destFile = new File(vaultDir, mediaTypeFolder + "/" + uniqueFileName);

        // Copy file to vault
        copyFile(sourceFile, destFile);

        // Save metadata
        long mediaId = database.addMedia(
                mediaFile.getName(),
                destFile.getAbsolutePath(),
                mediaFile.getType(),
                sourceFile.length(),
                null, // thumbnail - implement if needed
                mediaFile.getPath()
        );

        // Delete original file
        boolean deleted = sourceFile.delete();
        if (!deleted) {
            Log.w(TAG, "Failed to delete original file: " + mediaFile.getPath());
        }

        // Remove from MediaStore
        deleteFromMediaStore(mediaFile);

        Log.d(TAG, "File hidden successfully: " + mediaFile.getName());
    }

    /**
     * Hide file from URI
     */
    private void hideFileFromUri(Uri uri, String mediaType) throws Exception {
        ContentResolver resolver = context.getContentResolver();
        InputStream inputStream = null;
        File destFile = null;
        long mediaId = -1;

        try {
            inputStream = resolver.openInputStream(uri);
            if (inputStream == null) {
                throw new Exception("Cannot open file");
            }

            String fileName = getFileNameFromUri(uri);
            String originalPath = getOriginalPathFromUri(uri);

            // Generate unique filename
            String uniqueFileName = System.currentTimeMillis() + "_" + fileName;
            String mediaTypeFolder = getMediaTypeFolder(mediaType);
            destFile = new File(vaultDir, mediaTypeFolder + "/" + uniqueFileName);

            // Copy to vault
            copyStream(inputStream, destFile);

            // Get file size
            long fileSize = destFile.length();

            // Save to database
            mediaId = database.addMedia(
                    fileName,
                    destFile.getAbsolutePath(),
                    mediaType,
                    fileSize,
                    null,
                    originalPath != null ? originalPath : uri.toString()
            );

            // Delete original from MediaStore
            int deleted = resolver.delete(uri, null, null);
            Log.d(TAG, "Deleted from MediaStore: " + deleted + " rows");

            // Try to delete physical file if path is available
            if (originalPath != null) {
                File originalFile = new File(originalPath);
                if (originalFile.exists()) {
                    originalFile.delete();
                }
            }

        } catch (Exception e) {
            // Rollback on error
            if (destFile != null && destFile.exists()) {
                destFile.delete();
            }
            if (mediaId != -1) {
                database.deleteMedia(mediaId);
            }
            throw e;
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (Exception e) {
                    Log.e(TAG, "Error closing input stream", e);
                }
            }
        }
    }

    /**
     * Unhide media - Move from vault back to gallery
     */
    public void unhideMedia(long mediaId, VaultCallback callback) {
        new Thread(() -> {
            try {
                MediaFile mediaFile = database.getMediaById(mediaId);
                if (mediaFile == null) {
                    callback.onError("File not found in vault");
                    return;
                }

                File vaultFile = new File(mediaFile.getVaultPath());
                if (!vaultFile.exists()) {
                    callback.onError("File not found in vault storage");
                    return;
                }

                // Restore to gallery using MediaStore
                Uri restoredUri = restoreToGallery(vaultFile, mediaFile);

                if (restoredUri != null) {
                    // Delete from vault after successful restore
                    vaultFile.delete();
                    database.deleteMedia(mediaId);

                    callback.onSuccess();
                } else {
                    callback.onError("Failed to restore file to gallery");
                }

            } catch (Exception e) {
                Log.e(TAG, "Error unhiding media", e);
                callback.onError(e.getMessage());
            }
        }).start();
    }

    /**
     * Delete media permanently from vault
     */
    public void deleteMedia(long mediaId, boolean permanent, VaultCallback callback) {
        new Thread(() -> {
            try {
                if (permanent) {
                    MediaFile mediaFile = database.getMediaById(mediaId);
                    if (mediaFile == null) {
                        callback.onError("File not found");
                        return;
                    }

                    File file = new File(mediaFile.getVaultPath());
                    if (file.exists()) {
                        file.delete();
                    }

                    database.deleteMedia(mediaId);
                } else {
                    database.moveToRecycleBin(mediaId);
                }
                callback.onSuccess();
            } catch (Exception e) {
                Log.e(TAG, "Error deleting media", e);
                callback.onError(e.getMessage());
            }
        }).start();
    }

    /**
     * Get vault storage info
     */
    public VaultStorageInfo getVaultStorageInfo() {
        File[] files = vaultDir.listFiles();
        long totalSize = 0;
        int fileCount = 0;

        if (files != null) {
            for (File file : files) {
                if (file.isFile()) {
                    totalSize += file.length();
                    fileCount++;
                }
            }
        }

        return new VaultStorageInfo(fileCount, totalSize, FileUtils.formatFileSize(totalSize));
    }

    // ========== HELPER METHODS ==========

    private void copyFile(File source, File dest) throws Exception {
        try (FileInputStream fis = new FileInputStream(source);
             FileOutputStream fos = new FileOutputStream(dest)) {

            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
            }
        }
    }

    private void copyStream(InputStream input, File dest) throws Exception {
        try (FileOutputStream fos = new FileOutputStream(dest)) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = input.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
            }
        }
    }

    private Uri restoreToGallery(File vaultFile, MediaFile mediaFile) {
        try {
            ContentResolver resolver = context.getContentResolver();
            Uri collection = getCollectionUri(mediaFile.getType());

            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, mediaFile.getName());
            values.put(MediaStore.MediaColumns.MIME_TYPE, getMimeType(mediaFile));

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.put(MediaStore.MediaColumns.IS_PENDING, 1);
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, getRelativePathForType(mediaFile.getType()));
            }

            Uri uri = resolver.insert(collection, values);
            if (uri == null) {
                return null;
            }

            // Copy file content
            try (FileInputStream fis = new FileInputStream(vaultFile);
                 android.os.ParcelFileDescriptor pfd = resolver.openFileDescriptor(uri, "w")) {

                if (pfd != null) {
                    FileOutputStream fos = new FileOutputStream(pfd.getFileDescriptor());
                    byte[] buffer = new byte[8192];
                    int bytesRead;
                    while ((bytesRead = fis.read(buffer)) != -1) {
                        fos.write(buffer, 0, bytesRead);
                    }
                    fos.close();
                }
            }

            // Mark as ready
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear();
                values.put(MediaStore.MediaColumns.IS_PENDING, 0);
                resolver.update(uri, values, null, null);
            }

            // Scan file for older versions
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                MediaScannerHelper.scanFile(context, uri.getPath());
            }

            return uri;

        } catch (Exception e) {
            Log.e(TAG, "Error restoring to gallery", e);
            return null;
        }
    }

    private Uri getCollectionUri(String mediaType) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            switch (mediaType) {
                case "image":
                    return MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
                case "video":
                    return MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
                case "audio":
                    return MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
                default:
                    return MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
            }
        } else {
            switch (mediaType) {
                case "image":
                    return MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
                case "video":
                    return MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
                case "audio":
                    return MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
                default:
                    return MediaStore.Files.getContentUri("external");
            }
        }
    }

    private String getRelativePathForType(String mediaType) {
        switch (mediaType) {
            case "image":
                return Environment.DIRECTORY_PICTURES + "/";
            case "video":
                return Environment.DIRECTORY_MOVIES + "/";
            case "audio":
                return Environment.DIRECTORY_MUSIC + "/";
            case "document":
                return Environment.DIRECTORY_DOCUMENTS + "/";
            default:
                return Environment.DIRECTORY_DOWNLOADS + "/";
        }
    }

    private String getMediaTypeFolder(String mediaType) {
        switch (mediaType) {
            case "image": return "images";
            case "video": return "videos";
            case "audio": return "audio";
            case "document": return "documents";
            default: return "documents";
        }
    }

    private String getMimeType(MediaFile mediaFile) {
        String ext = FileUtils.getFileExtension(mediaFile.getName()).toLowerCase();
        switch (mediaFile.getType()) {
            case "image":
                if (ext.equals(".jpg") || ext.equals(".jpeg")) return "image/jpeg";
                if (ext.equals(".png")) return "image/png";
                if (ext.equals(".gif")) return "image/gif";
                return "image/*";
            case "video":
                if (ext.equals(".mp4")) return "video/mp4";
                if (ext.equals(".mkv")) return "video/x-matroska";
                return "video/*";
            case "audio":
                if (ext.equals(".mp3")) return "audio/mpeg";
                return "audio/*";
            default:
                return "application/octet-stream";
        }
    }

    private void deleteFromMediaStore(MediaFile mediaFile) {
        try {
            ContentResolver resolver = context.getContentResolver();

            if (mediaFile.getUri() != null) {
                resolver.delete(mediaFile.getUri(), null, null);
            }

            if (mediaFile.getPath() != null) {
                Uri contentUri = getContentUriForPath(mediaFile.getPath(), mediaFile.getType());
                if (contentUri != null) {
                    resolver.delete(contentUri, null, null);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error deleting from MediaStore", e);
        }
    }

    private Uri getContentUriForPath(String filePath, String mediaType) {
        Uri baseUri = getCollectionUri(mediaType);
        ContentResolver resolver = context.getContentResolver();

        String selection = MediaStore.MediaColumns.DATA + "=?";
        String[] selectionArgs = {filePath};

        Cursor cursor = null;
        try {
            cursor = resolver.query(baseUri,
                    new String[]{MediaStore.MediaColumns._ID},
                    selection, selectionArgs, null);

            if (cursor != null && cursor.moveToFirst()) {
                int idColumn = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID);
                long id = cursor.getLong(idColumn);
                return ContentUris.withAppendedId(baseUri, id);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting content URI", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return null;
    }

    private String getOriginalPathFromUri(Uri uri) {
        if (uri == null) return null;

        ContentResolver resolver = context.getContentResolver();
        Cursor cursor = null;
        try {
            cursor = resolver.query(uri,
                    new String[]{MediaStore.MediaColumns.DATA},
                    null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                int dataColumn = cursor.getColumnIndex(MediaStore.MediaColumns.DATA);
                if (dataColumn >= 0) {
                    return cursor.getString(dataColumn);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting path from URI", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return null;
    }

    private String getFileNameFromUri(Uri uri) {
        String fileName = "unknown";
        Cursor cursor = null;
        try {
            cursor = context.getContentResolver().query(uri, null, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (nameIndex >= 0) {
                    fileName = cursor.getString(nameIndex);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting file name from URI", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return fileName;
    }

    // ========== DATA CLASSES ==========

    public static class VaultStorageInfo {
        public int fileCount;
        public long totalSize;
        public String totalSizeReadable;

        public VaultStorageInfo(int fileCount, long totalSize, String totalSizeReadable) {
            this.fileCount = fileCount;
            this.totalSize = totalSize;
            this.totalSizeReadable = totalSizeReadable;
        }
    }
}