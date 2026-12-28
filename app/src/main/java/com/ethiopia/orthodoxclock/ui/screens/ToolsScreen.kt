package com.ethiopia.orthodoxclock.ui.screens

import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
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
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethiopia.orthodoxclock.core.AppSettings
import com.ethiopia.orthodoxclock.core.EthDate
import com.ethiopia.orthodoxclock.core.EthiopianCalendar
import com.ethiopia.orthodoxclock.core.PersonalEvent
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ToolsScreen(
    settings: AppSettings,
    events: List<PersonalEvent>,
    initialSubTab: Int,
    prefillDate: EthDate?,
    onClearPrefill: () -> Unit,
    onAddEvent: (PersonalEvent) -> Unit,
    onDeleteEvent: (Long) -> Unit
) {
    var subTab by remember(initialSubTab) { mutableIntStateOf(initialSubTab) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column {
            Text("ተግባራት", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text("መቁጠሪያ፣ የግል ማስታወሻ እና የዓለም ሰዓት", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            listOf("መቁጠሪያ", "ማስታወሻ", "ዓለም ሰዓት").forEachIndexed { idx, label ->
                SegmentedButton(
                    selected = subTab == idx,
                    onClick = { subTab = idx },
                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = 3)
                ) { Text(label, maxLines = 1) }
            }
        }

        when (subTab) {
            0 -> TimerPane(settings)
            1 -> EventsPane(settings, events, prefillDate, onClearPrefill, onAddEvent, onDeleteEvent)
            else -> WorldClockPane(settings)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TimerPane(settings: AppSettings) {
    val f: (Int, Boolean) -> String = { n, pad -> EthiopianCalendar.fmtNum(n, settings.useGeez, pad) }
    var isStopwatch by remember { mutableStateOf(true) }
    var running by remember { mutableStateOf(false) }
    var elapsedMs by remember { mutableLongStateOf(0L) }
    var cdTotalMs by remember { mutableLongStateOf(5 * 60 * 1000L) }
    var cdRemMs by remember { mutableLongStateOf(5 * 60 * 1000L) }
    val laps = remember { mutableStateListOf<Long>() }

    LaunchedEffect(running, isStopwatch) {
        var last = System.currentTimeMillis()
        while (running) {
            delay(50L)
            val now = System.currentTimeMillis()
            val dt = now - last
            last = now
            if (isStopwatch) {
                elapsedMs += dt
            } else {
                cdRemMs = (cdRemMs - dt).coerceAtLeast(0L)
                if (cdRemMs == 0L) {
                    running = false
                    try {
                        ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80)
                            .startTone(ToneGenerator.TONE_PROP_BEEP2, 450)
                    } catch (_: Exception) {}
                }
            }
        }
    }

    fun fmtDur(ms: Long): String {
        val c = ms.coerceAtLeast(0L)
        val tenths = ((c % 1000) / 100).toInt()
        val sec = (c / 1000).toInt()
        return "${f(sec / 3600, true)}:${f((sec / 60) % 60, true)}:${f(sec % 60, true)}.${f(tenths, false)}"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = isStopwatch, onClick = { isStopwatch = true; running = false }, label = { Text("ቆጣሪ") })
                FilterChip(selected = !isStopwatch, onClick = { isStopwatch = false; running = false }, label = { Text("የጊዜ ቆጣሪ") })
            }

            Text(
                fmtDur(if (isStopwatch) elapsedMs else cdRemMs),
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                style = androidx.compose.ui.text.TextStyle(fontFeatureSettings = "tnum")
            )

            Text(
                when {
                    !isStopwatch && cdRemMs == 0L && !running -> "ጊዜው አልቋል!"
                    running -> "በመቁጠር ላይ..."
                    else -> "ለመጀመር ዝግጁ ነው"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!isStopwatch) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1, 5, 15, 25).forEach { m ->
                        FilterChip(
                            selected = cdTotalMs == m * 60_000L,
                            onClick = { running = false; cdTotalMs = m * 60_000L; cdRemMs = cdTotalMs },
                            label = { Text("${f(m, false)} ደቂቃ") }
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = {
                    if (!isStopwatch && cdRemMs == 0L) cdRemMs = cdTotalMs
                    running = !running
                }) { Text(if (running) "አቁም" else "ጀምር") }

                if (isStopwatch) {
                    OutlinedButton(onClick = { if (elapsedMs > 0L) laps.add(elapsedMs) }) { Text("ዙር") }
                }
                OutlinedButton(onClick = {
                    running = false
                    if (isStopwatch) { elapsedMs = 0L; laps.clear() } else cdRemMs = cdTotalMs
                }) { Text("ዳግም") }
            }

            if (isStopwatch && laps.isNotEmpty()) {
                HorizontalDivider()
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    laps.takeLast(5).forEachIndexed { idx, ms ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("ዙር ${f(laps.size - laps.takeLast(5).size + idx + 1, false)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(fmtDur(ms), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EventsPane(
    settings: AppSettings,
    events: List<PersonalEvent>,
    prefillDate: EthDate?,
    onClearPrefill: () -> Unit,
    onAddEvent: (PersonalEvent) -> Unit,
    onDeleteEvent: (Long) -> Unit
) {
    val ctx = LocalContext.current
    val now = remember { EthiopianCalendar.getAddisNow() }
    val todayJdn = remember { EthiopianCalendar.gregToJdn(now.greg.year, now.greg.month, now.greg.day) }
    val todayEth = remember { EthiopianCalendar.jdnToEth(todayJdn) }
    val f: (Int) -> String = { n -> EthiopianCalendar.fmtNum(n, settings.useGeez) }

    var title by remember { mutableStateOf("") }
    var month by remember { mutableIntStateOf(prefillDate?.month ?: todayEth.month) }
    var dayText by remember { mutableStateOf((prefillDate?.day ?: todayEth.day).toString()) }
    var yearText by remember { mutableStateOf((prefillDate?.year ?: todayEth.year).toString()) }
    var yearly by remember { mutableStateOf(true) }
    var monthOpen by remember { mutableStateOf(false) }

    LaunchedEffect(prefillDate) {
        if (prefillDate != null) {
            month = prefillDate.month
            dayText = prefillDate.day.toString()
            yearText = prefillDate.year.toString()
            onClearPrefill()
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("አዲስ ማስታወሻ (EC)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("ርዕስ (ልደት፣ ተስካር፣ ቀጠሮ...)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            ExposedDropdownMenuBox(expanded = monthOpen, onExpandedChange = { monthOpen = !monthOpen }) {
                OutlinedTextField(
                    value = EthiopianCalendar.ETH_MONTHS[month - 1],
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("ወር") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = monthOpen) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = monthOpen, onDismissRequest = { monthOpen = false }) {
                    EthiopianCalendar.ETH_MONTHS.forEachIndexed { idx, name ->
                        DropdownMenuItem(text = { Text(name) }, onClick = { month = idx + 1; monthOpen = false })
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = dayText,
                    onValueChange = { dayText = it.filter { c -> c.isDigit() }.take(2) },
                    label = { Text("ቀን") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = yearText,
                    onValueChange = { yearText = it.filter { c -> c.isDigit() }.take(4) },
                    label = { Text("ዓመት") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1.2f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Switch(checked = yearly, onCheckedChange = { yearly = it })
                    Text("በየዓመቱ ይደገም", style = MaterialTheme.typography.bodySmall)
                }
                Button(onClick = {
                    val t = title.trim()
                    if (t.isNotEmpty()) {
                        val y = yearText.toIntOrNull() ?: todayEth.year
                        val d = (dayText.toIntOrNull() ?: 1).coerceIn(1, EthiopianCalendar.ethMonthDays(y, month))
                        onAddEvent(PersonalEvent(System.currentTimeMillis(), t, y, month, d, yearly))
                        title = ""
                    }
                }) { Text("አስቀምጥ") }
            }
        }
    }

    val sorted = events.map { it to EthiopianCalendar.nextOccurrenceJdn(it, todayJdn, todayEth) }.sortedBy { it.second }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("ማስታወሻዎች (${f(events.size)})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                if (sorted.isNotEmpty()) {
                    TextButton(onClick = {
                        val ics = EthiopianCalendar.buildIcs(
                            sorted.map { (ev, jdn) -> Triple(jdn, ev.title, "${EthiopianCalendar.ETH_MONTHS[ev.month - 1]} ${ev.day} EC") },
                            "My Ethiopian Events"
                        )
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/calendar"
                            putExtra(Intent.EXTRA_SUBJECT, "ethiopian-events.ics")
                            putExtra(Intent.EXTRA_TEXT, ics)
                        }
                        ctx.startActivity(Intent.createChooser(send, ".ics አጋራ / አውርድ"))
                    }) { Text(".ics አጋራ") }
                }
            }

            if (sorted.isEmpty()) {
                Text("እስካሁን ምንም ማስታወሻ አልተመዘገበም", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                sorted.forEachIndexed { idx, (ev, nextJdn) ->
                    val greg = EthiopianCalendar.jdnToGreg(nextJdn)
                    val diff = nextJdn - todayJdn
                    val whenTxt = when {
                        diff == 0 -> "ዛሬ!"
                        diff > 0 -> "በ${f(diff)} ቀን"
                        else -> "አልፏል"
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ev.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                "${EthiopianCalendar.ETH_MONTHS[ev.month - 1]} ${f(ev.day)}${if (ev.yearly) " (ዓመታዊ)" else "፣ ${f(ev.year)}"} · ${EthiopianCalendar.formatDualDate(greg)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = if (diff == 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(whenTxt, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp), style = MaterialTheme.typography.labelSmall)
                        }
                        IconButton(onClick = { onDeleteEvent(ev.id) }) {
                            Icon(Icons.Rounded.Close, contentDescription = "አጥፋ")
                        }
                    }
                    if (idx < sorted.lastIndex) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }
}

@Composable
private fun WorldClockPane(settings: AppSettings) {
    var tick by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) { delay(1000L); tick++ }
    }
    val f: (Int, Boolean) -> String = { n, pad -> EthiopianCalendar.fmtNum(n, settings.useGeez, pad) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            EthiopianCalendar.WORLD_CITIES.forEachIndexed { idx, wc ->
                val cal = Calendar.getInstance(TimeZone.getTimeZone(wc.timeZoneId))
                val h24 = cal.get(Calendar.HOUR_OF_DAY)
                val mi = cal.get(Calendar.MINUTE)
                val mo = cal.get(Calendar.MONTH) + 1
                val d = cal.get(Calendar.DAY_OF_MONTH)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(wc.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        Text(wc.en, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        if (idx == 0) {
                            Text(
                                "${f(EthiopianCalendar.getEthHour12(h24), false)}:${f(mi, true)} ${EthiopianCalendar.getEthPeriod(h24)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text("የኢትዮጵያ ሰዓት · %02d:%02d".format(h24, mi), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            val ap = if (h24 >= 12) "PM" else "AM"
                            val h12 = (h24 % 12).let { if (it == 0) 12 else it }
                            Text("%02d:%02d %s".format(h12, mi, ap), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${EthiopianCalendar.GREG_SHORT[mo - 1]} $d", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                if (idx < EthiopianCalendar.WORLD_CITIES.lastIndex) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
    Spacer(Modifier.height((tick * 0).dp)) // read tick cleanly
}
