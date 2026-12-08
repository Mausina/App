package ie.atu.mystuff.ui.items

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Checks when the save button of the form is allowed to work
class ItemFormStateTest {

    private val filledForm = ItemFormState(name = "Guitar", category = "Music", price = "450.00")

    @Test
    fun formWithEveryField_isValid() {
        assertTrue(filledForm.isValid)
    }

    @Test
    fun emptyForm_isNotValid() {
        assertFalse(ItemFormState().isValid)
    }

    @Test
    fun nameOfSpaces_isNotValid() {
        assertFalse(filledForm.copy(name = "   ").isValid)
    }

    @Test
    fun missingCategory_isNotValid() {
        assertFalse(filledForm.copy(category = "").isValid)
    }

    @Test
    fun priceOfZero_isNotValid() {
        assertFalse(filledForm.copy(price = "0").isValid)
    }

    @Test
    fun priceWithAComma_isReadAsADecimalNumber() {
        val form = filledForm.copy(price = "12,50")

        assertEquals(12.5, form.priceValue, 0.001)
        assertTrue(form.isValid)
    }

    @Test
    fun priceThatIsNotANumber_countsAsZero() {
        val form = filledForm.copy(price = "..")

        assertEquals(0.0, form.priceValue, 0.001)
        assertFalse(form.isValid)
    }
}
