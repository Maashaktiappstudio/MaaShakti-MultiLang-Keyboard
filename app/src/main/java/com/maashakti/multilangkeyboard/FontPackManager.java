package com.maashakti.multilangkeyboard;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class FontPackManager {

    public interface Callback {
        void onComplete(boolean success, String message);
    }

    public static final String URL_NOTO_GUJARATI =
        "https://github.com/googlefonts/noto-fonts/raw/main/hinted/ttf/NotoSansGujarati/NotoSansGujarati-Bold.ttf";
    public static final String URL_PACIFICO =
        "https://github.com/google/fonts/raw/main/ofl/pacifico/Pacifico-Regular.ttf";

    public static File getFontFile(Context ctx, String fileName) {
        File dir = new File(ctx.getFilesDir(), "fonts");
        if (!dir.exists()) dir.mkdirs();
        return new File(dir, fileName);
    }

    public static File getActiveStickerFontFile(Context ctx) {
        String activeName = PrefsHelper.getActiveStickerFont(ctx);
        if (activeName == null || activeName.isEmpty()) return null;
        File f = getFontFile(ctx, activeName);
        return (f.exists() && f.length() > 1024) ? f : null;
    }

    public static void downloadFont(Context ctx, String fileName, String fontUrl, Callback cb) {
        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(fontUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(15000);
                conn.connect();

                if (conn.getResponseCode() != HttpURLConnection.HTTP_OK) {
                    throw new Exception("HTTP " + conn.getResponseCode());
                }

                File out = getFontFile(ctx, fileName);
                try (InputStream is = conn.getInputStream();
                     FileOutputStream fos = new FileOutputStream(out)) {
                    byte[] buf = new byte[4096];
                    int len;
                    while ((len = is.read(buf)) != -1) {
                        fos.write(buf, 0, len);
                    }
                }
                PrefsHelper.setActiveStickerFont(ctx, fileName);
                new Handler(Looper.getMainLooper()).post(() ->
                    cb.onComplete(true, "Downloaded & activated: " + fileName)
                );
            } catch (Exception e) {
                new Handler(Looper.getMainLooper()).post(() ->
                    cb.onComplete(false, "Download failed: " + e.getMessage())
                );
            } finally {
                if (conn != null) conn.disconnect();
            }
        }).start();
    }
}
