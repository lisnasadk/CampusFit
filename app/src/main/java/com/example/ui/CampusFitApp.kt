package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.ActivityEntry
import com.example.ui.components.ClearAllDialog
import com.example.ui.components.EditGoalDialog
import com.example.ui.components.LogActivitySheet
import com.example.ui.components.TodayScreen
import com.example.ui.components.WeekScreen
import com.example.ui.theme.CampusBackground
import com.example.ui.theme.CampusBorder
import com.example.ui.theme.CampusForest
import com.example.ui.theme.CampusForestMuted
import com.example.ui.theme.CampusLime
import com.example.ui.theme.CampusSurface
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampusFitApp(
    viewModel: CampusFitViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Refresh local calendar date whenever app resumes
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshCurrentDate()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Automatically refresh date at local midnight while the app stays open
    LaunchedEffect(uiState.currentDateKey) {
        while (true) {
            delay(viewModel.millisUntilNextMidnight())
            viewModel.refreshCurrentDate()
        }
    }

    val handleDeleteActivity: (ActivityEntry) -> Unit = { entry ->
        viewModel.deleteActivity(entry)
        val label = context.getString(entry.type.labelRes)
        val message = context.getString(R.string.snackbar_entry_deleted, label, entry.minutes)
        val undoLabel = context.getString(R.string.action_undo)
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = undoLabel,
                duration = SnackbarDuration.Short,
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.undoDeleteActivity()
            }
        }
    }

    val handleUndoWater: () -> Unit = {
        val undone = viewModel.undoLastWaterToday()
        if (undone) {
            val message = context.getString(R.string.snackbar_water_undone)
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(
                    message = message,
                    duration = SnackbarDuration.Short,
                )
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 840.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = CampusBackground,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                CenterAlignedTopAppBar(
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = CampusBackground,
                        titleContentColor = CampusForest,
                        actionIconContentColor = CampusForest,
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(CampusLime),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.headlineMedium,
                                color = CampusForest,
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { viewModel.openClearAllDialog() },
                            modifier = Modifier.testTag("clear_all_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteSweep,
                                contentDescription = stringResource(R.string.cd_clear_all),
                                tint = CampusForest,
                            )
                        }
                    },
                )
            },
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = CampusForest,
                        contentColor = CampusSurface,
                        actionColor = CampusLime,
                        shape = RoundedCornerShape(14.dp),
                    )
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = CampusSurface,
                        tonalElevation = 0.dp,
                    ) {
                        NavigationBarItem(
                            selected = uiState.selectedTab == CampusFitTab.TODAY,
                            onClick = { viewModel.selectTab(CampusFitTab.TODAY) },
                            icon = {
                                Icon(
                                    imageVector = if (uiState.selectedTab == CampusFitTab.TODAY) {
                                        Icons.Rounded.Today
                                    } else {
                                        Icons.Outlined.Today
                                    },
                                    contentDescription = null,
                                )
                            },
                            label = { Text(stringResource(R.string.nav_today)) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CampusForest,
                                selectedTextColor = CampusForest,
                                indicatorColor = CampusLime,
                                unselectedIconColor = CampusForestMuted,
                                unselectedTextColor = CampusForestMuted,
                            ),
                            modifier = Modifier.testTag("nav_today"),
                        )
                        NavigationBarItem(
                            selected = uiState.selectedTab == CampusFitTab.WEEK,
                            onClick = { viewModel.selectTab(CampusFitTab.WEEK) },
                            icon = {
                                Icon(
                                    imageVector = if (uiState.selectedTab == CampusFitTab.WEEK) {
                                        Icons.Rounded.BarChart
                                    } else {
                                        Icons.Outlined.BarChart
                                    },
                                    contentDescription = null,
                                )
                            },
                            label = { Text(stringResource(R.string.nav_week)) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CampusForest,
                                selectedTextColor = CampusForest,
                                indicatorColor = CampusLime,
                                unselectedIconColor = CampusForestMuted,
                                unselectedTextColor = CampusForestMuted,
                            ),
                            modifier = Modifier.testTag("nav_week"),
                        )
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = CampusSurface,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        NavigationRailItem(
                            selected = uiState.selectedTab == CampusFitTab.TODAY,
                            onClick = { viewModel.selectTab(CampusFitTab.TODAY) },
                            icon = {
                                Icon(
                                    imageVector = if (uiState.selectedTab == CampusFitTab.TODAY) {
                                        Icons.Rounded.Today
                                    } else {
                                        Icons.Outlined.Today
                                    },
                                    contentDescription = null,
                                )
                            },
                            label = { Text(stringResource(R.string.nav_today)) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = CampusForest,
                                selectedTextColor = CampusForest,
                                indicatorColor = CampusLime,
                                unselectedIconColor = CampusForestMuted,
                                unselectedTextColor = CampusForestMuted,
                            ),
                            modifier = Modifier.testTag("nav_today"),
                        )
                        NavigationRailItem(
                            selected = uiState.selectedTab == CampusFitTab.WEEK,
                            onClick = { viewModel.selectTab(CampusFitTab.WEEK) },
                            icon = {
                                Icon(
                                    imageVector = if (uiState.selectedTab == CampusFitTab.WEEK) {
                                        Icons.Rounded.BarChart
                                    } else {
                                        Icons.Outlined.BarChart
                                    },
                                    contentDescription = null,
                                )
                            },
                            label = { Text(stringResource(R.string.nav_week)) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = CampusForest,
                                selectedTextColor = CampusForest,
                                indicatorColor = CampusLime,
                                unselectedIconColor = CampusForestMuted,
                                unselectedTextColor = CampusForestMuted,
                            ),
                            modifier = Modifier.testTag("nav_week"),
                        )
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .widthIn(max = 600.dp),
                    ) {
                        when (uiState.selectedTab) {
                            CampusFitTab.TODAY -> TodayScreen(
                                uiState = uiState,
                                onOpenLogSheet = viewModel::openLogSheet,
                                onOpenEditGoal = viewModel::openEditGoalDialog,
                                onAddWater = viewModel::addWater,
                                onUndoWater = handleUndoWater,
                                onDeleteActivity = handleDeleteActivity,
                            )

                            CampusFitTab.WEEK -> WeekScreen(
                                uiState = uiState,
                                onSelectDay = viewModel::selectWeekDay,
                                onDeleteActivity = handleDeleteActivity,
                            )
                        }
                    }
                }
            }
        }
    }

    if (uiState.isLogSheetOpen) {
        LogActivitySheet(
            onDismiss = viewModel::closeLogSheet,
            onSave = viewModel::logActivity,
        )
    }

    if (uiState.isEditGoalOpen) {
        EditGoalDialog(
            currentGoalMinutes = uiState.dailyGoalMinutes,
            onDismiss = viewModel::closeEditGoalDialog,
            onSave = viewModel::saveDailyGoal,
        )
    }

    if (uiState.isClearAllDialogOpen) {
        ClearAllDialog(
            onDismiss = viewModel::closeClearAllDialog,
            onConfirmClear = {
                viewModel.clearAllEntries()
                val message = context.getString(R.string.snackbar_cleared_all)
                scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        message = message,
                        duration = SnackbarDuration.Short,
                    )
                }
            },
        )
    }
}
