package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivityType
import com.example.data.MinutesError
import com.example.ui.theme.CampusBorder
import com.example.ui.theme.CampusError
import com.example.ui.theme.CampusForest
import com.example.ui.theme.CampusForestMuted
import com.example.ui.theme.CampusLime
import com.example.ui.theme.CampusSurface
import com.example.ui.theme.CampusSurfaceMuted

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LogActivitySheet(
    onDismiss: () -> Unit,
    onSave: (ActivityType, String) -> MinutesError?,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedType by rememberSaveable { mutableStateOf(ActivityType.WALKING) }
    var minutesText by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<MinutesError?>(null) }

    val submit: () -> Unit = {
        val validationError = onSave(selectedType, minutesText)
        error = validationError
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CampusSurface,
        contentColor = CampusForest,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.log_sheet_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = CampusForest,
                    )
                    Text(
                        text = stringResource(R.string.log_sheet_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CampusForestMuted,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_log_sheet_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close_sheet),
                        tint = CampusForestMuted,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.log_sheet_type_label),
                    style = MaterialTheme.typography.titleSmall,
                    color = CampusForest,
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ActivityType.entries.forEach { type ->
                        val isSelected = selectedType == type
                        Surface(
                            onClick = { selectedType = type },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) CampusLime else CampusSurfaceMuted,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) CampusForest else CampusBorder,
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .semantics { selected = isSelected }
                                .testTag("activity_type_${type.storageKey}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = type.icon(),
                                    contentDescription = null,
                                    tint = CampusForest,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = stringResource(type.labelRes),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CampusForest,
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = minutesText,
                onValueChange = { updated ->
                    minutesText = updated
                    if (error != null) error = null
                },
                label = { Text(stringResource(R.string.log_sheet_minutes_label)) },
                placeholder = { Text(stringResource(R.string.log_sheet_minutes_hint)) },
                isError = error != null,
                supportingText = {
                    error?.let { err ->
                        Text(
                            text = stringResource(err.toMessageRes(isGoal = false)),
                            color = CampusError,
                            modifier = Modifier.testTag("minutes_error_text"),
                        )
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CampusForest,
                    unfocusedBorderColor = CampusBorder,
                    focusedLabelColor = CampusForest,
                    unfocusedLabelColor = CampusForestMuted,
                    cursorColor = CampusForest,
                    errorBorderColor = CampusError,
                    errorLabelColor = CampusError,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("minutes_input"),
            )

            Button(
                onClick = submit,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CampusLime,
                    contentColor = CampusForest,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_activity_button"),
            ) {
                Text(
                    text = stringResource(R.string.action_save),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@Composable
fun EditGoalDialog(
    currentGoalMinutes: Int,
    onDismiss: () -> Unit,
    onSave: (String) -> MinutesError?,
) {
    var goalText by rememberSaveable(currentGoalMinutes) { mutableStateOf(currentGoalMinutes.toString()) }
    var error by rememberSaveable { mutableStateOf<MinutesError?>(null) }

    val submit: () -> Unit = {
        val validationError = onSave(goalText)
        error = validationError
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CampusSurface,
        titleContentColor = CampusForest,
        textContentColor = CampusForest,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = stringResource(R.string.edit_goal_title),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            OutlinedTextField(
                value = goalText,
                onValueChange = { updated ->
                    goalText = updated
                    if (error != null) error = null
                },
                label = { Text(stringResource(R.string.edit_goal_label)) },
                placeholder = { Text(stringResource(R.string.edit_goal_hint)) },
                isError = error != null,
                supportingText = {
                    error?.let { err ->
                        Text(
                            text = stringResource(err.toMessageRes(isGoal = true)),
                            color = CampusError,
                            modifier = Modifier.testTag("goal_error_text"),
                        )
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CampusForest,
                    unfocusedBorderColor = CampusBorder,
                    focusedLabelColor = CampusForest,
                    unfocusedLabelColor = CampusForestMuted,
                    cursorColor = CampusForest,
                    errorBorderColor = CampusError,
                    errorLabelColor = CampusError,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("goal_input"),
            )
        },
        confirmButton = {
            Button(
                onClick = submit,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CampusLime,
                    contentColor = CampusForest,
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("save_goal_button"),
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("cancel_goal_button"),
            ) {
                Text(
                    text = stringResource(R.string.action_cancel),
                    color = CampusForestMuted,
                )
            }
        },
    )
}

@Composable
fun ClearAllDialog(
    onDismiss: () -> Unit,
    onConfirmClear: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CampusSurface,
        titleContentColor = CampusForest,
        textContentColor = CampusForestMuted,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = stringResource(R.string.clear_all_title),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Text(
                text = stringResource(R.string.clear_all_message),
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmClear,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CampusError,
                    contentColor = CampusSurface,
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("confirm_clear_all_button"),
            ) {
                Text(stringResource(R.string.action_clear_all))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("cancel_clear_all_button"),
            ) {
                Text(
                    text = stringResource(R.string.action_cancel),
                    color = CampusForest,
                )
            }
        },
    )
}
