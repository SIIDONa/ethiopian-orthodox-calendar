package com.ethiopia.orthodoxclock.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ethiopia.orthodoxclock.core.AppSettings
import com.ethiopia.orthodoxclock.core.EthiopianCalendar

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ConverterScreen(settings: AppSettings) {
    val ctx = LocalContext.current
    val now = remember { EthiopianCalendar.getAddisNow() }
    val todayJdn = remember { EthiopianCalendar.gregToJdn(now.greg.year, now.greg.month, now.greg.day) }
    val todayEth = remember { EthiopianCalendar.jdnToEth(todayJdn) }
    val f: (Int) -> String = { n -> EthiopianCalendar.fmtNum(n, settings.useGeez) }

    var ecToGc by remember { mutableStateOf(true) }
    var activeJdn by remember { mutableIntStateOf(todayJdn) }

    val eth = EthiopianCalendar.jdnToEth(activeJdn)
    val greg = EthiopianCalendar.jdnToGreg(activeJdn)
    val info = EthiopianCalendar.getDayOrthodoxInfo(activeJdn, settings.showEnglish)

    var ecYearText by remember(activeJdn) { mutableStateOf(eth.year.toString()) }
    var ecDayText by remember(activeJdn) { mutableStateOf(eth.day.toString()) }
    var monthMenuOpen by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text("ቀን መቀየሪያ", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text("ከኢትዮጵያ (EC) ወደ ፈረንጆች (GC) እና በተገላቢጦሽ", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = ecToGc,
                onClick = { ecToGc = true },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
            ) { Text("EC → GC") }
            SegmentedButton(
                selected = !ecToGc,
                onClick = { ecToGc = false },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
            ) { Text("GC → EC") }
        }

        // Focused Single Input Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            if (ecToGc) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ExposedDropdownMenuBox(
                        expanded = monthMenuOpen,
                        onExpandedChange = { monthMenuOpen = !monthMenuOpen }
                    ) {
                        OutlinedTextField(
                            value = EthiopianCalendar.ETH_MONTHS[eth.month - 1],
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("ወር") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = monthMenuOpen) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = monthMenuOpen,
                            onDismissRequest = { monthMenuOpen = false }
                        ) {
                            EthiopianCalendar.ETH_MONTHS.forEachIndexed { idx, name ->
                                DropdownMenuItem(
                                    text = { Text(if (settings.showEnglish) "$name (${EthiopianCalendar.ETH_MONTHS_EN[idx]})" else name) },
                                    onClick = {
                                        monthMenuOpen = false
                                        val m = idx + 1
                                        val d = eth.day.coerceAtMost(EthiopianCalendar.ethMonthDays(eth.year, m))
                                        activeJdn = EthiopianCalendar.ethToJdn(eth.year, m, d)
                                    }
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = ecDayText,
                            onValueChange = { txt ->
                                ecDayText = txt.filter { it.isDigit() }.take(2)
                                val d = ecDayText.toIntOrNull() ?: return@OutlinedTextField
                                val md = EthiopianCalendar.ethMonthDays(eth.year, eth.month)
                                if (d in 1..md) activeJdn = EthiopianCalendar.ethToJdn(eth.year, eth.month, d)
                            },
                            label = { Text("ቀን") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = ecYearText,
                            onValueChange = { txt ->
                                ecYearText = txt.filter { it.isDigit() }.take(4)
                                val y = ecYearText.toIntOrNull() ?: return@OutlinedTextField
                                if (y in 1800..2200) {
                                    val d = eth.day.coerceAtMost(EthiopianCalendar.ethMonthDays(y, eth.month))
                                    activeJdn = EthiopianCalendar.ethToJdn(y, eth.month, d)
                                }
                            },
                            label = { Text("ዓመት (ዓ.ም.)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1.3f)
                        )
                    }
                }
            } else {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("የፈረንጆች ቀን (Gregorian)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedButton(
                        onClick = {
                            DatePickerDialog(ctx, { _, y, m, d ->
                                activeJdn = EthiopianCalendar.gregToJdn(y, m + 1, d)
                            }, greg.year, greg.month - 1, greg.day).show()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("${EthiopianCalendar.GREG_MONTHS[greg.month - 1]} ${greg.day}, ${greg.year}", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }

        // Result Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val diff = activeJdn - todayJdn
                val diffLabel = when {
                    diff == 0 -> "ዛሬ"
                    diff > 0 -> "ከዛሬ በ${f(diff)} ቀናት ውስጥ"
                    else -> "ከዛሬ ${f(-diff)} ቀናት በፊት"
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (ecToGc) "ውጤት (Gregorian)" else "ውጤት (Ethiopian)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(999.dp)) {
                        Text(diffLabel, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }

                Text(
                    if (ecToGc) "${EthiopianCalendar.WEEKDAYS_EN[info.weekdayIndex]}, ${EthiopianCalendar.GREG_MONTHS[greg.month - 1]} ${greg.day}, ${greg.year}"
                    else "${EthiopianCalendar.WEEKDAYS_AM[info.weekdayIndex]}፣ ${EthiopianCalendar.ETH_MONTHS[eth.month - 1]} ${f(eth.day)} ቀን ${f(eth.year)} ዓ.ም.",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    if (ecToGc) "${EthiopianCalendar.ETH_MONTHS[eth.month - 1]} ${f(eth.day)}፣ ${f(eth.year)} ዓ.ም."
                    else "ግዕዝ፡ ${EthiopianCalendar.toGeez(eth.day)} / ${EthiopianCalendar.toGeez(eth.year)} ዓ.ም.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                HorizontalDivider()
                InfoRow("ዘመነ ወንጌላዊ", "ዘመነ ${info.bh.evangelist}")
                InfoRow("ወርኃዊ መታሰቢያ", info.saintPrimary)
                InfoRow("በዓል / ጾም", (info.annualFeasts + listOfNotNull(info.fast?.name)).joinToString(" · ").ifBlank { "የፍሥክ ቀን" })
            }
        }

        // Quick preset chips
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val bh = remember(todayEth.year) { EthiopianCalendar.getBahireHasab(todayEth.year) }
            FilterChip(selected = false, onClick = { activeJdn = todayJdn }, label = { Text("ዛሬ") })
            FilterChip(selected = false, onClick = { activeJdn = EthiopianCalendar.ethToJdn(todayEth.year, 1, 1) }, label = { Text("እንቁጣጣሽ") })
            FilterChip(selected = false, onClick = { activeJdn = EthiopianCalendar.ethToJdn(todayEth.year, 4, if (todayEth.year % 4 == 0) 28 else 29) }, label = { Text("ገና") })
            FilterChip(selected = false, onClick = { activeJdn = EthiopianCalendar.ethToJdn(todayEth.year, 5, 11) }, label = { Text("ጥምቀት") })
            FilterChip(selected = false, onClick = { activeJdn = bh.fasikaJdn }, label = { Text("ፋሲካ") })
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
    }
}
