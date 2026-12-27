package com.example.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Laptop
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class TransactionType(val label: String) {
    EXPENSE("Kharcha"),
    INCOME("Aamdani");

    companion object {
        fun fromKey(key: String): TransactionType =
            entries.firstOrNull { it.name == key } ?: EXPENSE
    }
}

enum class PaymentMode(val label: String, val icon: ImageVector) {
    UPI("UPI", Icons.Rounded.QrCode2),
    CASH("Cash", Icons.Rounded.Payments),
    CARD("Card", Icons.Rounded.CreditCard),
    BANK("Bank", Icons.Rounded.AccountBalance);

    companion object {
        fun fromKey(key: String): PaymentMode =
            entries.firstOrNull { it.name == key } ?: UPI
    }
}

enum class Category(
    val label: String,
    val icon: ImageVector,
    val color: Color,
    val type: TransactionType
) {
    // Expense categories
    KHANA("Khana", Icons.Rounded.Restaurant, Color(0xFFD97706), TransactionType.EXPENSE),
    RATION("Ration", Icons.Rounded.ShoppingCart, Color(0xFF066C47), TransactionType.EXPENSE),
    SAFAR("Safar", Icons.Rounded.DirectionsCar, Color(0xFF1F5F7A), TransactionType.EXPENSE),
    BILLS("Bills", Icons.Rounded.ReceiptLong, Color(0xFF7C3AED), TransactionType.EXPENSE),
    SHOPPING("Shopping", Icons.Rounded.ShoppingBag, Color(0xFFDB2777), TransactionType.EXPENSE),
    DAWAI("Dawai", Icons.Rounded.LocalHospital, Color(0xFFC23D32), TransactionType.EXPENSE),
    KIRAYA("Kiraya", Icons.Rounded.Home, Color(0xFF0D9488), TransactionType.EXPENSE),
    PADHAI("Padhai", Icons.Rounded.School, Color(0xFF2563EB), TransactionType.EXPENSE),
    MANORANJAN("Fun", Icons.Rounded.Movie, Color(0xFFEA580C), TransactionType.EXPENSE),
    ANYA_EXPENSE("Anya", Icons.Rounded.MoreHoriz, Color(0xFF57606A), TransactionType.EXPENSE),

    // Income categories
    SALARY("Salary", Icons.Rounded.Work, Color(0xFF0A7D52), TransactionType.INCOME),
    BUSINESS("Business", Icons.Rounded.Storefront, Color(0xFF066C47), TransactionType.INCOME),
    FREELANCE("Freelance", Icons.Rounded.Laptop, Color(0xFF1F5F7A), TransactionType.INCOME),
    BONUS("Bonus", Icons.Rounded.WorkspacePremium, Color(0xFFD97706), TransactionType.INCOME),
    GIFT("Gift", Icons.Rounded.CardGiftcard, Color(0xFFDB2777), TransactionType.INCOME),
    REFUND("Wapas", Icons.Rounded.Replay, Color(0xFF0D9488), TransactionType.INCOME),
    ANYA_INCOME("Anya", Icons.Rounded.AccountBalanceWallet, Color(0xFF57606A), TransactionType.INCOME);

    companion object {
        fun forType(type: TransactionType): List<Category> =
            entries.filter { it.type == type }

        fun fromKey(key: String, fallbackType: TransactionType): Category =
            entries.firstOrNull { it.name == key }
                ?: if (fallbackType == TransactionType.INCOME) ANYA_INCOME else ANYA_EXPENSE
    }
}

data class CategorySummary(
    val category: Category,
    val totalAmount: Double,
    val count: Int,
    val percentage: Float
)

data class PaymentSummary(
    val mode: PaymentMode,
    val totalAmount: Double,
    val count: Int,
    val percentage: Float
)

enum class TransactionFilter(val label: String) {
    ALL("Sab"),
    EXPENSE("Kharcha"),
    INCOME("Aamdani")
}
