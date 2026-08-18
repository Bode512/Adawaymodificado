package org.adaway.helper;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Helper class to manage first run state of the application.
 *
 * @author Bruce BUJON (bruce.bujon(at)gmail(dot)com)
 */
public class FirstRunHelper {
    private static final String PREF_NAME = "first_run_prefs";
    private static final String KEY_FIRST_RUN = "is_first_run";
    private static final String KEY_PERMANENT_WARNING_SHOWN = "permanent_warning_shown";

    /**
     * Check if this is the first run of the application.
     *
     * @param context The application context.
     * @return {@code true} if this is the first run, {@code false} otherwise.
     */
    public static boolean isFirstRun(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_FIRST_RUN, true);
    }

    /**
     * Mark that the application has been run for the first time.
     *
     * @param context The application context.
     */
    public static void markFirstRunComplete(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_FIRST_RUN, false).apply();
    }

    /**
     * Check if the permanent warning dialog has been shown.
     *
     * @param context The application context.
     * @return {@code true} if the warning has been shown, {@code false} otherwise.
     */
    public static boolean isPermanentWarningShown(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_PERMANENT_WARNING_SHOWN, false);
    }

    /**
     * Mark that the permanent warning dialog has been shown.
     *
     * @param context The application context.
     */
    public static void markPermanentWarningShown(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_PERMANENT_WARNING_SHOWN, true).apply();
    }
}
