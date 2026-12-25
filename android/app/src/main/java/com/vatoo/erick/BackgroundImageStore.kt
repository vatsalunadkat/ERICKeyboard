package com.vatoo.erick

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import com.vatoo.erick.shared.KeyboardBackground
import com.vatoo.erick.shared.PhotoSize
import com.vatoo.erick.shared.blurPhoto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.io.OutputStream
import kotlin.math.roundToInt

/**
 * The stored copies of the photo behind the keyboard: one without a blur, and the one the keyboard shows.
 * Each version has a folder of its own. The version in the settings is the one step that makes a change, so the
 * photo of before stays complete until then, and a folder with another version is never in use.
 * The backup rules in `res/xml` leave the copies out, so they never leave the device.
 */
class BackgroundImageStore(context: Context, private val preferencesManager: PreferencesManager) {
    private val contentResolver = context.contentResolver
    private val rootFolder = File(context.filesDir, "keyboard_background")

    /** Stores a small copy of the photo, or returns false and changes nothing when that does not work. */
    suspend fun setPhoto(uri: Uri): Boolean = change {
        storeNewVersion { settings, folder ->
            val photo = readPhoto(uri) ?: throw IOException()
            writePhoto(originalFile(folder), photo)
            writePhoto(shownFile(folder), blurred(photo, settings.blur))
            settings.blur
        }
    }

    /** Makes the shown copy again from the one without a blur, or returns false and changes nothing. */
    suspend fun setBlur(blur: Int): Boolean = change {
        storeNewVersion { settings, folder ->
            val currentOriginal = originalFile(versionFolder(settings.version))
            val photo = BitmapFactory.decodeFile(currentOriginal.path) ?: throw IOException()
            writeFile(originalFile(folder)) { stream -> currentOriginal.inputStream().use { it.copyTo(stream) } }
            writePhoto(shownFile(folder), blurred(photo, blur))
            blur
        }
    }

    /** Returns false and changes nothing when the settings cannot be saved, as on a full disk. */
    suspend fun remove(): Boolean = change {
        try {
            preferencesManager.removeBackgroundImage()
        } catch (_: IOException) {
            return@change false
        }
        rootFolder.deleteRecursively()
        true
    }

    /** Deletes what an interrupted change has left behind. */
    suspend fun deleteUnusedCopies() = change {
        deleteFoldersExcept(preferencesManager.backgroundImage.first().version)
    }

    /** The photo as the keyboard shows it, or null when there is none or the file is broken. */
    suspend fun loadShownPhoto(version: Long): Bitmap? = withContext(Dispatchers.IO) {
        try {
            if (version != 0L) BitmapFactory.decodeFile(shownFile(versionFolder(version)).path) else null
        } catch (_: OutOfMemoryError) {
            null
        }
    }

    /** [writeCopies] fills the new folder with both copies and returns the blur of the shown one. */
    private suspend fun storeNewVersion(writeCopies: (BackgroundImageSettings, File) -> Int): Boolean {
        var newFolder: File? = null
        val storedVersion = try {
            val settings = preferencesManager.backgroundImage.first()
            // Never the number of an earlier photo: a keyboard that missed the change must still see a new one
            val newVersion = maxOf(System.currentTimeMillis(), settings.version + 1)
            val folder = versionFolder(newVersion).also { newFolder = it }
            if (!folder.mkdirs()) throw IOException()
            preferencesManager.setBackgroundImage(newVersion, blur = writeCopies(settings, folder))
            newVersion
        } catch (_: Exception) {
            // The photo comes from another app, which can fail in any way. Its address must not go into a log.
            null
        } catch (_: OutOfMemoryError) {
            null
        }
        if (storedVersion == null) {
            newFolder?.deleteRecursively()
            return false
        }
        deleteFoldersExcept(storedVersion)
        return true
    }

    /** One change at a time, and each one runs to its end, also when the user closes the settings. */
    private suspend fun <T> change(block: suspend () -> T): T =
        withContext(NonCancellable + Dispatchers.IO) { changeLock.withLock { block() } }

    private fun versionFolder(version: Long) = File(rootFolder, version.toString())

