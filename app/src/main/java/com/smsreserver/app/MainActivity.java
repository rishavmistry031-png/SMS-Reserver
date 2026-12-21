package com.smsreserver.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.provider.Settings;
import android.text.TextUtils;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;

public class MainActivity extends Activity {

    TextView status;
    boolean sharingEnabled = false;

    private boolean hasNotificationAccess() {
        String enabledListeners = Settings.Secure.getString(
            getContentResolver(),
            "enabled_notification_listeners"
        );

        if (enabledListeners == null) return false;

        return enabledListeners.contains(getPackageName());
    }

    private void updateStatus() {
        if (sharingEnabled && hasNotificationAccess()) {
            status.setText("STATUS: ON");
        } else {
            status.setText("STATUS: OFF");
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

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

        Button impact = new Button(this);
        impact.setText("IMPACT");

        Button off = new Button(this);
        off.setText("OFF");

        layout.addView(title);
        layout.addView(status);
        layout.addView(impact);
        layout.addView(off);

        setContentView(layout);

        updateStatus();

        impact.setOnClickListener(v -> {
            if (hasNotificationAccess()) {
                sharingEnabled = true;
                updateStatus();
            } else {
                startActivity(new Intent(
                    Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS
                ));
            }
        });

        off.setOnClickListener(v -> {
            sharingEnabled = false;
            updateStatus();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (status != null) {
            updateStatus();
        }
    }
}
