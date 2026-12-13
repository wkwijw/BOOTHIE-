package com.boothie.memories.preferences;

import android.content.Context;
import android.content.SharedPreferences;

public class BoothiePreferences {

    private final SharedPreferences preferences;

    public BoothiePreferences(Context context) {

        preferences = context.getSharedPreferences(
                "boothie_settings",
                Context.MODE_PRIVATE
        );
    }

    public boolean isSoundEnabled() {
        return preferences.getBoolean("sound_enabled", true);
    }

    public void setSoundEnabled(boolean enabled) {
        preferences.edit()
                .putBoolean("sound_enabled", enabled)
                .apply();
    }

    public boolean isCountdownEnabled() {
        return preferences.getBoolean("countdown_enabled", true);
    }

    public void setCountdownEnabled(boolean enabled) {
        preferences.edit()
                .putBoolean("countdown_enabled", enabled)
                .apply();
    }

    public int getCountdownSeconds() {
        return preferences.getInt("countdown_seconds", 3);
    }

    public void setCountdownSeconds(int seconds) {
        preferences.edit()
                .putInt("countdown_seconds", seconds)
                .apply();
    }

    public boolean isFrontCameraDefault() {
        return preferences.getBoolean("front_camera_default", true);
    }

    public void setFrontCameraDefault(boolean front) {
        preferences.edit()
                .putBoolean("front_camera_default", front)
                .apply();
    }

    public String getSelectedMood() {
        return preferences.getString("selected_mood", "Classic");
    }

    public void setSelectedMood(String mood) {
        preferences.edit()
                .putString("selected_mood", mood)
                .apply();
    }
}