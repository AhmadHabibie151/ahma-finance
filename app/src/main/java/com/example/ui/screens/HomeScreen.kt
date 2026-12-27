package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.AhmaThemeMode
import com.example.data.local.BudgetPeriod
import com.example.data.model.SavingsGoalEntity
import com.example.data.model.TransactionEntity
import com.example.ui.AhmaUiState
import com.example.ui.WalletSummary
import com.example.ui.components.SavingsGoalQuickCard
import com.example.ui.components.TransactionRow
import com.example.ui.components.drawBatikKawung
import com.example.ui.theme.Amber400
import com.example.ui.theme.Amber50
import com.example.ui.theme.Amber600
import com.example.ui.theme.BatikGold
import com.example.ui.theme.BatikGoldLight
import com.example.ui.theme.BatikGoldSoft
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Emerald800
import com.example.ui.theme.Emerald900
import com.example.ui.theme.ExecSlateBlue
import com.example.ui.theme.ExecSlateBlueMid
import com.example.ui.theme.LocalAhmaIsDark
import com.example.ui.theme.LocalAhmaThemeMode
import com.example.ui.theme.Rose300
import com.example.ui.theme.Rose50
import com.example.ui.theme.Rose500
import com.example.ui.theme.Sky300
import com.example.ui.theme.Sky400
import com.example.ui.theme.Sky50
import com.example.ui.theme.Sky500
import com.example.ui.theme.Sky600
import com.example.ui.theme.Sky700
import com.example.ui.theme.Teal600
import com.example.ui.theme.Teal700
import com.example.ui.util.CurrencyUtils
import com.example.ui.util.WalletVisuals
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    uiState: AhmaUiState,
    onAddIncome: () -> Unit,
    onAddExpense: () -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onSeeAllTransactions: () -> Unit,
    onOpenWishlist: () -> Unit,
    onToggleWalletFilter: (String) -> Unit,
    onManageWallets: () -> Unit,
    onOpenBudgetSettings: () -> Unit,
    onQuickDeposit: (SavingsGoalEntity, Long) -> Unit,
    onEditSavingsGoal: (SavingsGoalEntity?) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Bento 1: Hero Saldo Utama Card
        item {
            BalanceHeroCard(
                balance = uiState.balance,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
            )
        }

        // Bento 2: Separate Wallets Horizontal Strip
        item {
            WalletsBentoSection(
                walletSummaries = uiState.walletSummaries,
                selectedWalletId = uiState.selectedWalletFilterId,
                onToggleWallet = onToggleWalletFilter,
                onManageWallets = onManageWallets,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
            )
        }

        // Bento 3: 2-Column Masuk & Keluar Hari Ini Metric Tiles
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                BentoMetricCard(
                    label = stringResource(R.string.today_in_label),
                    amount = uiState.todayIn,
                    icon = Icons.Rounded.ArrowDownward,
                    isPositive = true,
                    testTag = "home_today_in_text",
                    modifier = Modifier.weight(1f),
                )
                BentoMetricCard(
                    label = stringResource(R.string.today_out_label),
                    amount = uiState.todayOut,
                    icon = Icons.Rounded.ArrowUpward,
                    isPositive = false,
                    testTag = "home_today_out_text",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Bento 4: Quick Actions (+ Masuk & − Keluar)
        item {
            QuickActionRow(
                onAddIncome = onAddIncome,
                onAddExpense = onAddExpense,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
            )
        }

        // Anti-bosen 1: Daily Logging Streak Bento Tile
        item {
            StreakBentoCard(
                streakDays = uiState.currentStreakDays,
                loggedToday = uiState.loggedToday,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
            )
        }

        // Anti-bosen 2: Primary Target Tabungan / Reksa Dana Quick Deposit Card
        uiState.primarySavingsGoal?.let { primaryGoal ->
            item {
                SavingsGoalQuickCard(
                    goal = primaryGoal,
                    onQuickDeposit = { amount -> onQuickDeposit(primaryGoal, amount) },
                    onEdit = { onEditSavingsGoal(primaryGoal) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                )
            }
        }

        // Bento 5: Daily / Monthly Budget Limit Card
        item {
            BudgetBentoCard(
                enabled = uiState.budgetEnabled,
                period = uiState.budgetPeriod,
                spent = uiState.budgetSpent,
                limit = uiState.budgetLimit,
                onClick = onOpenBudgetSettings,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
            )
        }

        // Bento 6: Compact Wishlist Progress Glimpse Tile
        item {
            WishlistBentoGlimpseCard(
                saved = uiState.totalWishlistSaved,
                target = uiState.totalWishlistTarget,
                count = uiState.wishlists.size,
                onClick = onOpenWishlist,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
            )
        }

        // Bento 7: Transaksi Terakhir Card (tap any row to edit!)
        item {
            RecentTransactionsCard(
                transactions = uiState.recentTransactions,
                walletNameLookup = uiState::walletName,
                activeWalletName = uiState.selectedWalletFilterId?.let(uiState::walletName),
                onEditTransaction = onEditTransaction,
                onSeeAll = onSeeAllTransactions,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
            )
        }

        item {
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun BalanceHeroCard(
    balance: Long,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalAhmaIsDark.current
    val isBatik = LocalAhmaThemeMode.current == AhmaThemeMode.BATIK_EMERALD
    val shape = RoundedCornerShape(22.dp)
    val gradientColors = when {
        isBatik -> listOf(Emerald900, Color(0xFF0F4C3A))
        isDark -> listOf(Color(0xFF1D232E), Color(0xFF252D3B))
        else -> listOf(ExecSlateBlue, ExecSlateBlueMid)
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(Brush.linearGradient(colors = gradientColors))
            .border(
                width = 1.dp,
                color = when {
                    isBatik -> BatikGold.copy(alpha = 0.45f)
                    isDark -> Color.White.copy(alpha = 0.08f)
                    else -> Color.Transparent
                },
                shape = shape,
            )
            .then(
                if (isBatik) Modifier.drawBatikKawung(
                    strokeColor = BatikGoldLight.copy(alpha = 0.10f),
                    fillColor = BatikGoldLight.copy(alpha = 0.025f),
                    cellDp = 50f,
                ) else Modifier
            )
            .padding(horizontal = 24.dp, vertical = 26.dp)
            .testTag("balance_hero_card"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.balance_label),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.15.sp,
                    ),
                    color = Color.White.copy(alpha = 0.88f),
                )
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.18f),
                ) {
                    Text(
                        text = stringResource(R.string.filter_today),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = CurrencyUtils.formatRp(balance),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum",
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("home_balance_text"),
            )
        }
    }
}

