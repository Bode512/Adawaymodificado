package org.adaway.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import org.adaway.AdAwayApplication;
import org.adaway.R;
import org.adaway.model.adblocking.AdBlockModel;
import org.adaway.model.error.HostErrorException;
import org.adaway.util.AppExecutors;
import timber.log.Timber;

/**
 * Permanent foreground service to ensure ad blocking stays active.
 *
 * @author Bruce BUJON (bruce.bujon(at)gmail(dot)com)
 */
public class PermanentAdBlockingService extends Service {
    private static final String CHANNEL_ID = "permanent_ad_blocking_channel";
    private static final int NOTIFICATION_ID = 1001;
    private static final long MONITOR_INTERVAL = 30000; // 30 seconds
    
    private Handler monitorHandler;
    private Runnable monitorRunnable;
    private boolean isMonitoring = false;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        setupMonitoring();
        Timber.i("Permanent ad blocking service created");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Timber.i("Permanent ad blocking service started");
        
        // Create and start foreground notification
        Notification notification = createNotification();
        startForeground(NOTIFICATION_ID, notification);
        
        // Start monitoring
        startMonitoring();
        
        // Return START_STICKY to restart service if killed
        return START_STICKY;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        stopMonitoring();
        Timber.i("Permanent ad blocking service destroyed");
        
        // Restart service immediately if destroyed
        restartService();
    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        super.onTaskRemoved(rootIntent);
        Timber.i("Task removed, ensuring service continues");
        // Ensure service continues even if app is removed from recent tasks
        restartService();
    }

    private void setupMonitoring() {
        monitorHandler = new Handler(Looper.getMainLooper());
        monitorRunnable = new Runnable() {
            @Override
            public void run() {
                if (isMonitoring) {
                    checkAndRestoreAdBlocking();
                    monitorHandler.postDelayed(this, MONITOR_INTERVAL);
                }
            }
        };
    }

    private void startMonitoring() {
        if (!isMonitoring) {
            isMonitoring = true;
            monitorHandler.post(monitorRunnable);
            Timber.i("Started ad blocking monitoring");
        }
    }

    private void stopMonitoring() {
        isMonitoring = false;
        if (monitorHandler != null) {
            monitorHandler.removeCallbacks(monitorRunnable);
        }
        Timber.i("Stopped ad blocking monitoring");
    }

    private void checkAndRestoreAdBlocking() {
        AppExecutors.getInstance().diskIO().execute(() -> {
            try {
                AdBlockModel adBlockModel = ((AdAwayApplication) getApplication()).getAdBlockModel();
                Boolean isApplied = adBlockModel.isApplied().getValue();
                
                if (isApplied == null || !isApplied) {
                    Timber.w("Ad blocking is not active, re-enabling...");
                    adBlockModel.apply();
                    Timber.i("Ad blocking re-enabled successfully");
                } else {
                    Timber.d("Ad blocking is active and working");
                }
            } catch (HostErrorException e) {
                Timber.e(e, "Failed to restore ad blocking");
                // Try to restart the service
                restartService();
            }
        });
    }

    private void restartService() {
        try {
            Intent restartIntent = new Intent(this, PermanentAdBlockingService.class);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(restartIntent);
            } else {
                startService(restartIntent);
            }
            Timber.i("Service restart initiated");
        } catch (Exception e) {
            Timber.e(e, "Failed to restart service");
        }
    }

    /**
     * Create notification channel for Android 8.0+
     */
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    getString(R.string.permanent_service_channel_name),
                    NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription(getString(R.string.permanent_service_channel_description));
            channel.setShowBadge(false);
            channel.enableLights(false);
            channel.enableVibration(false);
            channel.setSound(null, null);
            
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    /**
     * Create the foreground notification.
     *
     * @return The notification.
     */
    private Notification createNotification() {
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(getString(R.string.permanent_service_notification_title))
                .setContentText(getString(R.string.permanent_service_notification_text))
                .setSmallIcon(R.drawable.logo)
                .setOngoing(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setCategory(NotificationCompat.CATEGORY_SERVICE)
                .setVisibility(NotificationCompat.VISIBILITY_SECRET)
                .setAutoCancel(false)
                .build();
    }

    /**
     * Start the permanent service.
     *
     * @param context The application context.
     */
    public static void startService(Context context) {
        try {
            Intent intent = new Intent(context, PermanentAdBlockingService.class);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent);
            } else {
                context.startService(intent);
            }
            Timber.i("Permanent service start requested");
        } catch (Exception e) {
            Timber.e(e, "Failed to start permanent service");
        }
    }

    /**
     * Stop the permanent service.
     *
     * @param context The application context.
     */
    public static void stopService(Context context) {
        try {
            Intent intent = new Intent(context, PermanentAdBlockingService.class);
            context.stopService(intent);
            Timber.i("Permanent service stop requested");
        } catch (Exception e) {
            Timber.e(e, "Failed to stop permanent service");
        }
    }
}
