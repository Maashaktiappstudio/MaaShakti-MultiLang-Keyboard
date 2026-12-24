package com.maashakti.multilangkeyboard;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class MainActivity extends AppCompatActivity {

    private LinearLayout tabLayouts, tabThemes, tabSettings;
    private TextView navLayouts, navThemes, navSettings, tvHeightLabel, tvPhotoStatus, tvPackStatus, tvFontPackStatus, tvCropPosLabel;
    private ImageView ivPhotoPreview;
    private SeekBar sbCropPos;
    private ActivityResultLauncher<String[]> photoPicker;

    private static final int[] BG_COLORS = {
        Color.parseColor("#111827"), // Dark Slate
        Color.parseColor("#0D47A1"), // Deep Blue
        Color.parseColor("#4A148C"), // Deep Purple
        Color.parseColor("#0F3D2E"), // Deep Green
        Color.parseColor("#880E4F"), // Maroon / Pink
        Color.parseColor("#BF360C"), // Deep Orange
        Color.parseColor("#000000"), // Pure Black
        Color.parseColor("#37474F"), // Blue Grey
        Color.parseColor("#1B5E20"), // Forest Green
        Color.parseColor("#FFFFFF")  // White
    };

    private static final int[] TEXT_COLORS = {
        Color.WHITE,
        Color.parseColor("#FFEB3B"), // Yellow
        Color.parseColor("#69F0AE"), // Mint Green
        Color.parseColor("#00E5FF"), // Cyan
        Color.parseColor("#FF80AB"), // Light Pink
        Color.parseColor("#FFB74D"), // Orange
        Color.parseColor("#FF5252"), // Red
        Color.parseColor("#111827"), // Dark Black
        Color.parseColor("#E0E0E0")  // Light Grey
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tabLayouts = findViewById(R.id.tab_layouts);
        tabThemes = findViewById(R.id.tab_themes);
        tabSettings = findViewById(R.id.tab_settings);

        navLayouts = findViewById(R.id.nav_layouts);
        navThemes = findViewById(R.id.nav_themes);
        navSettings = findViewById(R.id.nav_settings);

        tvHeightLabel = findViewById(R.id.tv_height_label);
        tvPhotoStatus = findViewById(R.id.tv_photo_status);
        tvPackStatus = findViewById(R.id.tv_pack_status);
        tvFontPackStatus = findViewById(R.id.tv_font_pack_status);
        tvCropPosLabel = findViewById(R.id.tv_crop_pos_label);
        ivPhotoPreview = findViewById(R.id.iv_photo_preview);
        sbCropPos = findViewById(R.id.sb_crop_pos);

        photoPicker = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(),
            uri -> {
                if (uri != null) {
                    try {
                        getContentResolver().takePersistableUriPermission(
                            uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                        );
                    } catch (Exception ignored) {}
                    PrefsHelper.setPhotoUri(this, uri.toString());
                    PrefsHelper.setThemeMode(this, "PHOTO");
                    int pos = PrefsHelper.getPhotoCropPos(this);
                    cropAndSavePhoto(uri, pos);
                    RadioButton rbPhoto = findViewById(R.id.rb_theme_photo);
                    rbPhoto.setChecked(true);
                    showPhotoCropControls(true);
                    Toast.makeText(this, "Photo cropped & saved!", Toast.LENGTH_SHORT).show();
                }
            }
        );

        navLayouts.setOnClickListener(v -> showTab(0));
        navThemes.setOnClickListener(v -> showTab(1));
        navSettings.setOnClickListener(v -> showTab(2));

        Button btnEnable = findViewById(R.id.btn_enable_ime);
        Button btnPick = findViewById(R.id.btn_pick_ime);
        btnEnable.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        btnPick.setOnClickListener(v -> {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) imm.showInputMethodPicker();
        });

        RadioButton rbGu = findViewById(R.id.rb_lang_gu);
        RadioButton rbEn = findViewById(R.id.rb_lang_en);
        RadioButton rbHi = findViewById(R.id.rb_lang_hi);
        String defLang = PrefsHelper.getDefaultLang(this);
        rbGu.setChecked("GU".equals(defLang));
        rbEn.setChecked("EN".equals(defLang));
        rbHi.setChecked("HI".equals(defLang));

        rbGu.setOnClickListener(v -> PrefsHelper.setDefaultLang(this, "GU"));
        rbEn.setOnClickListener(v -> PrefsHelper.setDefaultLang(this, "EN"));
        rbHi.setOnClickListener(v -> PrefsHelper.setDefaultLang(this, "HI"));

        Switch swNum = findViewById(R.id.sw_number_row);
        Switch swSub = findViewById(R.id.sw_sub_digits);
        Switch swShift = findViewById(R.id.sw_auto_shift);
        swNum.setChecked(PrefsHelper.isNumberRowEnabled(this));
        swSub.setChecked(PrefsHelper.isSubDigitsEnabled(this));
        swShift.setChecked(PrefsHelper.isAutoShiftEnabled(this));
        swNum.setOnCheckedChangeListener((b, c) -> PrefsHelper.setNumberRowEnabled(this, c));
        swSub.setOnCheckedChangeListener((b, c) -> PrefsHelper.setSubDigitsEnabled(this, c));
        swShift.setOnCheckedChangeListener((b, c) -> PrefsHelper.setAutoShiftEnabled(this, c));

        // Themes
        RadioButton rbBlue = findViewById(R.id.rb_theme_blue);
        RadioButton rbDark = findViewById(R.id.rb_theme_dark);
        RadioButton rbCustom = findViewById(R.id.rb_theme_custom);
        RadioButton rbPhoto = findViewById(R.id.rb_theme_photo);
        String theme = PrefsHelper.getThemeMode(this);
        rbBlue.setChecked("BLUE".equals(theme));
        rbDark.setChecked("DARK".equals(theme));
        rbCustom.setChecked("CUSTOM".equals(theme));
        rbPhoto.setChecked("PHOTO".equals(theme));

        rbBlue.setOnClickListener(v -> PrefsHelper.setThemeMode(this, "BLUE"));
        rbDark.setOnClickListener(v -> PrefsHelper.setThemeMode(this, "DARK"));
        rbCustom.setOnClickListener(v -> PrefsHelper.setThemeMode(this, "CUSTOM"));
        rbPhoto.setOnClickListener(v -> PrefsHelper.setThemeMode(this, "PHOTO"));

        // Color Palettes
        buildColorPalette(findViewById(R.id.bg_color_palette), BG_COLORS, true);
        buildColorPalette(findViewById(R.id.text_color_palette), TEXT_COLORS, false);

        Button btnPhoto = findViewById(R.id.btn_pick_photo);
        btnPhoto.setOnClickListener(v -> photoPicker.launch(new String[]{"image/*"}));

        File croppedFile = new File(getFilesDir(), "bg_cropped.jpg");
        if (croppedFile.exists()) {
            tvPhotoStatus.setText("Photo: Ready (Cropped)");
            ivPhotoPreview.setImageBitmap(BitmapFactory.decodeFile(croppedFile.getAbsolutePath()));
            showPhotoCropControls(true);
        }

        int cropPos = PrefsHelper.getPhotoCropPos(this);
        sbCropPos.setProgress(cropPos);
        tvCropPosLabel.setText("Photo Crop Position: " + cropPos + "%");
        sbCropPos.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                PrefsHelper.setPhotoCropPos(MainActivity.this, progress);
                tvCropPosLabel.setText("Photo Crop Position: " + progress + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {
                String uriStr = PrefsHelper.getPhotoUri(MainActivity.this);
                if (!uriStr.isEmpty()) {
                    cropAndSavePhoto(Uri.parse(uriStr), seekBar.getProgress());
                    Toast.makeText(MainActivity.this, "Crop updated!", Toast.LENGTH_SHORT).show();
                }
            }
        });

        SeekBar sbDim = findViewById(R.id.sb_dim);
        sbDim.setProgress(PrefsHelper.getDimAlpha(this));
        sbDim.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                PrefsHelper.setDimAlpha(MainActivity.this, progress);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Font Packs Download
        refreshFontPackStatus();
        findViewById(R.id.btn_dl_font_gu).setOnClickListener(v -> {
            tvFontPackStatus.setText("Downloading Noto Sans Gujarati...");
            FontPackManager.downloadFont(this, "NotoSansGujarati-Bold.ttf", FontPackManager.URL_NOTO_GUJARATI, (ok, msg) -> {
                refreshFontPackStatus();
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
            });
        });
        findViewById(R.id.btn_dl_font_stylish).setOnClickListener(v -> {
            tvFontPackStatus.setText("Downloading Pacifico...");
            FontPackManager.downloadFont(this, "Pacifico-Regular.ttf", FontPackManager.URL_PACIFICO, (ok, msg) -> {
                refreshFontPackStatus();
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
            });
        });
        findViewById(R.id.btn_reset_sticker_font).setOnClickListener(v -> {
            PrefsHelper.setActiveStickerFont(this, "");
            refreshFontPackStatus();
            Toast.makeText(this, "Sticker font reset to default", Toast.LENGTH_SHORT).show();
        });

        refreshPackStatus();
        findViewById(R.id.btn_dl_desi).setOnClickListener(v ->
            EmojiPackManager.downloadPack(this, "DESI", msg -> {
                refreshPackStatus();
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
            })
        );
        findViewById(R.id.btn_dl_festive).setOnClickListener(v ->
            EmojiPackManager.downloadPack(this, "FESTIVE", msg -> {
                refreshPackStatus();
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
            })
        );

        findViewById(R.id.btn_open_clipboard).setOnClickListener(v ->
            startActivity(new Intent(this, ClipboardManagerActivity.class))
        );

        int h = PrefsHelper.getKeyHeightDp(this);
        tvHeightLabel.setText("Keyboard height: " + h + "dp");
        SeekBar sbHeight = findViewById(R.id.sb_height);
        sbHeight.setProgress(h);
        sbHeight.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                PrefsHelper.setKeyHeightDp(MainActivity.this, progress);
                tvHeightLabel.setText("Keyboard height: " + progress + "dp");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        Switch swSound = findViewById(R.id.sw_sound);
        Switch swVib = findViewById(R.id.sw_vibrate);
        Switch swPop = findViewById(R.id.sw_popup);
        swSound.setChecked(PrefsHelper.isSoundEnabled(this));
        swVib.setChecked(PrefsHelper.isVibrateEnabled(this));
        swPop.setChecked(PrefsHelper.isPopupEnabled(this));

        swSound.setOnCheckedChangeListener((b, c) -> PrefsHelper.setSoundEnabled(this, c));
        swVib.setOnCheckedChangeListener((b, c) -> PrefsHelper.setVibrateEnabled(this, c));
        swPop.setOnCheckedChangeListener((b, c) -> PrefsHelper.setPopupEnabled(this, c));

        Button btnReset = findViewById(R.id.btn_clear_prefs);
        btnReset.setOnClickListener(v -> {
            PrefsHelper.getPrefs(this).edit().clear().apply();
            File f = new File(getFilesDir(), "bg_cropped.jpg");
            if (f.exists()) f.delete();
            Toast.makeText(this, "Settings reset", Toast.LENGTH_SHORT).show();
            recreate();
        });

        EditText etSearch = findViewById(R.id.et_search_settings);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                String q = s.toString().trim().toLowerCase();
                int vis = (q.isEmpty() || "height".contains(q) || "size".contains(q)) ? View.VISIBLE : View.GONE;
                tvHeightLabel.setVisibility(vis);
                sbHeight.setVisibility(vis);
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        showTab(1);
    }

    private void buildColorPalette(LinearLayout container, int[] colors, boolean isBg) {
        container.removeAllViews();
        int size = Math.round(34 * getResources().getDisplayMetrics().density);
        int margin = Math.round(5 * getResources().getDisplayMetrics().density);
        for (int color : colors) {
            View swatch = new View(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
            lp.setMargins(margin, 0, margin, 0);
            swatch.setLayoutParams(lp);

            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.OVAL);
            gd.setColor(color);
            gd.setStroke(3, Color.parseColor("#CBD5E1"));
            swatch.setBackground(gd);

            swatch.setOnClickListener(v -> {
                if (isBg) {
                    PrefsHelper.setBgColor(this, color);
                    PrefsHelper.setThemeMode(this, "CUSTOM");
                    ((RadioButton) findViewById(R.id.rb_theme_custom)).setChecked(true);
                    Toast.makeText(this, "Background color updated", Toast.LENGTH_SHORT).show();
                } else {
                    PrefsHelper.setTextColor(this, color);
                    Toast.makeText(this, "Key text color updated", Toast.LENGTH_SHORT).show();
                }
            });
            container.addView(swatch);
        }
    }

    private void showPhotoCropControls(boolean visible) {
        int vis = visible ? View.VISIBLE : View.GONE;
        ivPhotoPreview.setVisibility(vis);
        tvCropPosLabel.setVisibility(vis);
        sbCropPos.setVisibility(vis);
    }

    private void cropAndSavePhoto(Uri uri, int verticalPercent) {
        try (InputStream is = getContentResolver().openInputStream(uri)) {
            Bitmap src = BitmapFactory.decodeStream(is);
            if (src == null) return;

            // Target keyboard aspect ratio ~ 16:7 (wide banner)
            int srcW = src.getWidth();
            int srcH = src.getHeight();
            int targetH = Math.round(srcW * 0.45f);
            if (targetH > srcH) targetH = srcH;

            int maxTop = srcH - targetH;
            int top = Math.round(maxTop * (verticalPercent / 100f));

            Bitmap cropped = Bitmap.createBitmap(src, 0, top, srcW, targetH);
            File outFile = new File(getFilesDir(), "bg_cropped.jpg");
            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                cropped.compress(Bitmap.CompressFormat.JPEG, 88, fos);
            }
            ivPhotoPreview.setImageBitmap(cropped);
            tvPhotoStatus.setText("Photo: Cropped & saved");
        } catch (Exception e) {
            tvPhotoStatus.setText("Crop failed: " + e.getMessage());
        }
    }

    private void refreshFontPackStatus() {
        String active = PrefsHelper.getActiveStickerFont(this);
        tvFontPackStatus.setText("Active Sticker Font: " + (active.isEmpty() ? "System Default" : active));
    }

    private void refreshPackStatus() {
        StringBuilder sb = new StringBuilder("Installed: Core Smiles");
        if (EmojiPackManager.isPackInstalled(this, "DESI")) sb.append(", Desi");
        if (EmojiPackManager.isPackInstalled(this, "FESTIVE")) sb.append(", Festive");
        tvPackStatus.setText(sb.toString());
    }

    private void showTab(int index) {
        tabLayouts.setVisibility(index == 0 ? View.VISIBLE : View.GONE);
        tabThemes.setVisibility(index == 1 ? View.VISIBLE : View.GONE);
        tabSettings.setVisibility(index == 2 ? View.VISIBLE : View.GONE);

        navLayouts.setBackgroundResource(index == 0 ? R.drawable.nav_pill_active : 0);
        navThemes.setBackgroundResource(index == 1 ? R.drawable.nav_pill_active : 0);
        navSettings.setBackgroundResource(index == 2 ? R.drawable.nav_pill_active : 0);

        navLayouts.setTextColor(Color.parseColor(index == 0 ? "#0F3D2E" : "#111827"));
        navThemes.setTextColor(Color.parseColor(index == 1 ? "#0F3D2E" : "#111827"));
        navSettings.setTextColor(Color.parseColor(index == 2 ? "#0F3D2E" : "#111827"));
    }
}
