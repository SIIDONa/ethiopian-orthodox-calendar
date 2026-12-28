package com.ethiopia.orthodoxclock.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethiopia.orthodoxclock.core.AppSettings
import com.ethiopia.orthodoxclock.core.EthiopianCalendar
import com.ethiopia.orthodoxclock.core.PersonalEvent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    settings: AppSettings,
    events: List<PersonalEvent>,
    onAddEventOnDate: (Int, Int, Int) -> Unit
) {
    val now = remember { EthiopianCalendar.getAddisNow() }
    val todayJdn = remember { EthiopianCalendar.gregToJdn(now.greg.year, now.greg.month, now.greg.day) }
    val todayEth = remember { EthiopianCalendar.jdnToEth(todayJdn) }

    var viewYear by remember { mutableIntStateOf(todayEth.year) }
    var viewMonth by remember { mutableIntStateOf(todayEth.month) }
    var selectedJdn by remember { mutableStateOf<Int?>(null) }
    var showBahire by remember { mutableStateOf(false) }

    val f: (Int) -> String = { n -> EthiopianCalendar.fmtNum(n, settings.useGeez) }
    val firstJdn = remember(viewYear, viewMonth) { EthiopianCalendar.ethToJdn(viewYear, viewMonth, 1) }
    val daysInMonth = remember(viewYear, viewMonth) { EthiopianCalendar.ethMonthDays(viewYear, viewMonth) }
    val startOffset = remember(firstJdn) { EthiopianCalendar.weekdayFromJdn(firstJdn) }
    val gStart = remember(firstJdn) { EthiopianCalendar.jdnToGreg(firstJdn) }
    val gEnd = remember(firstJdn, daysInMonth) { EthiopianCalendar.jdnToGreg(firstJdn + daysInMonth - 1) }
    val bh = remember(viewYear) { EthiopianCalendar.getBahireHasab(viewYear) }
    val monthCells = remember(viewYear, viewMonth, events) {
        (1..daysInMonth).map { dayNum ->
            val cellJdn = firstJdn + dayNum - 1
            val info = EthiopianCalendar.getDayOrthodoxInfo(cellJdn, false)
            val greg = EthiopianCalendar.jdnToGreg(cellJdn)
            val hasEvent = events.any { it.month == viewMonth && it.day == dayNum && (it.yearly || it.year == viewYear) }
            Triple(cellJdn, Triple(info.annualFeasts.isNotEmpty(), info.fast != null, hasEvent), greg.day)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "${EthiopianCalendar.ETH_MONTHS[viewMonth - 1]} ${f(viewYear)} ዓ.ም.",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                val enPrefix = if (settings.showEnglish) "${EthiopianCalendar.ETH_MONTHS_EN[viewMonth - 1]} · " else ""
                Text(
                    "$enPrefix${EthiopianCalendar.GREG_SHORT[gStart.month - 1]} ${gStart.day} – ${EthiopianCalendar.GREG_SHORT[gEnd.month - 1]} ${gEnd.day}, ${gEnd.year} · ዘመነ ${bh.evangelist}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OutlinedButton(onClick = { showBahire = true }) {
                Text("ባሕረ ሐሳብ", style = MaterialTheme.typography.labelMedium)
            }
        }

        // Calendar Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row {
                        IconButton(onClick = {
                            if (viewMonth == 1) { viewMonth = 13; viewYear-- } else viewMonth--
                        }) {
                            Icon(Icons.Rounded.ChevronLeft, contentDescription = "ያለፈው ወር")
                        }
                        IconButton(onClick = {
                            if (viewMonth == 13) { viewMonth = 1; viewYear++ } else viewMonth++
                        }) {
                            Icon(Icons.Rounded.ChevronRight, contentDescription = "ቀጣዩ ወር")
                        }
                    }
                    TextButton(onClick = { viewYear = todayEth.year; viewMonth = todayEth.month }) {
                        Text("ዛሬ")
                    }
                }

                // Weekday headers
                Row(modifier = Modifier.fillMaxWidth()) {
                    EthiopianCalendar.WEEKDAYS_SHORT.forEach { wd ->
                        Text(
                            wd,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))

                // Month grid (memoized!)
                val totalCells = startOffset + daysInMonth
                val rows = (totalCells + 6) / 7
                for (r in 0 until rows) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (c in 0 until 7) {
                            val idx = r * 7 + c
                            val dayNum = idx - startOffset + 1
                            if (dayNum in 1..daysInMonth) {
                                val (cellJdn, flags, gregDay) = monthCells[dayNum - 1]
                                val (hasFeast, hasFast, hasEvent) = flags
                                val isToday = cellJdn == todayJdn

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp)
                                        .padding(2.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isToday) MaterialTheme.colorScheme.primary else Color.Transparent)
                                        .clickable { selectedJdn = cellJdn },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            f(dayNum),
                                            fontSize = 14.sp,
                                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isToday) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            gregDay.toString(),
                                            fontSize = 10.sp,
                                            color = if (isToday) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        if (hasFeast) {
                                            Box(Modifier.size(4.5.dp).clip(CircleShape).background(if (isToday) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.secondary))
                                        }
                                        if (hasFast) {
                                            Box(Modifier.size(4.5.dp).clip(CircleShape).background(if (isToday) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary))
                                        }
                                        if (hasEvent) {
                                            Box(Modifier.size(4.5.dp).clip(CircleShape).background(if (isToday) MaterialTheme.colorScheme.onPrimary else Color(0xFF3B82F6)))
                                        }
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f).height(54.dp))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    LegendDot(MaterialTheme.colorScheme.secondary, "በዓል")
                    LegendDot(MaterialTheme.colorScheme.primary, "ጾም")
                    LegendDot(Color(0xFF3B82F6), "ማስታወሻ")
                }
            }
        }

        Text(
            "ዝርዝር መታሰቢያና የጾም ሁኔታ ለማየት ማንኛውንም ቀን ይንኩ",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }

    // Selected Day Sheet
    selectedJdn?.let { jdn ->
        val info = EthiopianCalendar.getDayOrthodoxInfo(jdn, settings.showEnglish)
        val greg = EthiopianCalendar.jdnToGreg(jdn)
        val dayEvents = events.filter { it.month == info.eth.month && it.day == info.eth.day && (it.yearly || it.year == info.eth.year) }

        ModalBottomSheet(onDismissRequest = { selectedJdn = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    Text(EthiopianCalendar.WEEKDAYS_AM[info.weekdayIndex], style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(
                        "${EthiopianCalendar.ETH_MONTHS[info.eth.month - 1]} ${f(info.eth.day)} ቀን ${f(info.eth.year)} ዓ.ም.",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "ግዕዝ፡ ${EthiopianCalendar.toGeez(info.eth.day)} / ${EthiopianCalendar.toGeez(info.eth.year)} · ${EthiopianCalendar.GREG_MONTHS[greg.month - 1]} ${greg.day}, ${greg.year}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                HorizontalDivider()
                Column {
                    Text("ወርኃዊ በዓል / መታሰቢያ", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(info.saintPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    if (info.saintSecondary.isNotBlank()) {
                        Text(info.saintSecondary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                if (info.annualFeasts.isNotEmpty()) {
                    HorizontalDivider()
                    Column {
                        Text("ዓመታዊ በዓል", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(info.annualFeasts.joinToString(" · "), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.secondary)
                    }
                }

                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("የጾም ሁኔታ", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Surface(
                        color = if (info.fast != null) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        val txt = info.fast?.let {
                            if (it.totalDays != null && it.dayNum != null) "${it.name} (${f(it.dayNum)}/${f(it.totalDays)})" else it.name
                        } ?: "የፍሥክ ቀን"
                        Text(txt, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelMedium)
                    }
                }

                if (dayEvents.isNotEmpty()) {
                    HorizontalDivider()
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("የግል ማስታወሻዎች", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        dayEvents.forEach { ev -> Text("• ${ev.title}", style = MaterialTheme.typography.bodyMedium) }
                    }
                }

                Button(
                    onClick = {
                        selectedJdn = null
                        onAddEventOnDate(info.eth.year, info.eth.month, info.eth.day)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("+ በዚህ ቀን ማስታወሻ ጨምር")
                }
            }
        }
    }

    // Bahire Hasab Bottom Sheet
    if (showBahire) {
        ModalBottomSheet(onDismissRequest = { showBahire = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("ባሕረ ሐሳብ — ${f(viewYear)} ዓ.ም.", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    "ዓ.ዓ. ${f(bh.ameteAlem)} · ዘመነ ${bh.evangelist} · አበቅቴ ${f(bh.abekte)} · መጥቅዕ ${f(bh.metqie)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                HorizontalDivider()
                bh.movable.forEach { m ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(if (m.isFast) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary))
                            Text(if (settings.showEnglish) "${m.name} (${m.en})" else m.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("${EthiopianCalendar.ETH_MONTHS[m.eth.month - 1]} ${f(m.eth.day)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text("${EthiopianCalendar.GREG_SHORT[m.greg.month - 1]} ${m.greg.day}, ${m.greg.year}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
