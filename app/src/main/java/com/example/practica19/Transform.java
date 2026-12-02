package com.example.practica19;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;

public class Transform {
    public static int parseIntOrDefault(String value, int defaultValue) {
        try { return Integer.parseInt(value); }
        catch (NumberFormatException exception) { return defaultValue; }
    }

    public static boolean StringIsNotNull(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static void Vibrate(Context context) {
        Vibrator vibrator;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            android.os.VibratorManager manager = (android.os.VibratorManager)
                    context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
            vibrator = manager == null ? null : manager.getDefaultVibrator();
        } else {
            vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        }
        if (vibrator != null && vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                vibrator.vibrate(VibrationEffect.createOneShot(250, VibrationEffect.DEFAULT_AMPLITUDE));
            else vibrator.vibrate(250);
        }
    }

    public static void SaveUser(SharedPreferences preferences, String login, String password) {
        preferences.edit().putString(UserStaticInfo.LOGIN, login)
                .putString(UserStaticInfo.PASSWORD, password).apply();
    }
}
