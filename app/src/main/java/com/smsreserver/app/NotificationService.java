package com.smsreserver.app;

import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.content.SharedPreferences;
import android.util.Log;

public class NotificationService extends NotificationListenerService {

    private static final String TAG = "AurraVPN";

    private boolean isSharingEnabled() {
        SharedPreferences prefs =
            getSharedPreferences("AurraVPN", MODE_PRIVATE);

        return prefs.getBoolean("sharing_enabled", false);
    }

    @Override
    public void onListenerConnected() {
        super.onListenerConnected();
        Log.d(TAG, "Notification Access Connected");
    }

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        if (sbn == null) return;

        if (!isSharingEnabled()) return;

        if (sbn.getPackageName().equals(getPackageName())) return;

        // আপাতত শুধু notification event শনাক্ত হচ্ছে।
        // ব্যক্তিগত notification-এর লেখা সংগ্রহ বা পাঠানো হচ্ছে না।
        Log.d(TAG, "Notification event detected");
    }

    @Override
    public void onListenerDisconnected() {
        super.onListenerDisconnected();
        Log.d(TAG, "Notification Access Disconnected");
    }
}
