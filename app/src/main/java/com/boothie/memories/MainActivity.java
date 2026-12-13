package com.boothie.memories;

import android.Manifest;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.google.common.util.concurrent.ListenableFuture;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private static final int CAMERA_PERMISSION = 100;

    private final String[] booths = {
        "Classic Booth",
        "Flower Booth",
        "Retro Film Booth",
        "Polaroid Booth",
        "Y2K Flash Booth",
        "Minimal Studio",
        "Vintage Film Booth"
    };

    private final String[] emojis = {
        "🎀", "🌷", "🎞", "📷", "💿", "🤍", "📽"
    };

    private final ArrayList<File> memories = new ArrayList<>();

    private View homePanel;
    private View cameraPanel;
    private View editorPanel;
    private View galleryPanel;

    private GridLayout boothGrid;
    private PreviewView cameraPreview;
    private ImageView editorImage;
    private LinearLayout galleryList;

    private TextView cameraTitle;
    private TextView cameraMessage;
    private TextView photoTotal;

    private ImageCapture imageCapture;
    private CameraSelector cameraSelector =
        CameraSelector.DEFAULT_FRONT_CAMERA;

    private ExecutorService cameraExecutor;

    private File currentPhoto;
    private Bitmap originalBitmap;
    private Bitmap editedBitmap;

    private int selectedBooth = 0;
    private int brightness = 100;
    private boolean monochrome = false;
    private boolean warm = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        cameraExecutor = Executors.newSingleThreadExecutor();

        findViews();
        buildBooths();
        setupButtons();
        updateMemoryCount();

        showPanel(homePanel);
    }

    private void findViews() {
        homePanel = findViewById(R.id.homePanel);
        cameraPanel = findViewById(R.id.cameraPanel);
        editorPanel = findViewById(R.id.editorPanel);
        galleryPanel = findViewById(R.id.galleryPanel);

        boothGrid = findViewById(R.id.boothGrid);
        cameraPreview = findViewById(R.id.cameraPreview);
        editorImage = findViewById(R.id.editorImage);
        galleryList = findViewById(R.id.galleryList);

        cameraTitle = findViewById(R.id.cameraTitle);
        cameraMessage = findViewById(R.id.cameraMessage);
        photoTotal = findViewById(R.id.photoTotal);
    }

    private void buildBooths() {

        boothGrid.removeAllViews();

        for (int i = 0; i < booths.length; i++) {

            final int index = i;

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(android.view.Gravity.CENTER);
            card.setPadding(12, 18, 12, 18);
            card.setBackgroundColor(Color.WHITE);

            TextView emoji = new TextView(this);
            emoji.setText(emojis[i]);
            emoji.setTextSize(37);
            emoji.setGravity(android.view.Gravity.CENTER);

            TextView title = new TextView(this);
            title.setText(booths[i]);
            title.setTextSize(14);
            title.setTextColor(Color.rgb(73, 51, 62));
            title.setGravity(android.view.Gravity.CENTER);
            title.setPadding(0, 9, 0, 3);

            TextView subtitle = new TextView(this);
            subtitle.setText("Open studio ♡");
            subtitle.setTextSize(10);
            subtitle.setTextColor(Color.rgb(165, 139, 152));
            subtitle.setGravity(android.view.Gravity.CENTER);

            card.addView(emoji);
            card.addView(title);
            card.addView(subtitle);

            GridLayout.LayoutParams params =
                new GridLayout.LayoutParams();

            params.width = 0;
            params.height = GridLayout.LayoutParams.WRAP_CONTENT;
            params.columnSpec =
                GridLayout.spec(GridLayout.UNDEFINED, 1f);

            params.setMargins(7, 7, 7, 7);

            boothGrid.addView(card, params);

            card.setOnClickListener(v -> openBooth(index));
        }
    }

    private void setupButtons() {

        findViewById(R.id.homeTab).setOnClickListener(v -> {
            showPanel(homePanel);
        });

        findViewById(R.id.galleryTab).setOnClickListener(v -> {
            refreshGallery();
            showPanel(galleryPanel);
        });

        findViewById(R.id.captureButton).setOnClickListener(v -> {
            takePhoto();
        });

        findViewById(R.id.switchCamera).setOnClickListener(v -> {
            switchCamera();
        });

        findViewById(R.id.cameraBack).setOnClickListener(v -> {
            showPanel(homePanel);
        });

        findViewById(R.id.editorBack).setOnClickListener(v -> {
            openBooth(selectedBooth);
        });

        findViewById(R.id.originalFilter).setOnClickListener(v -> {
            monochrome = false;
            warm = false;
            renderEditor();
        });

        findViewById(R.id.monoFilter).setOnClickListener(v -> {
            monochrome = true;
            warm = false;
            renderEditor();
        });

        findViewById(R.id.warmFilter).setOnClickListener(v -> {
            monochrome = false;
            warm = true;
            renderEditor();
        });

        SeekBar brightnessBar = findViewById(R.id.brightnessBar);

        brightnessBar.setOnSeekBarChangeListener(
            new SeekBar.OnSeekBarChangeListener() {

                @Override
                public void onProgressChanged(
                    SeekBar seekBar,
                    int progress,
                    boolean fromUser
                ) {
                    brightness = 50 + progress;
                    renderEditor();
                }

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {}

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {}
            }
        );

        findViewById(R.id.saveButton).setOnClickListener(v -> {
            saveMemory();
        });

        findViewById(R.id.shareButton).setOnClickListener(v -> {
            shareMemory();
        });
    }

    private void showPanel(View panel) {

        homePanel.setVisibility(View.GONE);
        cameraPanel.setVisibility(View.GONE);
        editorPanel.setVisibility(View.GONE);
        galleryPanel.setVisibility(View.GONE);

        panel.setVisibility(View.VISIBLE);
    }

    private void openBooth(int index) {

        selectedBooth = index;
        cameraTitle.setText(booths[index]);

        showPanel(cameraPanel);

        if (hasCameraPermission()) {
            startCamera();
        } else {
            ActivityCompat.requestPermissions(
                this,
                new String[]{Manifest.permission.CAMERA},
                CAMERA_PERMISSION
            );
        }
    }

    private boolean hasCameraPermission() {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onRequestPermissionsResult(
        int requestCode,
        @NonNull String[] permissions,
        @NonNull int[] grantResults
    ) {
        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        );

        if (requestCode == CAMERA_PERMISSION &&
            grantResults.length > 0 &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            startCamera();

        } else if (requestCode == CAMERA_PERMISSION) {

            Toast.makeText(
                this,
                "Camera permission is needed to take photos.",
                Toast.LENGTH_LONG
            ).show();

            showPanel(homePanel);
        }
    }

    private void startCamera() {

        cameraMessage.setText("Starting camera ♡");

        ListenableFuture<ProcessCameraProvider> future =
            ProcessCameraProvider.getInstance(this);

        future.addListener(() -> {

            try {

                ProcessCameraProvider provider = future.get();

                Preview preview = new Preview.Builder().build();

                preview.setSurfaceProvider(
                    cameraPreview.getSurfaceProvider()
                );

                imageCapture = new ImageCapture.Builder()
                    .setCaptureMode(
                        ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY
                    )
                    .build();

                provider.unbindAll();

                provider.bindToLifecycle(
                    this,
                    cameraSelector,
                    preview,
                    imageCapture
                );

                cameraMessage.setText("Ready when you are ♡");

            } catch (Exception e) {

                cameraMessage.setText("Camera could not start.");
                Toast.makeText(
                    this,
                    "Camera error: " + e.getMessage(),
                    Toast.LENGTH_LONG
                ).show();
            }

        }, ContextCompat.getMainExecutor(this));
    }

    private void switchCamera() {

        cameraSelector =
            cameraSelector == CameraSelector.DEFAULT_FRONT_CAMERA
                ? CameraSelector.DEFAULT_BACK_CAMERA
                : CameraSelector.DEFAULT_FRONT_CAMERA;

        startCamera();
    }

    private void takePhoto() {

        if (imageCapture == null) {
            Toast.makeText(
                this,
                "Camera is not ready yet.",
                Toast.LENGTH_SHORT
            ).show();
            return;
        }

        File directory = getExternalFilesDir(
            Environment.DIRECTORY_PICTURES
        );

        if (directory == null) {
            Toast.makeText(
                this,
                "Storage unavailable.",
                Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (!directory.exists()) {
            directory.mkdirs();
        }

        currentPhoto = new File(
            directory,
            "boothie_" + System.currentTimeMillis() + ".jpg"
        );

        ImageCapture.OutputFileOptions options =
            new ImageCapture.OutputFileOptions.Builder(
                currentPhoto
            ).build();

        imageCapture.takePicture(
            options,
            ContextCompat.getMainExecutor(this),
            new ImageCapture.OnImageSavedCallback() {

                @Override
                public void onImageSaved(
                    @NonNull ImageCapture.OutputFileResults result
                ) {
                    showEditor(currentPhoto);
                }

                @Override
                public void onError(
                    @NonNull ImageCaptureException exception
                ) {
                    Toast.makeText(
                        MainActivity.this,
                        "Photo capture failed.",
                        Toast.LENGTH_LONG
                    ).show();
                }
            }
        );
    }

    private void showEditor(File photo) {

        try {

            currentPhoto = photo;

            originalBitmap = BitmapFactory.decodeFile(
                photo.getAbsolutePath()
            );

            if (originalBitmap == null) {
                throw new Exception("Image could not be opened.");
            }

            monochrome = false;
            warm = false;
            brightness = 100;

            ((SeekBar)findViewById(R.id.brightnessBar))
                .setProgress(50);

            renderEditor();
            showPanel(editorPanel);

        } catch (Exception e) {

            Toast.makeText(
                this,
                "Unable to open photo.",
                Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void renderEditor() {

        if (originalBitmap == null) return;

        Bitmap result = originalBitmap.copy(
            Bitmap.Config.ARGB_8888,
            true
        );

        if (monochrome) {
            result = NativeFilters.grayscale(result);
        }

        editedBitmap = result;

        float scale = brightness / 100f;

        ColorMatrix matrix = new ColorMatrix();

        matrix.setScale(scale, scale, scale, 1f);

        if (warm) {

            ColorMatrix warmMatrix = new ColorMatrix(new float[]{
                1.08f, 0, 0, 0, 8,
                0, 1.00f, 0, 0, 2,
                0, 0, 0.90f, 0, -2,
                0, 0, 0, 1, 0
            });

            matrix.postConcat(warmMatrix);
        }

        editorImage.setColorFilter(
            new ColorMatrixColorFilter(matrix)
        );

        editorImage.setImageBitmap(editedBitmap);
    }

    private void saveMemory() {

        if (editedBitmap == null) return;

        try {

            ContentValues values = new ContentValues();

            values.put(
                MediaStore.Images.Media.DISPLAY_NAME,
                "boothie_" + System.currentTimeMillis() + ".jpg"
            );

            values.put(
                MediaStore.Images.Media.MIME_TYPE,
                "image/jpeg"
            );

            values.put(
                MediaStore.Images.Media.RELATIVE_PATH,
                Environment.DIRECTORY_PICTURES + "/boothie"
            );

            Uri uri = getContentResolver().insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                values
            );

            if (uri == null) throw new Exception("Could not save image.");

            try (OutputStream output =
                     getContentResolver().openOutputStream(uri)) {

                if (output == null) throw new Exception("Storage error.");

                editedBitmap.compress(
                    Bitmap.CompressFormat.JPEG,
                    95,
                    output
                );
            }

            memories.add(currentPhoto);

            updateMemoryCount();

            Toast.makeText(
                this,
                "Saved to your memories ♡",
                Toast.LENGTH_SHORT
            ).show();

        } catch (Exception e) {

            Toast.makeText(
                this,
                "Save failed: " + e.getMessage(),
                Toast.LENGTH_LONG
            ).show();
        }
    }

    private void shareMemory() {

        if (currentPhoto == null) return;

        try {

            File shareFile = new File(
                getCacheDir(),
                "boothie_share.jpg"
            );

            try (FileOutputStream output =
                     new FileOutputStream(shareFile)) {

                editedBitmap.compress(
                    Bitmap.CompressFormat.JPEG,
                    95,
                    output
                );
            }

            Uri uri = FileProvider.getUriForFile(
                this,
                getPackageName() + ".provider",
                shareFile
            );

            Intent intent = new Intent(Intent.ACTION_SEND);

            intent.setType("image/jpeg");
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.putExtra(
                Intent.EXTRA_TEXT,
                "A little memory from boothie ♡"
            );

            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            startActivity(
                Intent.createChooser(intent, "Share your memory")
            );

        } catch (Exception e) {

            Toast.makeText(
                this,
                "Could not share photo.",
                Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void refreshGallery() {

        galleryList.removeAllViews();

        TextView title = new TextView(this);

        title.setText("Your memories ♡");
        title.setTextSize(24);
        title.setTextColor(Color.rgb(73, 51, 62));

        galleryList.addView(title);

        if (memories.isEmpty()) {

            TextView empty = new TextView(this);

            empty.setText(
                "\n📷\n\nNo saved memories yet.\nTake a photo and save it here!"
            );

            empty.setTextSize(15);
            empty.setTextColor(Color.GRAY);
            empty.setGravity(android.view.Gravity.CENTER);
            empty.setPadding(15, 50, 15, 50);

            galleryList.addView(empty);

            return;
        }

        for (File file : memories) {

            if (!file.exists()) continue;

            Button item = new Button(this);

            item.setText("♡  " + file.getName());

            item.setOnClickListener(v -> showEditor(file));

            galleryList.addView(item);
        }
    }

    private void updateMemoryCount() {
        photoTotal.setText(memories.size() + " memories");
    }

    @Override
    public void onBackPressed() {

        if (editorPanel.getVisibility() == View.VISIBLE) {
            showPanel(cameraPanel);
            return;
        }

        if (cameraPanel.getVisibility() == View.VISIBLE ||
            galleryPanel.getVisibility() == View.VISIBLE) {

            showPanel(homePanel);
            return;
        }

        super.onBackPressed();
    }

    @Override
    protected void onDestroy() {

        super.onDestroy();

        if (cameraExecutor != null) {
            cameraExecutor.shutdown();
        }
    }
}