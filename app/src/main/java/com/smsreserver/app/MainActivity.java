package com.smsreserver.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.provider.Settings;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;

import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends Activity {

    TextView status;
    TextView serverStatus;
    SharedPreferences prefs;

    private boolean hasNotificationAccess() {
        String enabledListeners = Settings.Secure.getString(
            getContentResolver(),
            "enabled_notification_listeners"
        );

        return enabledListeners != null &&
               enabledListeners.contains(getPackageName());
    }

    private boolean isSharingEnabled() {
        return prefs.getBoolean("sharing_enabled", false);
    }

    private void updateStatus() {
        if (isSharingEnabled() && hasNotificationAccess()) {
            status.setText("STATUS: ON");
        } else {
            status.setText("STATUS: OFF");
        }
    }

    private void testServer() {
        serverStatus.setText("Checking server...");

        new Thread(() -> {
            HttpURLConnection connection = null;

            try {
                URL url = new URL("http://127.0.0.1:8000/");
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);

                int responseCode = connection.getResponseCode();

                runOnUiThread(() -> {
                    if (responseCode == 200) {
                        serverStatus.setText("SERVER: CONNECTED");
                    } else {
                        serverStatus.setText("SERVER: ERROR " + responseCode);
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() ->
                    serverStatus.setText("SERVER: NOT CONNECTED")
                );

            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        }).start();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("AurraVPN", MODE_PRIVATE);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(30, 30, 30, 30);
        layout.setBackgroundColor(Color.BLACK);

        TextView title = new TextView(this);
        title.setText("AURRA VPN");
        title.setTextColor(Color.CYAN);
        title.setTextSize(28);
        title.setGravity(Gravity.CENTER);

        status = new TextView(this);
        status.setTextColor(Color.WHITE);
        status.setTextSize(18);
        status.setGravity(Gravity.CENTER);

        serverStatus = new TextView(this);
        serverStatus.setTextColor(Color.GREEN);
        serverStatus.setTextSize(16);
        serverStatus.setGravity(Gravity.CENTER);
        serverStatus.setText("SERVER: NOT CHECKED");

        Button impact = new Button(this);
        impact.setText("IMPACT");

        Button off = new Button(this);
        off.setText("OFF");

        Button connect = new Button(this);
        connect.setText("TEST SERVER");

        layout.addView(title);
        layout.addView(status);
        layout.addView(serverStatus);
        layout.addView(impact);
        layout.addView(off);
        layout.addView(connect);

        setContentView(layout);

        updateStatus();

        impact.setOnClickListener(v -> {
            if (hasNotificationAccess()) {
                prefs.edit().putBoolean("sharing_enabled", true).apply();
                updateStatus();
            } else {
                startActivity(new Intent(
                    Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS
                ));
            }
        });

        off.setOnClickListener(v -> {
            prefs.edit().putBoolean("sharing_enabled", false).apply();
            updateStatus();
        });

        connect.setOnClickListener(v -> testServer());
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (status != null && prefs != null) {
            updateStatus();
        }
    }
}
