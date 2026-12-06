package com.example.netpulse.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.netpulse.R
import com.example.netpulse.SpeedMonitorState
import com.example.netpulse.UsageRepository
import com.example.netpulse.ui.theme.spacing
import java.time.LocalDate
import kotlinx.coroutines.launch

private enum class NetPulseTab(val titleRes: Int, val iconRes: Int) {
    Live(R.string.tab_live, R.drawable.ic_nav_pulse),
    History(R.string.tab_history, R.drawable.ic_nav_chart),
    Settings(R.string.tab_settings, R.drawable.ic_nav_settings)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetPulseApp(
    repository: UsageRepository,
    isPremium: Boolean,
    darkTheme: Boolean,
    dynamicColor: Boolean,
    splitNotifications: Boolean,
    onStartMonitoring: () -> Unit,
    onStopMonitoring: () -> Unit,
    onBuyPremium: () -> Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onSplitNotificationsChange: (Boolean) -> Unit,
    onOpenBatterySettings: () -> Unit
) {
    val spacing = MaterialTheme.spacing
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val billingUnavailableMsg = stringResource(R.string.billing_unavailable)

    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    val tabs = NetPulseTab.entries
    val currentTab = tabs[selectedTabIndex.coerceIn(0, tabs.lastIndex)]

    val historyViewModel: UsageHistoryViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return UsageHistoryViewModel(repository) as T
            }
        }
    )

    val liveSnapshot by SpeedMonitorState.snapshot.collectAsStateWithLifecycle()
    val historyState by historyViewModel.uiState.collectAsStateWithLifecycle()

    val todayKey = LocalDate.now().toString()
    val todayUsage = (historyState as? UsageHistoryUiState.Content)
        ?.days
        ?.firstOrNull { it.date == todayKey }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (currentTab) {
                            NetPulseTab.Live -> stringResource(R.string.app_name)
                            NetPulseTab.History -> stringResource(R.string.tab_history)
                            NetPulseTab.Settings -> stringResource(R.string.tab_settings)
                        },
                        style = MaterialTheme.typography.headlineMedium
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = index == selectedTabIndex,
                        onClick = { selectedTabIndex = index },
                        icon = {
                            Icon(
                                painter = painterResource(tab.iconRes),
                                contentDescription = stringResource(tab.titleRes),
                                modifier = Modifier.size(spacing.iconLg)
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(tab.titleRes),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                NetPulseTab.Live -> LivePulseScreen(
                    snapshot = liveSnapshot,
                    todayUsage = todayUsage,
                    isPremium = isPremium,
                    splitNotifications = splitNotifications,
                    onToggleMonitoring = {
                        if (liveSnapshot.isMonitoring) onStopMonitoring() else onStartMonitoring()
                    },
                    onOpenBatterySettings = onOpenBatterySettings
                )

                NetPulseTab.History -> UsageHistoryScreen(
                    uiState = historyState,
                    onStartMonitoring = {
                        onStartMonitoring()
                        selectedTabIndex = NetPulseTab.Live.ordinal
                    },
                    onRetry = historyViewModel::retry
                )

                NetPulseTab.Settings -> SettingsScreen(
                    isPremium = isPremium,
                    darkTheme = darkTheme,
                    dynamicColor = dynamicColor,
                    splitNotifications = splitNotifications,
                    onBuyPremium = {
                        val launched = onBuyPremium()
                        if (!launched) {
                            scope.launch {
                                snackbarHostState.showSnackbar(billingUnavailableMsg)
                            }
                        }
                    },
                    onDarkThemeChange = onDarkThemeChange,
                    onDynamicColorChange = onDynamicColorChange,
                    onSplitNotificationsChange = onSplitNotificationsChange,
                    onOpenBatterySettings = onOpenBatterySettings
                )
            }
        }
    }
}
