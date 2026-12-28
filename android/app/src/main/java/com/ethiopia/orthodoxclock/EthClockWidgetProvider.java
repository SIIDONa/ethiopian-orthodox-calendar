package com.ethiopia.orthodoxclock;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.RemoteViews;

import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Resizable Ethiopian Local Clock & Orthodox Calendar Home-Screen Widget.
 * Always computes time and date in Africa/Addis_Ababa (UTC+3).
 */
public class EthClockWidgetProvider extends AppWidgetProvider {

    private static final String ACTION_TICK = "com.ethiopia.orthodoxclock.ACTION_WIDGET_TICK";
    private static final int ETH_EPOCH = 1723856;

    private static final String[] ETH_MONTHS = {
        "መስከረም", "ጥቅምት", "ኅዳር", "ታኅሣሥ", "ጥር", "የካቲት",
        "መጋቢት", "ሚያዝያ", "ግንቦት", "ሰኔ", "ሐምሌ", "ነሐሴ", "ጳጉሜ"
    };
    private static final String[] WEEKDAYS_AM = {
        "እሑድ", "ሰኞ", "ማክሰኞ", "ረቡዕ", "ሐሙስ", "ዓርብ", "ቅዳሜ"
    };
    private static final String[] GREG_SHORT = {
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    };
    private static final String[] SAINTS = {
        "", "ልደታ", "ታዴዎስ", "ባዕታ", "ዮሐንስ", "አቦ", "ቁስቋም", "ሥላሴ", "ማቴዎስ", "ቶማስ", "መስቀል",
        "ሐና ወኢያቄም", "ሚካኤል", "ሩፋኤል", "አቡነ አረጋዊ", "ቂርቆስ", "ኪዳነ ምሕረት", "እስጢፋኖስ",
        "ኤዎስጣቴዎስ", "ገብርኤል", "ሕንጸተ ማርያም", "ማርያም", "ዑራኤል", "ጊዮርጊስ", "ተክለ ሃይማኖት",
        "መርቆሬዎስ", "ዮሴፍ", "መድኃኔዓለም", "አማኑኤል", "በዓለ ወልድ", "ማርቆስ"
    };

    private static int mod(int a, int b) {
        return ((a % b) + b) % b;
    }

    private static int gregToJdn(int y, int m, int d) {
        int a = (14 - m) / 12;
        int y2 = y + 4800 - a;
        int m2 = m + 12 * a - 3;
        return d + (153 * m2 + 2) / 5 + 365 * y2 + y2 / 4 - y2 / 100 + y2 / 400 - 32045;
    }

    private static int[] jdnToEth(int jdn) {
        int r = mod(jdn - ETH_EPOCH, 1461);
        int n = mod(r, 365) + 365 * (r / 1460);
        int year = 4 * ((jdn - ETH_EPOCH) / 1461) + (r / 365) - (r / 1460);
        return new int[]{year, (n / 30) + 1, mod(n, 30) + 1};
    }

