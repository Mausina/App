package ie.atu.mystuff.ui.items

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ie.atu.mystuff.data.Item
import ie.atu.mystuff.data.ItemRepository
import ie.atu.mystuff.data.deletePhotoFile
import ie.atu.mystuff.ui.navigation.Routes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ItemDetailUiState(
    val item: Item? = null,
    val isLoading: Boolean = true
)

class ItemDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: ItemRepository
) : ViewModel() {

    private val itemId: Long = checkNotNull(savedStateHandle[Routes.ARG_ITEM_ID])

    val uiState: StateFlow<ItemDetailUiState> = repository.getItem(itemId)
        .map { item -> ItemDetailUiState(item = item, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = ItemDetailUiState()
        )

    private val _isDeleted = MutableStateFlow(false)
    val isDeleted: StateFlow<Boolean> = _isDeleted.asStateFlow()

    fun delete() {
        val item = uiState.value.item ?: return
        viewModelScope.launch {
            repository.delete(item)
            deletePhotoFile(item.photoPath)
            _isDeleted.value = true
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
