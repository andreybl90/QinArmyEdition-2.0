package com.example.qinarmy;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.widget.Button;
import android.app.AlertDialog;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.qinarmy.util.SystemUiHelper;
import java.util.List;

public class SettingsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        WallpaperHelper.apply(this, R.id.settings_root);

        Button wallpaperButton = findViewById(R.id.btn_wallpaper);
        wallpaperButton.setOnClickListener(v -> showWallpaperPicker());

        Button btn = findViewById(R.id.btn_exit_launcher);
        btn.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_HOME);
            PackageManager pm = getPackageManager();
            List<ResolveInfo> activities = pm.queryIntentActivities(intent, 0);

            for (ResolveInfo ri : activities) {
                if (!ri.activityInfo.packageName.equals(getPackageName())) {
                    Intent homeIntent = new Intent(Intent.ACTION_MAIN);
                    homeIntent.addCategory(Intent.CATEGORY_HOME);
                    homeIntent.setClassName(ri.activityInfo.packageName, ri.activityInfo.name);
                    try {
                        startActivity(homeIntent);
                        Toast.makeText(this, "Выход в обычный режим", Toast.LENGTH_SHORT).show();
                        return;
                    } catch (Exception e) {}
                }
            }
            Toast.makeText(this, "Стандартный лаунчер не найден", Toast.LENGTH_SHORT).show();
        });
    }

    private void showWallpaperPicker() {
        int selected = WallpaperHelper.getSelected(this);
        int checked = 0;
        for (int i = 0; i < WallpaperHelper.RESOURCES.length; i++) {
            if (WallpaperHelper.RESOURCES[i] == selected) { checked = i; break; }
        }
        new AlertDialog.Builder(this)
            .setTitle("Выбрать обои")
            .setSingleChoiceItems(WallpaperHelper.NAMES, checked, (dialog, which) -> {
                getSharedPreferences("launcher_prefs", MODE_PRIVATE).edit()
                    .putInt(WallpaperHelper.PREF_KEY, WallpaperHelper.RESOURCES[which]).apply();
                WallpaperHelper.apply(this, R.id.settings_root);
                dialog.dismiss();
                Toast.makeText(this, "Обои изменены", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("Отмена", null)
            .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        SystemUiHelper.hideSystemBars(getWindow());
    }
}