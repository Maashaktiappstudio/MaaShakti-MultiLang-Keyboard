package com.maashakti.multilangkeyboard;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class ClipboardManagerActivity extends AppCompatActivity {

    private LinearLayout listContainer;
    private boolean skipNextClipboardSync = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_clipboard_manager);

        listContainer = findViewById(R.id.clip_list_container);
        EditText etNew = findViewById(R.id.et_new_clip);
        Button btnAdd = findViewById(R.id.btn_add_clip);
        Button btnClearUnpinned = findViewById(R.id.btn_clear_unpinned);

        syncSystemClipboardOnce();

        btnAdd.setOnClickListener(v -> {
            String t = etNew.getText().toString().trim();
            if (!t.isEmpty()) {
                ClipboardStore.addOrPromoteClip(this, t);
                etNew.setText("");
                renderList();
            }
        });

        btnClearUnpinned.setOnClickListener(v -> {
            ClipboardStore.clearUnpinned(this);
            skipNextClipboardSync = true;
            renderList();
            Toast.makeText(this, "Unpinned clips cleared", Toast.LENGTH_SHORT).show();
        });

        renderList();
    }

    private void syncSystemClipboardOnce() {
        if (skipNextClipboardSync) return;
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null && cm.hasPrimaryClip()) {
            ClipData.Item item = cm.getPrimaryClip().getItemAt(0);
            if (item != null && item.getText() != null) {
                ClipboardStore.addOrPromoteClip(this, item.getText().toString());
            }
        }
    }

    private void renderList() {
        listContainer.removeAllViews();
        List<ClipboardStore.ClipItem> clips = ClipboardStore.getClips(this);

        if (clips.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("કોઈ ક્લિપબોર્ડ ટેક્સ્ટ સાચવેલ નથી.");
            empty.setPadding(16, 24, 16, 24);
            listContainer.addView(empty);
            return;
        }

        for (ClipboardStore.ClipItem clip : clips) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackgroundResource(R.drawable.card_bg);
            card.setPadding(14, 12, 14, 12);
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );
            cardParams.setMargins(0, 0, 0, 10);
            card.setLayoutParams(cardParams);

            TextView tv = new TextView(this);
            tv.setText((clip.pinned ? "📌 " : "") + clip.text);
            tv.setTextColor(0xFF111827);
            tv.setTextSize(15f);
            card.addView(tv);

            LinearLayout actions = new LinearLayout(this);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            actions.setPadding(0, 10, 0, 0);

            Button btnPin = new Button(this);
            btnPin.setText(clip.pinned ? "Unpin" : "Pin");
            btnPin.setAllCaps(false);
            btnPin.setOnClickListener(v -> {
                ClipboardStore.togglePin(this, clip.id);
                renderList();
            });

            Button btnEdit = new Button(this);
            btnEdit.setText("Edit");
            btnEdit.setAllCaps(false);
            btnEdit.setOnClickListener(v -> showEditDialog(clip));

            Button btnCopy = new Button(this);
            btnCopy.setText("Copy");
            btnCopy.setAllCaps(false);
            btnCopy.setOnClickListener(v -> {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(ClipData.newPlainText("MaaShaktiClip", clip.text));
                }
                ClipboardStore.addOrPromoteClip(this, clip.text);
                Toast.makeText(this, "Copied", Toast.LENGTH_SHORT).show();
            });

            Button btnDelete = new Button(this);
            btnDelete.setText("Delete");
            btnDelete.setAllCaps(false);
            final String targetId = clip.id;
            final String targetText = clip.text;
            btnDelete.setOnClickListener(v -> {
                ClipboardStore.deleteClip(this, targetId);
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null && cm.hasPrimaryClip()) {
                    ClipData.Item item = cm.getPrimaryClip().getItemAt(0);
                    if (item != null && item.getText() != null && targetText.equals(item.getText().toString().trim())) {
                        try {
                            cm.setPrimaryClip(ClipData.newPlainText("", ""));
                        } catch (Exception ignored) {}
                    }
                }
                skipNextClipboardSync = true;
                renderList();
                Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
            });

            actions.addView(btnPin);
            actions.addView(btnEdit);
            actions.addView(btnCopy);
            actions.addView(btnDelete);
            card.addView(actions);
            listContainer.addView(card);
        }
    }

    private void showEditDialog(ClipboardStore.ClipItem clip) {
        EditText input = new EditText(this);
        input.setText(clip.text);
        input.setSelection(input.getText().length());

        new AlertDialog.Builder(this)
            .setTitle("Edit Clipboard Text")
            .setView(input)
            .setPositiveButton("Save", (d, w) -> {
                ClipboardStore.updateText(this, clip.id, input.getText().toString());
                renderList();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
}
