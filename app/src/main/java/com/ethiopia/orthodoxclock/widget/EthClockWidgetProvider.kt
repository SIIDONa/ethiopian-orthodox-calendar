package com.ethiopia.orthodoxclock.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import com.ethiopia.orthodoxclock.MainActivity
import com.ethiopia.orthodoxclock.R
import com.ethiopia.orthodoxclock.core.EthiopianCalendar
import com.ethiopia.orthodoxclock.core.SettingsRepository

/**
 * 100% Native Kotlin Resizable Ethiopian Clock & Orthodox Calendar Widget.
 * Live-synced with app SettingsRepository (Ge'ez/Arabic, Theme, Ribbon, GC, Saint).
 */
class EthClockWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { updateSingle(context, manager, it) }
        scheduleNextTick(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        manager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        updateSingle(context, manager, appWidgetId)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_TICK,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_DATE_CHANGED -> {
                refreshAll(context)
                scheduleNextTick(context)
            }
        }
    }

    override fun onDisabled(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        am?.cancel(tickPendingIntent(context))
    }

    companion object {
        const val ACTION_TICK = "com.ethiopia.orthodoxclock.ACTION_WIDGET_TICK"

        fun refreshAll(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, EthClockWidgetProvider::class.java))
            ids.forEach { updateSingle(context, mgr, it) }
        }

        private fun tickPendingIntent(context: Context): PendingIntent {
            val intent = Intent(context, EthClockWidgetProvider::class.java).apply { action = ACTION_TICK }
            return PendingIntent.getBroadcast(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        private fun scheduleNextTick(context: Context) {
            try {
                val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
                val now = System.currentTimeMillis()
                val nextMinute = ((now / 60_000L) + 1L) * 60_000L + 500L
                am.set(AlarmManager.RTC, nextMinute, tickPendingIntent(context))
            } catch (_: Exception) {
                // Safe fallback if system restricts background alarm scheduling
            }
        }

        private fun updateSingle(context: Context, manager: AppWidgetManager, appWidgetId: Int) {
            try {
                val settings = SettingsRepository(context).loadSettings()
                val now = EthiopianCalendar.getAddisNow()
                val jdn = EthiopianCalendar.gregToJdn(now.greg.year, now.greg.month, now.greg.day)
                val info = EthiopianCalendar.getDayOrthodoxInfo(jdn, false)

                val f: (Int, Boolean) -> String = { n, pad -> EthiopianCalendar.fmtNum(n, settings.useGeez, pad) }
                val ethH = EthiopianCalendar.getEthHour12(now.hour24)
                val timeStr = "${f(ethH, false)}:${f(now.minute, true)}"
                val period = EthiopianCalendar.getEthPeriod(now.hour24)
                val mName = EthiopianCalendar.ETH_MONTHS[info.eth.month - 1]
                val wd = EthiopianCalendar.WEEKDAYS_AM[info.weekdayIndex]
                val badge = info.annualFeasts.firstOrNull() ?: info.fast?.name ?: info.saintPrimary

                val isDark = when (settings.themeMode) {
                    "dark" -> true
                    "light" -> false
                    else -> (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
                }

                val views = RemoteViews(context.packageName, R.layout.widget_eth_clock)
                views.setInt(
                    R.id.widget_root,
                    "setBackgroundResource",
                    if (isDark) R.drawable.widget_bg_dark else R.drawable.widget_bg_light
                )
                views.setViewVisibility(R.id.widget_ribbon, if (settings.widgetRibbon) View.VISIBLE else View.GONE)

                views.setTextColor(R.id.widget_time, if (isDark) Color.WHITE else Color.parseColor("#161816"))
                views.setTextColor(R.id.widget_period, Color.parseColor(if (isDark) "#34B383" else "#0F6B4B"))
                views.setTextColor(R.id.widget_eth_date, Color.parseColor(if (isDark) "#E9ECEA" else "#232825"))
                views.setTextColor(R.id.widget_sub_info, Color.parseColor(if (isDark) "#9AA59D" else "#5D645E"))

                views.setTextViewText(R.id.widget_time, timeStr)
                views.setTextViewText(R.id.widget_period, period)

                val opts = manager.getAppWidgetOptions(appWidgetId)
                val minWidth = opts?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 200) ?: 200

                val subParts = buildList {
                    if (settings.widgetShowGreg) add(EthiopianCalendar.formatDualDate(now.greg))
                    if (settings.widgetShowSaint) add(badge)
                }.joinToString(" · ")

                when {
                    minWidth < 165 -> {
                        views.setTextViewTextSize(R.id.widget_time, TypedValue.COMPLEX_UNIT_SP, 22f)
                        views.setTextViewText(R.id.widget_eth_date, "$mName ${f(info.eth.day, false)}")
                        views.setViewVisibility(R.id.widget_sub_info, View.GONE)
                    }
                    minWidth < 250 -> {
                        views.setTextViewTextSize(R.id.widget_time, TypedValue.COMPLEX_UNIT_SP, 28f)
                        views.setTextViewText(R.id.widget_eth_date, "$wd፣ $mName ${f(info.eth.day, false)}")
                        views.setTextViewText(R.id.widget_sub_info, subParts)
                        views.setViewVisibility(R.id.widget_sub_info, if (subParts.isEmpty()) View.GONE else View.VISIBLE)
                    }
                    else -> {
                        views.setTextViewTextSize(R.id.widget_time, TypedValue.COMPLEX_UNIT_SP, 34f)
                        views.setTextViewText(R.id.widget_eth_date, "$wd፣ $mName ${f(info.eth.day, false)} ቀን ${f(info.eth.year, false)} ዓ.ም.")
                        views.setTextViewText(R.id.widget_sub_info, subParts)
                        views.setViewVisibility(R.id.widget_sub_info, if (subParts.isEmpty()) View.GONE else View.VISIBLE)
                    }
                }

                val openIntent = Intent(context, MainActivity::class.java)
                val pi = PendingIntent.getActivity(
                    context,
                    0,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_root, pi)
                manager.updateAppWidget(appWidgetId, views)
            } catch (_: Throwable) {
                // Safe guard against OEM launcher RemoteViews quirks
            }
        }
    }
}
