package ie.atu.mystuff.data

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val FILE_NAME = "mystuff_settings"
private const val KEY_YEARLY_DROP = "yearlyDropPercent"
private const val KEY_LAST_UPDATE = "lastUpdate"

// Two small settings, they live in a preferences file because the database is only for the things
class SettingsStore(context: Context) {

    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    private val _yearlyDropPercent = MutableStateFlow(
        preferences.getInt(KEY_YEARLY_DROP, DEFAULT_YEARLY_DROP_PERCENT)
    )
    val yearlyDropPercent: StateFlow<Int> = _yearlyDropPercent.asStateFlow()

    private val _lastUpdate = MutableStateFlow(preferences.getLong(KEY_LAST_UPDATE, 0L))
    val lastUpdate: StateFlow<Long> = _lastUpdate.asStateFlow()

    fun setYearlyDropPercent(value: Int) {
        preferences.edit { putInt(KEY_YEARLY_DROP, value) }
        _yearlyDropPercent.value = value
    }

    fun setLastUpdate(millis: Long) {
        preferences.edit { putLong(KEY_LAST_UPDATE, millis) }
        _lastUpdate.value = millis
    }
}
