package com.maashakti.multilangkeyboard;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class StickerPackManager {

    public static class StickerCategory {
        public final String id;
        public final String label;
        public final String folder;

        public StickerCategory(String id, String label, String folder) {
            this.id = id;
            this.label = label;
            this.folder = folder;
        }
    }

    public static List<StickerCategory> getCategories() {
        return Arrays.asList(
            new StickerCategory("my_stickers", "My Stickers ⭐", ""),
            new StickerCategory("gujarati", "ગુજરાતી", "stickers/gujarati"),
            new StickerCategory("birthday", "Birthday 🎂", "stickers/birthday"),
            new StickerCategory("christmas", "Christmas 🎄", "stickers/christmas"),
            new StickerCategory("love", "Love ❤️", "stickers/love")
        );
    }

    public static List<String> listStickersInCategory(Context ctx, String folder) {
        List<String> result = new ArrayList<>();
        if (folder == null || folder.isEmpty()) return result;
        try {
            AssetManager am = ctx.getAssets();
            String[] files = am.list(folder);
            if (files != null) {
                Arrays.sort(files);
                for (String f : files) {
                    String lower = f.toLowerCase();
                    if (lower.endsWith(".webp") || lower.endsWith(".png") || lower.endsWith(".jpg")) {
                        result.add(folder + "/" + f);
                    }
                }
            }
        } catch (Exception ignored) {}
        return result;
    }

    public static List<File> listCustomStickerFiles(Context ctx) {
        return StickerCreatorHelper.listCustomStickers(ctx);
    }

    public static Bitmap loadBitmapFromAsset(Context ctx, String assetPath) {
        try (InputStream is = ctx.getAssets().open(assetPath)) {
            return BitmapFactory.decodeStream(is);
        } catch (Exception e) {
            return null;
        }
    }

    public static File copyAssetStickerToCache(Context ctx, String assetPath) {
        File dir = new File(ctx.getCacheDir(), "stickers");
        if (!dir.exists()) dir.mkdirs();

        String fileName = new File(assetPath).getName();
        File outFile = new File(dir, fileName);

        try (InputStream is = ctx.getAssets().open(assetPath);
             FileOutputStream fos = new FileOutputStream(outFile)) {
            byte[] buf = new byte[4096];
            int len;
            while ((len = is.read(buf)) > 0) {
                fos.write(buf, 0, len);
            }
            fos.flush();
            return outFile;
        } catch (Exception e) {
            return null;
        }
    }
}
