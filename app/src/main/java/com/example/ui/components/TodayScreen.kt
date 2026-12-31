package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivityEntry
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

@Composable
fun TodayScreen(
    uiState: CampusFitUiState,
    onOpenLogSheet: () -> Unit,
    onOpenEditGoal: () -> Unit,
    onAddWater: () -> Unit,
    onUndoWater: () -> Unit,
    onDeleteActivity: (ActivityEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val dateLabel = LocalDateHelper.formatLongDate(uiState.currentDateKey)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = dateLabel,
            style = MaterialTheme.typography.titleMedium,
            color = CampusForestMuted,
            modifier = Modifier.testTag("today_date_label"),
        )

        ActiveMinutesCard(
            activeMinutes = uiState.todayActiveMinutes,
            goalMinutes = uiState.dailyGoalMinutes,
            onEditGoal = onOpenEditGoal,
            onLogActivity = onOpenLogSheet,
        )

        WaterCard(
            waterMl = uiState.todayWaterMl,
            waterCount = uiState.todayWaterCount,
            onAddWater = onAddWater,
            onUndoWater = onUndoWater,
        )

        TodayEntriesSection(
            entries = uiState.todayEntries,
            onDeleteActivity = onDeleteActivity,
        )

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun ActiveMinutesCard(
    activeMinutes: Int,
    goalMinutes: Int,
    onEditGoal: () -> Unit,
    onLogActivity: () -> Unit,
) {
    val rawProgress = if (goalMinutes > 0) activeMinutes.toFloat() / goalMinutes.toFloat() else 0f
    val cappedTarget = rawProgress.coerceIn(0f, 1f)
    val animatedSweep by animateFloatAsState(
        targetValue = cappedTarget * 360f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "active_ring_sweep",
    )
    val ringDescription = stringResource(R.string.cd_progress_ring, activeMinutes, goalMinutes)
    val goalMet = activeMinutes >= goalMinutes
    val overBy = activeMinutes - goalMinutes
    val remaining = (goalMinutes - activeMinutes).coerceAtLeast(0)

    CampusCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.today_active_minutes_label),
                style = MaterialTheme.typography.titleLarge,
                color = CampusForest,
            )
            TextButton(
                onClick = onEditGoal,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("edit_goal_button")
                    .semantics { contentDescription = "Edit daily active minutes goal" },
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = null,
                    tint = CampusForest,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.today_edit_goal),
                    style = MaterialTheme.typography.labelLarge,
                    color = CampusForest,
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(196.dp)
                    .semantics { contentDescription = ringDescription }
                    .testTag("progress_ring"),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 18.dp.toPx()
                    val diameter = size.minDimension - strokeWidth
                    val topLeft = Offset(
                        (size.width - diameter) / 2f,
                        (size.height - diameter) / 2f,
                    )
                    val arcSize = Size(diameter, diameter)

                    drawArc(
                        color = CampusSurfaceMuted,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                    if (animatedSweep > 0f) {
                        drawArc(
                            color = CampusLime,
                            startAngle = -90f,
                            sweepAngle = animatedSweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = activeMinutes.toString(),
                        style = MaterialTheme.typography.displayLarge,
                        color = CampusForest,
                        modifier = Modifier.testTag("today_active_minutes_value"),
                    )
                    Text(
                        text = stringResource(R.string.today_unit_min),
                        style = MaterialTheme.typography.labelLarge,
                        color = CampusForestMuted,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.today_goal_of, goalMinutes),
                style = MaterialTheme.typography.bodyLarge,
                color = CampusForestMuted,
                modifier = Modifier.testTag("today_goal_label"),
            )

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (goalMet) CampusLimeTint else CampusSurfaceMuted,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (goalMet) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = CampusLimeText,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Text(
                        text = when {
                            overBy > 0 -> stringResource(R.string.today_goal_over, overBy)
                            goalMet -> stringResource(R.string.today_goal_met)
                            else -> stringResource(R.string.today_goal_remaining, remaining)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (goalMet) CampusLimeText else CampusForestMuted,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onLogActivity,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CampusLime,
                contentColor = CampusForest,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("log_activity_button"),
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.action_log_activity),
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Composable
private fun WaterCard(
    waterMl: Int,
    waterCount: Int,
    onAddWater: () -> Unit,
    onUndoWater: () -> Unit,
) {
    val drinksSubtitle = when (waterCount) {
        0 -> stringResource(R.string.water_drinks_count_zero)
        1 -> stringResource(R.string.water_drinks_count_one)
        else -> stringResource(R.string.water_drinks_count_many, waterCount)
    }

    CampusCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(CampusWaterTint),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.WaterDrop,
                    contentDescription = null,
                    tint = CampusWaterAccent,
                    modifier = Modifier.size(22.dp),
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.water_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = CampusForest,
                )
                Text(
                    text = drinksSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = CampusForestMuted,
                )
            }

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = waterMl.toString(),
                    style = MaterialTheme.typography.displayMedium,
                    color = CampusForest,
                    modifier = Modifier.testTag("today_water_value"),
                )
                Text(
                    text = stringResource(R.string.today_unit_ml),
                    style = MaterialTheme.typography.titleMedium,
                    color = CampusForestMuted,
                    modifier = Modifier.padding(bottom = 5.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Button(
                onClick = onAddWater,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CampusForest,
                    contentColor = CampusSurface,
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("water_add_button")
                    .semantics { contentDescription = "Add 250 milliliters of water" },
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.water_add_250),
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            OutlinedButton(
                onClick = onUndoWater,
                enabled = waterCount > 0,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CampusBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = CampusForest,
                    disabledContentColor = CampusForestMuted.copy(alpha = 0.45f),
                ),
                modifier = Modifier
                    .height(50.dp)
                    .testTag("water_undo_button")
                    .semantics { contentDescription = "Undo last water drink today" },
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Undo,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.action_undo),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun TodayEntriesSection(
    entries: List<ActivityEntry>,
    onDeleteActivity: (ActivityEntry) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.today_entries_title),
                style = MaterialTheme.typography.titleLarge,
                color = CampusForest,
            )
            if (entries.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = CampusSurfaceMuted,
                ) {
                    Text(
                        text = entries.size.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = CampusForest,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
        }

        if (entries.isEmpty()) {
            CampusCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                        .testTag("today_empty_state"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(R.string.today_entries_empty_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = CampusForest,
                    )
                    Text(
                        text = stringResource(R.string.today_entries_empty_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CampusForestMuted,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            entries.forEach { entry ->
                ActivityEntryRow(
                    entry = entry,
                    onDelete = onDeleteActivity,
                )
            }
        }
    }
}
