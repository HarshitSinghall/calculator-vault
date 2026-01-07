package com.developerths.calculator.utils;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;
import com.developerths.calculator.models.MediaFile;
import java.util.ArrayList;
import java.util.List;

public class MediaScanner {

    private Context context;

    public MediaScanner(Context context) {
        this.context = context;
    }

    public List<MediaFile> scanMedia(String mediaType) {
        switch (mediaType) {
            case "image":
                return scanImages();
            case "video":
                return scanVideos();
            case "audio":
                return scanAudio();
            case "document":
                return scanDocuments();
            default:
                return new ArrayList<>();
        }
    }

    private List<MediaFile> scanImages() {
        List<MediaFile> images = new ArrayList<>();

        Uri uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
        String[] projection = {
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME,
                MediaStore.Images.Media.DATA,
                MediaStore.Images.Media.SIZE,
                MediaStore.Images.Media.DATE_ADDED,
                MediaStore.Images.Media.MIME_TYPE
        };

        String selection = MediaStore.Images.Media.SIZE + " > 0";
        String sortOrder = MediaStore.Images.Media.DATE_ADDED + " DESC";

        try (Cursor cursor = context.getContentResolver().query(
                uri, projection, selection, null, sortOrder)) {

            if (cursor != null) {
                int idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID);
                int nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME);
                int dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
                int sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE);
                int dateColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED);
                int mimeColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.MIME_TYPE);

                while (cursor.moveToNext()) {
                    long id = cursor.getLong(idColumn);
                    String name = cursor.getString(nameColumn);
                    String path = cursor.getString(dataColumn);
                    long size = cursor.getLong(sizeColumn);
                    long dateAdded = cursor.getLong(dateColumn);
                    String mimeType = cursor.getString(mimeColumn);

                    Uri contentUri = Uri.withAppendedPath(
                            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                            String.valueOf(id)
                    );

                    MediaFile mediaFile = new MediaFile();
                    mediaFile.setId(id);
                    mediaFile.setName(name);
                    mediaFile.setPath(path);
                    mediaFile.setSize(size);
                    mediaFile.setDateAdded(dateAdded);
                    mediaFile.setType("image");
                    mediaFile.setMimeType(mimeType);
                    mediaFile.setUri(contentUri);  // IMPORTANT: Set URI for deletion

                    images.add(mediaFile);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return images;
    }

    private List<MediaFile> scanVideos() {
        List<MediaFile> videos = new ArrayList<>();

        Uri uri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
        String[] projection = {
                MediaStore.Video.Media._ID,
                MediaStore.Video.Media.DISPLAY_NAME,
                MediaStore.Video.Media.DATA,
                MediaStore.Video.Media.SIZE,
                MediaStore.Video.Media.DATE_ADDED,
                MediaStore.Video.Media.DURATION,
                MediaStore.Video.Media.MIME_TYPE
        };

        String selection = MediaStore.Video.Media.SIZE + " > 0";
        String sortOrder = MediaStore.Video.Media.DATE_ADDED + " DESC";

        try (Cursor cursor = context.getContentResolver().query(
                uri, projection, selection, null, sortOrder)) {

            if (cursor != null) {
                int idColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID);
                int nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME);
                int dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATA);
                int sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE);
                int dateColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED);
                int durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION);
                int mimeColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.MIME_TYPE);

                while (cursor.moveToNext()) {
                    long id = cursor.getLong(idColumn);
                    String name = cursor.getString(nameColumn);
                    String path = cursor.getString(dataColumn);
                    long size = cursor.getLong(sizeColumn);
                    long dateAdded = cursor.getLong(dateColumn);
                    long duration = cursor.getLong(durationColumn);
                    String mimeType = cursor.getString(mimeColumn);

                    Uri contentUri = Uri.withAppendedPath(
                            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                            String.valueOf(id)
                    );

                    MediaFile mediaFile = new MediaFile();
                    mediaFile.setId(id);
                    mediaFile.setName(name);
                    mediaFile.setPath(path);
                    mediaFile.setSize(size);
                    mediaFile.setDateAdded(dateAdded);
                    mediaFile.setDuration(duration);
                    mediaFile.setType("video");
                    mediaFile.setMimeType(mimeType);
                    mediaFile.setUri(contentUri);

                    videos.add(mediaFile);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return videos;
    }

    private List<MediaFile> scanAudio() {
        List<MediaFile> audioList = new ArrayList<>();

        Uri uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
        String[] projection = {
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.DISPLAY_NAME,
                MediaStore.Audio.Media.DATA,
                MediaStore.Audio.Media.SIZE,
                MediaStore.Audio.Media.DATE_ADDED,
                MediaStore.Audio.Media.DURATION,
                MediaStore.Audio.Media.MIME_TYPE
        };

        String selection = MediaStore.Audio.Media.SIZE + " > 0 AND " +
                MediaStore.Audio.Media.IS_MUSIC + " = 1";
        String sortOrder = MediaStore.Audio.Media.DATE_ADDED + " DESC";

        try (Cursor cursor = context.getContentResolver().query(
                uri, projection, selection, null, sortOrder)) {

            if (cursor != null) {
                int idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID);
                int nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME);
                int dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA);
                int sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE);
                int dateColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED);
                int durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION);
                int mimeColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE);

                while (cursor.moveToNext()) {
                    long id = cursor.getLong(idColumn);
                    String name = cursor.getString(nameColumn);
                    String path = cursor.getString(dataColumn);
                    long size = cursor.getLong(sizeColumn);
                    long dateAdded = cursor.getLong(dateColumn);
                    long duration = cursor.getLong(durationColumn);
                    String mimeType = cursor.getString(mimeColumn);

                    Uri contentUri = Uri.withAppendedPath(
                            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                            String.valueOf(id)
                    );

                    MediaFile mediaFile = new MediaFile();
                    mediaFile.setId(id);
                    mediaFile.setName(name);
                    mediaFile.setPath(path);
                    mediaFile.setSize(size);
                    mediaFile.setDateAdded(dateAdded);
                    mediaFile.setDuration(duration);
                    mediaFile.setType("audio");
                    mediaFile.setMimeType(mimeType);
                    mediaFile.setUri(contentUri);

                    audioList.add(mediaFile);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return audioList;
    }

    private List<MediaFile> scanDocuments() {
        List<MediaFile> documents = new ArrayList<>();

        Uri uri = MediaStore.Files.getContentUri("external");
        String[] projection = {
                MediaStore.Files.FileColumns._ID,
                MediaStore.Files.FileColumns.DISPLAY_NAME,
                MediaStore.Files.FileColumns.DATA,
                MediaStore.Files.FileColumns.SIZE,
                MediaStore.Files.FileColumns.DATE_ADDED,
                MediaStore.Files.FileColumns.MIME_TYPE
        };

        // Common document MIME types
        String selection = "(" +
                MediaStore.Files.FileColumns.MIME_TYPE + " = 'application/pdf' OR " +
                MediaStore.Files.FileColumns.MIME_TYPE + " LIKE 'application/msword%' OR " +
                MediaStore.Files.FileColumns.MIME_TYPE + " LIKE 'application/vnd.openxmlformats-officedocument%' OR " +
                MediaStore.Files.FileColumns.MIME_TYPE + " LIKE 'application/vnd.ms-%' OR " +
                MediaStore.Files.FileColumns.MIME_TYPE + " = 'text/plain' OR " +
                MediaStore.Files.FileColumns.MIME_TYPE + " LIKE 'application/zip%'" +
                ") AND " + MediaStore.Files.FileColumns.SIZE + " > 0";

        String sortOrder = MediaStore.Files.FileColumns.DATE_ADDED + " DESC";

        try (Cursor cursor = context.getContentResolver().query(
                uri, projection, selection, null, sortOrder)) {

            if (cursor != null) {
                int idColumn = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID);
                int nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DISPLAY_NAME);
                int dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATA);
                int sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.SIZE);
                int dateColumn = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATE_ADDED);
                int mimeColumn = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.MIME_TYPE);

                while (cursor.moveToNext()) {
                    long id = cursor.getLong(idColumn);
                    String name = cursor.getString(nameColumn);
                    String path = cursor.getString(dataColumn);
                    long size = cursor.getLong(sizeColumn);
                    long dateAdded = cursor.getLong(dateColumn);
                    String mimeType = cursor.getString(mimeColumn);

                    Uri contentUri = Uri.withAppendedPath(uri, String.valueOf(id));

                    MediaFile mediaFile = new MediaFile();
                    mediaFile.setId(id);
                    mediaFile.setName(name);
                    mediaFile.setPath(path);
                    mediaFile.setSize(size);
                    mediaFile.setDateAdded(dateAdded);
                    mediaFile.setType("document");
                    mediaFile.setMimeType(mimeType);
                    mediaFile.setUri(contentUri);

                    documents.add(mediaFile);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return documents;
    }
}