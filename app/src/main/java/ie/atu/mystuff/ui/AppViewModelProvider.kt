package ie.atu.mystuff.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ie.atu.mystuff.MyStuffApplication
import ie.atu.mystuff.ui.items.ItemDetailViewModel
import ie.atu.mystuff.ui.items.ItemEntryViewModel
import ie.atu.mystuff.ui.items.ItemsViewModel
import ie.atu.mystuff.ui.portfolio.PortfolioViewModel
import ie.atu.mystuff.ui.settings.SettingsViewModel

// Builds every view model of the app and hands it the repository
object AppViewModelProvider {

    val Factory = viewModelFactory {
        initializer {
            ItemsViewModel(myStuffApplication().repository)
        }
        initializer {
            ItemEntryViewModel(
                createSavedStateHandle(),
                myStuffApplication().repository,
                myStuffApplication().settings
            )
        }
        initializer {
            ItemDetailViewModel(createSavedStateHandle(), myStuffApplication().repository)
        }
        initializer {
            PortfolioViewModel(myStuffApplication().repository)
        }
        initializer {
            SettingsViewModel(myStuffApplication())
        }
    }
}

private fun CreationExtras.myStuffApplication(): MyStuffApplication =
    this[APPLICATION_KEY] as MyStuffApplication
