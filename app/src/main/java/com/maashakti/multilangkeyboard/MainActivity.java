package com.maashakti.multilangkeyboard;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private LinearLayout tabLayouts, tabThemes, tabSettings;
    private TextView navLayouts, navThemes, navSettings, tvHeightLabel, tvPhotoStatus, tvPackStatus, tvFontPackStatus;
    private ActivityResultLauncher<String[]> photoPicker;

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
                    tvPhotoStatus.setText("Photo selected");
                    RadioButton rbPhoto = findViewById(R.id.rb_theme_photo);
                    rbPhoto.setChecked(true);
                    Toast.makeText(this, "Background photo updated", Toast.LENGTH_SHORT).show();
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

        RadioButton rbBlue = findViewById(R.id.rb_theme_blue);
        RadioButton rbDark = findViewById(R.id.rb_theme_dark);
        RadioButton rbPhoto = findViewById(R.id.rb_theme_photo);
        String theme = PrefsHelper.getThemeMode(this);
        rbBlue.setChecked("BLUE".equals(theme));
        rbDark.setChecked("DARK".equals(theme));
        rbPhoto.setChecked("PHOTO".equals(theme));

        rbBlue.setOnClickListener(v -> PrefsHelper.setThemeMode(this, "BLUE"));
        rbDark.setOnClickListener(v -> PrefsHelper.setThemeMode(this, "DARK"));
        rbPhoto.setOnClickListener(v -> PrefsHelper.setThemeMode(this, "PHOTO"));

        Button btnPhoto = findViewById(R.id.btn_pick_photo);
        btnPhoto.setOnClickListener(v -> photoPicker.launch(new String[]{"image/*"}));
        if (!PrefsHelper.getPhotoUri(this).isEmpty()) {
            tvPhotoStatus.setText("Photo selected");
        }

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

        showTab(2);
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
