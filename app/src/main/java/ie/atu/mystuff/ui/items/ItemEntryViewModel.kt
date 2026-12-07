package ie.atu.mystuff.ui.items

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ie.atu.mystuff.data.Item
import ie.atu.mystuff.data.ItemRepository
import ie.atu.mystuff.data.SettingsStore
import ie.atu.mystuff.data.currentValueOf
import ie.atu.mystuff.data.deletePhotoFile
import ie.atu.mystuff.ui.navigation.Routes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// What the user has typed into the form so far
data class ItemFormState(
    val name: String = "",
    val category: String = "",
    val price: String = "",
    val purchaseDate: Long = System.currentTimeMillis(),
    val photoPath: String? = null
) {
    val priceValue: Double
        get() = price.replace(',', '.').toDoubleOrNull() ?: 0.0

    val isValid: Boolean
        get() = name.isNotBlank() && category.isNotBlank() && priceValue > 0.0
}

class ItemEntryViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: ItemRepository,
    private val settings: SettingsStore
) : ViewModel() {

    // The edit route carries an id, the add route does not
    private val itemId: Long? = savedStateHandle[Routes.ARG_ITEM_ID]

    val isEditing = itemId != null

    private var editedItem: Item? = null

    private val _formState = MutableStateFlow(ItemFormState())
    val formState: StateFlow<ItemFormState> = _formState.asStateFlow()

    private val _isSaved = MutableStateFlow(false)
    val isSaved: StateFlow<Boolean> = _isSaved.asStateFlow()

    init {
        if (itemId != null) {
            viewModelScope.launch {
                val item = repository.getItem(itemId).filterNotNull().first()
                editedItem = item
                _formState.value = ItemFormState(
                    name = item.name,
                    category = item.category,
                    price = item.price.toString(),
                    purchaseDate = item.purchaseDate,
                    photoPath = item.photoPath
                )
            }
        }
    }

    fun updateName(value: String) {
        _formState.value = _formState.value.copy(name = value)
    }

    fun updateCategory(value: String) {
        _formState.value = _formState.value.copy(category = value)
    }

    fun updatePrice(value: String) {
        if (value.all { it.isDigit() || it == '.' || it == ',' }) {
            _formState.value = _formState.value.copy(price = value)
        }
    }

    fun updatePurchaseDate(value: Long) {
        _formState.value = _formState.value.copy(purchaseDate = value)
    }

    fun updatePhotoPath(value: String?) {
        _formState.value = _formState.value.copy(photoPath = value)
    }

    fun save() {
        val form = _formState.value
        if (!form.isValid) return

        viewModelScope.launch {
            val existing = editedItem
            if (existing == null) {
                repository.insert(
                    Item(
                        name = form.name.trim(),
                        category = form.category,
                        price = form.priceValue,
                        purchaseDate = form.purchaseDate,
                        photoPath = form.photoPath,
                        currentValue = valueNow(form.priceValue, form.purchaseDate)
                    )
                )
            } else {
                // The old photo is not used by anything after the change, so the file goes too
                if (existing.photoPath != form.photoPath) {
                    deletePhotoFile(existing.photoPath)
                }

                // The value is counted again only when the price or the date of the item changed
                val keepValue = existing.price == form.priceValue &&
                    existing.purchaseDate == form.purchaseDate
                repository.update(
                    existing.copy(
                        name = form.name.trim(),
                        category = form.category,
                        price = form.priceValue,
                        purchaseDate = form.purchaseDate,
                        photoPath = form.photoPath,
                        currentValue = if (keepValue) {
                            existing.currentValue
                        } else {
                            valueNow(form.priceValue, form.purchaseDate)
                        }
                    )
                )
            }
            _isSaved.value = true
        }
    }

    // A thing bought years ago is worth less from the moment it is written down
    private fun valueNow(price: Double, purchaseDate: Long): Double = currentValueOf(
        price = price,
        purchaseDate = purchaseDate,
        now = System.currentTimeMillis(),
        yearlyDropPercent = settings.yearlyDropPercent.value
    )
}
