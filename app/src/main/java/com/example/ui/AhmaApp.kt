package com.example.ui

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.AhmaThemeMode
import com.example.notification.DailyReminderScheduler
import com.example.ui.components.AhmaBottomBar
import com.example.ui.components.AhmaHeader
import com.example.ui.components.AhmaLockScreen
import com.example.ui.components.AhmaNavigationRail
import com.example.ui.components.BudgetSettingsBottomSheet
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.ManageWalletsBottomSheet
import com.example.ui.components.SaveToWishlistBottomSheet
import com.example.ui.components.SavingsGoalBottomSheet
import com.example.ui.components.SecuritySettingsBottomSheet
import com.example.ui.components.TransactionBottomSheet
import com.example.ui.components.WishlistFormBottomSheet
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.WishlistScreen
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Rose600
import com.example.ui.theme.Sky600
import com.example.ui.theme.Slate800

private enum class ToastStyle {
    SUCCESS,
    CELEBRATION,
    ERROR,
    NEUTRAL,
}

@Composable
fun AhmaApp(
    viewModel: AhmaViewModel,
    themeMode: AhmaThemeMode,
    onSelectTheme: (AhmaThemeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbarHostState = remember { SnackbarHostState() }
    var lastToastStyle by remember { mutableStateOf(ToastStyle.SUCCESS) }
    var confettiTrigger by remember { mutableIntStateOf(0) }

    val undoLabel = stringResource(R.string.cd_undo)
    val txDeletedMsg = stringResource(R.string.toast_tx_deleted)
    val wlDeletedMsg = stringResource(R.string.toast_wl_deleted)
    val notifDeniedMsg = stringResource(R.string.reminder_permission_denied)

    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                viewModel.onAppBackgrounded()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BackHandler(enabled = !uiState.isLocked && uiState.selectedTab != AhmaTab.HOME) {
        viewModel.selectTab(AhmaTab.HOME)
    }

    // Runtime notification permission launcher for Android 13+
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            viewModel.updateReminder(true, uiState.reminderHour, uiState.reminderMinute)
            DailyReminderScheduler.schedule(context, uiState.reminderHour, uiState.reminderMinute)
        } else {
            viewModel.updateReminder(false, uiState.reminderHour, uiState.reminderMinute)
            viewModel.showInfoError(notifDeniedMsg)
        }
    }

    // SAF launchers for zero-permission Backup JSON, Export CSV, and Restore JSON
    val backupJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            viewModel.writeBackupJson(context.contentResolver, uri)
        }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        if (uri != null) {
            viewModel.writeExportCsv(context.contentResolver, uri)
        }
    }

    val restoreJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            viewModel.restoreBackupJson(context.contentResolver, uri)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            snackbarHostState.currentSnackbarData?.dismiss()
            when (event) {
                is AhmaEvent.Message -> {
                    lastToastStyle = if (event.isError) ToastStyle.ERROR else ToastStyle.SUCCESS
                    snackbarHostState.showSnackbar(
                        message = event.text,
                        duration = SnackbarDuration.Short,
                    )
                }

                is AhmaEvent.WishlistAchieved -> {
                    lastToastStyle = ToastStyle.CELEBRATION
                    confettiTrigger += 1
                    snackbarHostState.showSnackbar(
                        message = event.addedMessage,
                        duration = SnackbarDuration.Short,
                    )
                }

                is AhmaEvent.TransactionDeleted -> {
                    lastToastStyle = ToastStyle.NEUTRAL
                    val result = snackbarHostState.showSnackbar(
                        message = txDeletedMsg,
                        actionLabel = undoLabel,
                        duration = SnackbarDuration.Short,
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.undoDeleteTransaction(event.deleted)
                    }
                }

                is AhmaEvent.WishlistDeleted -> {
                    lastToastStyle = ToastStyle.NEUTRAL
                    val result = snackbarHostState.showSnackbar(
                        message = wlDeletedMsg,
                        actionLabel = undoLabel,
                        duration = SnackbarDuration.Short,
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.undoDeleteWishlist(event.deleted)
                    }
                }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    AhmaHeader(
                        dateText = uiState.todayDisplay,
                        badgeText = uiState.selectedTab.badgeLabel,
                        themeMode = themeMode,
                        onSelectTheme = onSelectTheme,
                        hasPasswordLock = uiState.hasPasswordLock,
                        onOpenSecurity = viewModel::openSecuritySettings,
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        AhmaBottomBar(
                            selectedTab = uiState.selectedTab,
                            onSelectTab = viewModel::selectTab,
                        )
                    }
                },
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    ) { data ->
                        val bg = when (lastToastStyle) {
                            ToastStyle.SUCCESS -> Emerald600
                            ToastStyle.CELEBRATION -> Sky600
                            ToastStyle.ERROR -> Rose600
                            ToastStyle.NEUTRAL -> Slate800
                        }
                        val icon = when (lastToastStyle) {
                            ToastStyle.SUCCESS -> Icons.Rounded.CheckCircle
                            ToastStyle.CELEBRATION -> Icons.Rounded.AutoAwesome
                            ToastStyle.ERROR -> Icons.Rounded.ErrorOutline
                            ToastStyle.NEUTRAL -> null
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = bg,
                            shadowElevation = 8.dp,
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    start = 16.dp,
                                    end = if (data.visuals.actionLabel != null) 6.dp else 16.dp,
                                    top = if (data.visuals.actionLabel != null) 4.dp else 12.dp,
                                    bottom = if (data.visuals.actionLabel != null) 4.dp else 12.dp,
                                ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                if (icon != null) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Text(
                                    text = data.visuals.message,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = Color.White,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                data.visuals.actionLabel?.let { label ->
                                    TextButton(onClick = { data.performAction() }) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                            ),
                                            color = Color.White,
                                        )
                                    }
                                }
                            }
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
                        AhmaNavigationRail(
                            selectedTab = uiState.selectedTab,
                            onSelectTab = viewModel::selectTab,
                        )
                        VerticalDivider(
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
                        )
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        AnimatedContent(
                            targetState = uiState.selectedTab,
                            transitionSpec = {
                                val movingForward = targetState.ordinal > initialState.ordinal
                                val enterOffset: (Int) -> Int = { width ->
                                    if (movingForward) width / 8 else -width / 8
                                }
                                val exitOffset: (Int) -> Int = { width ->
                                    if (movingForward) -width / 10 else width / 10
                                }
                                (slideInHorizontally(
                                    animationSpec = tween(260, easing = FastOutSlowInEasing),
                                    initialOffsetX = enterOffset,
                                ) + fadeIn(tween(220)))
                                    .togetherWith(
                                        slideOutHorizontally(
                                            animationSpec = tween(220, easing = FastOutSlowInEasing),
                                            targetOffsetX = exitOffset,
                                        ) + fadeOut(tween(150))
                                    )
                            },
                            label = "tab_slide_transition",
                        ) { tab ->
                            when (tab) {
                                AhmaTab.HOME -> HomeScreen(
                                    uiState = uiState,
                                    onAddIncome = { viewModel.openAddTransaction("in") },
                                    onAddExpense = { viewModel.openAddTransaction("out") },
                                    onEditTransaction = viewModel::openEditTransaction,
                                    onSeeAllTransactions = { viewModel.selectTab(AhmaTab.HISTORY) },
                                    onOpenWishlist = { viewModel.selectTab(AhmaTab.WISHLIST) },
                                    onToggleWalletFilter = viewModel::toggleWalletFilter,
                                    onManageWallets = viewModel::openManageWallets,
                                    onOpenBudgetSettings = viewModel::openBudgetSettings,
                                    onQuickDeposit = viewModel::quickDepositToSavings,
                                    onEditSavingsGoal = viewModel::openEditSavingsGoal,
                                )

                                AhmaTab.WISHLIST -> WishlistScreen(
                                    wishlists = uiState.wishlists,
                                    savingsGoals = uiState.savingsGoals,
                                    totalSaved = uiState.totalWishlistSaved,
                                    completedCount = uiState.completedWishlistCount,
                                    onAddWishlist = viewModel::openAddWishlist,
                                    onEditWishlist = viewModel::openEditWishlist,
                                    onSaveToWishlist = viewModel::openSaveToWishlist,
                                    onDeleteWishlist = viewModel::deleteWishlist,
                                    onQuickDeposit = viewModel::quickDepositToSavings,
                                    onEditSavingsGoal = viewModel::openEditSavingsGoal,
                                )

                                AhmaTab.HISTORY -> HistoryScreen(
                                    filter = uiState.historyFilter,
                                    selectedYearMonth = uiState.selectedYearMonth,
                                    searchQuery = uiState.searchQuery,
                                    filteredIn = uiState.filteredIn,
                                    filteredOut = uiState.filteredOut,
                                    categoryBreakdown = uiState.categoryBreakdown,
                                    transactions = uiState.filteredTransactions,
                                    walletNameLookup = uiState::walletName,
                                    reminderEnabled = uiState.reminderEnabled,
                                    reminderHour = uiState.reminderHour,
                                    reminderMinute = uiState.reminderMinute,
                                    hasPasswordLock = uiState.hasPasswordLock,
                                    onFilterChange = viewModel::setHistoryFilter,
                                    onShiftMonth = viewModel::shiftMonth,
                                    onSearchQueryChange = viewModel::updateSearchQuery,
                                    onEditTransaction = viewModel::openEditTransaction,
                                    onDeleteTransaction = viewModel::deleteTransaction,
                                    onOpenSecurity = viewModel::openSecuritySettings,
                                    onToggleReminder = { turnOn ->
                                        if (turnOn) {
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                val granted = ContextCompat.checkSelfPermission(
                                                    context,
                                                    Manifest.permission.POST_NOTIFICATIONS,
                                                ) == PackageManager.PERMISSION_GRANTED
                                                if (granted) {
                                                    viewModel.updateReminder(true, uiState.reminderHour, uiState.reminderMinute)
                                                    DailyReminderScheduler.schedule(context, uiState.reminderHour, uiState.reminderMinute)
                                                } else {
                                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                                }
                                            } else {
                                                viewModel.updateReminder(true, uiState.reminderHour, uiState.reminderMinute)
                                                DailyReminderScheduler.schedule(context, uiState.reminderHour, uiState.reminderMinute)
                                            }
                                        } else {
                                            viewModel.updateReminder(false, uiState.reminderHour, uiState.reminderMinute)
                                            DailyReminderScheduler.cancel(context)
                                        }
                                    },
                                    onPickReminderTime = {
                                        TimePickerDialog(
                                            context,
                                            { _, hourOfDay, minute ->
                                                viewModel.updateReminder(uiState.reminderEnabled, hourOfDay, minute)
                                                if (uiState.reminderEnabled) {
                                                    DailyReminderScheduler.schedule(context, hourOfDay, minute)
                                                }
                                            },
                                            uiState.reminderHour,
                                            uiState.reminderMinute,
                                            true,
                                        ).show()
                                    },
                                    onBackupJson = {
                                        backupJsonLauncher.launch("ahma-backup-${uiState.todayIso}.json")
                                    },
                                    onExportCsv = {
                                        exportCsvLauncher.launch("ahma-riwayat-${uiState.todayIso}.csv")
                                    },
                                    onRestoreJson = {
                                        restoreJsonLauncher.launch(arrayOf("application/json", "*/*"))
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }

        ConfettiOverlay(
            triggerKey = confettiTrigger,
            onFinished = { confettiTrigger = 0 },
        )

        if (uiState.isLocked) {
            AhmaLockScreen(
                onUnlock = viewModel::unlock,
                onResetPassword = viewModel::resetPassword,
            )
        }
    }

    when (val sheet = uiState.activeSheet) {
        ActiveSheet.None -> Unit

        is ActiveSheet.AddTransaction -> TransactionBottomSheet(
            initialType = sheet.type,
            wallets = uiState.wallets,
            defaultWalletId = sheet.defaultWalletId,
            editingTransaction = null,
            onDismiss = viewModel::dismissSheet,
            onSubmit = { type, amount, category, note, walletId ->
                viewModel.submitTransaction(type, amount, category, note, walletId)
            },
        )

        is ActiveSheet.EditTransaction -> TransactionBottomSheet(
            initialType = sheet.transaction.type,
            wallets = uiState.wallets,
            editingTransaction = sheet.transaction,
            onDismiss = viewModel::dismissSheet,
            onSubmit = { type, amount, category, note, walletId ->
                viewModel.updateTransaction(sheet.transaction, type, amount, category, note, walletId)
            },
            onDelete = { viewModel.deleteTransaction(sheet.transaction) },
        )

        ActiveSheet.AddWishlist -> WishlistFormBottomSheet(
            editingWishlist = null,
            onDismiss = viewModel::dismissSheet,
            onSubmit = { name, target, saved, priority, deadline ->
                viewModel.submitWishlist(name, target, saved, priority, deadline)
            },
        )

        is ActiveSheet.EditWishlist -> WishlistFormBottomSheet(
            editingWishlist = sheet.wishlist,
            onDismiss = viewModel::dismissSheet,
            onSubmit = { name, target, saved, priority, deadline ->
                viewModel.updateWishlist(sheet.wishlist, name, target, saved, priority, deadline)
            },
            onDelete = { viewModel.deleteWishlist(sheet.wishlist) },
        )

        is ActiveSheet.SaveToWishlist -> SaveToWishlistBottomSheet(
            wishlist = sheet.wishlist,
            wallets = uiState.wallets,
            onDismiss = viewModel::dismissSheet,
            onSubmit = { amount, walletId, recordAsTx ->
                viewModel.submitSaveToWishlist(sheet.wishlist.id, amount, walletId, recordAsTx)
            },
        )

        ActiveSheet.ManageWallets -> ManageWalletsBottomSheet(
            walletSummaries = uiState.walletSummaries,
            onDismiss = viewModel::dismissSheet,
            onAddWallet = viewModel::addWallet,
            onDeleteWallet = viewModel::deleteWallet,
        )

        ActiveSheet.BudgetSettings -> BudgetSettingsBottomSheet(
            initialEnabled = uiState.budgetEnabled,
            initialPeriod = uiState.budgetPeriod,
            initialLimit = uiState.budgetLimit,
            onDismiss = viewModel::dismissSheet,
            onSave = viewModel::saveBudget,
        )

        ActiveSheet.SecuritySettings -> SecuritySettingsBottomSheet(
            hasPasswordLock = uiState.hasPasswordLock,
            autoLockEnabled = uiState.autoLockEnabled,
            onToggleAutoLock = viewModel::setAutoLockEnabled,
            onSetOrChangePassword = viewModel::setOrChangePassword,
            onResetPassword = viewModel::resetPassword,
            onLockNow = viewModel::lockNow,
            onDismiss = viewModel::dismissSheet,
        )

        is ActiveSheet.EditSavingsGoal -> SavingsGoalBottomSheet(
            editingGoal = sheet.goal,
            onDismiss = viewModel::dismissSheet,
            onSubmit = viewModel::saveSavingsGoal,
        )
    }
}
