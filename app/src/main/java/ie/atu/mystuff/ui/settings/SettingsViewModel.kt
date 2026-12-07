package ie.atu.mystuff.ui.settings

import androidx.lifecycle.ViewModel
import ie.atu.mystuff.MyStuffApplication
import ie.atu.mystuff.work.runValueUpdateNow
import kotlinx.coroutines.flow.StateFlow

class SettingsViewModel(private val application: MyStuffApplication) : ViewModel() {

    val yearlyDropPercent: StateFlow<Int> = application.settings.yearlyDropPercent

    val lastUpdate: StateFlow<Long> = application.settings.lastUpdate

    // A new percent means nothing until the values are counted again, so both go together
    fun updateYearlyDropPercent(value: Int) {
        application.settings.setYearlyDropPercent(value)
        runValueUpdateNow(application)
    }

    fun recalculateNow() {
        runValueUpdateNow(application)
    }
}
