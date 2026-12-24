package com.maashakti.multilangkeyboard;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.Toast;

import androidx.core.content.FileProvider;
import androidx.core.view.inputmethod.EditorInfoCompat;
import androidx.core.view.inputmethod.InputConnectionCompat;
import androidx.core.view.inputmethod.InputContentInfoCompat;

import java.io.File;
import java.io.FileOutputStream;

public class StickerHelper {

    public static Uri createTextStickerPng(Context ctx, String text) {
        if (text == null || text.trim().isEmpty()) text = "MaaShakti";
        text = text.trim();

        Typeface tf = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC);
        File fontFile = FontPackManager.getActiveStickerFontFile(ctx);
        if (fontFile != null) {
            try {
                tf = Typeface.createFromFile(fontFile);
            } catch (Exception ignored) {}
        }

        Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setTextSize(105f);
        textPaint.setTypeface(tf);
        textPaint.setColor(Color.WHITE);

        Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        strokePaint.setTextSize(105f);
        strokePaint.setTypeface(tf);
        strokePaint.setColor(Color.parseColor("#2B262B"));
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeWidth(16f);

        Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        shadowPaint.setTextSize(105f);
        shadowPaint.setTypeface(tf);
        shadowPaint.setColor(Color.parseColor("#8A4C5E"));

        float measuredW = textPaint.measureText(text);
        int w = Math.max(260, Math.min(1280, Math.round(measuredW + 100f)));
        int h = 240;

        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);

        float x = 40f;
        float y = 155f;

        canvas.drawText(text, x + 8f, y + 10f, shadowPaint);
        canvas.drawText(text, x, y, strokePaint);
        canvas.drawText(text, x, y, textPaint);

        File dir = new File(ctx.getCacheDir(), "stickers");
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IllegalStateException("Cannot create stickers cache dir");
        }
        File out = new File(dir, "sticker_" + System.currentTimeMillis() + ".png");

        try (FileOutputStream fos = new FileOutputStream(out)) {
            if (!bmp.compress(Bitmap.CompressFormat.PNG, 100, fos)) {
                throw new IllegalStateException("PNG compress failed");
            }
            fos.flush();
        } catch (Exception e) {
            throw new RuntimeException("Failed to write sticker PNG", e);
        } finally {
            bmp.recycle();
        }

        String authority = ctx.getPackageName() + ".fileprovider";
        return FileProvider.getUriForFile(ctx, authority, out);
    }

    public static boolean commitAssetStickerToActiveApp(Context ctx, InputConnection ic, EditorInfo editorInfo, String assetPath) {
        if (ic == null || editorInfo == null) {
            Toast.makeText(ctx, "Active input field not available", Toast.LENGTH_SHORT).show();
            return false;
        }
        File cached = StickerPackManager.copyAssetStickerToCache(ctx, assetPath);
        if (cached == null || !cached.exists()) {
            Toast.makeText(ctx, "Sticker load error", Toast.LENGTH_SHORT).show();
            return false;
        }
        String mime = assetPath.toLowerCase().endsWith(".webp") ? "image/webp" : "image/png";
        String authority = ctx.getPackageName() + ".fileprovider";
        Uri uri = FileProvider.getUriForFile(ctx, authority, cached);
        return commitUriToActiveApp(ctx, ic, editorInfo, uri, mime);
    }

    public static boolean commitStickerToActiveApp(Context ctx, InputConnection ic, EditorInfo editorInfo, String text) {
        if (ic == null || editorInfo == null) {
            Toast.makeText(ctx, "Active input field not available", Toast.LENGTH_SHORT).show();
            return false;
        }
        try {
            Uri uri = createTextStickerPng(ctx, text);
            return commitUriToActiveApp(ctx, ic, editorInfo, uri, "image/png");
        } catch (Exception e) {
            Toast.makeText(ctx, "Sticker error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            return false;
        }
    }

    private static boolean commitUriToActiveApp(Context ctx, InputConnection ic, EditorInfo editorInfo, Uri uri, String mimeType) {
        String[] mimeTypes = EditorInfoCompat.getContentMimeTypes(editorInfo);
        boolean supports = false;
        if (mimeTypes != null) {
            for (String m : mimeTypes) {
                if (mimeType.equals(m) || "image/*".equals(m) || (mimeType.equals("image/webp") && "image/png".equals(m))) {
                    supports = true;
                    break;
                }
            }
        }

        if (!supports) {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newUri(ctx.getContentResolver(), "Sticker", uri));
            }
            Toast.makeText(ctx, "આ એપ સીધું સ્ટીકર સ્વીકારતી નથી — ક્લિપબોર્ડમાં કોપી કર્યું", Toast.LENGTH_LONG).show();
            return false;
        }

        try {
            String targetPkg = editorInfo.packageName;
            if (targetPkg != null && !targetPkg.isEmpty()) {
                ctx.grantUriPermission(targetPkg, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            }

            InputContentInfoCompat info = new InputContentInfoCompat(
                uri,
                new ClipDescription("MaaShakti Sticker", new String[]{mimeType}),
                null
            );

            int flags = 0;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1) {
                flags |= InputConnectionCompat.INPUT_CONTENT_GRANT_READ_URI_PERMISSION;
            }

            boolean committed = InputConnectionCompat.commitContent(ic, editorInfo, info, flags, null);
            if (committed) {
                Toast.makeText(ctx, "Sticker sent", Toast.LENGTH_SHORT).show();
                return true;
            } else {
                ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(ClipData.newUri(ctx.getContentResolver(), "Sticker", uri));
                }
                Toast.makeText(ctx, "સ્ટીકર મોકલી શકાયું નહીં — ક્લિપબોર્ડમાં કોપી કર્યું", Toast.LENGTH_LONG).show();
                return false;
            }
        } catch (Exception e) {
            Toast.makeText(ctx, "Sticker error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            return false;
        }
    }
}
