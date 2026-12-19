package com.example.qinarmy;

import android.app.Activity;
import android.content.SharedPreferences;
import android.view.View;

public final class WallpaperHelper {
    private WallpaperHelper() {}

    public static final String PREF_KEY = "wallpaper_res";
    public static final int DEFAULT_WALLPAPER = R.drawable.wallpaper_classic_blue;

    public static final String[] NAMES = {
        "Классический синий", "Северное сияние", "Закат", "Изумруд",
        "Графит", "Фиолетовый", "Океан", "Розовый неон"
    };

    public static final int[] RESOURCES = {
        R.drawable.wallpaper_classic_blue,
        R.drawable.wallpaper_aurora,
        R.drawable.wallpaper_sunset,
        R.drawable.wallpaper_emerald,
        R.drawable.wallpaper_graphite,
        R.drawable.wallpaper_violet,
        R.drawable.wallpaper_ocean,
        R.drawable.wallpaper_neon
    };

    public static int getSelected(Activity activity) {
        SharedPreferences prefs = activity.getSharedPreferences("launcher_prefs", Activity.MODE_PRIVATE);
        int selected = prefs.getInt(PREF_KEY, DEFAULT_WALLPAPER);
        for (int resource : RESOURCES) if (resource == selected) return selected;
        return DEFAULT_WALLPAPER;
    }

    public static void apply(Activity activity, int viewId) {
        View target = activity.findViewById(viewId);
        if (target != null) target.setBackgroundResource(getSelected(activity));
    }
}
