package com.example.clayoverlay;

import android.app.Activity;
import android.app.AppOpsManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final int OVERLAY_REQ = 44;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 48, 32, 32);

        TextView info = new TextView(this);
        info.setText("Clay Graphics Overlay\n\n1. Разреши отображение поверх других приложений.\n2. Разреши доступ к статистике использования, чтобы фильтр включался только в Standoff 2.\n3. Нажми Запустить.\n\nФильтр меняет цвета всего игрового кадра, включая HUD. Он не меняет текстуры или геометрию.");
        layout.addView(info);

        Button overlay = new Button(this);
        overlay.setText("Разрешить отображение поверх окон");
        overlay.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
                startActivityForResult(i, OVERLAY_REQ);
            }
        });
        layout.addView(overlay);

        Button usage = new Button(this);
        usage.setText("Разрешить доступ к статистике использования");
        usage.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)));
        layout.addView(usage);

        Button start = new Button(this);
        start.setText("Запустить фильтр");
        start.setOnClickListener(v -> {
            if (Settings.canDrawOverlays(this) && hasUsageAccess()) {
                startService(new Intent(this, OverlayService.class));
                info.setText("Служба запущена. Открой Standoff 2. Для остановки вернись сюда и нажми «Остановить фильтр».");
            } else {
                info.setText("Сначала выдай оба разрешения.");
            }
        });
        layout.addView(start);

        Button stop = new Button(this);
        stop.setText("Остановить фильтр");
        stop.setOnClickListener(v -> stopService(new Intent(this, OverlayService.class)));
        layout.addView(stop);

        setContentView(layout);
    }

    private boolean hasUsageAccess() {
        AppOpsManager appOps = (AppOpsManager) getSystemService(Context.APP_OPS_SERVICE);
        int mode = appOps.checkOpNoThrow("android:get_usage_stats",
            android.os.Process.myUid(), getPackageName());
        return mode == AppOpsManager.MODE_ALLOWED;
    }
}
