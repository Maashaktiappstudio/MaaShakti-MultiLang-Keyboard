package com.maashakti.multilangkeyboard;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.net.Uri;

import androidx.core.content.FileProvider;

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

        float width = Math.max(260f, textPaint.measureText(text) + 90f);
        int w = Math.min(1024, Math.round(width));
        int h = 240;

        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);

        float x = 40f;
        float y = 155f;

        canvas.drawText(text, x + 8f, y + 10f, shadowPaint);
        canvas.drawText(text, x, y, strokePaint);
        canvas.drawText(text, x, y, textPaint);

        File dir = new File(ctx.getCacheDir(), "stickers");
        if (!dir.exists()) dir.mkdirs();
        File out = new File(dir, "sticker_" + System.currentTimeMillis() + ".png");

        try (FileOutputStream fos = new FileOutputStream(out)) {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, fos);
        } catch (Exception ignored) {}

        return FileProvider.getUriForFile(ctx, ctx.getPackageName() + ".fileprovider", out);
    }

    public static void shareSticker(Context ctx, String text) {
        Uri uri = createTextStickerPng(ctx, text);
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("image/png");
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        ctx.startActivity(Intent.createChooser(intent, "Send Text Sticker").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }
}
