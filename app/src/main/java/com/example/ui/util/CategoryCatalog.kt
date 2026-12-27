package com.example.ui.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Wallet
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.Amber50
import com.example.ui.theme.Amber600
import com.example.ui.theme.Blue50
import com.example.ui.theme.Blue600
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Indigo50
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Orange50
import com.example.ui.theme.Orange600
import com.example.ui.theme.Sky50
import com.example.ui.theme.Sky600
import com.example.ui.theme.Teal50
import com.example.ui.theme.Teal600
import com.example.ui.theme.Violet50
import com.example.ui.theme.Violet600

data class CategoryItem(
    val id: String,
    val icon: ImageVector,
    val tint: Color,
    val containerLight: Color,
    val containerDark: Color,
)

object CategoryCatalog {
    val expenseCategories: List<CategoryItem> = listOf(
        CategoryItem(
            id = "Makan",
            icon = Icons.Rounded.Restaurant,
            tint = Orange600,
            containerLight = Orange50,
            containerDark = Color(0xFF331D0F),
        ),
        CategoryItem(
            id = "Transport",
            icon = Icons.Rounded.DirectionsBike,
            tint = Blue600,
            containerLight = Blue50,
            containerDark = Color(0xFF10223E),
        ),
        CategoryItem(
            id = "Kuliah",
            icon = Icons.Rounded.MenuBook,
            tint = Indigo600,
            containerLight = Indigo50,
            containerDark = Color(0xFF1E1E3F),
        ),
        CategoryItem(
            id = "Jajan",
            icon = Icons.Rounded.LocalCafe,
            tint = Amber600,
            containerLight = Amber50,
            containerDark = Color(0xFF33240B),
        ),
        CategoryItem(
            id = "Tabungan",
            icon = Icons.Rounded.Savings,
            tint = Emerald600,
            containerLight = Emerald50,
            containerDark = Color(0xFF0A2E23),
        ),
        CategoryItem(
            id = "Lainnya",
            icon = Icons.Rounded.AutoAwesome,
            tint = Violet600,
            containerLight = Violet50,
            containerDark = Color(0xFF281940),
        ),
    )

    val incomeCategories: List<CategoryItem> = listOf(
        CategoryItem(
            id = "Uang Saku",
            icon = Icons.Rounded.Wallet,
            tint = Emerald600,
            containerLight = Emerald50,
            containerDark = Color(0xFF0A2E23),
        ),
        CategoryItem(
            id = "Gaji",
            icon = Icons.Rounded.WorkOutline,
            tint = Sky600,
            containerLight = Sky50,
            containerDark = Color(0xFF0B293D),
        ),
        CategoryItem(
            id = "Freelance",
            icon = Icons.Rounded.LaptopMac,
            tint = Indigo600,
            containerLight = Indigo50,
            containerDark = Color(0xFF1E1E3F),
        ),
        CategoryItem(
            id = "Bonus",
            icon = Icons.Rounded.TrendingUp,
            tint = Teal600,
            containerLight = Teal50,
            containerDark = Color(0xFF0A2B2A),
        ),
        CategoryItem(
            id = "Hadiah",
            icon = Icons.Rounded.CardGiftcard,
            tint = Amber600,
            containerLight = Amber50,
            containerDark = Color(0xFF33240B),
        ),
        CategoryItem(
            id = "Lainnya",
            icon = Icons.Rounded.AutoAwesome,
            tint = Violet600,
            containerLight = Violet50,
            containerDark = Color(0xFF281940),
        ),
    )

    private val allCategories: List<CategoryItem> = (expenseCategories + incomeCategories).distinctBy { it.id }

    fun forType(type: String): List<CategoryItem> {
        return if (type == "in") incomeCategories else expenseCategories
    }

    fun defaultForType(type: String): String {
        return if (type == "in") "Uang Saku" else "Makan"
    }

    fun find(id: String): CategoryItem {
        return allCategories.firstOrNull { it.id.equals(id, ignoreCase = true) }
            ?: expenseCategories.last()
    }
}

object WalletVisuals {
    fun iconFor(iconKey: String): ImageVector = when (iconKey) {
        "bank" -> Icons.Rounded.AccountBalance
        "ewallet" -> Icons.Rounded.AccountBalanceWallet
        "card" -> Icons.Rounded.CreditCard
        else -> Icons.Rounded.Payments
    }

    fun tintFor(colorKey: String): Color = when (colorKey) {
        "sky" -> Sky600
        "violet" -> Violet600
        "amber" -> Amber600
        else -> Emerald600
    }

    fun containerFor(colorKey: String, isDark: Boolean): Color = when (colorKey) {
        "sky" -> if (isDark) Color(0xFF0C2B40) else Sky50
        "violet" -> if (isDark) Color(0xFF281940) else Violet50
        "amber" -> if (isDark) Color(0xFF33240B) else Amber50
        else -> if (isDark) Color(0xFF0A2E23) else Emerald50
    }
}
