package com.maashakti.multilangkeyboard;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ClipboardStore {
    private static final String KEY_CLIPS = "saved_clips_json";
    private static final int MAX_ITEMS = 60;

    public static class ClipItem {
        public String id;
        public String text;
        public boolean pinned;
        public long timestamp;

        public ClipItem(String id, String text, boolean pinned, long timestamp) {
            this.id = id;
            this.text = text;
            this.pinned = pinned;
            this.timestamp = timestamp;
        }
    }

    public static List<ClipItem> getClips(Context ctx) {
        SharedPreferences prefs = PrefsHelper.getPrefs(ctx);
        String raw = prefs.getString(KEY_CLIPS, "[]");
        List<ClipItem> list = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                String id = o.optString("id", "");
                if (id.isEmpty()) id = "clip_" + i + "_" + o.optLong("ts", 0L);
                list.add(new ClipItem(
                    id,
                    o.optString("text", ""),
                    o.optBoolean("pinned", false),
                    o.optLong("ts", 0L)
                ));
            }
        } catch (Exception ignored) {}
        Collections.sort(list, (a, b) -> {
            if (a.pinned != b.pinned) return a.pinned ? -1 : 1;
            return Long.compare(b.timestamp, a.timestamp);
        });
        return list;
    }

    public static void saveClips(Context ctx, List<ClipItem> list) {
        JSONArray arr = new JSONArray();
        for (ClipItem item : list) {
            try {
                JSONObject o = new JSONObject();
                o.put("id", item.id);
                o.put("text", item.text);
                o.put("pinned", item.pinned);
                o.put("ts", item.timestamp);
                arr.put(o);
            } catch (Exception ignored) {}
        }
        PrefsHelper.getPrefs(ctx).edit().putString(KEY_CLIPS, arr.toString()).commit();
    }

    public static void addOrPromoteClip(Context ctx, String text) {
        if (text == null) return;
        String trimmed = text.trim();
        if (trimmed.isEmpty()) return;

        List<ClipItem> list = getClips(ctx);
        for (ClipItem item : list) {
            if (item.text.equals(trimmed)) {
                item.timestamp = System.currentTimeMillis();
                saveClips(ctx, list);
                return;
            }
        }
        String id = String.valueOf(System.currentTimeMillis()) + "_" + (int)(Math.random() * 100000);
        list.add(0, new ClipItem(id, trimmed, false, System.currentTimeMillis()));

        List<ClipItem> pinned = new ArrayList<>();
        List<ClipItem> unpinned = new ArrayList<>();
        for (ClipItem item : list) {
            if (item.pinned) pinned.add(item);
            else unpinned.add(item);
        }
        if (unpinned.size() > MAX_ITEMS) unpinned = unpinned.subList(0, MAX_ITEMS);
        pinned.addAll(unpinned);
        saveClips(ctx, pinned);
    }

    public static void togglePin(Context ctx, String id) {
        List<ClipItem> list = getClips(ctx);
        for (ClipItem item : list) {
            if (item.id.equals(id)) {
                item.pinned = !item.pinned;
                item.timestamp = System.currentTimeMillis();
                break;
            }
        }
        saveClips(ctx, list);
    }

    public static void updateText(Context ctx, String id, String newText) {
        if (newText == null) return;
        String trimmed = newText.trim();
        if (trimmed.isEmpty()) return;
        List<ClipItem> list = getClips(ctx);
        for (ClipItem item : list) {
            if (item.id.equals(id)) {
                item.text = trimmed;
                item.timestamp = System.currentTimeMillis();
                break;
            }
        }
        saveClips(ctx, list);
    }

    public static void deleteClip(Context ctx, String id) {
        List<ClipItem> list = getClips(ctx);
        List<ClipItem> updated = new ArrayList<>();
        for (ClipItem item : list) {
            if (!item.id.equals(id)) updated.add(item);
        }
        saveClips(ctx, updated);
    }

    public static void clearUnpinned(Context ctx) {
        List<ClipItem> list = getClips(ctx);
        List<ClipItem> updated = new ArrayList<>();
        for (ClipItem item : list) {
            if (item.pinned) updated.add(item);
        }
        saveClips(ctx, updated);
    }
}
