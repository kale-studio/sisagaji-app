package com.sisagaji.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sisagaji.app.data.AppDatabase
import com.sisagaji.app.data.TransactionEntity
import com.sisagaji.app.data.TransactionRepository
import com.sisagaji.app.data.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class TransactionFilter(val label: String) {
    SEMUA("Semua"),
    PEMASUKAN("Pemasukan"),
    PENGELUARAN("Pengeluaran")
}

data class FinanceUiState(
    val transactions: List<TransactionEntity> = emptyList(),
    val filteredTransactions: List<TransactionEntity> = emptyList(),
    val totalIncome: Long = 0L,
    val totalExpense: Long = 0L,
    val balance: Long = 0L,
    val selectedFilter: TransactionFilter = TransactionFilter.SEMUA,
    val searchQuery: String = ""
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TransactionRepository

    private val _filter = MutableStateFlow(TransactionFilter.SEMUA)
    private val _searchQuery = MutableStateFlow("")

    init {
        val dao = AppDatabase.getDatabase(application).transactionDao()
        repository = TransactionRepository(dao)
    }

    val uiState: StateFlow<FinanceUiState> = combine(
        repository.allTransactions,
        _filter,
        _searchQuery
    ) { transactions, filter, query ->
        val totalIncome = transactions
            .filter { it.type == TransactionType.PEMASUKAN }
            .sumOf { it.amount }
        val totalExpense = transactions
            .filter { it.type == TransactionType.PENGELUARAN }
            .sumOf { it.amount }

        val filtered = transactions.filter { item ->
            val matchesFilter = when (filter) {
                TransactionFilter.SEMUA -> true
                TransactionFilter.PEMASUKAN -> item.type == TransactionType.PEMASUKAN
                TransactionFilter.PENGELUARAN -> item.type == TransactionType.PENGELUARAN
            }
            val matchesQuery = query.isBlank() ||
                item.title.contains(query, ignoreCase = true) ||
                item.category.contains(query, ignoreCase = true) ||
                item.note.contains(query, ignoreCase = true)
            matchesFilter && matchesQuery
        }

        FinanceUiState(
            transactions = transactions,
            filteredTransactions = filtered,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            balance = totalIncome - totalExpense,
            selectedFilter = filter,
            searchQuery = query
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FinanceUiState()
    )

    fun setFilter(filter: TransactionFilter) {
        _filter.value = filter
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun saveTransaction(
        id: Long = 0L,
        title: String,
        amount: Long,
        type: TransactionType,
        category: String,
        note: String
    ) {
        viewModelScope.launch {
            val entity = TransactionEntity(
                id = id,
                title = title.trim(),
                amount = amount,
                type = type,
                category = category,
                note = note.trim(),
                timestamp = System.currentTimeMillis()
            )
            if (id == 0L) {
                repository.insert(entity)
            } else {
                repository.update(entity)
            }
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.delete(transaction)
        }
    }
}
