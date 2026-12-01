package ie.atu.mystuff

import android.app.Application
import ie.atu.mystuff.data.ItemRepository
import ie.atu.mystuff.data.MyStuffDatabase

// Keeps the database and the repository alive while the app is running
class MyStuffApplication : Application() {

    private val database by lazy { MyStuffDatabase.getDatabase(this) }

    val repository by lazy { ItemRepository(database.itemDao()) }
}
