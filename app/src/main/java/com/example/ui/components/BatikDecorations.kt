package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.AhmaThemeMode
import com.example.data.model.SavingsGoalEntity
import com.example.ui.theme.BatikGold
import com.example.ui.theme.BatikGoldLight
import com.example.ui.theme.BatikGoldSoft
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Emerald800
import com.example.ui.theme.LocalAhmaIsDark
import com.example.ui.theme.LocalAhmaThemeMode
import com.example.ui.theme.Sky400
import com.example.ui.theme.Sky50
import com.example.ui.theme.Sky500
import com.example.ui.theme.Sky600
import com.example.ui.util.CurrencyUtils
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Draws a subtle geometric Kawung Batik motif behind hero surfaces.
 */
fun Modifier.drawBatikKawung(
    strokeColor: Color = BatikGoldLight.copy(alpha = 0.09f),
    fillColor: Color = BatikGoldLight.copy(alpha = 0.025f),
    cellDp: Float = 48f,
): Modifier = drawBehind {
    val cellPx = cellDp * density
    val cols = (size.width / cellPx).toInt() + 2
    val rows = (size.height / cellPx).toInt() + 2
    val r = cellPx * 0.27f
    val d = cellPx * 0.24f
    val stroke = Stroke(width = 1.dp.toPx())

    for (row in 0..rows) {
        for (col in 0..cols) {
            val cx = col * cellPx
            val cy = row * cellPx
            val offsets = arrayOf(
                Offset(cx - d, cy - d),
                Offset(cx + d, cy - d),
                Offset(cx - d, cy + d),
                Offset(cx + d, cy + d),
            )
            offsets.forEach { center ->
                drawCircle(color = fillColor, radius = r, center = center)
                drawCircle(color = strokeColor, radius = r, center = center, style = stroke)
            }
            drawCircle(color = strokeColor.copy(alpha = strokeColor.alpha * 1.3f), radius = 2.dp.toPx(), center = Offset(cx, cy))
        }
    }
}

private val QuickDepositOptions = listOf(
    10_000L to "+10rb",
    25_000L to "+25rb",
    50_000L to "+50rb",
    100_000L to "+100rb",
)

@Composable
fun SavingsGoalQuickCard(
    goal: SavingsGoalEntity,
    onQuickDeposit: (Long) -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalAhmaIsDark.current
    val themeMode = LocalAhmaThemeMode.current
    val isBatik = themeMode == AhmaThemeMode.BATIK_EMERALD

    val rawRatio = if (goal.target > 0L) goal.balance.toFloat() / goal.target.toFloat() else 0f
    val clampedRatio = rawRatio.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clampedRatio,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "savings_goal_progress",
    )
    val pct = min(100, (clampedRatio * 100f).roundToInt())
    val isDone = pct >= 100
    val isReksaDana = goal.kind.equals("reksadana", ignoreCase = true)

    val accentTint = when {
        isBatik -> BatikGold
        isDark -> Emerald400
        else -> Emerald600
    }
    val iconBg = when {
        isBatik -> BatikGoldSoft
        isDark -> Emerald700.copy(alpha = 0.35f)
        isReksaDana -> Emerald50
        else -> Sky50
    }
    val barBrush = when {
        isBatik -> Brush.horizontalGradient(listOf(Emerald700, Emerald500, BatikGold))
        isDone -> Brush.horizontalGradient(listOf(Emerald500, Emerald400))
        else -> Brush.horizontalGradient(listOf(Emerald500, Sky500))
    }

    Surface(
        modifier = modifier.testTag("savings_goal_card_${goal.id}"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = when {
                isDone -> Emerald500.copy(alpha = 0.45f)
                isBatik -> BatikGold.copy(alpha = 0.40f)
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.85f)
            },
        ),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onEdit)
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(iconBg),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isReksaDana) Icons.Rounded.TrendingUp else Icons.Rounded.Savings,
                            contentDescription = null,
                            tint = if (isBatik) Emerald800 else if (isReksaDana) accentTint else if (isDark) Sky400 else Sky600,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = goal.name,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (isReksaDana) "Reksa Dana • Ketuk ubah" else "Tabungan • Ketuk ubah",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Normal,
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = if (isBatik) BatikGoldSoft else if (isDone) Emerald500.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "$pct%",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = if (isBatik) Emerald800 else accentTint,
                        )
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = stringResource(R.string.savings_edit_btn),
                            tint = if (isBatik) Emerald800 else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(12.dp),
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(barBrush),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = CurrencyUtils.formatRp(goal.balance),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Target ${CurrencyUtils.formatRp(goal.target)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFeatureSettings = "tnum",
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.savings_quick_label),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    QuickDepositOptions.forEach { (amount, label) ->
                        Surface(
                            onClick = { onQuickDeposit(amount) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isBatik) {
                                Emerald800.copy(alpha = 0.08f)
                            } else {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            },
                            border = BorderStroke(
                                1.dp,
                                if (isBatik) BatikGold.copy(alpha = 0.55f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .heightIn(min = 42.dp)
                                .testTag("savings_quick_${goal.id}_$amount"),
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = if (isBatik) Emerald800 else MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
