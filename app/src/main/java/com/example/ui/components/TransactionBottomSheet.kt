package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.TransactionEntity
import com.example.data.model.WalletEntity
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald600
import com.example.ui.theme.LocalAhmaIsDark
import com.example.ui.theme.Rose500
import com.example.ui.theme.Rose600
import com.example.ui.util.CategoryCatalog
import com.example.ui.util.CategoryItem
import com.example.ui.util.CurrencyUtils
import com.example.ui.util.WalletVisuals

private val quickAmounts = listOf(
    10_000L to "+10rb",
    25_000L to "+25rb",
    50_000L to "+50rb",
    100_000L to "+100rb",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionBottomSheet(
    initialType: String,
    wallets: List<WalletEntity>,
    defaultWalletId: String? = null,
    editingTransaction: TransactionEntity? = null,
    onDismiss: () -> Unit,
    onSubmit: (type: String, amount: Long, category: String, note: String, walletId: String) -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    val isEditing = editingTransaction != null
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var txType by remember(editingTransaction?.id, initialType) {
        mutableStateOf(editingTransaction?.type ?: initialType)
    }
    val isIncome = txType == "in"

    var amountField by remember(editingTransaction?.id, initialType) {
        val text = editingTransaction?.amount?.let { CurrencyUtils.formatDigitsWithDots(it) } ?: ""
        mutableStateOf(TextFieldValue(text, TextRange(text.length)))
    }
    var selectedCategory by remember(editingTransaction?.id, initialType) {
        mutableStateOf(editingTransaction?.category ?: CategoryCatalog.defaultForType(initialType))
    }
    var selectedWalletId by remember(editingTransaction?.id, defaultWalletId, wallets) {
        val preferred = editingTransaction?.walletId ?: defaultWalletId
        val resolved = wallets.firstOrNull { it.id == preferred }?.id
            ?: wallets.firstOrNull()?.id
            ?: TransactionEntity.DEFAULT_WALLET_ID
        mutableStateOf(resolved)
    }
    var noteText by remember(editingTransaction?.id, initialType) {
        mutableStateOf(editingTransaction?.note ?: "")
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = when {
                        isEditing -> stringResource(R.string.tx_modal_title_edit)
                        isIncome -> stringResource(R.string.tx_modal_title_in)
                        else -> stringResource(R.string.tx_modal_title_out)
                    },
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("tx_sheet_close_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close_sheet),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Allow switching Masuk / Keluar when editing
            if (isEditing) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    listOf(
                        "in" to R.string.action_income,
                        "out" to R.string.action_expense,
                    ).forEach { (typeKey, labelRes) ->
                        val active = txType == typeKey
                        val activeColor = if (typeKey == "in") Emerald600 else Rose500
                        Surface(
                            onClick = {
                                if (txType != typeKey) {
                                    txType = typeKey
                                    val validCats = CategoryCatalog.forType(typeKey).map { it.id }
                                    if (selectedCategory !in validCats) {
                                        selectedCategory = CategoryCatalog.defaultForType(typeKey)
                                    }
                                }
                            },
                            shape = RoundedCornerShape(11.dp),
                            color = if (active) MaterialTheme.colorScheme.surface else Color.Transparent,
                            shadowElevation = if (active) 1.dp else 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("tx_type_toggle_$typeKey"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = stringResource(labelRes),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (active) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.tx_amount_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                RupiahAmountField(
                    value = amountField,
                    onValueChange = { amountField = it },
                    placeholder = "0",
                    testTag = "tx_amount_input",
                    emphasized = true,
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    quickAmounts.forEach { (value, label) ->
                        Surface(
                            onClick = {
                                val next = CurrencyUtils.parseDigits(amountField.text) + value
                                val formatted = CurrencyUtils.formatDigitsWithDots(next)
                                amountField = TextFieldValue(
                                    text = formatted,
                                    selection = TextRange(formatted.length),
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("quick_amount_$value"),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
            }

            if (wallets.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.tx_wallet_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        wallets.forEach { wallet ->
                            val selected = wallet.id == selectedWalletId
                            val tint = WalletVisuals.tintFor(wallet.colorKey)
                            Surface(
                                onClick = { selectedWalletId = wallet.id },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("tx_wallet_chip_${wallet.id}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = WalletVisuals.iconFor(wallet.iconKey),
                                        contentDescription = null,
                                        tint = if (selected) MaterialTheme.colorScheme.primary else tint,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = wallet.name,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                        ),
                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                        else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.tx_category_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                CategoryGrid(
                    categories = CategoryCatalog.forType(txType),
                    selectedId = selectedCategory,
                    onSelect = { selectedCategory = it },
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.tx_note_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tx_note_input"),
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.tx_note_placeholder),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                        )
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (isEditing && onDelete != null) {
                    OutlinedButton(
                        onClick = onDelete,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Rose500.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Rose600),
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("tx_edit_delete_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_transaction),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                Button(
                    onClick = {
                        val amount = CurrencyUtils.parseDigits(amountField.text)
                        onSubmit(txType, amount, selectedCategory, noteText, selectedWalletId)
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isIncome) Emerald600 else Rose500,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("tx_submit_btn"),
                ) {
                    Text(
                        text = when {
                            isEditing -> stringResource(R.string.tx_submit_edit)
                            isIncome -> stringResource(R.string.tx_submit_in)
                            else -> stringResource(R.string.tx_submit_out)
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryGrid(
    categories: List<CategoryItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
) {
    val rows = remember(categories) { categories.chunked(3) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rowItems.forEach { item ->
                    CategoryChipCard(
                        item = item,
                        selected = item.id == selectedId,
                        onClick = { onSelect(item.id) },
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(3 - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun CategoryChipCard(
    item: CategoryItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalAhmaIsDark.current
    val containerColor = if (selected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.55f else 0.7f)
    }
    val borderColor = if (selected) Emerald500 else MaterialTheme.colorScheme.outline
    val textColor = if (selected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(containerColor)
            .border(
                BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
                shape = RoundedCornerShape(16.dp),
            )
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 6.dp)
            .testTag("category_chip_${item.id}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = item.id,
            tint = if (selected) MaterialTheme.colorScheme.primary else item.tint,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = item.id,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            ),
            color = textColor,
            maxLines = 1,
        )
    }
}
