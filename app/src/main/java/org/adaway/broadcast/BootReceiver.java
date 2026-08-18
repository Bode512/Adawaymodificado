/*
 * Copyright (C) 2011-2012 Dominik Schürmann <dominik@dominikschuermann.de>
 *
 * This file is part of AdAway.
 *
 * AdAway is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * AdAway is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with AdAway.  If not, see <http://www.gnu.org/licenses/>.
 *
 */

package org.adaway.broadcast;

import static android.content.Intent.ACTION_BOOT_COMPLETED;
import static android.content.Intent.ACTION_MY_PACKAGE_REPLACED;
import static android.content.Intent.ACTION_PACKAGE_REPLACED;
import static org.adaway.model.adblocking.AdBlockMethod.ROOT;
import static org.adaway.model.adblocking.AdBlockMethod.VPN;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;

import org.adaway.AdAwayApplication;
import org.adaway.helper.PreferenceHelper;
import org.adaway.model.adblocking.AdBlockMethod;
import org.adaway.model.adblocking.AdBlockModel;
import org.adaway.model.error.HostErrorException;
import org.adaway.service.PermanentAdBlockingService;
import org.adaway.util.AppExecutors;
import org.adaway.util.WebServerUtils;
import org.adaway.vpn.VpnServiceControls;
import org.adaway.worker.PermanentServiceWorker;

import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;
import timber.log.Timber;

/**
 * This broadcast receiver is executed after boot and package replacement.
 *
 * @author Bruce BUJON (bruce.bujon(at)gmail(dot)com)
 */
public class BootReceiver extends BroadcastReceiver {
    private static final long BOOT_DELAY = 10000; // 10 seconds delay after boot
    
    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        Timber.d("BootReceiver invoked with action: %s", action);
        
        if (ACTION_BOOT_COMPLETED.equals(action)) {
            handleBootCompleted(context);
        } else if (ACTION_MY_PACKAGE_REPLACED.equals(action) || 
                   (ACTION_PACKAGE_REPLACED.equals(action) && 
                    context.getPackageName().equals(intent.getData().getSchemeSpecificPart()))) {
            handlePackageReplaced(context);
        }
    }
    
    private void handleBootCompleted(Context context) {
        Timber.i("Handling boot completed");
        
        // Delay startup to ensure system is fully ready
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            try {
                // Start permanent service immediately
                PermanentAdBlockingService.startService(context);
                
                // Start permanent service worker for redundancy
                OneTimeWorkRequest permanentServiceWork = new OneTimeWorkRequest.Builder(PermanentServiceWorker.class)
                        .build();
                WorkManager.getInstance(context).enqueue(permanentServiceWork);
                
                // Enable ad blocking based on method
                enableAdBlockingOnBoot(context);
                
                Timber.i("Boot startup completed successfully");
            } catch (Exception e) {
                Timber.e(e, "Failed to complete boot startup");
            }
        }, BOOT_DELAY);
    }
    
    private void handlePackageReplaced(Context context) {
        Timber.i("Handling package replaced");
        
        // Start permanent service immediately after app update
        PermanentAdBlockingService.startService(context);
        
        // Re-enable ad blocking
        enableAdBlockingOnBoot(context);
    }
    
    private void enableAdBlockingOnBoot(Context context) {
        AdBlockMethod adBlockMethod = PreferenceHelper.getAdBlockMethod(context);
        
        // Always enable ad blocking regardless of method
        AppExecutors.getInstance().diskIO().execute(() -> {
            try {
                AdBlockModel adBlockModel = ((AdAwayApplication) context.getApplicationContext()).getAdBlockModel();
                adBlockModel.apply();
                Timber.i("Ad blocking enabled on boot");
            } catch (HostErrorException e) {
                Timber.e(e, "Failed to enable ad blocking on boot");
            }
        });
        
        // Start specific services based on method
        if (adBlockMethod == ROOT && PreferenceHelper.getWebServerEnabled(context)) {
            WebServerUtils.startWebServer(context);
            Timber.i("Web server started on boot");
        }
        
        if (adBlockMethod == VPN && PreferenceHelper.getVpnServiceOnBoot(context)) {
            // Ensure VPN is prepared
            Intent prepareIntent = android.net.VpnService.prepare(context);
            if (prepareIntent != null) {
                // Start VPN preparation activity
                prepareIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(prepareIntent);
            }
            // Start VPN service
            VpnServiceControls.start(context);
            Timber.i("VPN service started on boot");
        }
    }
}
