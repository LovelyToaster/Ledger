package com.verdantgem.ledger.ui.screens.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.verdantgem.ledger.data.model.Budget
import com.verdantgem.ledger.data.model.Category
import com.verdantgem.ledger.data.repository.LedgerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

private fun currentMonthStart(): Long = Calendar.getInstance().apply {
    set(Calendar.DAY_OF_MONTH, 1)
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis

private fun currentMonthEnd(): Long = Calendar.getInstance().apply {
    set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
    set(Calendar.HOUR_OF_DAY, 23)
    set(Calendar.MINUTE, 59)
    set(Calendar.SECOND, 59)
    set(Calendar.MILLISECOND, 999)
}.timeInMillis

@HiltViewModel
class BudgetEditViewModel @Inject constructor(
    private val repository: LedgerRepository
) : ViewModel() {

    private val monthStart = currentMonthStart()
    private val monthEnd = currentMonthEnd()

    val budgets: StateFlow<List<Budget>> = repository.budgetsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val expenseParentCategories: StateFlow<List<Category>> = repository.allCategories
        .map { categories ->
            categories.filter { !it.isIncome && it.parentName == null }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val budgetUsages: StateFlow<Map<String, Double>> = repository
        .getCategoryBudgetUsageFlow(monthStart, monthEnd)
        .map { rows -> rows.associate { it.categorySyncUuid to it.spent } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val monthlyExpense: StateFlow<Double> = repository
        .getMonthlyExpenseFlow(monthStart, monthEnd)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    fun saveOverallBudget(amount: Double): Job = viewModelScope.launch {
        repository.saveOverallBudget(amount)
    }

    fun saveCategoryBudget(category: Category, amount: Double): Job = viewModelScope.launch {
        repository.saveCategoryBudget(category, amount)
    }

    fun clearBudget(budget: Budget): Job = viewModelScope.launch {
        repository.clearBudget(budget)
    }

    /** 兼容旧调用方，默认保存总预算。 */
    fun saveBudget(amount: Double): Job = saveOverallBudget(amount)

    /** 兼容旧调用方，默认清除总预算。 */
    fun clearBudget(): Job? = budgets.value
        .firstOrNull { it.categorySyncUuid == Budget.ALL_EXPENSES_CATEGORY_KEY }
        ?.let(::clearBudget)
}
