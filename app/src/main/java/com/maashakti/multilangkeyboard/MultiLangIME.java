package com.maashakti.multilangkeyboard;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.inputmethodservice.InputMethodService;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.Vibrator;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.util.List;

public class MultiLangIME extends InputMethodService {

    private View rootView;
    private LinearLayout keysContainer;
    private LinearLayout gridMenu;
    private HorizontalScrollView fontBar;
    private LinearLayout fontChipsContainer;
    private LinearLayout stickerPanel;
    private EditText etStickerText;
    private LinearLayout clipboardPanel;
    private LinearLayout clipChipsContainer;
    private TextView btnLangCycle;

    private String currentMode = "EN";
    private String currentFontStyle = "DEFAULT";
    private boolean isShiftOn = false;

    private final Handler repeatHandler = new Handler(Looper.getMainLooper());
    private boolean isBackPressed = false;
    private final Runnable backRepeatRunnable = new Runnable() {
        @Override
        public void run() {
            if (isBackPressed) {
                deleteOneChar();
                repeatHandler.postDelayed(this, 60);
            }
        }
    };

    private Toast activeToast;
    private final Handler toastHandler = new Handler(Looper.getMainLooper());

    private static final String[] EN_NUMS = {"1","2","3","4","5","6","7","8","9","0"};
    private static final String[] GU_SUBS = {"૧","૨","૩","૪","૫","૬","૭","૮","૯","૦"};

    private static final String[][] EN_ROWS = {
        {"1","2","3","4","5","6","7","8","9","0"},
        {"q","w","e","r","t","y","u","i","o","p"},
        {"a","s","d","f","g","h","j","k","l"},
        {"SHIFT","z","x","c","v","b","n","m","BACK"}
    };

    private static final String[][] GU_ROWS = {
        {"૧","૨","૩","૪","૫","૬","૭","૮","૯","૦"},
        {"ા","િ","ી","ુ","ૂ","ે","ૈ","ો","ૌ","ં","્"},
        {"અ","આ","ઇ","ઈ","ઉ","ઊ","ઋ","એ","ઐ","ઓ","ઔ"},
        {"ઍ","ઑ","ૃ","ૅ","ૉ","ઁ","ઃ","ૐ","ત્ર","શ્ર"},
        {"ક","ખ","ગ","ઘ","ચ","છ","જ","ઝ","ટ","ઠ"},
        {"ડ","ઢ","ણ","ત","થ","દ","ધ","ન","પ","ફ"},
        {"બ","ભ","મ","ય","ર","લ","વ","શ","ષ","સ"},
        {"હ","ળ","ક્ષ","જ્ઞ","ઙ","ઞ","ઽ","઼","BACK"}
    };

    private static final String[][] HI_ROWS = {
        {"१","२","३","४","५","६","७","८","९","०"},
        {"ा","ि","ी","ु","ू","े","ै","ो","ौ","ं","्"},
        {"अ","आ","इ","ई","उ","ऊ","ऋ","ए","ऐ","ओ","औ"},
        {"ॲ","ऑ","ृ","ॅ","ॉ","ँ","ः","ॐ","श्र","ड़"},
        {"क","ख","ग","घ","च","छ","ज","झ","ट","ठ"},
        {"ड","ढ","ण","त","थ","द","ध","न","प","फ"},
        {"ब","भ","म","य","र","ल","व","श","ष","स"},
        {"ह","ळ","क्ष","त्र","ज्ञ","ङ","ञ","ऽ","़","BACK"}
    };

    private static final String[][] SYM_ROWS = {
        {"1","2","3","4","5","6","7","8","9","0"},
        {"@","#","₹","_","&","-","+","(",")","/"},
        {"*","\"","'",":",";","!","?","%","=","$"},
        {"SYM_EXT","[","]","{","}","<",">","^","BACK"}
    };

    private static final String[][] SYM_EXT_ROWS = {
        {"€","£","¥","₩","¢","₽","฿","₺","₫","₱"},
        {"₪","₦","₡","₴","₸","₭","₲","₵","£","±"},
        {"×","÷","=","≈","≠","≤","≥","°","•","|"},
        {"SYM","~","`","\\","©","®","™","✓","BACK"}
    };

    private void attachScaleAnimation(View v) {
        if (v == null) return;
        v.setOnTouchListener((view, event) -> {
            try {
                int action = event.getAction();
                if (action == MotionEvent.ACTION_DOWN) {
                    view.animate().scaleX(0.92f).scaleY(0.92f).setDuration(45).start();
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    view.animate().scaleX(1.0f).scaleY(1.0f).setDuration(75).start();
                }
            } catch (Throwable ignored) {}
            return false; // allow normal OnClickListener + Ripple to fire
        });
    }

