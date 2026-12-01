package ie.atu.mystuff.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// One thing the user owns, this is the table of the database
@Entity(tableName = "items")
data class Item(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val category: String,
    val price: Double,
    val purchaseDate: Long,
    val photoPath: String? = null,
    val currentValue: Double = price
)
