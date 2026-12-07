package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.AquaDroidEntity
import com.example.i18n.LocalAppStrings
import com.example.i18n.localizedName
import com.example.ui.components.AeroGlassCard
import com.example.ui.components.ExpressiveSpringButton
import com.example.ui.theme.AeroCyan
import com.example.ui.theme.AeroCyanBright
import com.example.ui.theme.AeroCyanDeep
import com.example.ui.theme.AeroMint
import com.example.ui.theme.AeroSolarAmber
import java.text.DateFormatSymbols
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AeroCalendarSheetContent(
    currentWorldTimeMs: Long,
    activeDroid: AquaDroidEntity?,
    hapticsEnabled: Boolean,
    onApplyWorldTime: (Long) -> Unit,
    onResetToRealTime: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val initialCal = remember(currentWorldTimeMs) {
        Calendar.getInstance().apply { timeInMillis = currentWorldTimeMs }
    }

    var year by remember(currentWorldTimeMs) { mutableIntStateOf(initialCal.get(Calendar.YEAR)) }
    var month by remember(currentWorldTimeMs) { mutableIntStateOf(initialCal.get(Calendar.MONTH)) } // 0..11
    var day by remember(currentWorldTimeMs) { mutableIntStateOf(initialCal.get(Calendar.DAY_OF_MONTH)) }
    var hour by remember(currentWorldTimeMs) { mutableIntStateOf(initialCal.get(Calendar.HOUR_OF_DAY)) }
    var minute by remember(currentWorldTimeMs) { mutableIntStateOf(initialCal.get(Calendar.MINUTE)) }

    val draftCal = remember(year, month, day, hour, minute) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
            val maxD = getActualMaximum(Calendar.DAY_OF_MONTH)
            set(Calendar.DAY_OF_MONTH, day.coerceIn(1, maxD))
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
        }
    }
    val maxDayInMonth = draftCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val clampedDay = day.coerceIn(1, maxDayInMonth)
    val monthNames = remember(strings.language) {
        DateFormatSymbols(Locale(strings.language.code)).shortMonths
    }
    val monthName = monthNames.getOrNull(month)?.replaceFirstChar { it.uppercase() } ?: "${month + 1}"

    fun applyQuickDelta(deltaMs: Long) {
        val nextCal = Calendar.getInstance().apply { timeInMillis = draftCal.timeInMillis + deltaMs }
        year = nextCal.get(Calendar.YEAR)
        month = nextCal.get(Calendar.MONTH)
        day = nextCal.get(Calendar.DAY_OF_MONTH)
        hour = nextCal.get(Calendar.HOUR_OF_DAY)
        minute = nextCal.get(Calendar.MINUTE)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(strings.calendarTitle, style = MaterialTheme.typography.headlineSmall)
        Text(
            strings.calendarSubtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Analog Aero Clock + Digital Time & Active Growth Info
        AeroGlassCard(
            accentGlow = if (hour in 6..18) AeroCyan else Color(0xFF6C5CE7),
            contentPadding = PaddingValues(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                AeroAnalogClockFace(
                    hour = hour,
                    minute = minute,
                    modifier = Modifier.size(84.dp)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = String.format(Locale.US, "%02d %s %d · %02d:%02d", clampedDay, monthName, year, hour, minute),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (activeDroid != null) {
                        Text(
                            text = "${activeDroid.name}: ${activeDroid.growthStage.localizedName(strings.language)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = "${strings.growthRuleEgg} · ${strings.growthRuleBaby}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Quick Time-Travel Growth & Neglect Chips
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                AssistChip(
                    onClick = { applyQuickDelta(5 * 60_000L) },
                    leadingIcon = { Icon(Icons.Rounded.FastForward, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(strings.jump5MinLabel) },
                    modifier = Modifier.testTag("calendar_jump_5m")
                )
            }
            item {
                AssistChip(
                    onClick = { applyQuickDelta(60 * 60_000L) },
                    leadingIcon = { Icon(Icons.Rounded.FastForward, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(strings.jump1HourLabel) },
                    modifier = Modifier.testTag("calendar_jump_1h")
                )
            }
            item {
                AssistChip(
                    onClick = { applyQuickDelta(4 * 3_600_000L) },
                    leadingIcon = { Icon(Icons.Rounded.FastForward, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("+4h") },
                    modifier = Modifier.testTag("calendar_jump_4h")
                )
            }
            item {
                AssistChip(
                    onClick = { applyQuickDelta(24 * 3_600_000L) },
                    leadingIcon = { Icon(Icons.Rounded.FastForward, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(strings.jump1DayLabel) },
                    modifier = Modifier.testTag("calendar_jump_1d")
                )
            }
            item {
                AssistChip(
                    onClick = { applyQuickDelta(5 * 24 * 3_600_000L) },
                    leadingIcon = { Icon(Icons.Rounded.FastForward, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("+5d") },
                    modifier = Modifier.testTag("calendar_jump_5d")
                )
            }
            item {
                AssistChip(
                    onClick = { applyQuickDelta(15 * 24 * 3_600_000L) },
                    leadingIcon = { Icon(Icons.Rounded.FastForward, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("+15d") },
                    modifier = Modifier.testTag("calendar_jump_15d")
                )
            }
        }

        // Year & Month Steppers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TimeStepperCard(
                label = strings.yearLabel,
                valueText = year.toString(),
                onMinus = { year = (year - 1).coerceAtLeast(2020) },
                onPlus = { year = (year + 1).coerceAtMost(2099) },
                testTagPrefix = "cal_year",
                modifier = Modifier.weight(1f)
            )
            TimeStepperCard(
                label = strings.monthLabel,
                valueText = monthName,
                onMinus = {
                    if (month == 0) {
                        month = 11
                        year = (year - 1).coerceAtLeast(2020)
                    } else month -= 1
                },
                onPlus = {
                    if (month == 11) {
                        month = 0
                        year = (year + 1).coerceAtMost(2099)
                    } else month += 1
                },
                testTagPrefix = "cal_month",
                modifier = Modifier.weight(1f)
            )
        }

        // Creative Monthly Day Grid (tap any day!)
        AeroGlassCard(contentPadding = PaddingValues(10.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "${strings.dayLabel}: $clampedDay $monthName $year",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                val daysList = (1..maxDayInMonth).toList()
                val rows = daysList.chunked(7)
                rows.forEach { week ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        week.forEach { d ->
                            val isSelected = d == clampedDay
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isSelected) AeroCyanDeep else Color.White.copy(alpha = 0.4f)
                                    )
                                    .border(
                                        1.dp,
                                        if (isSelected) Color.White else Color.White.copy(alpha = 0.6f),
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { day = d }
                                    .testTag("cal_day_$d"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$d",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) Color.White else Color(0xFF072238),
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        repeat(7 - week.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Hour & Minute Steppers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TimeStepperCard(
                label = strings.hourLabel,
                valueText = String.format(Locale.US, "%02d", hour),
                onMinus = { hour = (hour + 23) % 24 },
                onPlus = { hour = (hour + 1) % 24 },
                testTagPrefix = "cal_hour",
                modifier = Modifier.weight(1f)
            )
            TimeStepperCard(
                label = strings.minuteLabel,
                valueText = String.format(Locale.US, "%02d", minute),
                onMinus = { minute = (minute + 55) % 60 },
                onPlus = { minute = (minute + 5) % 60 },
                testTagPrefix = "cal_min",
                modifier = Modifier.weight(1f)
            )
        }

        // Growth Stages Timeline Legend
        AeroGlassCard(
            accentGlow = AeroMint,
            contentPadding = PaddingValues(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AeroMint)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(strings.growthRuleEgg, style = MaterialTheme.typography.labelSmall)
                    Text(strings.growthRuleBaby, style = MaterialTheme.typography.labelSmall)
                    Text(strings.growthRuleChild, style = MaterialTheme.typography.labelSmall)
                    Text(strings.growthRuleTeen, style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ExpressiveSpringButton(
                text = strings.syncRealTimeButton,
                icon = Icons.Rounded.Restore,
                onClick = {
                    onResetToRealTime()
                    onDismiss()
                },
                containerColor = AeroCyan,
                hapticsEnabled = hapticsEnabled,
                testTag = "calendar_sync_real_button",
                modifier = Modifier.weight(0.9f)
            )
            ExpressiveSpringButton(
                text = strings.applyTimeButton,
                icon = Icons.Rounded.Schedule,
                onClick = {
                    onApplyWorldTime(draftCal.timeInMillis)
                    onDismiss()
                },
                containerColor = AeroMint,
                hapticsEnabled = hapticsEnabled,
                testTag = "calendar_apply_button",
                modifier = Modifier.weight(1.2f)
            )
        }
    }
}

@Composable
private fun TimeStepperCard(
    label: String,
    valueText: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    testTagPrefix: String,
    modifier: Modifier = Modifier
) {
    AeroGlassCard(contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp), modifier = modifier) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onMinus, modifier = Modifier.testTag("${testTagPrefix}_minus")) {
                    Icon(Icons.Rounded.Remove, contentDescription = "-")
                }
                Text(valueText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                IconButton(onClick = onPlus, modifier = Modifier.testTag("${testTagPrefix}_plus")) {
                    Icon(Icons.Rounded.Add, contentDescription = "+")
                }
            }
        }
    }
}

@Composable
private fun AeroAnalogClockFace(
    hour: Int,
    minute: Int,
    modifier: Modifier = Modifier
) {
    val isDaytime = hour in 6..18
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension / 2f - 4f

        drawCircle(
            brush = Brush.radialGradient(
                if (isDaytime) listOf(Color.White, AeroCyanBright.copy(alpha = 0.55f))
                else listOf(Color(0xFF1A3A63), Color(0xFF0A1D38))
            ),
            radius = r,
            center = Offset(cx, cy)
        )
        drawCircle(Color.White.copy(alpha = 0.85f), r, Offset(cx, cy), style = Stroke(3f))

        // Sun or Moon badge
        drawCircle(
            color = if (isDaytime) AeroSolarAmber else Color(0xFFFFEA9F),
            radius = r * 0.16f,
            center = Offset(cx, cy - r * 0.45f)
        )

        // Hour hand
        val hourAngle = (((hour % 12) + minute / 60f) / 12f) * 2f * PI.toFloat() - PI.toFloat() / 2f
        drawLine(
            color = if (isDaytime) AeroCyanDeep else Color.White,
            start = Offset(cx, cy),
            end = Offset(cx + cos(hourAngle) * r * 0.48f, cy + sin(hourAngle) * r * 0.48f),
            strokeWidth = 5f,
            cap = StrokeCap.Round
        )
        // Minute hand
        val minAngle = (minute / 60f) * 2f * PI.toFloat() - PI.toFloat() / 2f
        drawLine(
            color = AeroMint,
            start = Offset(cx, cy),
            end = Offset(cx + cos(minAngle) * r * 0.74f, cy + sin(minAngle) * r * 0.74f),
            strokeWidth = 3.5f,
            cap = StrokeCap.Round
        )
        drawCircle(Color.White, 4.5f, Offset(cx, cy))
    }
}
