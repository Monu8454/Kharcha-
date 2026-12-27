package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.TransactionEntity
import com.example.data.model.Category
import com.example.data.model.CategorySummary
import com.example.data.model.PaymentMode
import com.example.data.model.PaymentSummary
import com.example.data.model.TransactionFilter
import com.example.data.model.TransactionType
import com.example.data.repository.KharchaRepository
import com.example.util.DateFormatter
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class MonthYear(
    val year: Int,
    val monthZeroBased: Int
) {
    val displayLabel: String
        get() = DateFormatter.formatMonthYear(year, monthZeroBased)

    fun shift(deltaMonths: Int): MonthYear {
        val cal = Calendar.getInstance().apply {
            clear()
            set(year, monthZeroBased, 1)
            add(Calendar.MONTH, deltaMonths)
        }
        return MonthYear(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH))
    }

    companion object {
        fun current(): MonthYear {
            val now = Calendar.getInstance()
            return MonthYear(now.get(Calendar.YEAR), now.get(Calendar.MONTH))
        }
    }
}

data class KharchaUiState(
    val selectedMonth: MonthYear = MonthYear.current(),
    val isCurrentMonth: Boolean = true,
    val filter: TransactionFilter = TransactionFilter.ALL,
    val searchQuery: String = "",
    val isSearchActive: Boolean = false,
    val monthlyTransactions: List<TransactionEntity> = emptyList(),
    val filteredTransactions: List<TransactionEntity> = emptyList(),
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val balance: Double = 0.0,
    val monthlyBudget: Double? = null,
    val expenseByCategory: List<CategorySummary> = emptyList(),
    val expenseByPayment: List<PaymentSummary> = emptyList(),
    val lifetimeIncome: Double = 0.0,
    val lifetimeExpense: Double = 0.0,
    val lifetimeCount: Int = 0
)

sealed interface UiEvent {
    data class ShowMessage(val message: String) : UiEvent
    data class ShowUndoDelete(val message: String, val deleted: TransactionEntity) : UiEvent
}

