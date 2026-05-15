package com.sopyun.cyberweatherrock;

import android.content.Context;
import android.content.SharedPreferences;

public class AppPrefs {
    private static final String PREFS = "cyber_weather_rock_prefs";

    public static SharedPreferences get(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static boolean isEnabled(Context context) {
        return get(context).getBoolean("enabled", false);
    }

    public static int hour(Context context) {
        return get(context).getInt("hour", 8);
    }

    public static int minute(Context context) {
        return get(context).getInt("minute", 0);
    }

    public static double latitude(Context context) {
        return Double.longBitsToDouble(get(context).getLong("latitude", Double.doubleToLongBits(37.5665)));
    }

    public static double longitude(Context context) {
        return Double.longBitsToDouble(get(context).getLong("longitude", Double.doubleToLongBits(126.9780)));
    }

    public static String timezone(Context context) {
        return get(context).getString("timezone", "Asia/Seoul");
    }

    public static void saveSettings(Context context, boolean enabled, int hour, int minute, double lat, double lon, String timezone) {
        get(context).edit()
                .putBoolean("enabled", enabled)
                .putInt("hour", hour)
                .putInt("minute", minute)
                .putLong("latitude", Double.doubleToLongBits(lat))
                .putLong("longitude", Double.doubleToLongBits(lon))
                .putString("timezone", timezone)
                .apply();
    }

    public static void setEnabled(Context context, boolean enabled) {
        get(context).edit()
                .putBoolean("enabled", enabled)
                .apply();
    }

    public static void saveLast(Context context, String rule, String message) {
        get(context).edit()
                .putString("last_rule", rule)
                .putString("last_message", message)
                .putLong("last_time", System.currentTimeMillis())
                .apply();
    }
}
