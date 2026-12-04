package com.musicinstrumentstore;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

public class ThemeManager {

    private static ThemeManager instance;
    private final SharedPreferences prefs;

    private static final String PREFS_NAME = "theme_prefs";
    private static final String KEY_THEME_MODE = "THEME_MODE";

    private ThemeManager(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized ThemeManager getInstance(Context context) {
        if (instance == null) {
            instance = new ThemeManager(context);
        }
        return instance;
    }

    public void saveThemeMode(int mode) {
        prefs.edit().putInt(KEY_THEME_MODE, mode).apply();
    }

    public int getThemeMode() {
        return prefs.getInt(KEY_THEME_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
    }

    public boolean isDarkTheme() {
        int mode = getThemeMode();
        if (mode == AppCompatDelegate.MODE_NIGHT_YES) {
            return true;
        }
        if (mode == AppCompatDelegate.MODE_NIGHT_NO) {
            return false;
        }
        int currentNightMode = prefs.getAll() != null
                ? AppCompatDelegate.getDefaultNightMode()
                : AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
        return currentNightMode == AppCompatDelegate.MODE_NIGHT_YES;
    }
}