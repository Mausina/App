package ie.atu.mystuff.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Item::class], version = 1, exportSchema = false)
abstract class MyStuffDatabase : RoomDatabase() {

    abstract fun itemDao(): ItemDao

    companion object {
        @Volatile
        private var instance: MyStuffDatabase? = null

        // Only one database object is created for the whole app
        fun getDatabase(context: Context): MyStuffDatabase {
            return instance ?: synchronized(this) {
                val database = Room.databaseBuilder(
                    context.applicationContext,
                    MyStuffDatabase::class.java,
                    "mystuff_database"
                ).build()
                instance = database
                database
            }
        }
    }
}
