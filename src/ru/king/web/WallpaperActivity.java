package ru.king.web;

import android.app.Activity;
import android.app.WallpaperManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

/**
 * Ставит обои Android из файла: am start -n ru.king.web/.WallpaperActivity --es path /sdcard/Download/king-wallpaper.png
 * Обои ставятся сразу на домашний экран и на экран блокировки.
 */
public class WallpaperActivity extends Activity {

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        String path = getIntent() != null ? getIntent().getStringExtra("path") : null;
        if (path == null || path.length() == 0) path = privateWallpaper();

        try {
            Bitmap bitmap = BitmapFactory.decodeFile(path);
            if (bitmap == null) {
                String fallback = privateWallpaper();
                if (!fallback.equals(path)) { path = fallback; bitmap = BitmapFactory.decodeFile(path); }
            }
            if (bitmap == null) {
                toast("Не нашёл картинку: " + path);
                finish();
                return;
            }
            WallpaperManager manager = WallpaperManager.getInstance(this);
            int before = -1;
            try { before = manager.getWallpaperId(WallpaperManager.FLAG_SYSTEM); } catch (Throwable ignored) { }
            Log.d("KingWall", "before id=" + before + " file=" + path + " " + bitmap.getWidth() + "x" + bitmap.getHeight());
            if (Build.VERSION.SDK_INT >= 24) {
                manager.setBitmap(bitmap, null, true, WallpaperManager.FLAG_SYSTEM | WallpaperManager.FLAG_LOCK);
            } else {
                manager.setBitmap(bitmap);
            }
            bitmap.recycle();
            int after = -1;
            try { after = manager.getWallpaperId(WallpaperManager.FLAG_SYSTEM); } catch (Throwable ignored) { }
            Log.d("KingWall", "after id=" + after);
            toast("Обои обновлены");
        } catch (Throwable e) {
            toast("Не вышло: " + e.getMessage());
        }
        finish();
    }

    private String privateWallpaper() {
        java.io.File dir = getExternalFilesDir(null);
        return new java.io.File(dir != null ? dir : getFilesDir(), "king-wallpaper.png").getAbsolutePath();
    }

    private void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }
}
