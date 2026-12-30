package com.example.homedecoratorplanner;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferencesManager {
    private static final String PREF_NAME = "HomeDecoratorPrefs";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_LAST_SYNC_TIME = "last_sync_time";
    private static final String KEY_OFFLINE_MODE = "offline_mode_enabled";

    private final SharedPreferences prefs;

    public PreferencesManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void setUserEmail(String email) {
        prefs.edit().putString(KEY_USER_EMAIL, email).apply();
    }

    public String getUserEmail() {
        return prefs.getString(KEY_USER_EMAIL, "designer@example.com");
    }

    public void setLastSyncTime(String timestamp) {
        prefs.edit().putString(KEY_LAST_SYNC_TIME, timestamp).apply();
    }

    public String getLastSyncTime() {
        return prefs.getString(KEY_LAST_SYNC_TIME, "Never synced");
    }

    public void setOfflineMode(boolean enabled) {
        prefs.edit().putBoolean(KEY_OFFLINE_MODE, enabled).apply();
    }

    public boolean isOfflineMode() {
        return prefs.getBoolean(KEY_OFFLINE_MODE, false);
    }
}
