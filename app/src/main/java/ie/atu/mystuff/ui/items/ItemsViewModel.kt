package ie.atu.mystuff.ui.items

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ie.atu.mystuff.data.Item
import ie.atu.mystuff.data.ItemRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

// Everything the items list screen needs to draw itself
data class ItemsUiState(
    val items: List<Item> = emptyList(),
    val isLoading: Boolean = true
)

class ItemsViewModel(repository: ItemRepository) : ViewModel() {

    // The database sends a new list every time the items table changes
    val uiState: StateFlow<ItemsUiState> = repository.getAllItems()
        .map { items -> ItemsUiState(items = items, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = ItemsUiState()
        )

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
