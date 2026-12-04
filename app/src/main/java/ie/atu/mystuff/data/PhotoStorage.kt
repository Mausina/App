package ie.atu.mystuff.data

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val PHOTO_DIRECTORY = "photos"

// The photos live inside the private folder of the app, so no storage permission is needed
fun createPhotoFile(context: Context): File {
    val directory = File(context.filesDir, PHOTO_DIRECTORY)
    directory.mkdirs()
    val stamp = SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.UK).format(Date())
    return File(directory, "photo_$stamp.jpg")
}

fun deletePhotoFile(photoPath: String?) {
    val file = File(photoPath ?: return)
    if (file.exists()) {
        file.delete()
    }
}
