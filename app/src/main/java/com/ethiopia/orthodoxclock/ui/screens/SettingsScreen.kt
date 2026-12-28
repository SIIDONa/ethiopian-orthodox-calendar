package com.ethiopia.orthodoxclock.ui.screens

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethiopia.orthodoxclock.core.AppSettings
import com.ethiopia.orthodoxclock.core.EthiopianCalendar
import com.ethiopia.orthodoxclock.widget.EthClockWidgetProvider

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onUpdateSettings: (AppSettings) -> Unit
) {
    val ctx = LocalContext.current
    val now = remember { EthiopianCalendar.getAddisNow() }
    val todayJdn = remember { EthiopianCalendar.gregToJdn(now.greg.year, now.greg.month, now.greg.day) }
    val info = remember(todayJdn) { EthiopianCalendar.getDayOrthodoxInfo(todayJdn, false) }
    val f: (Int, Boolean) -> String = { n, pad -> EthiopianCalendar.fmtNum(n, settings.useGeez, pad) }
    var cityMenuOpen by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column {
            Text("ቅንብር እና Widget", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text("እዚህ የሚቀይሩት ሁሉ Home-Screen Widget ላይም በራስ-ሰር ይንጸባረቃል", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        // Core Preferences
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                SettingSwitch("የግዕዝ ቁጥሮች (፩፪፫)", "በአረብኛ (123) ፋንታ ግዕዝ ተጠቀም", settings.useGeez) {
                    onUpdateSettings(settings.copy(useGeez = it))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingSwitch("አማርኛ + እንግሊዝኛ", "የእንግሊዝኛ ስሞችን አብሮ አሳይ", settings.showEnglish) {
                    onUpdateSettings(settings.copy(showEnglish = it))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Column(modifier = Modifier.padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("ገጽታ (Theme)", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("auto" to "ራስ-ሰር", "light" to "ብርሃን", "dark" to "ጨለማ").forEach { (key, label) ->
                            FilterChip(
                                selected = settings.themeMode == key,
                                onClick = { onUpdateSettings(settings.copy(themeMode = key)) },
                                label = { Text(label) }
                            )
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Column(modifier = Modifier.padding(vertical = 12.dp)) {
                    val activeCity = EthiopianCalendar.ETH_CITIES.firstOrNull { it.id == settings.cityId } ?: EthiopianCalendar.ETH_CITIES.first()
                    ExposedDropdownMenuBox(expanded = cityMenuOpen, onExpandedChange = { cityMenuOpen = !cityMenuOpen }) {
                        OutlinedTextField(
                            value = activeCity.name,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("ከተማ (ለፀሐይ መውጫ/መጥለቂያ)") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = cityMenuOpen) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = cityMenuOpen, onDismissRequest = { cityMenuOpen = false }) {
                            EthiopianCalendar.ETH_CITIES.forEach { city ->
                                DropdownMenuItem(
                                    text = { Text("${city.name} (${city.en})") },
                                    onClick = { cityMenuOpen = false; onUpdateSettings(settings.copy(cityId = city.id)) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Live Synced Native Widget Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Native Resizable Home-Screen Widget", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)

                // Live Preview mirroring real RemoteViews widget
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column {
                        if (settings.widgetRibbon) {
                            Row(Modifier.fillMaxWidth().height(3.dp)) {
                                Box(Modifier.weight(1f).height(3.dp).background(Color(0xFF078930)))
                                Box(Modifier.weight(1f).height(3.dp).background(Color(0xFFFCDD09)))
                                Box(Modifier.weight(1f).height(3.dp).background(Color(0xFFDA121A)))
                            }
                        }
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    "${f(EthiopianCalendar.getEthHour12(now.hour24), false)}:${f(now.minute, true)}",
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    EthiopianCalendar.getEthPeriod(now.hour24),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(bottom = 3.dp)
                                )
                            }
                            Text(
                                "${EthiopianCalendar.WEEKDAYS_AM[info.weekdayIndex]}፣ ${EthiopianCalendar.ETH_MONTHS[info.eth.month - 1]} ${f(info.eth.day, false)} ቀን ${f(info.eth.year, false)} ዓ.ም.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            val sub = buildList {
                                if (settings.widgetShowGreg) add(EthiopianCalendar.formatDualDate(now.greg))
                                if (settings.widgetShowSaint) add(info.annualFeasts.firstOrNull() ?: info.fast?.name ?: info.saintPrimary)
                            }.joinToString(" · ")
                            if (sub.isNotEmpty()) {
                                Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = settings.widgetRibbon, onClick = { onUpdateSettings(settings.copy(widgetRibbon = !settings.widgetRibbon)) }, label = { Text("ቀለም መስመር") })
                    FilterChip(selected = settings.widgetShowGreg, onClick = { onUpdateSettings(settings.copy(widgetShowGreg = !settings.widgetShowGreg)) }, label = { Text("GC ቀን") })
                    FilterChip(selected = settings.widgetShowSaint, onClick = { onUpdateSettings(settings.copy(widgetShowSaint = !settings.widgetShowSaint)) }, label = { Text("በዓል/ጾም") })
                }

                Button(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            val mgr = AppWidgetManager.getInstance(ctx)
                            val provider = ComponentName(ctx, EthClockWidgetProvider::class.java)
                            if (mgr.isRequestPinAppWidgetSupported) {
                                mgr.requestPinAppWidget(provider, null, null)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Widget ወደ Home Screen ጨምር")
                }
            }
        }

        // Export full year Orthodox holidays .ics
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("የ${f(info.eth.year, false)} ዓ.ም. በዓላት (.ics)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text("ወደ Google / Apple Calendar ያጋሩ", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Button(onClick = {
                    val y = info.eth.year
                    val items = buildList {
                        EthiopianCalendar.getFixedAnnualFeasts(y).forEach { fe ->
                            add(Triple(EthiopianCalendar.ethToJdn(y, fe.month, fe.day), fe.name, fe.en))
                        }
                        EthiopianCalendar.getBahireHasab(y).movable.forEach { m ->
                            add(Triple(m.jdn, m.name, m.en))
                        }
                    }
                    val ics = EthiopianCalendar.buildIcs(items, "Ethiopian Orthodox $y E.C.")
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/calendar"
                        putExtra(Intent.EXTRA_SUBJECT, "ethiopian-orthodox-$y.ics")
                        putExtra(Intent.EXTRA_TEXT, ics)
                    }
                    ctx.startActivity(Intent.createChooser(intent, ".ics አጋራ"))
                }) { Text("አጋራ") }
            }
        }
        // Clean About & Developer Row (opens focused bottom sheet)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable { showAbout = true },
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("ስለ መተግበሪያው እና ገንቢ", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text("MELAX DIGITALS · v2.1.0", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(Icons.Rounded.ChevronRight, contentDescription = "ክፈት", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(8.dp))
    }

    if (showAbout) {
        ModalBottomSheet(onDismissRequest = { showAbout = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 30.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    Text("የኢትዮጵያ ሰዓትና ቀን መቁጠሪያ", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("v2.1.0 · 100% Pure Native Android (Offline)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                HorizontalDivider()

                AboutInfoRow("ገንቢ (Developer)", "መላኩ አብርሃም")
                AboutInfoRow("ድርጅት (Organization)", "MELAX DIGITALS")
                AboutInfoRow("አድራሻ (Location)", "ሆሣዕና፣ ኢትዮጵያ")
                AboutInfoRow("Telegram Community", "t.me/melaxdigitals")

                Spacer(Modifier.height(4.dp))

                Button(
                    onClick = {
                        try {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/melaxdigitals"))
                            ctx.startActivity(intent)
                        } catch (_: Exception) {}
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Telegram Community ይቀላቀሉ")
                }

                OutlinedButton(
                    onClick = { showAbout = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("ዝጋ")
                }
            }
        }
    }
}

@Composable
private fun AboutInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SettingSwitch(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
