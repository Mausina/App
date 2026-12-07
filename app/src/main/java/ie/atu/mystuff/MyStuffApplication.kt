package ie.atu.mystuff

import android.app.Application
import ie.atu.mystuff.data.ItemRepository
import ie.atu.mystuff.data.MyStuffDatabase
import ie.atu.mystuff.data.SettingsStore
import ie.atu.mystuff.work.scheduleWeeklyValueUpdate

// Keeps the database, the repository and the settings alive while the app is running
class MyStuffApplication : Application() {

    private val database by lazy { MyStuffDatabase.getDatabase(this) }

    val repository by lazy { ItemRepository(database.itemDao()) }

    val settings by lazy { SettingsStore(this) }

    override fun onCreate() {
        super.onCreate()
        scheduleWeeklyValueUpdate(this)
    }
}