    private fun originalFile(folder: File) = File(folder, "original.jpg")

    private fun shownFile(folder: File) = File(folder, "shown.jpg")

    private fun deleteFoldersExcept(version: Long) {
        rootFolder.listFiles()?.filter { it.name != version.toString() }?.forEach { it.deleteRecursively() }
    }

    private fun writePhoto(file: File, photo: Bitmap) = writeFile(file) { stream ->
        if (!photo.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, stream)) throw IOException()
    }

    /** The file is on the disk before the settings can name its version. */
    private fun writeFile(file: File, write: (OutputStream) -> Unit) {
        file.outputStream().use { stream ->
            write(stream)
            stream.fd.sync()
        }
    }

    private fun blurred(photo: Bitmap, blur: Int): Bitmap {
        val sigma = KeyboardBackground.blurSigma(blur, PhotoSize(photo.width, photo.height))
        if (sigma == 0f) return photo
        val pixels = IntArray(photo.width * photo.height)
        photo.getPixels(pixels, 0, photo.width, 0, 0, photo.width, photo.height)
        blurPhoto(pixels, photo.width, photo.height, sigma)
        return Bitmap.createBitmap(pixels, photo.width, photo.height, Bitmap.Config.ARGB_8888)
    }

    // --- Read a photo at a reduced size and turn it the right way up ---

    private fun readPhoto(uri: Uri): Bitmap? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) readWithImageDecoder(uri) else readWithBitmapFactory(uri)

    @RequiresApi(Build.VERSION_CODES.P)
    private fun readWithImageDecoder(uri: Uri): Bitmap {
        // ImageDecoder turns the photo by itself, and its sizes are those of the turned photo
        val decoded = ImageDecoder.decodeBitmap(ImageDecoder.createSource(contentResolver, uri)) { decoder, info, _ ->
            val size = KeyboardBackground.storedSize(info.size.width, info.size.height)
            decoder.setTargetSize(size.width, size.height)
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        }
        return redraw(decoded, Matrix())
    }

    private fun readWithBitmapFactory(uri: Uri): Bitmap? {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        openPhoto(uri).use { BitmapFactory.decodeStream(it, null, options) }
        if (options.outWidth <= 0 || options.outHeight <= 0) return null

        val size = KeyboardBackground.storedSize(options.outWidth, options.outHeight)
        var sampleSize = 1
        while (options.outWidth / (sampleSize * 2) >= size.width && options.outHeight / (sampleSize * 2) >= size.height) {
            sampleSize *= 2
        }
        options.inJustDecodeBounds = false
        options.inSampleSize = sampleSize
        val decoded = openPhoto(uri).use { BitmapFactory.decodeStream(it, null, options) } ?: return null
        val orientation = openPhoto(uri).use {
            ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        }
        return redraw(decoded, orientationMatrix(orientation))
    }

    private fun openPhoto(uri: Uri) = contentResolver.openInputStream(uri) ?: throw IOException()

    private fun orientationMatrix(orientation: Int) = Matrix().apply {
        when (orientation) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> setScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> setRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> setScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                setRotate(90f)
                postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_90 -> setRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                setRotate(-90f)
                postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_270 -> setRotate(-90f)
        }
    }

    /** Draws the photo on a new black picture, so that nothing but its pixels is left, also no transparency. */
    private fun redraw(photo: Bitmap, matrix: Matrix): Bitmap {
        val bounds = RectF(0f, 0f, photo.width.toFloat(), photo.height.toFloat())
        matrix.mapRect(bounds)
        val size = KeyboardBackground.storedSize(bounds.width().roundToInt(), bounds.height().roundToInt())
        matrix.postTranslate(-bounds.left, -bounds.top)
        matrix.postScale(size.width / bounds.width(), size.height / bounds.height())
        val result = Bitmap.createBitmap(size.width, size.height, Bitmap.Config.ARGB_8888)
        Canvas(result).apply {
            drawColor(Color.BLACK)
            drawBitmap(photo, matrix, Paint(Paint.FILTER_BITMAP_FLAG))
        }
        return result
    }

    private companion object {
        const val JPEG_QUALITY = 90
        val changeLock = Mutex()
    }
}
