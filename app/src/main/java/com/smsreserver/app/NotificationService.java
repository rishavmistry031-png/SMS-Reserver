package com.smsreserver.app;

import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.util.Log;

public class NotificationService extends NotificationListenerService {

    private static final String TAG = "AurraVPN";

    @Override
    public void onListenerConnected() {
        super.onListenerConnected();
        Log.d(TAG, "Notification Access Connected");
    }

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {

        if (sbn == null) return;

        String packageName = sbn.getPackageName();

        // নিজের অ্যাপের Notification বাদ
        if (packageName.equals(getPackageName())) return;

        Log.d(TAG, "New notification detected from: " + packageName);
    }

    @Override
    public void onListenerDisconnected() {
        super.onListenerDisconnected();
        Log.d(TAG, "Notification Access Disconnected");
    }
}
