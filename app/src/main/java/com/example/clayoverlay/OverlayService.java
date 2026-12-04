package com.example.clayoverlay;

import android.app.AppOpsManager;
import android.app.Service;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.IBinder;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;

public class OverlayService extends Service {
    private static final String GAME = "com.axlebolt.standoff2";
    private WindowManager wm;
    private View tint;
    private Handler handler;
    private boolean attached = false;

    private final Runnable checker = new Runnable() {
        @Override public void run() {
            boolean inGame = GAME.equals(getForegroundPackage());
            if (inGame) showTint(); else hideTint();
            handler.postDelayed(this, 700);
        }
    };

    @Override public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        handler = new Handler();
        tint = new View(this);
        // Subtle warm sand tint. Alpha is intentionally low to preserve visibility.
        tint.setBackgroundColor(Color.argb(28, 210, 135, 65));
        handler.post(checker);
    }

    private String getForegroundPackage() {
        UsageStatsManager usm = (UsageStatsManager) getSystemService(USAGE_STATS_SERVICE);
        long now = System.currentTimeMillis();
        UsageEvents events = usm.queryEvents(now - 24L * 60L * 60L * 1000L, now);
        UsageEvents.Event event = new UsageEvents.Event();
        String latest = "";
        long latestTime = 0;
        while (events.hasNextEvent()) {
            events.getNextEvent(event);
            if (event.getEventType() == UsageEvents.Event.MOVE_TO_FOREGROUND ||
                event.getEventType() == UsageEvents.Event.ACTIVITY_RESUMED) {
                if (event.getTimeStamp() >= latestTime) {
                    latestTime = event.getTimeStamp();
                    latest = event.getPackageName();
                }
            }
        }
        return latest;
    }

    private void showTint() {
        if (attached) return;
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE |
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN |
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.START;
        try { wm.addView(tint, p); attached = true; } catch (Exception ignored) {}
    }

    private void hideTint() {
        if (!attached) return;
        try { wm.removeView(tint); } catch (Exception ignored) {}
        attached = false;
    }

    @Override public void onDestroy() {
        handler.removeCallbacks(checker);
        hideTint();
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
          }
