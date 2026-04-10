package com.rhafa.simplenotes;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferencesManager {
    private static final String PREF_NAME = "SimpleNotesPrefs";
    private static final String KEY_AUTHOR_NAME = "author_name";
    private static final String KEY_FONT_SIZE = "font_size";
    private static final String KEY_SHOW_USER_INFO = "show_user_info";

    private final SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;

    public PreferencesManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME,
                Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    // Menyimpan nama author
    public void setAuthorName(String name) {
        editor.putString(KEY_AUTHOR_NAME, name);
        editor.apply();
    }

    // Mendapatkan nama author
    public String getAuthorName() {
        return sharedPreferences.getString(KEY_AUTHOR_NAME, "Anonymous");
    }

    // Menyimpan ukuran font (1=small, 2=medium, 3=large)
    public void setFontSize(int size) {
        editor.putInt(KEY_FONT_SIZE, size);
        editor.apply();
    }

    // Mendapatkan ukuran font
    public int getFontSize() {
        return sharedPreferences.getInt(KEY_FONT_SIZE, 2); // default medium
    }

    // Mendapatkan ukuran font dalam sp
    public float getFontSizeSp() {
        int size = getFontSize();
        switch (size) {
            case 1:
                return 12f;
            case 2:
                return 16f;
            case 3:
                return 20f;
            default:
                return 16f;
        }
    }

    // Menyimpan preferensi tampilkan info user
    public void setShowUserInfo(boolean show) {
        editor.putBoolean(KEY_SHOW_USER_INFO, show);
        editor.apply();
    }
    // Mendapatkan preferensi tampilkan info user
    public boolean isShowUserInfo() {
        return sharedPreferences.getBoolean(KEY_SHOW_USER_INFO, true);
    }
    // Menghapus semua preferences
    public void clearPreferences() {
        editor.clear();
        editor.apply();
    }
}
