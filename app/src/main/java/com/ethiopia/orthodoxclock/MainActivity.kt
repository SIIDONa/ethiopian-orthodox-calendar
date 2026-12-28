package com.ethiopia.orthodoxclock

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import com.ethiopia.orthodoxclock.core.EthDate
import com.ethiopia.orthodoxclock.core.SettingsRepository
import com.ethiopia.orthodoxclock.ui.screens.CalendarScreen
import com.ethiopia.orthodoxclock.ui.screens.CodingSplashScreen
import com.ethiopia.orthodoxclock.ui.screens.ConverterScreen
import com.ethiopia.orthodoxclock.ui.screens.HomeClockScreen
import com.ethiopia.orthodoxclock.ui.screens.SettingsScreen
import com.ethiopia.orthodoxclock.ui.screens.ToolsScreen
import com.ethiopia.orthodoxclock.ui.theme.EthiopianClockTheme
import com.ethiopia.orthodoxclock.widget.EthClockWidgetProvider

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EthiopianCalendarApp()
        }
    }
}

private data class NavTab(val label: String, val icon: ImageVector)

@Composable
private fun EthiopianCalendarApp() {
    val ctx = LocalContext.current
    val repo = remember { SettingsRepository(ctx) }
    var settings by remember { mutableStateOf(repo.loadSettings()) }
    var events by remember { mutableStateOf(repo.loadEvents()) }
    var showSplash by remember { mutableStateOf(true) }

    var activeTab by remember { mutableIntStateOf(0) }
    var toolsSubTab by remember { mutableIntStateOf(0) }
    var prefillDate by remember { mutableStateOf<EthDate?>(null) }

    val tabs = remember {
        listOf(
            NavTab("ዛሬ", Icons.Rounded.Schedule),
            NavTab("ቀን", Icons.Rounded.CalendarMonth),
            NavTab("መቀየሪያ", Icons.Rounded.SwapHoriz),
            NavTab("ተግባር", Icons.Rounded.GridView),
            NavTab("ቅንብር", Icons.Rounded.Settings)
        )
    }

    EthiopianClockTheme(themeMode = settings.themeMode) {
        Crossfade(
            targetState = showSplash,
            animationSpec = tween(durationMillis = 360),
            label = "splashCrossfade"
        ) { splashVisible ->
            if (splashVisible) {
                CodingSplashScreen(onFinished = { showSplash = false })
            } else {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NavigationBar {
                            tabs.forEachIndexed { idx, tab ->
                                NavigationBarItem(
                                    selected = activeTab == idx,
                                    onClick = { activeTab = idx },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label) }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        when (activeTab) {
                            0 -> HomeClockScreen(settings = settings)
                            1 -> CalendarScreen(
                                settings = settings,
                                events = events,
                                onAddEventOnDate = { y, m, d ->
                                    prefillDate = EthDate(y, m, d)
                                    toolsSubTab = 1
                                    activeTab = 3
                                }
                            )
                            2 -> ConverterScreen(settings = settings)
                            3 -> ToolsScreen(
                                settings = settings,
                                events = events,
                                initialSubTab = toolsSubTab,
                                prefillDate = prefillDate,
                                onClearPrefill = { prefillDate = null },
                                onAddEvent = { ev ->
                                    val next = events + ev
                                    events = next
                                    repo.saveEvents(next)
                                },
                                onDeleteEvent = { id ->
                                    val next = events.filterNot { it.id == id }
                                    events = next
                                    repo.saveEvents(next)
                                }
                            )
                            else -> SettingsScreen(
                                settings = settings,
                                onUpdateSettings = { next ->
                                    settings = next
                                    repo.saveSettings(next)
                                    EthClockWidgetProvider.refreshAll(ctx)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
