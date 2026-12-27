package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.Category
import com.example.data.model.PaymentMode
import com.example.data.model.TransactionType

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val amount: Double,
    val type: String,
    val categoryKey: String,
    val paymentModeKey: String,
    val note: String,
    val timestamp: Long
) {
    val transactionType: TransactionType
        get() = TransactionType.fromKey(type)

    val category: Category
        get() = Category.fromKey(categoryKey, transactionType)

    val paymentMode: PaymentMode
        get() = PaymentMode.fromKey(paymentModeKey)
}
