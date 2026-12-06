package com.example.netpulse.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.netpulse.DailyUsage
import com.example.netpulse.R
import com.example.netpulse.UsageRepository
import com.example.netpulse.ui.components.EmptyUsageCard
import com.example.netpulse.ui.components.ErrorUsageCard
import com.example.netpulse.ui.components.LoadingChartSkeleton
import com.example.netpulse.ui.components.UsageChart
import com.example.netpulse.ui.format.formatBytes
import com.example.netpulse.ui.format.formatDisplayDate
import com.example.netpulse.ui.theme.NetPulseTheme
import com.example.netpulse.ui.theme.extendedColors
import com.example.netpulse.ui.theme.spacing
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn

sealed interface UsageHistoryUiState {
    data object Loading : UsageHistoryUiState
    data object Empty : UsageHistoryUiState
    data class Error(val message: String) : UsageHistoryUiState
    data class Content(
        val days: List<DailyUsage>,
        val totalBytes: Long,
        val peakDayBytes: Long
    ) : UsageHistoryUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class UsageHistoryViewModel(
    private val repository: UsageRepository
) : ViewModel() {

    private val retryTrigger = MutableStateFlow(0)

    val uiState: StateFlow<UsageHistoryUiState> = retryTrigger
        .flatMapLatest {
            repository.observeLast30Days()
                .map { days ->
                    if (days.isEmpty()) {
                        UsageHistoryUiState.Empty
                    } else {
                        val total = days.sumOf { it.receivedBytes + it.transmittedBytes }
                        val peak = days.maxOf { it.receivedBytes + it.transmittedBytes }
                        UsageHistoryUiState.Content(
                            days = days,
                            totalBytes = total,
                            peakDayBytes = peak
                        )
                    }
                }
                .onStart { emit(UsageHistoryUiState.Loading) }
                .catch { emit(UsageHistoryUiState.Error(it.message ?: "")) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UsageHistoryUiState.Loading
        )

    fun retry() {
        retryTrigger.value += 1
    }
}

@Composable
fun UsageHistoryScreen(
    uiState: UsageHistoryUiState,
    onStartMonitoring: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = MaterialTheme.spacing
    val scheme = MaterialTheme.colorScheme
    val ext = MaterialTheme.extendedColors
    val todayLabel = stringResource(R.string.label_today)

    when (uiState) {
        is UsageHistoryUiState.Loading -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(horizontal = spacing.md, vertical = spacing.sm),
                verticalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = scheme.surfaceContainer,
                    border = BorderStroke(spacing.hairline, scheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(spacing.md),
                        verticalArrangement = Arrangement.spacedBy(spacing.sm)
                    ) {
                        Text(
                            text = stringResource(R.string.history_chart_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = scheme.onSurface
                        )
                        LoadingChartSkeleton()
                    }
                }
            }
        }

        is UsageHistoryUiState.Empty -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(horizontal = spacing.md, vertical = spacing.md)
            ) {
                EmptyUsageCard(onStartMonitoring = onStartMonitoring)
            }
        }

        is UsageHistoryUiState.Error -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(horizontal = spacing.md, vertical = spacing.md)
            ) {
                ErrorUsageCard(onRetry = onRetry)
            }
        }

        is UsageHistoryUiState.Content -> {
            val reversedDays = uiState.days.asReversed()
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = spacing.md, vertical = spacing.sm),
                verticalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                item(key = "kpi_row", contentType = "kpi") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                    ) {
                        SummaryStatCard(
                            label = stringResource(R.string.history_total_30d),
                            value = formatBytes(uiState.totalBytes),
                            accentColor = scheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryStatCard(
                            label = stringResource(R.string.history_peak_day),
                            value = formatBytes(uiState.peakDayBytes),
                            accentColor = ext.download,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item(key = "chart_card", contentType = "chart") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = scheme.surfaceContainer,
                        border = BorderStroke(spacing.hairline, scheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(spacing.md),
                            verticalArrangement = Arrangement.spacedBy(spacing.sm)
                        ) {
                            Text(
                                text = stringResource(R.string.history_chart_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = scheme.onSurface
                            )
                            UsageChart(items = uiState.days)
                        }
                    }
                }

                item(key = "daily_header", contentType = "header") {
                    Text(
                        text = stringResource(R.string.history_daily_breakdown),
                        style = MaterialTheme.typography.titleSmall,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = spacing.xs)
                    )
                }

                items(
                    items = reversedDays,
                    key = { it.date },
                    contentType = { "day_row" }
                ) { day ->
                    DailyUsageRow(
                        dateLabel = formatDisplayDate(day.date, todayLabel),
                        downloadText = formatBytes(day.receivedBytes),
                        uploadText = formatBytes(day.transmittedBytes),
                        totalText = formatBytes(day.receivedBytes + day.transmittedBytes)
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryStatCard(
    label: String,
    value: String,
    accentColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    val spacing = MaterialTheme.spacing
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(spacing.hairline, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.xxs)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = accentColor
            )
        }
    }
}

@Composable
private fun DailyUsageRow(
    dateLabel: String,
    downloadText: String,
    uploadText: String,
    totalText: String
) {
    val spacing = MaterialTheme.spacing
    val scheme = MaterialTheme.colorScheme
    val ext = MaterialTheme.extendedColors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = scheme.surfaceContainerLow,
        border = BorderStroke(spacing.hairline, scheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.md, vertical = spacing.sm),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = scheme.onSurface
                )
                Text(
                    text = totalText,
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "↓ $downloadText",
                    style = MaterialTheme.typography.labelMedium,
                    color = ext.download
                )
                Text(
                    text = "↑ $uploadText",
                    style = MaterialTheme.typography.labelMedium,
                    color = ext.upload
                )
            }
        }
    }
}

@Preview(name = "History Content Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Preview(name = "History Content Light", showBackground = true)
@Composable
private fun UsageHistoryPreview() {
    val sample = listOf(
        DailyUsage("2026-12-03", 1_500_000_000L, 320_000_000L),
        DailyUsage("2026-12-04", 2_750_000_000L, 540_000_000L),
        DailyUsage("2026-12-05", 3_900_000_000L, 810_000_000L),
        DailyUsage("2026-12-06", 2_100_000_000L, 480_000_000L)
    )
    NetPulseTheme(darkTheme = true) {
        UsageHistoryScreen(
            uiState = UsageHistoryUiState.Content(
                days = sample,
                totalBytes = sample.sumOf { it.receivedBytes + it.transmittedBytes },
                peakDayBytes = 4_710_000_000L
            ),
            onStartMonitoring = {},
            onRetry = {}
        )
    }
}
