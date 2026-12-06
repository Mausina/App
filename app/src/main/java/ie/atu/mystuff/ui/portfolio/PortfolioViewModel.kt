package ie.atu.mystuff.ui.portfolio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ie.atu.mystuff.data.CategoryTotal
import ie.atu.mystuff.data.ItemRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

// Everything the portfolio screen shows, the database counts the sums itself
data class PortfolioUiState(
    val totalValue: Double = 0.0,
    val totalPaid: Double = 0.0,
    val itemCount: Int = 0,
    val categories: List<CategoryTotal> = emptyList(),
    val isLoading: Boolean = true
) {
    val change: Double get() = totalValue - totalPaid
}

class PortfolioViewModel(repository: ItemRepository) : ViewModel() {

    // Four queries watch the same table, combine sends a new state when any of them changes
    val uiState: StateFlow<PortfolioUiState> = combine(
        repository.getTotalValue(),
        repository.getTotalPaid(),
        repository.getItemCount(),
        repository.getCategoryTotals()
    ) { value, paid, count, categories ->
        PortfolioUiState(
            totalValue = value ?: 0.0,
            totalPaid = paid ?: 0.0,
            itemCount = count,
            categories = categories,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = PortfolioUiState()
    )

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
