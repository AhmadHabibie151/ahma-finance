package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.AhmaThemeMode
import com.example.data.model.SavingsGoalEntity
import com.example.data.model.WishlistEntity
import com.example.ui.components.SavingsGoalQuickCard
import com.example.ui.theme.BatikGold
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Emerald800
import com.example.ui.theme.LocalAhmaIsDark
import com.example.ui.theme.LocalAhmaThemeMode
import com.example.ui.theme.Rose500
import com.example.ui.theme.Sky400
import com.example.ui.theme.Sky50
import com.example.ui.theme.Sky500
import com.example.ui.theme.Sky600
import com.example.ui.util.CurrencyUtils
import kotlin.math.ceil
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun WishlistScreen(
    wishlists: List<WishlistEntity>,
    savingsGoals: List<SavingsGoalEntity>,
    totalSaved: Long,
    completedCount: Int,
    onAddWishlist: () -> Unit,
    onEditWishlist: (WishlistEntity) -> Unit,
    onSaveToWishlist: (WishlistEntity) -> Unit,
    onDeleteWishlist: (WishlistEntity) -> Unit,
    onQuickDeposit: (SavingsGoalEntity, Long) -> Unit,
    onEditSavingsGoal: (SavingsGoalEntity?) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("wishlist_screen"),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (savingsGoals.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.savings_title),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .padding(horizontal = 4.dp),
                )
            }
            items(
                items = savingsGoals,
                key = { "sg_${it.id}" },
            ) { goal ->
                SavingsGoalQuickCard(
                    goal = goal,
                    onQuickDeposit = { amount -> onQuickDeposit(goal, amount) },
                    onEdit = { onEditSavingsGoal(goal) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                )
            }
        }

        item {
            WishlistHeaderCard(
                onAddWishlist = onAddWishlist,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
            )
        }

        if (wishlists.isNotEmpty()) {
            item {
                WishlistBentoSummaryRow(
                    totalSaved = totalSaved,
                    completedCount = completedCount,
                    totalCount = wishlists.size,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                )
            }
        }

        if (wishlists.isEmpty()) {
            item {
                EmptyWishlistCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                )
            }
        } else {
            items(
                items = wishlists,
                key = { it.id },
            ) { item ->
                WishlistItemCard(
                    item = item,
                    onEdit = { onEditWishlist(item) },
                    onSave = { onSaveToWishlist(item) },
                    onDelete = { onDeleteWishlist(item) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .animateItem(),
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun WishlistHeaderCard(
    onAddWishlist: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalAhmaIsDark.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f)),
        shadowElevation = if (isDark) 0.dp else 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(R.string.wishlist_title),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.wishlist_subtitle),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Button(
                onClick = onAddWishlist,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Emerald600,
                    contentColor = Color.White,
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("btn_add_wishlist"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.size(4.dp))
                Text(
                    text = "Tambah",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}

@Composable
private fun WishlistBentoSummaryRow(
    totalSaved: Long,
    completedCount: Int,
    totalCount: Int,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalAhmaIsDark.current
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f)),
            shadowElevation = if (isDark) 0.dp else 2.dp,
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isDark) Emerald700.copy(alpha = 0.35f) else Emerald50),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Savings,
                        contentDescription = null,
                        tint = if (isDark) Emerald400 else Emerald600,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Text(
                    text = stringResource(R.string.wishlist_bento_saved),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = CurrencyUtils.formatRp(totalSaved),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Surface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f)),
            shadowElevation = if (isDark) 0.dp else 2.dp,
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isDark) Sky600.copy(alpha = 0.25f) else Sky50),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = if (isDark) Sky400 else Sky600,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Text(
                    text = stringResource(R.string.wishlist_bento_targets),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "$completedCount / $totalCount",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun EmptyWishlistCard(modifier: Modifier = Modifier) {
    val isDark = LocalAhmaIsDark.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 36.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (isDark) Sky600.copy(alpha = 0.22f) else Sky50),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.TrackChanges,
                    contentDescription = null,
                    tint = if (isDark) Sky400 else Sky600,
                    modifier = Modifier.size(28.dp),
                )
            }
            Text(
                text = stringResource(R.string.empty_wishlist),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun WishlistItemCard(
    item: WishlistEntity,
    onEdit: () -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalAhmaIsDark.current
    val rawRatio = if (item.target > 0L) item.saved.toFloat() / item.target.toFloat() else 0f
    val clampedRatio = rawRatio.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clampedRatio,
        animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing),
        label = "wishlist_progress",
    )
    val pct = min(100, (clampedRatio * 100f).roundToInt())
    val isDone = pct >= 100
    val remaining = (item.target - item.saved).coerceAtLeast(0L)

    val (priorityLabel, priorityColor) = when (item.priority) {
        WishlistEntity.PRIORITY_HIGH -> stringResource(R.string.wl_priority_high) to Rose500
        WishlistEntity.PRIORITY_LOW -> stringResource(R.string.wl_priority_low) to Emerald600
        else -> stringResource(R.string.wl_priority_medium) to Sky600
    }

    val daysLeft = item.deadlineDate?.let { CurrencyUtils.daysUntil(it) }
    val deadlineText = when {
        item.deadlineDate == null -> null
        isDone -> CurrencyUtils.formatShortDate(item.deadlineDate)
        daysLeft == null -> CurrencyUtils.formatShortDate(item.deadlineDate)
        daysLeft < 0L -> stringResource(R.string.wl_deadline_overdue)
        daysLeft == 0L -> stringResource(R.string.wl_deadline_today)
        else -> {
            val perDay = ceil(remaining.toDouble() / daysLeft.toDouble()).toLong()
            "$daysLeft hari lagi • ~${CurrencyUtils.formatRp(perDay)}/hari"
        }
    }
    val deadlineIsOverdue = !isDone && daysLeft != null && daysLeft < 0L

    val collectedPrefix = stringResource(R.string.wishlist_collected_prefix)
    val ofText = stringResource(R.string.wishlist_of)

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onEdit)
            .testTag("wishlist_card_${item.id}"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isDone) 1.5.dp else 1.dp,
            color = if (isDone) {
                Emerald500.copy(alpha = if (isDark) 0.55f else 0.45f)
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.8f)
            },
        ),
        shadowElevation = if (isDark) 0.dp else 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 8.dp, end = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Surface(
                            shape = CircleShape,
                            color = if (isDone) {
                                if (isDark) Emerald800 else Emerald100
                            } else {
                                priorityColor.copy(alpha = 0.14f)
                            },
                        ) {
                            Text(
                                text = if (isDone) stringResource(R.string.wishlist_achieved) else priorityLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = if (isDone) {
                                    if (isDark) Emerald100 else Emerald700
                                } else {
                                    priorityColor
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }

                    Text(
                        text = buildAnnotatedString {
                            append(collectedPrefix)
                            withStyle(
                                SpanStyle(
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                )
                            ) {
                                append(CurrencyUtils.formatRp(item.saved))
                            }
                            append(ofText)
                            append(CurrencyUtils.formatRp(item.target))
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Normal,
                            fontFeatureSettings = "tnum",
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    if (deadlineText != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarToday,
                                contentDescription = null,
                                tint = if (deadlineIsOverdue) Rose500 else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = deadlineText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = if (deadlineIsOverdue) Rose500 else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_wishlist_${item.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_delete_wishlist),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    val isBatik = LocalAhmaThemeMode.current == AhmaThemeMode.BATIK_EMERALD
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(
                                when {
                                    isBatik -> Brush.horizontalGradient(listOf(Emerald700, Emerald500, BatikGold))
                                    isDone -> Brush.horizontalGradient(listOf(Emerald500, Emerald400))
                                    else -> Brush.horizontalGradient(listOf(Emerald500, Sky500))
                                }
                            ),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (isDone) {
                            stringResource(R.string.wishlist_target_met)
                        } else {
                            stringResource(R.string.wishlist_remaining_prefix) + CurrencyUtils.formatRp(remaining)
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = when {
                            isDone && isDark -> Emerald400
                            isDone -> Emerald600
                            isDark -> Sky400
                            else -> Sky600
                        },
                    )
                }
            }

            Button(
                onClick = onSave,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDone) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        if (isDark) Sky600.copy(alpha = 0.22f) else Sky50
                    },
                    contentColor = if (isDone) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        if (isDark) Sky400 else Sky600
                    },
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 10.dp)
                    .height(48.dp)
                    .testTag("btn_save_wishlist_${item.id}"),
            ) {
                Text(
                    text = stringResource(R.string.action_save_to_wishlist),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}
