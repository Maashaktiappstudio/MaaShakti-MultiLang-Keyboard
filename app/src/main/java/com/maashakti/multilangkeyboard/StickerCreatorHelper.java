package com.maashakti.multilangkeyboard;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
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
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class StickerCreatorHelper {

    public static final String CUSTOM_STICKER_DIR = "custom_stickers";

    public static File getCustomStickerDir(Context ctx) {
        File dir = new File(ctx.getFilesDir(), CUSTOM_STICKER_DIR);
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    public static List<File> listCustomStickers(Context ctx) {
        List<File> list = new ArrayList<>();
        File dir = getCustomStickerDir(ctx);
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                if (f.isFile() && f.getName().toLowerCase().endsWith(".png")) {
                    list.add(f);
                }
            }
        }
        Collections.sort(list, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
        return list;
    }

    public static File createTextStickerFile(
            Context ctx,
            String text,
            int textColor,
            int strokeColor,
            int shadowColor,
            String styleMode
    ) {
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
        textPaint.setTextSize(92f);
        textPaint.setTypeface(tf);
        textPaint.setColor(textColor);

        Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        strokePaint.setTextSize(92f);
        strokePaint.setTypeface(tf);
        strokePaint.setColor(strokeColor);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeWidth(18f);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);

        Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        shadowPaint.setTextSize(92f);
        shadowPaint.setTypeface(tf);
        shadowPaint.setColor(shadowColor);

        String[] lines = text.split("\n");
        float maxW = 0f;
        for (String line : lines) {
            float w = textPaint.measureText(line);
            if (w > maxW) maxW = w;
        }

        int width = Math.max(320, Math.min(1024, Math.round(maxW + 120f)));
        int lineHeight = 115;
        int height = Math.max(240, lines.length * lineHeight + 90);

        Bitmap bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);

        if ("BUBBLE".equals(styleMode)) {
            Paint bubbleBg = new Paint(Paint.ANTI_ALIAS_FLAG);
            bubbleBg.setColor(Color.parseColor("#0D47A1"));
            RectF rf = new RectF(16f, 16f, width - 16f, height - 16f);
            canvas.drawRoundRect(rf, 44f, 44f, bubbleBg);

            Paint bubbleBorder = new Paint(Paint.ANTI_ALIAS_FLAG);
            bubbleBorder.setColor(Color.WHITE);
            bubbleBorder.setStyle(Paint.Style.STROKE);
            bubbleBorder.setStrokeWidth(8f);
            canvas.drawRoundRect(rf, 44f, 44f, bubbleBorder);
        }

        float startY = 120f;
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            float lineW = textPaint.measureText(line);
            float x = (width - lineW) / 2f;
            float y = startY + i * lineHeight;

            if (!"BUBBLE".equals(styleMode)) {
                canvas.drawText(line, x + 8f, y + 10f, shadowPaint);
            }
            canvas.drawText(line, x, y, strokePaint);
            canvas.drawText(line, x, y, textPaint);
        }

        File out = new File(getCustomStickerDir(ctx), "txt_sticker_" + System.currentTimeMillis() + ".png");
        try (FileOutputStream fos = new FileOutputStream(out)) {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.flush();
        } catch (Exception e) {
            throw new RuntimeException("Text sticker save failed", e);
        } finally {
            bmp.recycle();
        }
        return out;
    }

    public static File createImageStickerFile(Context ctx, Uri imageUri, String shapeMode, boolean addWhiteBorder) {
        try (InputStream is = ctx.getContentResolver().openInputStream(imageUri)) {
            Bitmap src = BitmapFactory.decodeStream(is);
            if (src == null) throw new IllegalStateException("Cannot decode image");

            int size = 512;
            Bitmap scaled = Bitmap.createScaledBitmap(src, size, size, true);
            if (scaled != src) src.recycle();

            Bitmap outBmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(outBmp);

            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            Rect rect = new Rect(24, 24, size - 24, size - 24);
            RectF rectF = new RectF(rect);

            Path clipPath = new Path();
            if ("CIRCLE".equals(shapeMode)) {
                clipPath.addOval(rectF, Path.Direction.CW);
            } else if ("ROUNDED".equals(shapeMode)) {
                clipPath.addRoundRect(rectF, 72f, 72f, Path.Direction.CW);
            } else {
                clipPath.addRect(rectF, Path.Direction.CW);
            }

            if (addWhiteBorder) {
                Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                borderPaint.setColor(Color.WHITE);
                borderPaint.setStyle(Paint.Style.STROKE);
                borderPaint.setStrokeWidth(22f);
                canvas.drawPath(clipPath, borderPaint);
            }

            canvas.save();
            canvas.clipPath(clipPath);
            canvas.drawBitmap(scaled, null, rect, paint);
            canvas.restore();
            scaled.recycle();

            File out = new File(getCustomStickerDir(ctx), "img_sticker_" + System.currentTimeMillis() + ".png");
            try (FileOutputStream fos = new FileOutputStream(out)) {
                outBmp.compress(Bitmap.CompressFormat.PNG, 100, fos);
                fos.flush();
            } finally {
                outBmp.recycle();
            }
            return out;
        } catch (Exception e) {
            throw new RuntimeException("Image sticker failed: " + e.getMessage(), e);
        }
    }

    public static boolean commitFileStickerToActiveApp(
            Context ctx,
            InputConnection ic,
            EditorInfo editorInfo,
            File stickerFile
    ) {
        if (ic == null || editorInfo == null) {
            Toast.makeText(ctx, "Active input field not available", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (stickerFile == null || !stickerFile.exists()) {
            Toast.makeText(ctx, "Sticker file not found", Toast.LENGTH_SHORT).show();
            return false;
        }

        String authority = ctx.getPackageName() + ".fileprovider";
        Uri uri = FileProvider.getUriForFile(ctx, authority, stickerFile);
        String mimeType = "image/png";

        String[] mimeTypes = EditorInfoCompat.getContentMimeTypes(editorInfo);
        boolean supports = false;
        if (mimeTypes != null) {
            for (String m : mimeTypes) {
                if ("image/png".equals(m) || "image/*".equals(m)) {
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

            boolean ok = InputConnectionCompat.commitContent(ic, editorInfo, info, flags, null);
            if (ok) {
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
