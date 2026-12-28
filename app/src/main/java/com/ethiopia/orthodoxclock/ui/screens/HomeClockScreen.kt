package com.ethiopia.orthodoxclock.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethiopia.orthodoxclock.core.AppSettings
import com.ethiopia.orthodoxclock.core.EthiopianCalendar
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HomeClockScreen(settings: AppSettings) {
    // Only recompute static day info when date/city/language changes — ZERO per-second churn!
    val initialNow = remember { EthiopianCalendar.getAddisNow() }
    val todayJdn = remember(initialNow.greg) {
        EthiopianCalendar.gregToJdn(initialNow.greg.year, initialNow.greg.month, initialNow.greg.day)
    }
    val city = remember(settings.cityId) {
        EthiopianCalendar.ETH_CITIES.firstOrNull { it.id == settings.cityId }
            ?: EthiopianCalendar.ETH_CITIES.first()
    }
    val info = remember(todayJdn, settings.showEnglish) {
        EthiopianCalendar.getDayOrthodoxInfo(todayJdn, settings.showEnglish)
    }
    val sun = remember(todayJdn, city.id) {
        EthiopianCalendar.getSunTimesEAT(initialNow.greg.year, initialNow.greg.month, initialNow.greg.day, city.lat, city.lon)
    }
    val nextFeast = remember(todayJdn) { EthiopianCalendar.getNextMajorFeast(todayJdn) }
    val f: (Int, Boolean) -> String = { n, pad -> EthiopianCalendar.fmtNum(n, settings.useGeez, pad) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header (static)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = if (settings.showEnglish) "${city.name} (${city.en})" else city.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "የኢትዮጵያ ሰዓት · UTC+3",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(
                    text = "ዘመነ ${info.bh.evangelist}",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Isolated live clock card: ONLY this composable ticks once per second!
        ClockHeroCard(
            settings = settings,
            ethDateText = "${EthiopianCalendar.WEEKDAYS_AM[info.weekdayIndex]}፣ ${EthiopianCalendar.ETH_MONTHS[info.eth.month - 1]} ${f(info.eth.day, false)} ቀን ${f(info.eth.year, false)} ዓ.ም.",
            gregDateText = "${EthiopianCalendar.GREG_MONTHS[initialNow.greg.month - 1]} ${initialNow.greg.day}, ${initialNow.greg.year}"
        )

        // Fasting Progress (static)
        if (info.fast != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("የዛሬ ጾም", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(info.fast.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            val badge = if (info.fast.totalDays != null && info.fast.dayNum != null) {
                                "ቀን ${f(info.fast.dayNum, false)} / ${f(info.fast.totalDays, false)}"
                            } else {
                                "ሳምንታዊ"
                            }
                            Text(
                                badge,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    if (info.fast.totalDays != null && info.fast.dayNum != null) {
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { (info.fast.dayNum.toFloat() / info.fast.totalDays.toFloat()).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }
        }

        // Monthly Saint / Annual Feast (static)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("ወርኃዊ መታሰቢያ", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(info.saintPrimary, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                }
                if (info.annualFeasts.isNotEmpty()) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            info.annualFeasts.first(),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                } else if (info.fast == null) {
                    Text("የፍሥክ ቀን", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Sunrise / Sunset / Next Feast strip (static)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp, horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MiniStat("ፀሐይ መውጫ", "${f(sun.sunrise.ethHour, false)}:${f(sun.sunrise.minute, true)}")
                MiniStat("ፀሐይ መጥለቂያ", "${f(sun.sunset.ethHour, false)}:${f(sun.sunset.minute, true)}")
                MiniStat(
                    nextFeast?.name?.substringBefore(" ") ?: "ቀጣይ በዓል",
                    nextFeast?.let { if (it.daysRemaining == 0) "ዛሬ!" else "በ${f(it.daysRemaining, false)} ቀን" } ?: "—"
                )
            }
        }
    }
}

@Composable
private fun ClockHeroCard(
    settings: AppSettings,
    ethDateText: String,
    gregDateText: String
) {
    // Tick cleanly once per second aligned to exact second boundary (zero lag / battery drain!)
    var now by remember { mutableStateOf(EthiopianCalendar.getAddisNow()) }
    LaunchedEffect(Unit) {
        while (true) {
            val msToNext = 1000L - (System.currentTimeMillis() % 1000L)
            delay(msToNext.coerceIn(50L, 1000L))
            now = EthiopianCalendar.getAddisNow()
        }
    }

    val ethHour = EthiopianCalendar.getEthHour12(now.hour24)
    val period = EthiopianCalendar.getEthPeriod(now.hour24)
    val f: (Int, Boolean) -> String = { n, pad -> EthiopianCalendar.fmtNum(n, settings.useGeez, pad) }
    val ampm = if (now.hour24 >= 12) "PM" else "AM"
    val ih = (now.hour24 % 12).let { if (it == 0) 12 else it }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            EthiopianAnalogClock(
                ethHour = ethHour,
                minute = now.minute,
                second = now.second,
                period = period,
                useGeez = settings.useGeez,
                modifier = Modifier.size(196.dp)
            )

            Spacer(Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${f(ethHour, false)}:${f(now.minute, true)}:${f(now.second, true)}",
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
                Text(
                    text = period,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 7.dp)
                )
            }

            Text(
                text = "ዓለም አቀፍ ሰዓት፡ %02d:%02d %s".format(ih, now.minute, ampm),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = ethDateText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            Text(
                text = gregDateText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun EthiopianAnalogClock(
    ethHour: Int,
    minute: Int,
    second: Int,
    period: String,
    useGeez: Boolean,
    modifier: Modifier = Modifier
) {
    val bgColor = MaterialTheme.colorScheme.background
    val ringColor = MaterialTheme.colorScheme.outline
    val handColor = MaterialTheme.colorScheme.onSurface
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant
    val accentColor = MaterialTheme.colorScheme.primary

    // Pre-allocate Paint objects ONCE (zero allocation inside Canvas draw!)
    val numPaint = remember(handColor) {
        android.graphics.Paint().apply {
            isAntiAlias = true
            color = handColor.toArgb()
            textAlign = android.graphics.Paint.Align.CENTER
        }
    }
    val periodPaint = remember(mutedColor) {
        android.graphics.Paint().apply {
            isAntiAlias = true
            color = mutedColor.toArgb()
            textAlign = android.graphics.Paint.Align.CENTER
        }
    }
    val numeralLabels = remember(useGeez) {
        (1..12).map { EthiopianCalendar.fmtNum(it, useGeez) }
    }

    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        drawCircle(color = bgColor, radius = radius * 0.96f, center = center)
        drawCircle(color = ringColor, radius = radius * 0.96f, center = center, style = Stroke(width = 3f))

        for (i in 0 until 60) {
            val angle = (i * 6 - 90) * PI / 180.0
            val isHour = i % 5 == 0
            val r1 = radius * if (isHour) 0.78f else 0.84f
            val r2 = radius * 0.89f
            drawLine(
                color = if (isHour) handColor else mutedColor.copy(alpha = 0.45f),
                start = Offset(center.x + (r1 * cos(angle)).toFloat(), center.y + (r1 * sin(angle)).toFloat()),
                end = Offset(center.x + (r2 * cos(angle)).toFloat(), center.y + (r2 * sin(angle)).toFloat()),
                strokeWidth = if (isHour) 4f else 2f,
                cap = StrokeCap.Round
            )
        }

        numPaint.textSize = radius * (if (useGeez) 0.145f else 0.155f)
        periodPaint.textSize = radius * 0.135f
        for (h in 1..12) {
            val angle = (h * 30 - 90) * PI / 180.0
            val r = radius * 0.63f
            numPaint.isFakeBoldText = (h % 3 == 0)
            drawContext.canvas.nativeCanvas.drawText(
                numeralLabels[h - 1],
                center.x + (r * cos(angle)).toFloat(),
                center.y + (r * sin(angle)).toFloat() + numPaint.textSize * 0.35f,
                numPaint
            )
        }
        drawContext.canvas.nativeCanvas.drawText(
            period,
            center.x,
            center.y + radius * 0.38f,
            periodPaint
        )

        val hrAngle = (((ethHour % 12) + minute / 60.0 + second / 3600.0) * 30.0 - 90.0) * PI / 180.0
        drawLine(
            color = handColor,
            start = center,
            end = Offset(
                center.x + (radius * 0.48f * cos(hrAngle)).toFloat(),
                center.y + (radius * 0.48f * sin(hrAngle)).toFloat()
            ),
            strokeWidth = 9f,
            cap = StrokeCap.Round
        )

        val minAngle = ((minute + second / 60.0) * 6.0 - 90.0) * PI / 180.0
        drawLine(
            color = handColor,
            start = center,
            end = Offset(
                center.x + (radius * 0.68f * cos(minAngle)).toFloat(),
                center.y + (radius * 0.68f * sin(minAngle)).toFloat()
            ),
            strokeWidth = 6f,
            cap = StrokeCap.Round
        )

        val secAngle = (second * 6.0 - 90.0) * PI / 180.0
        drawLine(
            color = accentColor,
            start = Offset(
                center.x - (radius * 0.14f * cos(secAngle)).toFloat(),
                center.y - (radius * 0.14f * sin(secAngle)).toFloat()
            ),
            end = Offset(
                center.x + (radius * 0.74f * cos(secAngle)).toFloat(),
                center.y + (radius * 0.74f * sin(secAngle)).toFloat()
            ),
            strokeWidth = 3.5f,
            cap = StrokeCap.Round
        )

        drawCircle(color = accentColor, radius = 9f, center = center)
        drawCircle(color = bgColor, radius = 4f, center = center)
    }
}
