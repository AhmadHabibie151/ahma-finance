package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.AhmaThemeMode
import com.example.ui.theme.Amber400
import com.example.ui.theme.BatikCreamBg
import com.example.ui.theme.BatikGold
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald800
import com.example.ui.theme.Emerald900
import com.example.ui.theme.ExecSlateBlue
import com.example.ui.theme.ExecSlateBlueMid
import com.example.ui.theme.LightBackground
import com.example.ui.theme.Sky500
import com.example.ui.theme.Sky600

@Composable
fun AhmaHeader(
    dateText: String,
    badgeText: String,
    themeMode: AhmaThemeMode,
    onSelectTheme: (AhmaThemeMode) -> Unit,
    hasPasswordLock: Boolean,
    onOpenSecurity: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isBatik = themeMode == AhmaThemeMode.BATIK_EMERALD
    val logoDesc = stringResource(R.string.cd_app_logo)
    val themePickerDesc = stringResource(R.string.cd_theme_picker)
    val securityDesc = stringResource(R.string.cd_lock_security)
    var themeMenuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.96f))
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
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
                        .size(38.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(
                            when (themeMode) {
                                AhmaThemeMode.BATIK_EMERALD -> Brush.linearGradient(colors = listOf(Emerald900, Emerald800))
                                AhmaThemeMode.DARK -> Brush.linearGradient(colors = listOf(Color(0xFF262D3A), Color(0xFF1A1F29)))
                                AhmaThemeMode.LIGHT -> Brush.linearGradient(colors = listOf(ExecSlateBlue, ExecSlateBlueMid))
                            }
                        )
                        .border(
                            width = if (isBatik) 1.dp else 0.dp,
                            color = if (isBatik) BatikGold.copy(alpha = 0.65f) else Color.Transparent,
                            shape = RoundedCornerShape(13.dp),
                        )
                        .semantics { contentDescription = logoDesc },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "A",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = stringResource(R.string.brand_title),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.4).sp,
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                    )
                    Text(
                        text = "${stringResource(R.string.owner_name)} • $dateText",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .border(
                            width = 1.dp,
                            color = if (isBatik) BatikGold.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline,
                            shape = CircleShape,
                        )
                        .testTag("header_tab_badge"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isBatik) Brush.linearGradient(listOf(Emerald800, BatikGold))
                                    else Brush.linearGradient(listOf(Emerald500, Sky500))
                                ),
                        )
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                IconButton(
                    onClick = onOpenSecurity,
                    modifier = Modifier.testTag("header_security_btn"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(
                                width = 1.dp,
                                color = if (hasPasswordLock) Emerald500.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline,
                                shape = RoundedCornerShape(12.dp),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (hasPasswordLock) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                            contentDescription = securityDesc,
                            tint = if (hasPasswordLock) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(17.dp),
                        )
                    }
                }

                IconButton(
                    onClick = { themeMenuExpanded = !themeMenuExpanded },
                    modifier = Modifier.testTag("theme_toggle_btn"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (themeMenuExpanded) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surface
                            )
                            .border(
                                width = 1.dp,
                                color = when {
                                    themeMenuExpanded -> MaterialTheme.colorScheme.primary
                                    isBatik -> BatikGold.copy(alpha = 0.65f)
                                    else -> MaterialTheme.colorScheme.outline
                                },
                                shape = RoundedCornerShape(12.dp),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        AnimatedContent(
                            targetState = themeMode,
                            transitionSpec = {
                                (fadeIn(tween(180)) + scaleIn(tween(180), initialScale = 0.75f))
                                    .togetherWith(fadeOut(tween(140)) + scaleOut(tween(140), targetScale = 0.75f))
                            },
                            label = "theme_icon_anim",
                        ) { mode ->
                            Icon(
                                imageVector = when (mode) {
                                    AhmaThemeMode.LIGHT -> Icons.Rounded.LightMode
                                    AhmaThemeMode.DARK -> Icons.Rounded.DarkMode
                                    AhmaThemeMode.BATIK_EMERALD -> Icons.Rounded.AutoAwesome
                                },
                                contentDescription = themePickerDesc,
                                tint = when (mode) {
                                    AhmaThemeMode.LIGHT -> Sky600
                                    AhmaThemeMode.DARK -> Amber400
                                    AhmaThemeMode.BATIK_EMERALD -> BatikGold
                                },
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = themeMenuExpanded,
            enter = expandVertically(animationSpec = tween(200)) + fadeIn(animationSpec = tween(160)),
            exit = shrinkVertically(animationSpec = tween(180)) + fadeOut(animationSpec = tween(140)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AhmaThemeMode.entries.forEach { mode ->
                    val selected = mode == themeMode
                    val swatchColors = when (mode) {
                        AhmaThemeMode.LIGHT -> listOf(LightBackground, ExecSlateBlue)
                        AhmaThemeMode.DARK -> listOf(DarkBackground, Sky500)
                        AhmaThemeMode.BATIK_EMERALD -> listOf(Emerald900, BatikGold, BatikCreamBg)
                    }
                    Surface(
                        onClick = {
                            onSelectTheme(mode)
                            themeMenuExpanded = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = when {
                                selected && mode == AhmaThemeMode.BATIK_EMERALD -> BatikGold
                                selected -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.outline
                            },
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("theme_option_${mode.name.lowercase()}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(swatchColors))
                                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                            )
                            Text(
                                text = when (mode) {
                                    AhmaThemeMode.LIGHT -> stringResource(R.string.theme_light)
                                    AhmaThemeMode.DARK -> stringResource(R.string.theme_dark)
                                    AhmaThemeMode.BATIK_EMERALD -> "Batik"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                ),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(start = 6.dp),
                            )
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = if (mode == AhmaThemeMode.BATIK_EMERALD) BatikGold else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .padding(start = 3.dp)
                                        .size(13.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
        )
    }
}