    private int dpToPx(int dp) {
        return Math.round(TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics()
        ));
    }

    @Override
    public void onWindowShown() {
        super.onWindowShown();
        syncSystemClipboardToStore();

        String voiceText = PrefsHelper.getLastVoiceText(this);
        if (voiceText != null && !voiceText.isEmpty()) {
            commitRawText(voiceText + " ");
            PrefsHelper.setLastVoiceText(this, "");
        }
        if (rootView != null) {
            applyTheme(rootView);
            renderKeys();
        }
    }

    @Override
    public View onCreateInputView() {
        View view = getLayoutInflater().inflate(R.layout.keyboard_view, null);
        rootView = view;
        currentMode = PrefsHelper.getDefaultLang(this);
        isShiftOn = PrefsHelper.isAutoShiftEnabled(this);

        keysContainer = view.findViewById(R.id.keys_container);
        gridMenu = view.findViewById(R.id.grid_menu);
        fontBar = view.findViewById(R.id.font_bar);
        fontChipsContainer = view.findViewById(R.id.font_chips_container);
        stickerPanel = view.findViewById(R.id.sticker_panel);
        etStickerText = view.findViewById(R.id.et_sticker_text);
        clipboardPanel = view.findViewById(R.id.clipboard_panel);
        clipChipsContainer = view.findViewById(R.id.clip_chips_container);
        btnLangCycle = view.findViewById(R.id.btn_lang_cycle);

        TextView btnMenu = view.findViewById(R.id.btn_menu);
        TextView btnEmoji = view.findViewById(R.id.btn_emoji);
        TextView btnClipboard = view.findViewById(R.id.btn_clipboard);
        TextView btnFontStyle = view.findViewById(R.id.btn_font_style);
        TextView btnSettingsOpen = view.findViewById(R.id.btn_settings_open);
        TextView btnMic = view.findViewById(R.id.btn_mic);

        Button btnSymbols = view.findViewById(R.id.btn_symbols);
        Button btnComma = view.findViewById(R.id.btn_comma);
        Button btnLangToggle = view.findViewById(R.id.btn_lang_toggle);
        Button btnSpace = view.findViewById(R.id.btn_space);
        Button btnDot = view.findViewById(R.id.btn_dot);
        Button btnEnter = view.findViewById(R.id.btn_enter);

        btnSymbols.setText("?123");

        btnMenu.setOnClickListener(v -> togglePanel(gridMenu));
        btnEmoji.setOnClickListener(v -> {
            currentMode = "EMOJI".equals(currentMode) ? PrefsHelper.getDefaultLang(this) : "EMOJI";
            renderKeys();
        });
        btnClipboard.setOnClickListener(v -> {
            syncSystemClipboardToStore();
            renderClipboardChips();
            togglePanel(clipboardPanel);
        });
        btnFontStyle.setOnClickListener(v -> {
            renderFontChips();
            togglePanel(fontBar);
        });
        btnSettingsOpen.setOnClickListener(v -> openApp());
        btnMic.setOnClickListener(v -> {
            Intent i = new Intent(this, VoiceInputActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        });

        view.findViewById(R.id.g_text_sticker).setOnClickListener(v -> {
            gridMenu.setVisibility(View.GONE);
            stickerPanel.setVisibility(View.VISIBLE);
            if (etStickerText != null) {
                etStickerText.requestFocus();
            }
        });
        view.findViewById(R.id.g_emoji).setOnClickListener(v -> {
            gridMenu.setVisibility(View.GONE);
            currentMode = "EMOJI";
            renderKeys();
        });
        view.findViewById(R.id.g_numpad).setOnClickListener(v -> {
            gridMenu.setVisibility(View.GONE);
            currentMode = "SYM";
            renderKeys();
        });
        view.findViewById(R.id.g_themes).setOnClickListener(v -> openApp());
        view.findViewById(R.id.g_gu_qwerty).setOnClickListener(v -> { gridMenu.setVisibility(View.GONE); currentMode = "GU"; renderKeys(); });
        view.findViewById(R.id.g_en_qwerty).setOnClickListener(v -> { gridMenu.setVisibility(View.GONE); currentMode = "EN"; renderKeys(); });
        view.findViewById(R.id.g_hi_qwerty).setOnClickListener(v -> { gridMenu.setVisibility(View.GONE); currentMode = "HI"; renderKeys(); });

        view.findViewById(R.id.btn_send_sticker).setOnClickListener(v -> {
            EditText targetEdit = (etStickerText != null) ? etStickerText : (EditText) rootView.findViewById(R.id.et_sticker_text);
            String t = (targetEdit != null) ? targetEdit.getText().toString().trim() : "";
            if (t.isEmpty()) {
                Toast.makeText(this, "સ્ટીકર ટેક્સ્ટ લખો", Toast.LENGTH_SHORT).show();
                return;
            }
            StickerHelper.commitStickerToActiveApp(this, getCurrentInputConnection(), getCurrentInputEditorInfo(), t);
            if (targetEdit != null) targetEdit.setText("");
            stickerPanel.setVisibility(View.GONE);
        });
        view.findViewById(R.id.btn_close_sticker).setOnClickListener(v -> stickerPanel.setVisibility(View.GONE));

        view.findViewById(R.id.clip_manage_btn).setOnClickListener(v -> {
            Intent i = new Intent(this, ClipboardManagerActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        });
        view.findViewById(R.id.clip_close_btn).setOnClickListener(v -> clipboardPanel.setVisibility(View.GONE));

        btnLangCycle.setOnClickListener(v -> cycleLang());
        btnLangToggle.setOnClickListener(v -> cycleLang());

        btnSymbols.setOnClickListener(v -> {
            currentMode = "SYM".equals(currentMode) ? PrefsHelper.getDefaultLang(this) : "SYM";
            btnSymbols.setText("SYM".equals(currentMode) ? "ABC" : "?123");
            renderKeys();
        });

        btnComma.setOnClickListener(v -> commitRawText(","));
        btnDot.setOnClickListener(v -> commitRawText("."));
        btnSpace.setOnClickListener(v -> commitRawText(" "));
        btnEnter.setOnClickListener(v -> {
            feedback();
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) {
                ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
                ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER));
            }
        });

        applyTheme(view);
        renderKeys();
        return view;
    }

    private void deleteOneChar() {
        try {
            if (stickerPanel != null && stickerPanel.getVisibility() == View.VISIBLE && etStickerText != null) {
                int start = etStickerText.getSelectionStart();
                if (start > 0) {
                    etStickerText.getText().delete(start - 1, start);
                }
                return;
            }
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) ic.deleteSurroundingText(1, 0);
        } catch (Throwable ignored) {}
    }

    private void showShortToast(String text) {
        try {
            if (activeToast != null) activeToast.cancel();
            toastHandler.removeCallbacksAndMessages(null);
            activeToast = Toast.makeText(this, text, Toast.LENGTH_SHORT);
            activeToast.show();
            toastHandler.postDelayed(() -> {
                try {
                    if (activeToast != null) activeToast.cancel();
                } catch (Throwable ignored) {}
            }, 350);
        } catch (Throwable ignored) {}
    }

    private void togglePanel(View target) {
        int nextVis = (target.getVisibility() == View.VISIBLE) ? View.GONE : View.VISIBLE;
        gridMenu.setVisibility(View.GONE);
        fontBar.setVisibility(View.GONE);
        stickerPanel.setVisibility(View.GONE);
        clipboardPanel.setVisibility(View.GONE);
        target.setVisibility(nextVis);
    }

    private void renderFontChips() {
        fontChipsContainer.removeAllViews();
        String[][] styles = {
            {"DEFAULT", "Default"},
            {"WRITTEN", "Written"},
            {"BOLD", "BOLD"},
            {"ITALIC", "italic"},
            {"OUTLINE", "Outline"},
            {"CAPITAL", "CAPITAL"},
            {"MONO", "Mono"},
            {"GOTHIC", "Gothic"},
            {"CIRCLED", "Circled"}
        };
        int txtColor = PrefsHelper.getTextColor(this);
        for (String[] s : styles) {
            Button b = new Button(this);
            b.setText(s[1]);
            b.setTextColor(currentFontStyle.equals(s[0]) ? Color.parseColor("#69F0AE") : txtColor);
            b.setTextSize(11f);
            b.setAllCaps(false);
            b.setBackgroundResource(currentFontStyle.equals(s[0]) ? R.drawable.key_bg_special : R.drawable.key_bg);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dpToPx(30)
            );
            lp.setMargins(2, 0, 4, 0);
            b.setLayoutParams(lp);
            b.setPadding(dpToPx(10), 0, dpToPx(10), 0);
            b.setOnClickListener(v -> {
                currentFontStyle = s[0];
                renderFontChips();
                showShortToast("Font: " + s[1]);
            });
            fontChipsContainer.addView(b);
        }
    }

    private void syncSystemClipboardToStore() {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null && cm.hasPrimaryClip()) {
            ClipData.Item item = cm.getPrimaryClip().getItemAt(0);
            if (item != null && item.getText() != null) {
                ClipboardStore.addOrPromoteClip(this, item.getText().toString());
            }
        }
    }

    private void renderClipboardChips() {
        clipChipsContainer.removeAllViews();
        List<ClipboardStore.ClipItem> clips = ClipboardStore.getClips(this);
        if (clips.isEmpty()) {
            TextView tv = new TextView(this);
            tv.setText("No saved clips yet");
            tv.setTextColor(PrefsHelper.getTextColor(this));
            tv.setPadding(8, 6, 8, 6);
            clipChipsContainer.addView(tv);
            return;
        }
        int txtColor = PrefsHelper.getTextColor(this);
        for (ClipboardStore.ClipItem clip : clips) {
            Button chip = new Button(this);
            String preview = clip.text.replace("\n", " ");
            if (preview.length() > 24) preview = preview.substring(0, 24) + "…";
            chip.setText((clip.pinned ? "📌 " : "") + preview);
            chip.setTextColor(txtColor);
            chip.setTextSize(11f);
            chip.setAllCaps(false);
            chip.setBackgroundResource(clip.pinned ? R.drawable.key_bg_special : R.drawable.key_bg);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dpToPx(32)
            );
            lp.setMargins(2, 0, 4, 0);
            chip.setLayoutParams(lp);
            chip.setPadding(dpToPx(10), 0, dpToPx(10), 0);
            chip.setOnClickListener(v -> {
                commitRawText(clip.text);
                ClipboardStore.addOrPromoteClip(this, clip.text);
            });
            chip.setOnLongClickListener(v -> {
                ClipboardStore.togglePin(this, clip.id);
                renderClipboardChips();
                return true;
            });
            clipChipsContainer.addView(chip);
        }
    }

    private void cycleLang() {
        if ("EN".equals(currentMode)) currentMode = "GU";
        else if ("GU".equals(currentMode)) currentMode = "HI";
        else currentMode = "EN";
        renderKeys();
    }

    private void openApp() {
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(i);
    }

    private void applyTheme(View root) {
        FrameLayout kbRoot = root.findViewById(R.id.keyboard_root);
        ImageView bgImg = root.findViewById(R.id.keyboard_bg_image);
        LinearLayout overlay = root.findViewById(R.id.keyboard_overlay);

        int alpha = PrefsHelper.getDimAlpha(this);
        overlay.setBackgroundColor(Color.argb(alpha, 0, 0, 0));

        String mode = PrefsHelper.getThemeMode(this);
        File croppedFile = new File(getFilesDir(), "bg_cropped.jpg");

        if ("PHOTO".equals(mode) && croppedFile.exists()) {
            bgImg.setVisibility(View.VISIBLE);
            Bitmap bmp = BitmapFactory.decodeFile(croppedFile.getAbsolutePath());
            bgImg.setImageBitmap(bmp);
            kbRoot.setBackgroundColor(Color.BLACK);
        } else if ("PHOTO".equals(mode) && !PrefsHelper.getPhotoUri(this).isEmpty()) {
            bgImg.setVisibility(View.VISIBLE);
            try {
                bgImg.setImageURI(Uri.parse(PrefsHelper.getPhotoUri(this)));
            } catch (Exception e) {
                bgImg.setVisibility(View.GONE);
                kbRoot.setBackgroundResource(R.drawable.keyboard_default_bg);
            }
        } else if ("CUSTOM".equals(mode)) {
            bgImg.setVisibility(View.GONE);
            kbRoot.setBackgroundColor(PrefsHelper.getBgColor(this));
            overlay.setBackgroundColor(Color.TRANSPARENT);
        } else if ("DARK".equals(mode)) {
            bgImg.setVisibility(View.GONE);
            kbRoot.setBackgroundColor(Color.parseColor("#111827"));
        } else {
            bgImg.setVisibility(View.GONE);
            kbRoot.setBackgroundResource(R.drawable.keyboard_default_bg);
        }

        int txtColor = PrefsHelper.getTextColor(this);
        int[] toolbarIds = {R.id.btn_menu, R.id.btn_emoji, R.id.btn_clipboard, R.id.btn_font_style, R.id.btn_lang_cycle, R.id.btn_settings_open, R.id.btn_mic};
        for (int id : toolbarIds) {
            TextView tv = root.findViewById(id);
            if (tv != null) tv.setTextColor(txtColor);
        }
        int[] bottomBtnIds = {R.id.btn_symbols, R.id.btn_comma, R.id.btn_space, R.id.btn_dot, R.id.btn_enter};
        for (int id : bottomBtnIds) {
            Button b = root.findViewById(id);
            if (b != null) b.setTextColor(txtColor);
        }
    }

    private void feedback() {
        try {
            if (PrefsHelper.isSoundEnabled(this)) {
                AudioManager am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
                if (am != null) am.playSoundEffect(AudioManager.FX_KEY_CLICK);
            }
        } catch (Throwable ignored) {}
        try {
            if (PrefsHelper.isVibrateEnabled(this)) {
                Vibrator vib = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
                if (vib != null && vib.hasVibrator()) {
                    vib.vibrate(18);
                }
            }
        } catch (Throwable ignored) {}
    }

    private void commitStyledText(String text) {
        String out = text;
        try {
            if ("EN".equals(currentMode)) {
                out = FontStyler.stylize(text, currentFontStyle);
            }
        } catch (Throwable ignored) {
            out = text;
        }
        commitRawText(out);
    }

    private void commitRawText(String text) {
        feedback();
        try {
            if (PrefsHelper.isPopupEnabled(this)) {
                showShortToast(text);
            }
        } catch (Throwable ignored) {}
        try {
            if (stickerPanel != null && stickerPanel.getVisibility() == View.VISIBLE && etStickerText != null) {
                int start = Math.max(etStickerText.getSelectionStart(), 0);
                int end = Math.max(etStickerText.getSelectionEnd(), 0);
                etStickerText.getText().replace(Math.min(start, end), Math.max(start, end), text, 0, text.length());
                return;
            }
            InputConnection ic = getCurrentInputConnection();
            if (ic != null && text != null) {
                ic.commitText(text, 1);
            }
        } catch (Throwable ignored) {}
    }

    private void renderKeys() {
        if (btnLangCycle != null) {
            btnLangCycle.setText("GU".equals(currentMode) ? "ગુજ" : ("HI".equals(currentMode) ? "हिं" : "EN"));
        }
        keysContainer.removeAllViews();

        int baseHeightDp = PrefsHelper.getKeyHeightDp(this);
        int txtColor = PrefsHelper.getTextColor(this);

        if ("EMOJI".equals(currentMode)) {
            List<String> emojis = EmojiPackManager.getActiveEmojis(this);
            int cols = 10;
            int keyHeight = dpToPx(Math.max(40, baseHeightDp));
            int marginPx = dpToPx(2);

            for (int i = 0; i < emojis.size(); i += cols) {
                LinearLayout rowLayout = new LinearLayout(this);
                rowLayout.setOrientation(LinearLayout.HORIZONTAL);
                rowLayout.setGravity(Gravity.CENTER);
                for (int c = i; c < Math.min(i + cols, emojis.size()); c++) {
                    String em = emojis.get(c);
                    Button btn = new Button(this);
                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, keyHeight, 1.0f);
                    params.setMargins(marginPx, marginPx, marginPx, marginPx);
                    btn.setLayoutParams(params);
                    btn.setPadding(0, 0, 0, 0);
                    btn.setMinHeight(0);
                    btn.setMinimumHeight(0);
                    btn.setBackgroundResource(R.drawable.key_bg);
                    btn.setText(em);
                    btn.setTextSize(16f);
                    btn.setOnClickListener(v -> commitRawText(em));
                    attachScaleAnimation(btn);
                    rowLayout.addView(btn);
                }
                keysContainer.addView(rowLayout);
            }
            return;
        }

        String[][] rows = EN_ROWS;
        int effectiveHeightDp = baseHeightDp + 12;
        if ("GU".equals(currentMode)) {
            rows = GU_ROWS;
            effectiveHeightDp = baseHeightDp;
        } else if ("HI".equals(currentMode)) {
            rows = HI_ROWS;
            effectiveHeightDp = baseHeightDp;
        } else if ("SYM".equals(currentMode)) {
            rows = SYM_ROWS;
            effectiveHeightDp = baseHeightDp + 12;
        } else if ("SYM_EXT".equals(currentMode)) {
            rows = SYM_EXT_ROWS;
            effectiveHeightDp = baseHeightDp + 12;
        }

        boolean showNumRow = PrefsHelper.isNumberRowEnabled(this);
        boolean showSubDigits = PrefsHelper.isSubDigitsEnabled(this);
        int keyHeight = dpToPx(effectiveHeightDp);
        int marginPx = dpToPx(2);

        for (int r = 0; r < rows.length; r++) {
            if (r == 0 && !showNumRow) continue;

            String[] row = rows[r];
            LinearLayout rowLayout = new LinearLayout(this);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            rowLayout.setGravity(Gravity.CENTER);

            for (int c = 0; c < row.length; c++) {
                String key = row[c];
                Button btn = new Button(this);
                float weight = ("SHIFT".equals(key) || "BACK".equals(key) || "ABC".equals(key) || "SYM_EXT".equals(key) || "SYM".equals(key)) ? 1.45f : 1.0f;
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, keyHeight, weight);
                params.setMargins(marginPx, marginPx, marginPx, marginPx);
                btn.setLayoutParams(params);
                btn.setPadding(0, 0, 0, 0);
                btn.setMinHeight(0);
                btn.setMinimumHeight(0);
                btn.setAllCaps(false);
                btn.setTextColor(txtColor);

                if ("SHIFT".equals(key)) {
                    btn.setBackgroundResource(R.drawable.key_bg_special);
                    btn.setText(isShiftOn ? "⬆" : "⇧");
                    btn.setTextSize(17f);
                    btn.setOnClickListener(v -> { isShiftOn = !isShiftOn; renderKeys(); });
                    attachScaleAnimation(btn);
                } else if ("BACK".equals(key)) {
                    btn.setBackgroundResource(R.drawable.key_bg_special);
                    btn.setText("⌫");
                    btn.setTextSize(16f);
                    btn.setOnTouchListener((v, event) -> {
                        if (event.getAction() == MotionEvent.ACTION_DOWN) {
                            feedback();
                            deleteOneChar();
                            isBackPressed = true;
                            repeatHandler.removeCallbacks(backRepeatRunnable);
                            repeatHandler.postDelayed(backRepeatRunnable, 400);
                            v.setPressed(true);
                            v.animate().scaleX(0.92f).scaleY(0.92f).setDuration(45).start();
                            return true;
                        } else if (event.getAction() == MotionEvent.ACTION_UP
                                || event.getAction() == MotionEvent.ACTION_CANCEL) {
                            isBackPressed = false;
                            repeatHandler.removeCallbacks(backRepeatRunnable);
                            v.setPressed(false);
                            v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(75).start();
                            return true;
                        }
                        return false;
                    });
                } else if ("ABC".equals(key)) {
                    btn.setBackgroundResource(R.drawable.key_bg_special);
                    btn.setText("ABC");
                    btn.setTextSize(13f);
                    btn.setOnClickListener(v -> { currentMode = "EN"; renderKeys(); });
                    attachScaleAnimation(btn);
                } else if ("SYM_EXT".equals(key)) {
                    btn.setBackgroundResource(R.drawable.key_bg_special);
                    btn.setText("€£¥");
                    btn.setTextSize(12f);
                    btn.setOnClickListener(v -> { currentMode = "SYM_EXT"; renderKeys(); });
                    attachScaleAnimation(btn);
                } else if ("SYM".equals(key)) {
                    btn.setBackgroundResource(R.drawable.key_bg_special);
                    btn.setText("123");
                    btn.setTextSize(12f);
                    btn.setOnClickListener(v -> { currentMode = "SYM"; renderKeys(); });
                    attachScaleAnimation(btn);
                } else {
                    btn.setBackgroundResource(R.drawable.key_bg);
                    String label = key;
                    if ("EN".equals(currentMode) && isShiftOn && key.length() == 1) label = key.toUpperCase();
                    if (r == 0 && "EN".equals(currentMode) && showSubDigits && c < EN_NUMS.length) {
                        label = key + "\n" + GU_SUBS[c];
                        btn.setTextSize(11f);
                    } else {
                        btn.setTextSize(rows.length >= 6 ? 14f : 17f);
                    }
                    btn.setText(label);
                    final String outText = ("EN".equals(currentMode) && isShiftOn && key.length() == 1)
                        ? key.toUpperCase() : key;
                    btn.setOnClickListener(v -> commitStyledText(outText));
                    attachScaleAnimation(btn);
                }
                rowLayout.addView(btn);
            }
            keysContainer.addView(rowLayout);
        }
    }
}
