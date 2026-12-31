package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.PedalBike
import androidx.compose.material.icons.rounded.SportsTennis
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivityEntry
import com.example.data.ActivityType
import com.example.data.LocalDateHelper
import com.example.data.MinutesError
import com.example.ui.theme.CampusBorder
import com.example.ui.theme.CampusForest
import com.example.ui.theme.CampusForestMuted
import com.example.ui.theme.CampusLimeTint
import com.example.ui.theme.CampusSurface

fun ActivityType.icon(): ImageVector = when (this) {
    ActivityType.WALKING -> Icons.AutoMirrored.Rounded.DirectionsWalk
    ActivityType.CYCLING -> Icons.Rounded.PedalBike
    ActivityType.BADMINTON -> Icons.Rounded.SportsTennis
    ActivityType.GYM -> Icons.Rounded.FitnessCenter
    ActivityType.OTHER -> Icons.Rounded.Bolt
}

fun MinutesError.toMessageRes(isGoal: Boolean = false): Int = when (this) {
    MinutesError.BLANK -> if (isGoal) R.string.error_goal_blank else R.string.error_minutes_blank
    MinutesError.NOT_WHOLE_NUMBER -> if (isGoal) R.string.error_goal_whole else R.string.error_minutes_whole
    MinutesError.OUT_OF_RANGE -> if (isGoal) R.string.error_goal_range else R.string.error_minutes_range
}

@Composable
fun CampusCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = CampusSurface,
        border = BorderStroke(1.dp, CampusBorder),
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content,
        )
    }
}

@Composable
fun ActivityEntryRow(
    entry: ActivityEntry,
    onDelete: (ActivityEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = stringResource(entry.type.labelRes)
    val timeLabel = LocalDateHelper.formatTime(entry.createdAtMillis)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("activity_row_${entry.type.storageKey}_${entry.minutes}"),
        shape = RoundedCornerShape(18.dp),
        color = CampusSurface,
        border = BorderStroke(1.dp, CampusBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(CampusLimeTint),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = entry.type.icon(),
                    contentDescription = null,
                    tint = CampusForest,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    color = CampusForest,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = timeLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = CampusForestMuted,
                    maxLines = 1,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${entry.minutes} ${stringResource(R.string.today_unit_min)}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CampusForest,
                )
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(
                    onClick = { onDelete(entry) },
                    modifier = Modifier.testTag("delete_activity_${entry.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(
                            R.string.cd_delete_entry,
                            label,
                            entry.minutes,
                        ),
                        tint = CampusForestMuted,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}
