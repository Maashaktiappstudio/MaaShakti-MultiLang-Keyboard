package com.maashakti.multilangkeyboard;

import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.util.List;

public class StickerMakerActivity extends AppCompatActivity {

    private EditText etText;
    private ImageView ivPreview;
    private LinearLayout galleryContainer;
    private Uri selectedImageUri;
    private File lastCreatedFile;

    private int textColor = Color.WHITE;
    private int strokeColor = Color.parseColor("#111827");
    private int shadowColor = Color.parseColor("#D81B60");
    private String textStyleMode = "OUTLINE";
    private String imageShapeMode = "CIRCLE";

    private ActivityResultLauncher<String[]> imagePicker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sticker_maker);

        etText = findViewById(R.id.et_sticker_input);
        ivPreview = findViewById(R.id.iv_sticker_preview);
        galleryContainer = findViewById(R.id.my_stickers_container);
        CheckBox cbBorder = findViewById(R.id.cb_white_border);

        imagePicker = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(),
            uri -> {
                if (uri != null) {
                    try {
                        getContentResolver().takePersistableUriPermission(
                            uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                        );
                    } catch (Exception ignored) {}
                    selectedImageUri = uri;
                    File f = StickerCreatorHelper.createImageStickerFile(this, uri, imageShapeMode, cbBorder.isChecked());
                    lastCreatedFile = f;
                    showPreview(f);
                    refreshGallery();
                    Toast.makeText(this, "Image Sticker saved!", Toast.LENGTH_SHORT).show();
                }
            }
        );

        findViewById(R.id.btn_pick_sticker_image).setOnClickListener(v ->
            imagePicker.launch(new String[]{"image/*"})
        );

        RadioButton rbCircle = findViewById(R.id.rb_shape_circle);
        RadioButton rbRounded = findViewById(R.id.rb_shape_rounded);
        rbCircle.setChecked(true);
        rbCircle.setOnClickListener(v -> {
            imageShapeMode = "CIRCLE";
            if (selectedImageUri != null) {
                lastCreatedFile = StickerCreatorHelper.createImageStickerFile(this, selectedImageUri, imageShapeMode, cbBorder.isChecked());
                showPreview(lastCreatedFile);
                refreshGallery();
            }
        });
        rbRounded.setOnClickListener(v -> {
            imageShapeMode = "ROUNDED";
            if (selectedImageUri != null) {
                lastCreatedFile = StickerCreatorHelper.createImageStickerFile(this, selectedImageUri, imageShapeMode, cbBorder.isChecked());
                showPreview(lastCreatedFile);
                refreshGallery();
            }
        });

        Button btnCreateText = findViewById(R.id.btn_create_text_sticker);
        btnCreateText.setOnClickListener(v -> {
            String txt = etText.getText().toString().trim();
            if (txt.isEmpty()) {
                Toast.makeText(this, "ટેક્સ્ટ લખો (દા.ત. રાધે રાધે)", Toast.LENGTH_SHORT).show();
                return;
            }
            File f = StickerCreatorHelper.createTextStickerFile(this, txt, textColor, strokeColor, shadowColor, textStyleMode);
            lastCreatedFile = f;
            showPreview(f);
            refreshGallery();
            Toast.makeText(this, "Text Sticker saved in My Stickers!", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btn_style_outline).setOnClickListener(v -> {
            textStyleMode = "OUTLINE";
            textColor = Color.WHITE;
            strokeColor = Color.parseColor("#111827");
            shadowColor = Color.parseColor("#D81B60");
            Toast.makeText(this, "Style: Outline", Toast.LENGTH_SHORT).show();
        });
        findViewById(R.id.btn_style_bubble).setOnClickListener(v -> {
            textStyleMode = "BUBBLE";
            textColor = Color.parseColor("#FFEB3B");
            strokeColor = Color.parseColor("#0D47A1");
            shadowColor = Color.BLACK;
            Toast.makeText(this, "Style: Blue Bubble", Toast.LENGTH_SHORT).show();
        });

        refreshGallery();
    }

    private void showPreview(File f) {
        if (f != null && f.exists()) {
            ivPreview.setImageBitmap(BitmapFactory.decodeFile(f.getAbsolutePath()));
        }
    }

    private void refreshGallery() {
        galleryContainer.removeAllViews();
        List<File> files = StickerCreatorHelper.listCustomStickers(this);
        if (files.isEmpty()) {
            TextView tv = new TextView(this);
            tv.setText("હજુ કોઈ કસ્ટમ સ્ટીકર બન્યું નથી.");
            tv.setPadding(8, 8, 8, 8);
            galleryContainer.addView(tv);
            return;
        }
        int size = Math.round(92 * getResources().getDisplayMetrics().density);
        for (File f : files) {
            ImageView iv = new ImageView(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
            lp.setMargins(6, 6, 6, 6);
            iv.setLayoutParams(lp);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            iv.setImageBitmap(BitmapFactory.decodeFile(f.getAbsolutePath()));
            iv.setOnClickListener(v -> {
                showPreview(f);
                Toast.makeText(this, "Selected: " + f.getName(), Toast.LENGTH_SHORT).show();
            });
            galleryContainer.addView(iv);
        }
    }
}
