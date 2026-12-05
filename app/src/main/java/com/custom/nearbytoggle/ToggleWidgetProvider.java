package com.custom.nearbytoggle;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.widget.RemoteViews;
import android.widget.Toast;

public class ToggleWidgetProvider extends AppWidgetProvider {
    public static final String ACTION_TOGGLE = "com.custom.nearbytoggle.ACTION_TOGGLE";

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int id : appWidgetIds) {
            updateSingleWidget(context, appWidgetManager, id);
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (ACTION_TOGGLE.equals(intent.getAction())) {
            if (!ShizukuShell.isShizukuReady()) {
                Toast.makeText(context, "Запустите Shizuku и дайте права", Toast.LENGTH_SHORT).show();
            } else {
                boolean nowAllowed = ShizukuShell.toggle(context);
                Toast.makeText(context,
                        nowAllowed ? "Поиск устройств: РАЗРЕШЁН" : "Поиск устройств: ЗАПРЕЩЁН",
                        Toast.LENGTH_SHORT).show();
            }
            updateAllWidgets(context);
        }
    }

    public static void updateAllWidgets(Context context) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(context);
        int[] ids = mgr.getAppWidgetIds(new ComponentName(context, ToggleWidgetProvider.class));
        for (int id : ids) {
            updateSingleWidget(context, mgr, id);
        }
    }

    private static void updateSingleWidget(Context context, AppWidgetManager mgr, int widgetId) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_toggle);

        Intent clickIntent = new Intent(context, ToggleWidgetProvider.class);
        clickIntent.setAction(ACTION_TOGGLE);
        PendingIntent pi = PendingIntent.getBroadcast(
                context, 0, clickIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.widget_root, pi);

        if (!ShizukuShell.isShizukuReady()) {
            views.setTextViewText(R.id.widget_state, "НЕТ СВЯЗИ");
            views.setTextColor(R.id.widget_state, Color.parseColor("#FFB74D"));
        } else {
            boolean allowed = ShizukuShell.isAllowed(context);
            views.setTextViewText(R.id.widget_state, allowed ? "ВКЛ" : "ВЫКЛ");
            views.setTextColor(R.id.widget_state,
                    Color.parseColor(allowed ? "#4CAF50" : "#FF5252"));
        }
        mgr.updateAppWidget(widgetId, views);
    }
}
