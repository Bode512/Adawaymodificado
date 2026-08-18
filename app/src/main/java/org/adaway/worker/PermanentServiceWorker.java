package org.adaway.worker;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import org.adaway.AdAwayApplication;
import org.adaway.model.adblocking.AdBlockModel;
import org.adaway.model.error.HostErrorException;
import org.adaway.service.PermanentAdBlockingService;
import org.adaway.util.AppExecutors;
import timber.log.Timber;

/**
 * Worker to ensure permanent service is running.
 *
 * @author Bruce BUJON (bruce.bujon(at)gmail(dot)com)
 */
public class PermanentServiceWorker extends Worker {
    private static final int MAX_RETRY_ATTEMPTS = 3;
    
    public PermanentServiceWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Timber.i("Permanent service worker started");
        
        try {
            // Start the permanent service
            PermanentAdBlockingService.startService(getApplicationContext());
            Timber.i("Permanent service started successfully");
            
            // Also ensure ad blocking is enabled
            ensureAdBlockingEnabled();
            
            return Result.success();
        } catch (Exception e) {
            Timber.e(e, "Failed to start permanent service");
            
            // Retry if we haven't exceeded max attempts
            if (getRunAttemptCount() < MAX_RETRY_ATTEMPTS) {
                Timber.i("Retrying permanent service start, attempt %d of %d", 
                        getRunAttemptCount() + 1, MAX_RETRY_ATTEMPTS);
                return Result.retry();
            } else {
                Timber.e("Max retry attempts reached, giving up");
                return Result.failure();
            }
        }
    }
    
    private void ensureAdBlockingEnabled() {
        AppExecutors.getInstance().diskIO().execute(() -> {
            try {
                AdBlockModel adBlockModel = ((AdAwayApplication) getApplicationContext()).getAdBlockModel();
                Boolean isApplied = adBlockModel.isApplied().getValue();
                
                if (isApplied == null || !isApplied) {
                    Timber.w("Ad blocking is not active in worker, enabling...");
                    adBlockModel.apply();
                    Timber.i("Ad blocking enabled by worker");
                } else {
                    Timber.d("Ad blocking is already active");
                }
            } catch (HostErrorException e) {
                Timber.e(e, "Failed to ensure ad blocking is enabled in worker");
            }
        });
    }
}
