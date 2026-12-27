package com.example.data.repository

import com.example.data.local.BudgetPreferences
import com.example.data.local.TransactionDao
import com.example.data.local.TransactionEntity
import kotlinx.coroutines.flow.Flow

class KharchaRepository(
    private val transactionDao: TransactionDao,
    private val budgetPreferences: BudgetPreferences
) {
    val allTransactions: Flow<List<TransactionEntity>> = transactionDao.observeAll()
    val monthlyBudget: Flow<Double?> = budgetPreferences.monthlyBudgetFlow

    suspend fun addTransaction(transaction: TransactionEntity): Long =
        transactionDao.insert(transaction)

    suspend fun updateTransaction(transaction: TransactionEntity) =
        transactionDao.update(transaction)

    suspend fun deleteTransaction(transaction: TransactionEntity) =
        transactionDao.delete(transaction)

    suspend fun restoreTransaction(transaction: TransactionEntity) =
        transactionDao.insert(transaction)

    suspend fun deleteAllTransactions() =
        transactionDao.deleteAll()

    suspend fun saveMonthlyBudget(amount: Double) =
        budgetPreferences.saveMonthlyBudget(amount)

    suspend fun clearMonthlyBudget() =
        budgetPreferences.clearMonthlyBudget()
}