@Composable
private fun WalletsBentoSection(
    walletSummaries: List<WalletSummary>,
    selectedWalletId: String?,
    onToggleWallet: (String) -> Unit,
    onManageWallets: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalAhmaIsDark.current
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.wallets_title),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(
                onClick = onManageWallets,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                modifier = Modifier.testTag("btn_manage_wallets"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = null,
                    tint = if (isDark) Sky400 else Sky600,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.size(4.dp))
                Text(
                    text = stringResource(R.string.wallets_manage),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isDark) Sky400 else Sky600,
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            walletSummaries.forEach { summary ->
                val wallet = summary.wallet
                val selected = wallet.id == selectedWalletId
                val tint = WalletVisuals.tintFor(wallet.colorKey)
                val iconBg = WalletVisuals.containerFor(wallet.colorKey, isDark)

                Surface(
                    onClick = { onToggleWallet(wallet.id) },
                    shape = RoundedCornerShape(18.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.8f),
                    ),
                    shadowElevation = if (isDark) 0.dp else 2.dp,
                    modifier = Modifier
                        .widthIn(min = 128.dp)
                        .testTag("wallet_card_${wallet.id}"),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(iconBg),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = WalletVisuals.iconFor(wallet.iconKey),
                                    contentDescription = wallet.name,
                                    tint = tint,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                            Text(
                                text = wallet.name,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = CurrencyUtils.formatRp(summary.balance),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BentoMetricCard(
    label: String,
    amount: Long,
    icon: ImageVector,
    isPositive: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalAhmaIsDark.current
    val iconTint = when {
        isPositive && isDark -> Emerald400
        isPositive -> Emerald600
        isDark -> Rose300
        else -> Rose500
    }
    val iconBg = when {
        isPositive && isDark -> Emerald700.copy(alpha = 0.35f)
        isPositive -> Emerald50
        isDark -> Rose500.copy(alpha = 0.22f)
        else -> Rose50
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f)),
        shadowElevation = if (isDark) 0.dp else 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Text(
                text = CurrencyUtils.formatRp(amount),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum",
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag(testTag),
            )
        }
    }
}

@Composable
private fun QuickActionRow(
    onAddIncome: () -> Unit,
    onAddExpense: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Button(
            onClick = onAddIncome,
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .testTag("btn_add_income"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Emerald600,
                contentColor = Color.White,
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.20f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                )
            }
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = stringResource(R.string.action_income),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            )
        }

        Button(
            onClick = onAddExpense,
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .testTag("btn_add_expense"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Rose500,
                contentColor = Color.White,
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Remove,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                )
            }
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = stringResource(R.string.action_expense),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            )
        }
    }
}

@Composable
private fun StreakBentoCard(
    streakDays: Int,
    loggedToday: Boolean,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalAhmaIsDark.current
    val isBatik = LocalAhmaThemeMode.current == AhmaThemeMode.BATIK_EMERALD

    val iconBg = when {
        isBatik -> BatikGoldSoft
        isDark -> Amber600.copy(alpha = 0.22f)
        else -> Amber50
    }
    val accentColor = when {
        isBatik -> BatikGold
        isDark -> Amber400
        else -> Amber600
    }
    val subtitle = when {
        loggedToday -> stringResource(R.string.streak_logged_today)
        streakDays > 0 -> stringResource(R.string.streak_remind_today)
        else -> stringResource(R.string.streak_start_hint)
    }

    Surface(
        modifier = modifier.testTag("home_streak_bento"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isBatik) BatikGold.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.8f),
        ),
        shadowElevation = if (isDark) 0.dp else 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(19.dp),
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = stringResource(R.string.streak_title),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Normal,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = iconBg,
            ) {
                Text(
                    text = "$streakDays hari",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = if (isBatik) Emerald800 else accentColor,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                )
            }
        }
    }
}

