package com.example.qinarmy;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.view.KeyEvent;
import android.view.View;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.content.Context;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

public class DmbTimerActivity extends Activity {
    private final Handler handler = new Handler();
    private TimerView timerView;
    private final Runnable ticker = new Runnable() {
        @Override public void run() {
            if (timerView != null) timerView.invalidate();
            handler.postDelayed(this, 1000);
        }
    };

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        timerView = new TimerView(this);
        setContentView(timerView);
    }
    @Override protected void onResume() { super.onResume(); handler.post(ticker); }
    @Override protected void onPause() { handler.removeCallbacks(ticker); super.onPause(); }
    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) { finish(); return true; }
        return super.onKeyDown(keyCode, event);
    }

    private static long dateMillis(int year, int month, int day) {
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(year, month, day, 0, 0, 0);
        return c.getTimeInMillis();
    }

    private static class TimerView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final long start = dateMillis(2026, Calendar.DECEMBER, 3);
        private final long end = dateMillis(2027, Calendar.DECEMBER, 3);
        private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMMM yyyy", new Locale("ru"));
        TimerView(Context context) { super(context); setFocusable(true); }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w=getWidth(), h=getHeight();
            canvas.drawColor(Color.rgb(7,18,40));
            p.setTextAlign(Paint.Align.CENTER);
            p.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
            p.setColor(Color.WHITE);
            p.setTextSize(25);
            canvas.drawText("ДО ДЕМБЕЛЯ", w/2, h*.13f, p);
            p.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            p.setTextSize(14);
            canvas.drawText("3 декабря 2026 — 3 декабря 2027",w/2,h*.19f,p);

            long now=System.currentTimeMillis();
            long remaining=Math.max(0,end-now);
            long totalSeconds=remaining/1000;
            long days=totalSeconds/86400;
            long hours=(totalSeconds%86400)/3600;
            long minutes=(totalSeconds%3600)/60;
            long seconds=totalSeconds%60;
            p.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));
            p.setTextSize(Math.min(58,w*.15f));
            canvas.drawText(String.valueOf(days),w/2,h*.43f,p);
            p.setTextSize(16);p.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL));
            canvas.drawText("ДНЕЙ ОСТАЛОСЬ",w/2,h*.48f,p);
            p.setTextSize(23);p.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));
            canvas.drawText(String.format(Locale.getDefault(),"%02d : %02d : %02d",hours,minutes,seconds),w/2,h*.58f,p);
            p.setTextSize(12);p.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL));
            canvas.drawText("ЧАСЫ       МИНУТЫ       СЕКУНДЫ",w/2,h*.62f,p);

            float progress=Math.max(0,Math.min(1f,(now-start)/(float)(end-start)));
            float left=w*.12f,right=w*.88f,barY=h*.72f;
            p.setColor(0xFF34445D);canvas.drawRoundRect(new RectF(left,barY,right,barY+12),6,6,p);
            p.setColor(0xFF64C8E8);canvas.drawRoundRect(new RectF(left,barY,left+(right-left)*progress,barY+12),6,6,p);
            p.setColor(Color.LTGRAY);p.setTextSize(13);
            canvas.drawText("Служба пройдена: "+Math.round(progress*100)+"%",w/2,h*.78f,p);
            p.setTextSize(12);
            if(now<start) canvas.drawText("Отсчёт начнётся 3 декабря 2026",w/2,h*.86f,p);
            else if(now<end) canvas.drawText("Дата демобилизации: 3 декабря 2027",w/2,h*.86f,p);
            else canvas.drawText("С ДЕМБЕЛЕМ!",w/2,h*.86f,p);
            p.setTextSize(11);canvas.drawText("Нажмите Назад для выхода",w/2,h*.95f,p);
        }
    }
}
