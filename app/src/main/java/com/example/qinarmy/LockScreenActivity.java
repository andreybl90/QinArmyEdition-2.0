package com.example.qinarmy;

import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.Bundle;
import android.os.Handler;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class LockScreenActivity extends AppCompatActivity {
    private TextView timeView, dateView, batteryView;
    private final Handler handler = new Handler();
    private Runnable clockRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lock);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);

        View root = findViewById(R.id.lock_root);
        root.setOnTouchListener((v, event) -> true);
        root.setFocusableInTouchMode(true);
        root.requestFocus();

        timeView = findViewById(R.id.lock_time);
        dateView = findViewById(R.id.lock_date);
        batteryView = findViewById(R.id.lock_battery);

        clockRunnable = new Runnable() {
            @Override public void run() {
                Date now = new Date();
                timeView.setText(new SimpleDateFormat("HH:mm", Locale.getDefault()).format(now));
                dateView.setText(new SimpleDateFormat("EEEE, d MMMM", new Locale("ru")).format(now));
                updateBattery();
                handler.postDelayed(this, 1000);
            }
        };
    }

    private void updateBattery() {
        Intent battery = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (battery != null) {
            int level = battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = battery.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
            if (level >= 0 && scale > 0) batteryView.setText("▰ " + (level * 100 / scale) + "%");
        }
    }

    private void unlock() {
        getSharedPreferences("launcher_prefs", MODE_PRIVATE).edit()
                .putBoolean("need_lock", false).apply();
        finish();
    }

    @Override protected void onResume() {
        super.onResume();
        handler.post(clockRunnable);
    }

    @Override protected void onPause() {
        super.onPause();
        handler.removeCallbacks(clockRunnable);
    }

    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_POUND || keyCode == KeyEvent.KEYCODE_NUMPAD2) {
            if (event.getRepeatCount() == 0) event.startTracking();
            return true;
        }
        return true;
    }

    @Override public boolean onKeyLongPress(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_POUND || keyCode == KeyEvent.KEYCODE_NUMPAD2) {
            unlock();
            return true;
        }
        return super.onKeyLongPress(keyCode, event);
    }

    @Override public boolean onKeyUp(int keyCode, KeyEvent event) {
        return true;
    }
}
