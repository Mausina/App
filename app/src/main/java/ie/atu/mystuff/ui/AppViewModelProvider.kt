package ie.atu.mystuff.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ie.atu.mystuff.MyStuffApplication
import ie.atu.mystuff.ui.items.ItemsViewModel

// Builds every view model of the app and hands it the repository
object AppViewModelProvider {

    val Factory = viewModelFactory {
        initializer {
            ItemsViewModel(myStuffApplication().repository)
        }
    }
}

private fun CreationExtras.myStuffApplication(): MyStuffApplication =
    this[APPLICATION_KEY] as MyStuffApplication
