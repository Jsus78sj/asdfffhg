package com.example.netpulse.ui.screens

import android.content.res.Configuration
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import com.example.netpulse.BuildConfig
import com.example.netpulse.R
import com.example.netpulse.ui.theme.NetPulseTheme
import com.example.netpulse.ui.theme.extendedColors
import com.example.netpulse.ui.theme.spacing

@Composable
fun SettingsScreen(
    isPremium: Boolean,
    darkTheme: Boolean,
    dynamicColor: Boolean,
    splitNotifications: Boolean,
    onBuyPremium: () -> Unit,
    onDarkThemeChange: (Boolean) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onSplitNotificationsChange: (Boolean) -> Unit,
    onOpenBatterySettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = MaterialTheme.spacing
    val scheme = MaterialTheme.colorScheme
    val ext = MaterialTheme.extendedColors

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.md, vertical = spacing.sm),
        verticalArrangement = Arrangement.spacedBy(spacing.md)
    ) {
        // Pro Banner Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            color = scheme.surfaceContainer,
            border = BorderStroke(spacing.hairline, ext.proAccent.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spacing.md),
                verticalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(spacing.badgeBox)
                                .clip(MaterialTheme.shapes.small)
                                .background(ext.proContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_crown),
                                contentDescription = null,
                                tint = ext.proAccent,
                                modifier = Modifier.size(spacing.iconMd)
                            )
                        }
                        Text(
                            text = stringResource(R.string.pro_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = scheme.onSurface
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = if (isPremium) scheme.primaryContainer else ext.proContainer
                    ) {
                        Text(
                            text = if (isPremium) {
                                stringResource(R.string.pro_badge_active)
                            } else {
                                stringResource(R.string.pro_badge_onetime)
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isPremium) scheme.onPrimaryContainer else ext.proAccent,
                            modifier = Modifier.padding(horizontal = spacing.sm, vertical = spacing.xxs)
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.pro_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant
                )

                Button(
                    onClick = onBuyPremium,
                    enabled = !isPremium,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = spacing.minTouchTarget)
                ) {
                    Text(
                        text = if (isPremium) {
                            stringResource(R.string.pro_button_owned)
                        } else {
                            stringResource(R.string.pro_button_buy)
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // Appearance & Notification Settings Group
        Text(
            text = stringResource(R.string.settings_section_preferences),
            style = MaterialTheme.typography.titleSmall,
            color = scheme.onSurfaceVariant
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = scheme.surfaceContainer,
            border = BorderStroke(spacing.hairline, scheme.outlineVariant)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                AccessibleToggleRow(
                    title = stringResource(R.string.setting_dark_theme),
                    subtitle = if (isPremium) {
                        stringResource(R.string.setting_dark_theme_desc)
                    } else {
                        stringResource(R.string.setting_pro_locked)
                    },
                    checked = darkTheme,
                    enabled = isPremium,
                    showLock = !isPremium,
                    onCheckedChange = onDarkThemeChange
                )

                HorizontalDivider(color = scheme.outlineVariant)

                AccessibleToggleRow(
                    title = stringResource(R.string.setting_split_notif),
                    subtitle = if (isPremium) {
                        stringResource(R.string.setting_split_notif_desc)
                    } else {
                        stringResource(R.string.setting_pro_locked)
                    },
                    checked = splitNotifications,
                    enabled = isPremium,
                    showLock = !isPremium,
                    onCheckedChange = onSplitNotificationsChange
                )

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    HorizontalDivider(color = scheme.outlineVariant)
                    AccessibleToggleRow(
                        title = stringResource(R.string.setting_dynamic_color),
                        subtitle = stringResource(R.string.setting_dynamic_color_desc),
                        checked = dynamicColor,
                        enabled = true,
                        showLock = false,
                        onCheckedChange = onDynamicColorChange
                    )
                }
            }
        }

        // Background Reliability Group
        Text(
            text = stringResource(R.string.settings_section_system),
            style = MaterialTheme.typography.titleSmall,
            color = scheme.onSurfaceVariant
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.large)
                .clickable(onClick = onOpenBatterySettings),
            shape = MaterialTheme.shapes.large,
            color = scheme.surfaceContainer,
            border = BorderStroke(spacing.hairline, scheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = spacing.minRowHeight)
                    .padding(spacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                Box(
                    modifier = Modifier
                        .size(spacing.badgeBox)
                        .clip(MaterialTheme.shapes.small)
                        .background(scheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_battery_bolt),
                        contentDescription = null,
                        tint = scheme.onPrimaryContainer,
                        modifier = Modifier.size(spacing.iconMd)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(spacing.xxs)
                ) {
                    Text(
                        text = stringResource(R.string.battery_settings_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = scheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.battery_settings_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_end),
                    contentDescription = null,
                    tint = scheme.onSurfaceVariant,
                    modifier = Modifier.size(spacing.iconMd)
                )
            }
        }

        Text(
            text = stringResource(R.string.app_version_footer, BuildConfig.VERSION_NAME),
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurfaceVariant,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(vertical = spacing.xs)
        )
    }
}

@Composable
private fun AccessibleToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    showLock: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val spacing = MaterialTheme.spacing
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = spacing.minRowHeight)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange
            )
            .padding(horizontal = spacing.md, vertical = spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.sm)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(spacing.xxs)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (enabled) scheme.onSurface else scheme.onSurfaceVariant
                )
                if (showLock) {
                    Icon(
                        painter = painterResource(R.drawable.ic_lock),
                        contentDescription = stringResource(R.string.a11y_locked_pro),
                        tint = scheme.onSurfaceVariant,
                        modifier = Modifier.size(spacing.iconSm)
                    )
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.size(spacing.xs))
        Switch(
            checked = checked,
            onCheckedChange = null, // Handled by whole-row toggleable for >=56dp target
            enabled = enabled
        )
    }
}

@Preview(name = "Settings Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Preview(name = "Settings Light", showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    NetPulseTheme(darkTheme = true) {
        SettingsScreen(
            isPremium = false,
            darkTheme = true,
            dynamicColor = false,
            splitNotifications = false,
            onBuyPremium = {},
            onDarkThemeChange = {},
            onDynamicColorChange = {},
            onSplitNotificationsChange = {},
            onOpenBatterySettings = {}
        )
    }
}
