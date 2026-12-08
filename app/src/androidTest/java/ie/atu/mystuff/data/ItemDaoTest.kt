package ie.atu.mystuff.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

// The database lives in memory only while the test runs, the real file is never touched
@RunWith(AndroidJUnit4::class)
class ItemDaoTest {

    private lateinit var database: MyStuffDatabase
    private lateinit var dao: ItemDao

    private val guitar = Item(
        name = "Guitar",
        category = "Music",
        price = 450.0,
        purchaseDate = 1_764_000_000_000L,
        currentValue = 440.0
    )

    private val laptop = Item(
        name = "Laptop",
        category = "Electronics",
        price = 900.0,
        purchaseDate = 1_700_000_000_000L,
        currentValue = 800.0
    )

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, MyStuffDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = database.itemDao()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun insertedItem_isReadBackWithItsNewId() = runBlocking {
        val id = dao.insert(guitar)

        val saved = dao.getItem(id).first()
        assertEquals("Guitar", saved?.name)
        assertEquals(450.0, saved?.price ?: 0.0, 0.001)
        assertTrue(id > 0)
    }

    @Test
    fun items_comeBackSortedByName() = runBlocking {
        dao.insert(laptop)
        dao.insert(guitar)

        val names = dao.getAllItems().first().map { it.name }
        assertEquals(listOf("Guitar", "Laptop"), names)
    }

    @Test
    fun updatedItem_keepsItsIdAndTakesTheNewValues() = runBlocking {
        val id = dao.insert(guitar)
        val saved = dao.getItem(id).first()

        dao.update(saved!!.copy(name = "Bass guitar", currentValue = 400.0))

        val changed = dao.getItem(id).first()
        assertEquals("Bass guitar", changed?.name)
        assertEquals(400.0, changed?.currentValue ?: 0.0, 0.001)
        assertEquals(1, dao.getItemCount().first())
    }

    @Test
    fun deletedItem_isGone() = runBlocking {
        val id = dao.insert(guitar)
        val saved = dao.getItem(id).first()

        dao.delete(saved!!)

        assertNull(dao.getItem(id).first())
        assertEquals(0, dao.getItemCount().first())
    }

    @Test
    fun totals_addUpThePricesAndTheValues() = runBlocking {
        dao.insert(guitar)
        dao.insert(laptop)

        assertEquals(1350.0, dao.getTotalPaid().first() ?: 0.0, 0.001)
        assertEquals(1240.0, dao.getTotalValue().first() ?: 0.0, 0.001)
        assertEquals(2, dao.getItemCount().first())
    }

    @Test
    fun emptyTable_hasNoTotal() = runBlocking {
        assertNull(dao.getTotalValue().first())
        assertEquals(0, dao.getItemCount().first())
    }

    @Test
    fun categoryTotals_areGroupedAndTheBiggestComesFirst() = runBlocking {
        dao.insert(guitar)
        dao.insert(laptop)
        dao.insert(guitar.copy(name = "Amplifier", currentValue = 100.0))

        val totals = dao.getCategoryTotals().first()
        assertEquals(2, totals.size)
        assertEquals("Electronics", totals[0].category)
        assertEquals(800.0, totals[0].total, 0.001)
        assertEquals("Music", totals[1].category)
        assertEquals(540.0, totals[1].total, 0.001)
    }

    @Test
    fun itemsOnce_returnsEverythingForTheBackgroundTask() = runBlocking {
        dao.insert(guitar)
        dao.insert(laptop)

        assertEquals(2, dao.getAllItemsOnce().size)
    }
}
