package com.maashakti.multilangkeyboard;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

public class PrefsHelper {
    public static final String PREFS_NAME = "maashakti_kb_prefs";

    public static SharedPreferences getPrefs(Context ctx) {
        return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static String getDefaultLang(Context ctx) {
        return getPrefs(ctx).getString("default_lang", "GU");
    }

    public static void setDefaultLang(Context ctx, String lang) {
        getPrefs(ctx).edit().putString("default_lang", lang).apply();
    }

    public static int getKeyHeightDp(Context ctx) {
        return getPrefs(ctx).getInt("key_height_dp", 34);
    }

    public static void setKeyHeightDp(Context ctx, int dp) {
        getPrefs(ctx).edit().putInt("key_height_dp", dp).apply();
    }

    public static String getThemeMode(Context ctx) {
        return getPrefs(ctx).getString("theme_mode", "BLUE");
    }

    public static void setThemeMode(Context ctx, String mode) {
        getPrefs(ctx).edit().putString("theme_mode", mode).apply();
    }

    public static String getPhotoUri(Context ctx) {
        return getPrefs(ctx).getString("photo_uri", "");
    }

    public static void setPhotoUri(Context ctx, String uri) {
        getPrefs(ctx).edit().putString("photo_uri", uri).apply();
    }

    public static int getDimAlpha(Context ctx) {
        return getPrefs(ctx).getInt("dim_alpha", 110);
    }

    public static void setDimAlpha(Context ctx, int alpha) {
        getPrefs(ctx).edit().putInt("dim_alpha", alpha).apply();
    }

    // Custom Background & Text Color
    public static int getBgColor(Context ctx) {
        return getPrefs(ctx).getInt("bg_color", Color.parseColor("#111827"));
    }

    public static void setBgColor(Context ctx, int color) {
        getPrefs(ctx).edit().putInt("bg_color", color).apply();
    }

    public static int getTextColor(Context ctx) {
        return getPrefs(ctx).getInt("text_color", Color.WHITE);
    }

    public static void setTextColor(Context ctx, int color) {
        getPrefs(ctx).edit().putInt("text_color", color).apply();
    }

    // Photo crop vertical position (0 = Top, 50 = Center, 100 = Bottom)
    public static int getPhotoCropPos(Context ctx) {
        return getPrefs(ctx).getInt("photo_crop_pos", 50);
    }

    public static void setPhotoCropPos(Context ctx, int pos) {
        getPrefs(ctx).edit().putInt("photo_crop_pos", pos).apply();
    }

    public static boolean isSoundEnabled(Context ctx) {
        return getPrefs(ctx).getBoolean("sound_enabled", true);
    }

    public static void setSoundEnabled(Context ctx, boolean enabled) {
        getPrefs(ctx).edit().putBoolean("sound_enabled", enabled).apply();
    }

    public static boolean isVibrateEnabled(Context ctx) {
        return getPrefs(ctx).getBoolean("vibrate_enabled", true);
    }

    public static void setVibrateEnabled(Context ctx, boolean enabled) {
        getPrefs(ctx).edit().putBoolean("vibrate_enabled", enabled).apply();
    }

    public static boolean isPopupEnabled(Context ctx) {
        return getPrefs(ctx).getBoolean("popup_enabled", false);
    }

    public static void setPopupEnabled(Context ctx, boolean enabled) {
        getPrefs(ctx).edit().putBoolean("popup_enabled", enabled).apply();
    }

    public static boolean isNumberRowEnabled(Context ctx) {
        return getPrefs(ctx).getBoolean("number_row", true);
    }

    public static void setNumberRowEnabled(Context ctx, boolean enabled) {
        getPrefs(ctx).edit().putBoolean("number_row", enabled).apply();
    }

    public static boolean isSubDigitsEnabled(Context ctx) {
        return getPrefs(ctx).getBoolean("sub_digits", true);
    }

    public static void setSubDigitsEnabled(Context ctx, boolean enabled) {
        getPrefs(ctx).edit().putBoolean("sub_digits", enabled).apply();
    }

    public static boolean isAutoShiftEnabled(Context ctx) {
        return getPrefs(ctx).getBoolean("auto_shift", false);
    }

    public static void setAutoShiftEnabled(Context ctx, boolean enabled) {
        getPrefs(ctx).edit().putBoolean("auto_shift", enabled).apply();
    }

    public static String getLastVoiceText(Context ctx) {
        return getPrefs(ctx).getString("last_voice_text", "");
    }

    public static void setLastVoiceText(Context ctx, String text) {
        getPrefs(ctx).edit().putString("last_voice_text", text).apply();
    }

    public static String getActiveStickerFont(Context ctx) {
        return getPrefs(ctx).getString("active_sticker_font", "");
    }

    public static void setActiveStickerFont(Context ctx, String fileName) {
        getPrefs(ctx).edit().putString("active_sticker_font", fileName).apply();
    }
}