class KharchaViewModel(
    private val repository: KharchaRepository
) : ViewModel() {

    private val _selectedMonth = MutableStateFlow(MonthYear.current())
    private val _filter = MutableStateFlow(TransactionFilter.ALL)
    private val _searchQuery = MutableStateFlow("")
    private val _isSearchActive = MutableStateFlow(false)

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    val uiState: StateFlow<KharchaUiState> = combine(
        repository.allTransactions,
        repository.monthlyBudget,
        _selectedMonth,
        _filter,
        combine(_searchQuery, _isSearchActive) { query, active -> query to active }
    ) { allTx, budget, month, filter, searchPair ->
        val (searchQuery, isSearchActive) = searchPair
        val (monthStart, monthEnd) = DateFormatter.monthBounds(month.year, month.monthZeroBased)
        val monthTx = allTx.filter { it.timestamp in monthStart..monthEnd }

        val totalIncome = monthTx
            .filter { it.transactionType == TransactionType.INCOME }
            .sumOf { it.amount }
        val totalExpense = monthTx
            .filter { it.transactionType == TransactionType.EXPENSE }
            .sumOf { it.amount }

        val normalizedQuery = searchQuery.trim().lowercase()
        val filtered = monthTx.filter { tx ->
            val matchesType = when (filter) {
                TransactionFilter.ALL -> true
                TransactionFilter.EXPENSE -> tx.transactionType == TransactionType.EXPENSE
                TransactionFilter.INCOME -> tx.transactionType == TransactionType.INCOME
            }
            val matchesQuery = normalizedQuery.isEmpty() ||
                tx.note.lowercase().contains(normalizedQuery) ||
                tx.category.label.lowercase().contains(normalizedQuery) ||
                tx.paymentMode.label.lowercase().contains(normalizedQuery)
            matchesType && matchesQuery
        }

        val expenseTx = monthTx.filter { it.transactionType == TransactionType.EXPENSE }
        val expenseByCategory = expenseTx
            .groupBy { it.category }
            .map { (cat, list) ->
                val sum = list.sumOf { it.amount }
                CategorySummary(
                    category = cat,
                    totalAmount = sum,
                    count = list.size,
                    percentage = if (totalExpense > 0.0) (sum / totalExpense).toFloat() else 0f
                )
            }
            .sortedByDescending { it.totalAmount }

        val expenseByPayment = expenseTx
            .groupBy { it.paymentMode }
            .map { (mode, list) ->
                val sum = list.sumOf { it.amount }
                PaymentSummary(
                    mode = mode,
                    totalAmount = sum,
                    count = list.size,
                    percentage = if (totalExpense > 0.0) (sum / totalExpense).toFloat() else 0f
                )
            }
            .sortedByDescending { it.totalAmount }

        val lifetimeIncome = allTx
            .filter { it.transactionType == TransactionType.INCOME }
            .sumOf { it.amount }
        val lifetimeExpense = allTx
            .filter { it.transactionType == TransactionType.EXPENSE }
            .sumOf { it.amount }

        KharchaUiState(
            selectedMonth = month,
            isCurrentMonth = month == MonthYear.current(),
            filter = filter,
            searchQuery = searchQuery,
            isSearchActive = isSearchActive,
            monthlyTransactions = monthTx,
            filteredTransactions = filtered,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            balance = totalIncome - totalExpense,
            monthlyBudget = budget,
            expenseByCategory = expenseByCategory,
            expenseByPayment = expenseByPayment,
            lifetimeIncome = lifetimeIncome,
            lifetimeExpense = lifetimeExpense,
            lifetimeCount = allTx.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = KharchaUiState()
    )

    fun changeMonth(delta: Int) {
        _selectedMonth.value = _selectedMonth.value.shift(delta)
    }

    fun jumpToCurrentMonth() {
        _selectedMonth.value = MonthYear.current()
    }

    fun setFilter(filter: TransactionFilter) {
        _filter.value = filter
    }

    fun setSearchActive(active: Boolean) {
        _isSearchActive.value = active
        if (!active) _searchQuery.value = ""
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun saveTransaction(
        existingId: Long?,
        amount: Double,
        type: TransactionType,
        category: Category,
        paymentMode: PaymentMode,
        note: String,
        timestamp: Long
    ) {
        viewModelScope.launch {
            val cleanNote = note.trim()
            if (existingId == null || existingId == 0L) {
                repository.addTransaction(
                    TransactionEntity(
                        amount = amount,
                        type = type.name,
                        categoryKey = category.name,
                        paymentModeKey = paymentMode.name,
                        note = cleanNote,
                        timestamp = timestamp
                    )
                )
                _events.emit(UiEvent.ShowMessage("Entry save ho gayi"))
            } else {
                repository.updateTransaction(
                    TransactionEntity(
                        id = existingId,
                        amount = amount,
                        type = type.name,
                        categoryKey = category.name,
                        paymentModeKey = paymentMode.name,
                        note = cleanNote,
                        timestamp = timestamp
                    )
                )
                _events.emit(UiEvent.ShowMessage("Entry update ho gayi"))
            }
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
            _events.emit(UiEvent.ShowUndoDelete("Entry delete hui", transaction))
        }
    }

    fun restoreTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.restoreTransaction(transaction)
        }
    }

    fun saveMonthlyBudget(amount: Double) {
        viewModelScope.launch {
            repository.saveMonthlyBudget(amount)
            _events.emit(UiEvent.ShowMessage("Monthly budget save ho gaya"))
        }
    }

    fun clearMonthlyBudget() {
        viewModelScope.launch {
            repository.clearMonthlyBudget()
            _events.emit(UiEvent.ShowMessage("Budget hata diya gaya"))
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.deleteAllTransactions()
            _events.emit(UiEvent.ShowMessage("Saara data clear ho gaya"))
        }
    }

    class Factory(private val repository: KharchaRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return KharchaViewModel(repository) as T
        }
    }
}
