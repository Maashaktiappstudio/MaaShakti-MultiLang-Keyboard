package com.maashakti.multilangkeyboard;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class EmojiPackManager {

    public interface Callback {
        void onComplete(String message);
    }

    public static final String[] CORE_EMOJIS = {
        "😀","😁","😂","🤣","😊","😍","🙏","👍","👌","❤️",
        "🔥","✨","🎉","💯","😎","🤝","🙌","👏","🌹","🇮🇳"
    };

    public static final String[] DESI_PACK = {
        "🪔","🛕","🪷","🦚","🐘","🥭","🏏","🛺","🪘","🌺"
    };

    public static final String[] FESTIVE_PACK = {
        "🎂","🎁","🥳","💐","💖","😘","🥰","🌟","✨","🥂"
    };

    public static boolean isPackInstalled(Context ctx, String key) {
        return PrefsHelper.getPrefs(ctx).getBoolean("pack_" + key, false);
    }

    public static void downloadPack(Context ctx, String key, Callback cb) {
        new Thread(() -> {
            try {
                Thread.sleep(500);
            } catch (InterruptedException ignored) {}
            PrefsHelper.getPrefs(ctx).edit().putBoolean("pack_" + key, true).apply();
            new Handler(Looper.getMainLooper()).post(() ->
                cb.onComplete("Downloaded " + key + " pack")
            );
        }).start();
    }

    public static List<String> getActiveEmojis(Context ctx) {
        List<String> all = new ArrayList<>(Arrays.asList(CORE_EMOJIS));
        if (isPackInstalled(ctx, "DESI")) all.addAll(Arrays.asList(DESI_PACK));
        if (isPackInstalled(ctx, "FESTIVE")) all.addAll(Arrays.asList(FESTIVE_PACK));
        return all;
    }
}
