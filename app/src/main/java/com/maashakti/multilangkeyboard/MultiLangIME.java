package com.maashakti.multilangkeyboard;

import android.graphics.Color;
import android.inputmethodservice.InputMethodService;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MultiLangIME extends InputMethodService {

    private LinearLayout keysContainer;
    private String currentMode = "EN";
    private boolean isShiftOn = false;

    private static final String[][] EN_ROWS = {
        {"1","2","3","4","5","6","7","8","9","0"},
        {"q","w","e","r","t","y","u","i","o","p"},
        {"a","s","d","f","g","h","j","k","l"},
        {"SHIFT","z","x","c","v","b","n","m","BACK"}
    };

    private static final String[][] GU_ROWS = {
        {"૧","૨","૩","૪","૫","૬","૭","૮","૯","૦"},
        {"અ","આ","ઇ","ઈ","ઉ","ઊ","એ","ઐ","ઓ","ઔ"},
        {"ક","ખ","ગ","ઘ","ચ","છ","જ","ઝ","ટ","ઠ"},
        {"ડ","ઢ","ણ","ત","થ","દ","ધ","ન","પ","ફ"},
        {"બ","ભ","મ","ય","ર","લ","વ","શ","ષ","સ"},
        {"હ","ળ","ક્ષ","જ્ઞ","ા","િ","ી","ુ","ૂ","ે","ૈ","ો","ૌ","ં","BACK"}
    };

    private static final String[][] HI_ROWS = {
        {"१","२","३","४","५","६","७","८","९","०"},
        {"अ","आ","इ","ई","उ","ऊ","ए","ऐ","ओ","औ"},
        {"क","ख","ग","घ","च","छ","ज","झ","ट","ठ"},
        {"ड","ढ","ण","त","थ","द","ध","न","प","फ"},
        {"ब","भ","म","य","र","ल","व","श","ष","स"},
        {"ह","क्ष","त्र","ज्ञ","ा","ि","ी","ु","ू","े","ै","ो","ौ","ं","BACK"}
    };

    private static final String[][] SYM_ROWS = {
        {"1","2","3","4","5","6","7","8","9","0"},
        {"@","#","₹","_","&","-","+","(",")","/"},
        {"*","\"","'",":",";","!","?","%","=","₹"},
        {"ABC","[","]","{","}","<",">","^","BACK"}
    };

    private static final String[][] EMOJI_ROWS = {
        {"😀","😁","😂","🤣","😊","😍","🙏","👍","👌","❤️"},
        {"🔥","✨","🎉","💯","😎","🤝","🙌","👏","🌹","🇮🇳"},
        {"🤩","🥰","😇","🤔","😮","😢","😡","💪","⭐","✅"},
        {"ABC","☀","🌙","⚡","🏠","📞","📩","📍","BACK"}
    };

    @Override
    public View onCreateInputView() {
        View view = getLayoutInflater().inflate(R.layout.keyboard_view, null);
        keysContainer = view.findViewById(R.id.keys_container);

        TextView btnEn = view.findViewById(R.id.btn_lang_cycle);
        TextView btnGu = view.findViewById(R.id.btn_gu_quick);
        TextView btnHi = view.findViewById(R.id.btn_hi_quick);
        TextView btnEmoji = view.findViewById(R.id.btn_emoji);

        Button btnSymbols = view.findViewById(R.id.btn_symbols);
        Button btnComma = view.findViewById(R.id.btn_comma);
        Button btnLangToggle = view.findViewById(R.id.btn_lang_toggle);
        Button btnSpace = view.findViewById(R.id.btn_space);
        Button btnDot = view.findViewById(R.id.btn_dot);
        Button btnEnter = view.findViewById(R.id.btn_enter);

        btnSymbols.setText("?123");

        btnEn.setOnClickListener(v -> { currentMode = "EN"; renderKeys(); });
        btnGu.setOnClickListener(v -> { currentMode = "GU"; renderKeys(); });
        btnHi.setOnClickListener(v -> { currentMode = "HI"; renderKeys(); });
        btnEmoji.setOnClickListener(v -> {
            currentMode = "EMOJI".equals(currentMode) ? "EN" : "EMOJI";
            renderKeys();
        });

        btnSymbols.setOnClickListener(v -> {
            currentMode = "SYM".equals(currentMode) ? "EN" : "SYM";
            btnSymbols.setText("SYM".equals(currentMode) ? "ABC" : "?123");
            renderKeys();
        });

        btnLangToggle.setOnClickListener(v -> {
            if ("EN".equals(currentMode)) currentMode = "GU";
            else if ("GU".equals(currentMode)) currentMode = "HI";
            else currentMode = "EN";
            renderKeys();
        });

        btnComma.setOnClickListener(v -> commitText(","));
        btnDot.setOnClickListener(v -> commitText("."));
        btnSpace.setOnClickListener(v -> commitText(" "));
        btnEnter.setOnClickListener(v -> {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) {
                ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
                ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER));
            }
        });

        renderKeys();
        return view;
    }

    private void commitText(String text) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) {
            ic.commitText(text, 1);
        }
    }

    private void renderKeys() {
        keysContainer.removeAllViews();
        String[][] rows = EN_ROWS;
        if ("GU".equals(currentMode)) rows = GU_ROWS;
        else if ("HI".equals(currentMode)) rows = HI_ROWS;
        else if ("SYM".equals(currentMode)) rows = SYM_ROWS;
        else if ("EMOJI".equals(currentMode)) rows = EMOJI_ROWS;

        for (int r = 0; r < rows.length; r++) {
            String[] row = rows[r];
            LinearLayout rowLayout = new LinearLayout(this);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            rowLayout.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );
            rowLayout.setLayoutParams(rowParams);

            int keyHeight = (rows.length >= 6) ? 105 : 122;

            for (String key : row) {
                Button btn = new Button(this);
                float weight = ("SHIFT".equals(key) || "BACK".equals(key) || "ABC".equals(key)) ? 1.45f : 1.0f;
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    0, keyHeight, weight
                );
                params.setMargins(3, 3, 3, 3);
                btn.setLayoutParams(params);
                btn.setPadding(0, 0, 0, 0);
                btn.setAllCaps(false);
                btn.setTextColor(Color.WHITE);

                if ("SHIFT".equals(key)) {
                    btn.setBackgroundResource(R.drawable.key_bg_special);
                    btn.setText(isShiftOn ? "⬆" : "⇧");
                    btn.setTextSize(18f);
                    btn.setOnClickListener(v -> {
                        isShiftOn = !isShiftOn;
                        renderKeys();
                    });
                } else if ("BACK".equals(key)) {
                    btn.setBackgroundResource(R.drawable.key_bg_special);
                    btn.setText("⌫");
                    btn.setTextSize(18f);
                    btn.setOnClickListener(v -> {
                        InputConnection ic = getCurrentInputConnection();
                        if (ic != null) ic.deleteSurroundingText(1, 0);
                    });
                } else if ("ABC".equals(key)) {
                    btn.setBackgroundResource(R.drawable.key_bg_special);
                    btn.setText("ABC");
                    btn.setTextSize(13f);
                    btn.setOnClickListener(v -> {
                        currentMode = "EN";
                        renderKeys();
                    });
                } else {
                    btn.setBackgroundResource(R.drawable.key_bg);
                    String label = key;
                    if ("EN".equals(currentMode) && isShiftOn && key.length() == 1) {
                        label = key.toUpperCase();
                    }
                    btn.setText(label);
                    btn.setTextSize(("EMOJI".equals(currentMode)) ? 18f : 17f);
                    final String outText = label;
                    btn.setOnClickListener(v -> commitText(outText));
                }
                rowLayout.addView(btn);
            }
            keysContainer.addView(rowLayout);
        }
    }
}