    private static String getPeriod(int h24) {
        if (h24 >= 6 && h24 < 12) return "ጠዋት";
        if (h24 >= 12 && h24 < 15) return "ቀን";
        if (h24 >= 15 && h24 < 18) return "ከሰዓት";
        if (h24 >= 18 && h24 < 24) return "ማታ";
        return "ሌሊት";
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] appWidgetIds) {
        for (int id : appWidgetIds) {
            updateWidget(context, manager, id);
        }
        scheduleNextTick(context);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager manager, int appWidgetId, Bundle newOptions) {
        updateWidget(context, manager, appWidgetId);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (ACTION_TICK.equals(intent.getAction())
            || Intent.ACTION_TIME_CHANGED.equals(intent.getAction())
            || Intent.ACTION_TIMEZONE_CHANGED.equals(intent.getAction())
            || Intent.ACTION_DATE_CHANGED.equals(intent.getAction())) {
            AppWidgetManager mgr = AppWidgetManager.getInstance(context);
            int[] ids = mgr.getAppWidgetIds(new ComponentName(context, EthClockWidgetProvider.class));
            for (int id : ids) updateWidget(context, mgr, id);
            if (ids.length > 0) scheduleNextTick(context);
        }
    }

    @Override
    public void onDisabled(Context context) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am != null) {
            am.cancel(getTickPendingIntent(context));
        }
    }

    private static PendingIntent getTickPendingIntent(Context context) {
        Intent i = new Intent(context, EthClockWidgetProvider.class);
        i.setAction(ACTION_TICK);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        return PendingIntent.getBroadcast(context, 0, i, flags);
    }

    private static void scheduleNextTick(Context context) {
        try {
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;
            long now = System.currentTimeMillis();
            long nextMinute = ((now / 60000L) + 1L) * 60000L + 500L;
            am.set(AlarmManager.RTC, nextMinute, getTickPendingIntent(context));
        } catch (Exception ignored) {
            // Safe fallback if system restricts background alarm scheduling
        }
    }

    private static void updateWidget(Context context, AppWidgetManager manager, int appWidgetId) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("Africa/Addis_Ababa"));
        int gy = cal.get(Calendar.YEAR);
        int gm = cal.get(Calendar.MONTH) + 1;
        int gd = cal.get(Calendar.DAY_OF_MONTH);
        int h24 = cal.get(Calendar.HOUR_OF_DAY);
        int min = cal.get(Calendar.MINUTE);

        int ethH = (h24 + 6) % 12;
        if (ethH == 0) ethH = 12;
        String timeStr = String.format(Locale.US, "%d:%02d", ethH, min);
        String period = getPeriod(h24);

        int jdn = gregToJdn(gy, gm, gd);
        int[] eth = jdnToEth(jdn);
        String wd = WEEKDAYS_AM[mod(jdn + 1, 7)];
        String mName = ETH_MONTHS[Math.max(0, Math.min(12, eth[1] - 1))];
        String saint = eth[1] <= 12 && eth[2] >= 1 && eth[2] <= 30 ? SAINTS[eth[2]] : "ጳጉሜ";

        Bundle opts = manager.getAppWidgetOptions(appWidgetId);
        int minWidth = opts != null ? opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 200) : 200;

        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_eth_clock);
        views.setTextViewText(R.id.widget_time, timeStr);
        views.setTextViewText(R.id.widget_period, period);

        if (minWidth < 165) {
            // Compact 1x1 / narrow layout
            views.setTextViewTextSize(R.id.widget_time, TypedValue.COMPLEX_UNIT_SP, 22);
            views.setTextViewText(R.id.widget_eth_date, mName + " " + eth[2]);
            views.setViewVisibility(R.id.widget_sub_info, View.GONE);
        } else if (minWidth < 250) {
            // Medium 2x1 / 3x1 layout
            views.setTextViewTextSize(R.id.widget_time, TypedValue.COMPLEX_UNIT_SP, 28);
            views.setTextViewText(R.id.widget_eth_date, wd + "፣ " + mName + " " + eth[2]);
            views.setTextViewText(R.id.widget_sub_info, GREG_SHORT[gm - 1] + " " + gd + ", " + gy);
            views.setViewVisibility(R.id.widget_sub_info, View.VISIBLE);
        } else {
            // Wide / Large layout
            views.setTextViewTextSize(R.id.widget_time, TypedValue.COMPLEX_UNIT_SP, 34);
            views.setTextViewText(R.id.widget_eth_date, wd + "፣ " + mName + " " + eth[2] + " ቀን " + eth[0] + " ዓ.ም.");
            views.setTextViewText(R.id.widget_sub_info, GREG_SHORT[gm - 1] + " " + gd + ", " + gy + " · " + saint);
            views.setViewVisibility(R.id.widget_sub_info, View.VISIBLE);
        }

        // Tap anywhere on widget to open the app
        Intent openApp = new Intent(context, MainActivity.class);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        PendingIntent pi = PendingIntent.getActivity(context, 0, openApp, flags);
        views.setOnClickPendingIntent(R.id.widget_root, pi);

        manager.updateAppWidget(appWidgetId, views);
    }
}
