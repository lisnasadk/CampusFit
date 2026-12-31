package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivityEntry
import com.example.data.DaySummary
import com.example.data.LocalDateHelper
import com.example.ui.CampusFitUiState
import com.example.ui.theme.CampusBorder
import com.example.ui.theme.CampusForest
import com.example.ui.theme.CampusForestMuted
import com.example.ui.theme.CampusLime
import com.example.ui.theme.CampusLimeText
import com.example.ui.theme.CampusLimeTint
import com.example.ui.theme.CampusSurface
import com.example.ui.theme.CampusSurfaceMuted
import com.example.ui.theme.CampusWaterAccent
import com.example.ui.theme.CampusWaterTint
import kotlin.math.max

@Composable
fun WeekScreen(
    uiState: CampusFitUiState,
    onSelectDay: (String) -> Unit,
    onDeleteActivity: (ActivityEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val isWeekEmpty = uiState.weeklyActiveMinutes == 0 && uiState.weeklyWaterMl == 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.week_title),
            style = MaterialTheme.typography.titleMedium,
            color = CampusForestMuted,
        )

        WeeklySummaryCard(
            weeklyActiveMinutes = uiState.weeklyActiveMinutes,
            weeklyWaterMl = uiState.weeklyWaterMl,
            daysGoalMet = uiState.daysGoalMet,
            dailyGoalMinutes = uiState.dailyGoalMinutes,
        )

        WeeklyBarChartCard(
            days = uiState.weekDays,
            selectedDateKey = uiState.selectedWeekDateKey,
            goalMinutes = uiState.dailyGoalMinutes,
            isWeekEmpty = isWeekEmpty,
            onSelectDay = onSelectDay,
        )

        uiState.selectedDaySummary?.let { selectedDay ->
            SelectedDayDetailCard(
                day = selectedDay,
                onDeleteActivity = onDeleteActivity,
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun WeeklySummaryCard(
    weeklyActiveMinutes: Int,
    weeklyWaterMl: Int,
    daysGoalMet: Int,
    dailyGoalMinutes: Int,
) {
    CampusCard {
        Text(
            text = stringResource(R.string.week_total_label),
            style = MaterialTheme.typography.labelLarge,
            color = CampusForestMuted,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = weeklyActiveMinutes.toString(),
                style = MaterialTheme.typography.displayLarge,
                color = CampusForest,
                modifier = Modifier.testTag("week_total_minutes"),
            )
            Text(
                text = stringResource(R.string.today_unit_min),
                style = MaterialTheme.typography.titleLarge,
                color = CampusForestMuted,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (daysGoalMet > 0) CampusLimeTint else CampusSurfaceMuted,
            ) {
                Text(
                    text = stringResource(R.string.week_goal_days, daysGoalMet, dailyGoalMinutes),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (daysGoalMet > 0) CampusLimeText else CampusForestMuted,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = CampusWaterTint,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WaterDrop,
                        contentDescription = null,
                        tint = CampusWaterAccent,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "$weeklyWaterMl ${stringResource(R.string.today_unit_ml)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = CampusWaterAccent,
                    )
                }
            }
        }
    }
}

@Composable
private fun WeeklyBarChartCard(
    days: List<DaySummary>,
    selectedDateKey: String,
    goalMinutes: Int,
    isWeekEmpty: Boolean,
    onSelectDay: (String) -> Unit,
) {
    val maxMinutes = max(days.maxOfOrNull { it.activeMinutes } ?: 0, goalMinutes).coerceAtLeast(1)

    CampusCard(contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 20.dp)) {
        Text(
            text = stringResource(R.string.week_chart_title),
            style = MaterialTheme.typography.titleLarge,
            color = CampusForest,
            modifier = Modifier.padding(horizontal = 8.dp),
        )

        if (isWeekEmpty) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CampusSurfaceMuted,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .testTag("week_empty_banner"),
            ) {
                Text(
                    text = stringResource(R.string.week_empty_banner),
                    style = MaterialTheme.typography.bodyMedium,
                    color = CampusForestMuted,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            days.forEach { day ->
                val isSelected = day.date == selectedDateKey
                val fraction = (day.activeMinutes.toFloat() / maxMinutes.toFloat()).coerceIn(0f, 1f)
                val barHeight = if (day.activeMinutes == 0) 6.dp else maxOf(14f, fraction * 132f).dp
                val shortDay = LocalDateHelper.formatShortDayOfWeek(day.date)
                val dayNum = LocalDateHelper.formatDayOfMonth(day.date)
                val fullDate = LocalDateHelper.formatLongDate(day.date)
                val selectedSuffix = if (isSelected) stringResource(R.string.week_day_selected_suffix) else ""
                val accessibilityText = stringResource(
                    R.string.week_day_summary_cd,
                    fullDate,
                    day.activeMinutes,
                    day.waterMl,
                    selectedSuffix,
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSelected) CampusLimeTint else CampusSurface)
                        .border(
                            width = if (isSelected) 1.5.dp else 0.dp,
                            color = if (isSelected) CampusForest else CampusSurface,
                            shape = RoundedCornerShape(14.dp),
                        )
                        .clickable(
                            role = Role.Button,
                            onClick = { onSelectDay(day.date) },
                        )
                        .padding(vertical = 8.dp, horizontal = 2.dp)
                        .semantics(mergeDescendants = true) {
                            contentDescription = accessibilityText
                            selected = isSelected
                        }
                        .testTag("week_bar_${day.date}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = day.activeMinutes.toString(),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (isSelected || day.activeMinutes > 0) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (day.activeMinutes > 0) CampusForest else CampusForestMuted,
                        maxLines = 1,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .height(136.dp)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.58f)
                                .height(barHeight)
                                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                                .background(
                                    when {
                                        day.activeMinutes == 0 -> CampusBorder
                                        day.isToday || isSelected -> CampusLime
                                        else -> CampusForest
                                    },
                                ),
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = shortDay,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (day.isToday || isSelected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (day.isToday || isSelected) CampusForest else CampusForestMuted,
                        maxLines = 1,
                    )
                    Text(
                        text = dayNum,
                        style = MaterialTheme.typography.labelSmall,
                        color = CampusForestMuted,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectedDayDetailCard(
    day: DaySummary,
    onDeleteActivity: (ActivityEntry) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("week_selected_day_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CampusCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = LocalDateHelper.formatFullDate(day.date),
                            style = MaterialTheme.typography.titleLarge,
                            color = CampusForest,
                        )
                        if (day.isToday) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = CampusLime,
                            ) {
                                Text(
                                    text = stringResource(R.string.week_day_today_badge),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = CampusForest,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }
                    }
                    Text(
                        text = stringResource(R.string.week_day_water, day.waterMl),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CampusForestMuted,
                        modifier = Modifier.testTag("week_selected_day_water"),
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = day.activeMinutes.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        color = CampusForest,
                        modifier = Modifier.testTag("week_selected_day_minutes"),
                    )
                    Text(
                        text = stringResource(R.string.today_unit_min),
                        style = MaterialTheme.typography.labelSmall,
                        color = CampusForestMuted,
                    )
                }
            }

            if (day.entries.isEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CampusSurfaceMuted,
                    border = BorderStroke(1.dp, CampusBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(R.string.week_day_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CampusForestMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 16.dp, horizontal = 12.dp),
                    )
                }
            }
        }

        if (day.entries.isNotEmpty()) {
            day.entries.forEach { entry ->
                ActivityEntryRow(
                    entry = entry,
                    onDelete = onDeleteActivity,
                )
            }
        }
    }
}
