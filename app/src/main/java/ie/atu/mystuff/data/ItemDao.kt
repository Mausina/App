package ie.atu.mystuff.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {

    @Query("SELECT * FROM items ORDER BY name ASC")
    fun getAllItems(): Flow<List<Item>>

    @Query("SELECT * FROM items WHERE id = :id")
    fun getItem(id: Long): Flow<Item?>

    @Insert
    suspend fun insert(item: Item): Long

    @Update
    suspend fun update(item: Item)

    @Delete
    suspend fun delete(item: Item)

    @Query("SELECT SUM(currentValue) FROM items")
    fun getTotalValue(): Flow<Double?>

    @Query("SELECT SUM(price) FROM items")
    fun getTotalPaid(): Flow<Double?>

    @Query("SELECT COUNT(*) FROM items")
    fun getItemCount(): Flow<Int>

    @Query("SELECT category, SUM(currentValue) AS total FROM items GROUP BY category ORDER BY total DESC")
    fun getCategoryTotals(): Flow<List<CategoryTotal>>

    // Used by the background task, it needs the items once and not as a stream
    @Query("SELECT * FROM items")
    suspend fun getAllItemsOnce(): List<Item>
}
