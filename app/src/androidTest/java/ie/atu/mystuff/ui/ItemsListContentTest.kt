package ie.atu.mystuff.ui

import android.content.Context
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ie.atu.mystuff.R
import ie.atu.mystuff.data.Item
import ie.atu.mystuff.ui.screens.ItemsListContent
import ie.atu.mystuff.ui.theme.MyStuffTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

// Drives the real list screen on the device and reads what the user would see
@RunWith(AndroidJUnit4::class)
class ItemsListContentTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    private val guitar = Item(
        id = 7,
        name = "Guitar",
        category = "Music",
        price = 450.0,
        purchaseDate = 1_764_720_000_000L,
        currentValue = 449.51
    )

    private fun showList(
        items: List<Item>,
        isLoading: Boolean = false,
        onItemClick: (Long) -> Unit = {},
        onAddClick: () -> Unit = {}
    ) {
        composeRule.setContent {
            MyStuffTheme {
                ItemsListContent(
                    items = items,
                    isLoading = isLoading,
                    contentPadding = PaddingValues(),
                    onItemClick = onItemClick,
                    onAddClick = onAddClick
                )
            }
        }
    }

    @Test
    fun emptyList_showsTheMessageAboutNoItems() {
        showList(items = emptyList())

        composeRule.onNodeWithText(context.getString(R.string.items_empty)).assertIsDisplayed()
    }

    @Test
    fun whileTheDatabaseIsRead_theMessageIsNotShown() {
        showList(items = emptyList(), isLoading = true)

        composeRule.onNodeWithText(context.getString(R.string.items_empty)).assertDoesNotExist()
    }

    @Test
    fun item_showsItsNameCategoryAndValue() {
        showList(items = listOf(guitar))

        composeRule.onNodeWithText("Guitar").assertIsDisplayed()
        composeRule.onNodeWithText("Music").assertIsDisplayed()
        composeRule.onNodeWithText("449.51 EUR").assertIsDisplayed()
    }

    @Test
    fun tapOnAnItem_reportsItsId() {
        var clickedId = 0L
        showList(items = listOf(guitar), onItemClick = { clickedId = it })

        composeRule.onNodeWithText("Guitar").performClick()

        assertEquals(7L, clickedId)
    }

    @Test
    fun tapOnThePlusButton_opensTheForm() {
        var addClicks = 0
        showList(items = listOf(guitar), onAddClick = { addClicks++ })

        composeRule.onNodeWithContentDescription(context.getString(R.string.action_add_item))
            .performClick()

        assertEquals(1, addClicks)
    }
}
