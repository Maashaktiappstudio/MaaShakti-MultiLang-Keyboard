package com.maashakti.keyboard;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;

public class MultiLangIME extends InputMethodService {

    private int langIndex = 0; // 0 = EN, 1 = GU, 2 = HI
    private LinearLayout keyboardContainer;

    private static final String[][] ROW_NUMBERS = {
        {"1", "2", "3", "4", "5", "6", "7", "8", "9", "0"},
        {"૧", "૨", "૩", "૪", "૫", "૬", "૭", "૮", "૯", "૦"},
        {"१", "२", "३", "४", "५", "६", "७", "८", "९", "०"}
    };

    private static final String[][] ROW_MATRA = {
        {"@", "#", "$", "%", "&", "-", "+", "(", ")", "/"},
        {"ા", "િ", "ી", "ુ", "ૂ", "ે", "ૈ", "ો", "ૌ", "ં", "્"},
        {"ा", "ि", "ी", "ु", "ू", "े", "ै", "ो", "ौ", "ं", "्"}
    };

    private static final String[][][] LANG_ROWS = {
        // English QWERTY
        {
            {"q", "w", "e", "r", "t", "y", "u", "i", "o", "p"},
            {"a", "s", "d", "f", "g", "h", "j", "k", "l"},
            {"z", "x", "c", "v", "b", "n", "m", ".", ","}
        },
        // Gujarati
        {
            {"ક", "ખ", "ગ", "ઘ", "ચ", "છ", "જ", "ઝ", "ટ", "ઠ"},
            {"ડ", "ઢ", "ણ", "ત", "થ", "દ", "ધ", "ન", "પ", "ફ"},
            {"બ", "ભ", "મ", "ય", "ર", "લ", "વ", "શ", "ષ", "સ", "હ", "ળ"}
        },
        // Hindi
        {
            {"क", "ख", "ग", "घ", "च", "छ", "ज", "झ", "ट", "ठ"},
            {"ड", "ढ", "ण", "त", "थ", "द", "ध", "न", "प", "फ"},
            {"ब", "भ", "म", "य", "र", "ल", "व", "श", "ष", "स", "ह"}
        }
    };

    private static final String[][] VOWELS = {
        {"a", "e", "i", "o", "u"},
        {"અ", "આ", "ઇ", "ઈ", "ઉ", "ઊ", "એ", "ઐ", "ઓ", "ઔ"},
        {"अ", "आ", "इ", "ई", "उ", "ऊ", "ए", "ऐ", "ओ", "औ"}
    };

    private static final String[] LANG_LABELS = {"🌐 EN", "🌐 ગુ", "🌐 हि"};

    @Override
    public View onCreateInputView() {
        ScrollView scrollView = new ScrollView(this);
        keyboardContainer = new LinearLayout(this);
        keyboardContainer.setOrientation(LinearLayout.VERTICAL);
        keyboardContainer.setBackgroundColor(Color.parseColor("#E6EAF0"));
        keyboardContainer.setPadding(6, 8, 6, 8);
        scrollView.addView(keyboardContainer);

        rebuildKeyboard();
        return scrollView;
    }

    private void rebuildKeyboard() {
        keyboardContainer.removeAllViews();

        // Top row: Numbers
        addKeyRow(ROW_NUMBERS[langIndex], false);

        // Second row: Matra / Symbols
        addKeyRow(ROW_MATRA[langIndex], false);

        // Main letter rows
        for (String[] row : LANG_ROWS[langIndex]) {
            addKeyRow(row, false);
        }

        // Vowels row
        addKeyRow(VOWELS[langIndex], false);

        // Bottom control row: Language switch, Space, Backspace, Enter
        LinearLayout bottomRow = new LinearLayout(this);
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);
        bottomRow.setGravity(Gravity.CENTER);
        bottomRow.setPadding(0, 6, 0, 2);

        Button btnLang = createKeyButton(LANG_LABELS[langIndex], 1.3f, "#CFD8DC");
        btnLang.setOnClickListener(v -> {
            langIndex = (langIndex + 1) % 3;
            rebuildKeyboard();
        });

        Button btnSpace = createKeyButton("SPACE", 2.5f, "#FFFFFF");
        btnSpace.setOnClickListener(v -> commitText(" "));

        Button btnDel = createKeyButton("⌫", 1.2f, "#FFCDD2");
        btnDel.setOnClickListener(v -> {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) {
                ic.deleteSurroundingText(1, 0);
            }
        });

        Button btnEnter = createKeyButton("↵", 1.3f, "#C8E6C9");
        btnEnter.setOnClickListener(v -> {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) {
                ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
                ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER));
            }
        });

        bottomRow.addView(btnLang);
        bottomRow.addView(btnSpace);
        bottomRow.addView(btnDel);
        bottomRow.addView(btnEnter);

        keyboardContainer.addView(bottomRow);
    }

    private void addKeyRow(String[] keys, boolean isSpecial) {
        LinearLayout rowLayout = new LinearLayout(this);
        rowLayout.setOrientation(LinearLayout.HORIZONTAL);
        rowLayout.setGravity(Gravity.CENTER);
        rowLayout.setPadding(0, 4, 0, 4);

        for (String key : keys) {
            Button btn = createKeyButton(key, 1f, isSpecial ? "#CFD8DC" : "#FFFFFF");
            btn.setOnClickListener(v -> commitText(key));
            rowLayout.addView(btn);
        }
        keyboardContainer.addView(rowLayout);
    }

    private Button createKeyButton(String label, float weight, String bgHex) {
        Button btn = new Button(this);
        btn.setText(label);
        btn.setTextSize(15f);
        btn.setTextColor(Color.parseColor("#111827"));
        btn.setAllCaps(false);
        btn.setPadding(2, 10, 2, 10);
        btn.setMinWidth(0);
        btn.setMinimumWidth(0);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(bgHex));
        bg.setCornerRadius(12f);
        bg.setStroke(1, Color.parseColor("#B0BEC5"));
        btn.setBackground(bg);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            weight
        );
        params.setMargins(3, 0, 3, 0);
        btn.setLayoutParams(params);
        return btn;
    }

    private void commitText(String text) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) {
            ic.commitText(text, 1);
        }
    }
}
