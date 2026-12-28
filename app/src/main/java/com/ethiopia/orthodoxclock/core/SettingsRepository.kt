package com.ethiopia.orthodoxclock.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class AppSettings(
    val useGeez: Boolean = false,
    val showEnglish: Boolean = false,
    val themeMode: String = "auto", // "auto" | "light" | "dark"
    val cityId: String = "addis",
    val widgetRibbon: Boolean = true,
    val widgetShowGreg: Boolean = true,
    val widgetShowSaint: Boolean = true
)

data class PersonalEvent(
    val id: Long,
    val title: String,
    val year: Int,
    val month: Int,
    val day: Int,
    val yearly: Boolean
)

class SettingsRepository(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSettings(): AppSettings = AppSettings(
        useGeez = prefs.getBoolean("useGeez", false),
        showEnglish = prefs.getBoolean("showEnglish", false),
        themeMode = prefs.getString("themeMode", "auto") ?: "auto",
        cityId = prefs.getString("cityId", "addis") ?: "addis",
        widgetRibbon = prefs.getBoolean("widgetRibbon", true),
        widgetShowGreg = prefs.getBoolean("widgetShowGreg", true),
        widgetShowSaint = prefs.getBoolean("widgetShowSaint", true)
    )

    fun saveSettings(s: AppSettings) {
        prefs.edit()
            .putBoolean("useGeez", s.useGeez)
            .putBoolean("showEnglish", s.showEnglish)
            .putString("themeMode", s.themeMode)
            .putString("cityId", s.cityId)
            .putBoolean("widgetRibbon", s.widgetRibbon)
            .putBoolean("widgetShowGreg", s.widgetShowGreg)
            .putBoolean("widgetShowSaint", s.widgetShowSaint)
            .apply()
    }

    fun loadEvents(): List<PersonalEvent> {
        val raw = prefs.getString("events_json", "[]") ?: "[]"
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        PersonalEvent(
                            id = o.optLong("id", System.currentTimeMillis() + i),
                            title = o.optString("title", ""),
                            year = o.optInt("year", 2019),
                            month = o.optInt("month", 1),
                            day = o.optInt("day", 1),
                            yearly = o.optBoolean("yearly", true)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveEvents(events: List<PersonalEvent>) {
        val arr = JSONArray()
        events.forEach { ev ->
            arr.put(
                JSONObject().apply {
                    put("id", ev.id)
                    put("title", ev.title)
                    put("year", ev.year)
                    put("month", ev.month)
                    put("day", ev.day)
                    put("yearly", ev.yearly)
                }
            )
        }
        prefs.edit().putString("events_json", arr.toString()).apply()
    }

    companion object {
        const val PREFS_NAME = "eth_ortho_native_prefs"
    }
}
