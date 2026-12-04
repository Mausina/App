package ie.atu.mystuff.ui.navigation

// All navigation routes of the app in one place
object Routes {
    const val ITEMS = "items"
    const val PORTFOLIO = "portfolio"
    const val SETTINGS = "settings"
    const val CAMERA = "camera"

    const val ITEM_DETAIL = "item/{itemId}"
    const val ADD_ITEM = "addItem"
    const val EDIT_ITEM = "editItem/{itemId}"

    fun itemDetail(itemId: Long) = "item/$itemId"
    fun editItem(itemId: Long) = "editItem/$itemId"

    const val ARG_ITEM_ID = "itemId"

    // The camera screen hands the file of the photo back to the form screen
    const val RESULT_PHOTO_PATH = "photoPath"
}