@Composable
private fun BudgetBentoCard(
    enabled: Boolean,
    period: BudgetPeriod,
    spent: Long,
    limit: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalAhmaIsDark.current
    val rawRatio = if (enabled && limit > 0L) spent.toFloat() / limit.toFloat() else 0f
    val clampedRatio = rawRatio.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clampedRatio,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "budget_progress",
    )
    val isOver = enabled && limit > 0L && spent > limit
    val isWarning = enabled && !isOver && rawRatio >= 0.8f

    val statusColor = when {
        isOver -> Rose500
        isWarning -> Amber600
        else -> Emerald600
    }
    val statusText = when {
        isOver -> stringResource(R.string.budget_over)
        isWarning -> stringResource(R.string.budget_warning)
        else -> stringResource(R.string.budget_safe)
    }
    val periodText = stringResource(
        if (period == BudgetPeriod.DAILY) R.string.budget_daily_label else R.string.budget_monthly_label
    )

    Surface(
        onClick = onClick,
        modifier = modifier.testTag("home_budget_bento"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isOver) 1.5.dp else 1.dp,
            color = if (isOver) Rose500.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.8f),
        ),
        shadowElevation = if (isDark) 0.dp else 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (enabled) statusColor.copy(alpha = 0.14f)
                                else MaterialTheme.colorScheme.surfaceVariant
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Speed,
                            contentDescription = null,
                            tint = if (enabled) statusColor else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Column {
                        Text(
                            text = if (enabled) {
                                "${stringResource(R.string.budget_card_title)} $periodText"
                            } else {
                                stringResource(R.string.budget_card_title)
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (!enabled) {
                            Text(
                                text = stringResource(R.string.budget_setup_hint),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Normal,
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                if (enabled) {
                    Surface(
                        shape = CircleShape,
                        color = statusColor.copy(alpha = 0.14f),
                    ) {
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = statusColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            if (enabled) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(
                                when {
                                    isOver -> Brush.horizontalGradient(listOf(Rose500, Rose300))
                                    isWarning -> Brush.horizontalGradient(listOf(Amber600, Rose500))
                                    else -> Brush.horizontalGradient(listOf(Emerald500, Sky500))
                                }
                            ),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = CurrencyUtils.formatRp(spent),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "/ ${CurrencyUtils.formatRp(limit)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFeatureSettings = "tnum",
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun WishlistBentoGlimpseCard(
    saved: Long,
    target: Long,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalAhmaIsDark.current
    val rawRatio = if (target > 0L) saved.toFloat() / target.toFloat() else 0f
    val clampedRatio = rawRatio.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clampedRatio,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "home_wishlist_progress",
    )
    val pct = min(100, (clampedRatio * 100f).roundToInt())

    Surface(
        onClick = onClick,
        modifier = modifier.testTag("home_wishlist_bento"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f)),
        shadowElevation = if (isDark) 0.dp else 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isDark) Sky600.copy(alpha = 0.25f) else Sky50),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = if (isDark) Sky400 else Sky600,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                    Text(
                        text = stringResource(R.string.home_bento_wishlist_title),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = if (count == 0) {
                            stringResource(R.string.home_bento_wishlist_empty)
                        } else {
                            "$pct%"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = if (isDark) Sky300 else Sky600,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(Brush.horizontalGradient(listOf(Emerald500, Sky500))),
                )
            }
        }
    }
}

@Composable
private fun RecentTransactionsCard(
    transactions: List<TransactionEntity>,
    walletNameLookup: (String) -> String,
    activeWalletName: String?,
    onEditTransaction: (TransactionEntity) -> Unit,
    onSeeAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalAhmaIsDark.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f)),
        shadowElevation = if (isDark) 0.dp else 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = if (activeWalletName != null) {
                        "${stringResource(R.string.recent_transactions_title)} • $activeWalletName"
                    } else {
                        stringResource(R.string.recent_transactions_title)
                    },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                TextButton(
                    onClick = onSeeAll,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("btn_see_all_transactions"),
                ) {
                    Text(
                        text = stringResource(R.string.see_all),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isDark) Sky400 else Sky600,
                    )
                }
            }

            if (transactions.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isDark) Sky600.copy(alpha = 0.2f) else Sky50),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ReceiptLong,
                            contentDescription = null,
                            tint = if (isDark) Sky300 else Sky600,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Text(
                        text = stringResource(R.string.empty_transactions_home),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                transactions.forEach { tx ->
                    TransactionRow(
                        transaction = tx,
                        walletName = walletNameLookup(tx.walletId),
                        allowDelete = false,
                        onClick = { onEditTransaction(tx) },
                        onDelete = {},
                    )
                }
            }
        }
    }
}
