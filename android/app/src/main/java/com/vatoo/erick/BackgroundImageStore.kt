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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import kotlin.math.roundToInt

/**
 * The stored copies of the photo behind the keyboard: one without a blur, and the one the keyboard shows.
 * The backup rules in `res/xml` leave the folder out, so the copies never leave the device.
 */
class BackgroundImageStore(context: Context, private val preferencesManager: PreferencesManager) {
    private val contentResolver = context.contentResolver
    private val folder = File(context.filesDir, "keyboard_background")
    private val originalFile = File(folder, "original.jpg")
    private val shownFile = File(folder, "shown.jpg")

    /** Stores a small copy of the photo, or returns false and changes nothing when that does not work. */
    suspend fun setPhoto(uri: Uri): Boolean = change {
        store(blur = preferencesManager.backgroundImage.first().blur, isNewPhoto = true) { readPhoto(uri) }
    }

    /** Makes the shown copy again from the one without a blur, or returns false and changes nothing. */
    suspend fun setBlur(blur: Int): Boolean = change {
        store(blur, isNewPhoto = false) { decodeFile(originalFile) }
    }

    suspend fun remove() = change {
        preferencesManager.removeBackgroundImage()
        folder.deleteRecursively()
        Unit
    }

    /** The photo as the keyboard shows it, or null when there is none or the file is broken. */
    suspend fun loadShownPhoto(): Bitmap? = withContext(Dispatchers.IO) { decodeFile(shownFile) }

    private suspend fun store(blur: Int, isNewPhoto: Boolean, readPhoto: () -> Bitmap?): Boolean {
        try {
            val photo = readPhoto() ?: return false
            val newOriginal = if (isNewPhoto) writeTemporaryFile(originalFile, photo) else null
            val newShown = writeTemporaryFile(shownFile, blurred(photo, blur))
            newOriginal?.let { replace(originalFile, it) }
            replace(shownFile, newShown)
        } catch (_: Exception) {
            // The photo comes from another app, which can fail in any way. Its address must not go into a log.
            return false
        } catch (_: OutOfMemoryError) {
            return false
        }
        preferencesManager.setBackgroundImage(newVersion(), blur)
        return true
    }

    /** One change at a time, and each one runs to its end, also when the user closes the settings. */
    private suspend fun <T> change(block: suspend () -> T): T =
        withContext(NonCancellable + Dispatchers.IO) { changeLock.withLock { block() } }

    /** Never the number of an earlier photo: a keyboard that missed the change must still see a new one. */
    private fun newVersion(): Long = System.currentTimeMillis()

    private fun decodeFile(file: File): Bitmap? = try {
        BitmapFactory.decodeFile(file.path)
    } catch (_: OutOfMemoryError) {
        null
    }

    // A keyboard that opens during a change must never read half a file, so a file is complete before it gets its name
    private fun writeTemporaryFile(file: File, photo: Bitmap): File {
        folder.mkdirs()
        val temporaryFile = File(folder, "${file.name}.tmp")
        temporaryFile.outputStream().use { stream ->
            if (!photo.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, stream)) throw IOException()
            stream.fd.sync()
        }
        return temporaryFile
    }

    private fun replace(file: File, newFile: File) {
        if (!newFile.renameTo(file)) throw IOException()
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
