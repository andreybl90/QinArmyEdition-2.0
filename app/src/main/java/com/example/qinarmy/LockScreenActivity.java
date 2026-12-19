package com.example.qinarmy;

import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.Bundle;
import android.os.Handler;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.telephony.TelephonyManager;
import android.telephony.PhoneStateListener;
import android.telephony.SignalStrength;
import android.content.pm.PackageManager;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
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
    private TelephonyManager signalTelephonyManager;
    private PhoneStateListener signalListener;
    private int signalLevel = 0;
    private static final int REQUEST_PHONE_STATE = 411;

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

    private void startSignalMonitoring() {
        if (checkSelfPermission(android.Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.READ_PHONE_STATE}, REQUEST_PHONE_STATE);
            return;
        }
        try {
            signalTelephonyManager = (TelephonyManager) getSystemService(TELEPHONY_SERVICE);
            if (signalTelephonyManager == null) return;
            signalListener = new PhoneStateListener() {
                @Override public void onSignalStrengthsChanged(SignalStrength strength) {
                    super.onSignalStrengthsChanged(strength);
                    signalLevel = strength.getLevel();
                    updateSignalBars();
                }
            };
            signalTelephonyManager.listen(signalListener, PhoneStateListener.LISTEN_SIGNAL_STRENGTHS);
            if (android.os.Build.VERSION.SDK_INT >= 29 && signalTelephonyManager.getSignalStrength() != null) {
                signalLevel = signalTelephonyManager.getSignalStrength().getLevel();
                updateSignalBars();
            }
        } catch (SecurityException ignored) { }
    }

    private void stopSignalMonitoring() {
        if (signalTelephonyManager != null && signalListener != null) {
            try { signalTelephonyManager.listen(signalListener, PhoneStateListener.LISTEN_NONE); }
            catch (SecurityException ignored) { }
        }
    }

    private void updateSignalBars() {
        TextView bars = findViewById(R.id.lock_signal);
        if (bars == null) return;
        String glyphs = "▂▄▆█";
        SpannableString styled = new SpannableString(glyphs);
        for (int i = 0; i < glyphs.length(); i++) {
            int color = i < signalLevel ? android.graphics.Color.WHITE : 0xFF65758A;
            styled.setSpan(new ForegroundColorSpan(color), i, i + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        bars.setText(styled);
        bars.setContentDescription("Уровень сигнала: " + signalLevel + " из 4");
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PHONE_STATE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) startSignalMonitoring();
    }

    @Override protected void onResume() {
        super.onResume();
        startSignalMonitoring();
        handler.post(clockRunnable);
    }

    @Override protected void onPause() {
        super.onPause();
        handler.removeCallbacks(clockRunnable);
        stopSignalMonitoring();
    }

    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_POUND) {
            if (event.getRepeatCount() == 0) event.startTracking();
            return true;
        }
        return true;
    }

    @Override public boolean onKeyLongPress(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_POUND) {
            unlock();
            return true;
        }
        return super.onKeyLongPress(keyCode, event);
    }

    @Override public boolean onKeyUp(int keyCode, KeyEvent event) {
        return true;
    }
}
