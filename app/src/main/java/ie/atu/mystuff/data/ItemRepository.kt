package ie.atu.mystuff.data

import kotlinx.coroutines.flow.Flow

// The rest of the app talks to the database through this class
class ItemRepository(private val itemDao: ItemDao) {

    fun getAllItems(): Flow<List<Item>> = itemDao.getAllItems()

    fun getItem(id: Long): Flow<Item?> = itemDao.getItem(id)

    fun getTotalValue(): Flow<Double?> = itemDao.getTotalValue()

    fun getTotalPaid(): Flow<Double?> = itemDao.getTotalPaid()

    fun getItemCount(): Flow<Int> = itemDao.getItemCount()

    fun getCategoryTotals(): Flow<List<CategoryTotal>> = itemDao.getCategoryTotals()

    suspend fun insert(item: Item): Long = itemDao.insert(item)

    suspend fun update(item: Item) = itemDao.update(item)

    suspend fun delete(item: Item) = itemDao.delete(item)

    suspend fun getAllItemsOnce(): List<Item> = itemDao.getAllItemsOnce()
}
