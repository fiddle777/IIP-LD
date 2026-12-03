package com.example.iip_ld;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

public class MainActivity extends AppCompatActivity {
    private TextView batteryLevel;  // the text that shows the battery %
    private boolean monitoring;     // is monitoring switched on?
    private boolean alertShown;     // did we already show the low battery notification?

    // The receiver: onReceive() runs every time the battery broadcast arrives.
    private final BroadcastReceiver batteryReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            // The broadcast carries the battery level (0-100) as an extra.
            int percent = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, 0);
            batteryLevel.setText("Akumuliatoriaus lygis: " + percent + "%");

            // Low battery and not shown yet -> show the notification once.
            if (percent <= 20 && !alertShown) {
                showLowBatteryNotification(percent);
                alertShown = true;
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Android 13+ (API 33) asks the user "Allow notifications?".
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }

        batteryLevel = findViewById(R.id.battery_level);
        SwitchCompat monitoringSwitch = findViewById(R.id.monitoring_switch);
        // Runs when the user flips the switch.
        monitoringSwitch.setOnCheckedChangeListener((button, checked) -> {
            monitoring = checked;
            if (checked) {
                // "Register" = tell Android: send me the battery broadcasts.
                registerReceiver(batteryReceiver, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            } else {
                // Stop listening.
                unregisterReceiver(batteryReceiver);
                alertShown = false;
                batteryLevel.setText(R.string.monitoring_off);
            }
        });
    }

    // Builds and shows the "low battery" notification.
    private void showLowBatteryNotification(int percent) {
        NotificationManager manager = getSystemService(NotificationManager.class);

        // Every notification must belong to a "channel" (the user can turn channels off
        // in the app settings). IMPORTANCE_LOW = no sound, doesn't wake the screen.
        manager.createNotificationChannel(new NotificationChannel("battery_alerts",
                "Akumuliatoriaus pranešimai", NotificationManager.IMPORTANCE_LOW));

        // What happens when the notification is tapped: open this screen.
        // A PendingIntent is an Intent we give to Android to use LATER, for us.
        // SINGLE_TOP: reuse the screen that is already open instead of opening a second copy.
        Intent openApp = new Intent(this, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, openApp,
                PendingIntent.FLAG_IMMUTABLE);

        Notification notification = new Notification.Builder(this, "battery_alerts")
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle("Žemas akumuliatoriaus lygis")
                .setContentText("Akumuliatoriaus lygis: " + percent + "%")
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)   // disappears after it's tapped
                .build();
        manager.notify(1, notification);
    }

    // Runs when the screen is closed for good (or re-created after rotation).
    // Stop listening, otherwise the old screen would keep receiving broadcasts.
    @Override
    protected void onDestroy() {
        if (monitoring) {
            unregisterReceiver(batteryReceiver);
        }
        super.onDestroy();
    }
}
