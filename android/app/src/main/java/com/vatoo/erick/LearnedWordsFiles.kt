package com.vatoo.erick

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import com.vatoo.erick.shared.LearnedWords
import com.vatoo.erick.shared.LearnedWordsFile
import com.vatoo.erick.shared.LearnedWordsFileProblem
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.InputStream

/** Reads and writes the files of the Learned Words screen. Call the functions away from the main thread. */
class LearnedWordsFiles(private val context: Context) {
    // res/xml/file_paths.xml gives the share sheet this folder, and nothing else
    private val exportFolder = File(context.cacheDir, "learned_words")

    /** Writes [text] to a file that only the app the user chooses can read, and returns the intent to share it. */
    @Throws(IOException::class)
    fun export(fileName: String, text: String): Intent {
        deleteExports()
        exportFolder.mkdirs()
        val file = File(exportFolder, fileName).apply { writeText(text) }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", file)
        return Intent(Intent.ACTION_SEND)
            .setType("application/json")
            .putExtra(Intent.EXTRA_STREAM, uri)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    /** The other app may still read a file after the share sheet closes, so an export stays until the next visit. */
    fun deleteExports() {
        exportFolder.deleteRecursively()
    }

    fun read(uri: Uri): LearnedWordsFile {
        return try {
            if ((sizeOf(uri) ?: 0) > LearnedWords.MAX_FILE_BYTES) {
                return LearnedWordsFile.Refused(LearnedWordsFileProblem.TOO_LARGE)
            }
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readUpTo(LearnedWords.MAX_FILE_BYTES + 1) }
            when {
                bytes == null -> LearnedWordsFile.Refused(LearnedWordsFileProblem.BROKEN)
                // Not every app gives the size of its file before
                bytes.size > LearnedWords.MAX_FILE_BYTES -> LearnedWordsFile.Refused(LearnedWordsFileProblem.TOO_LARGE)
                else -> LearnedWords.readFile(bytes.decodeToString(throwOnInvalidSequence = true))
            }
        } catch (_: IOException) {
            LearnedWordsFile.Refused(LearnedWordsFileProblem.BROKEN)
        } catch (_: SecurityException) {
            LearnedWordsFile.Refused(LearnedWordsFileProblem.BROKEN)
        }
    }

    private fun sizeOf(uri: Uri): Long? =
        context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst() && !cursor.isNull(0)) cursor.getLong(0) else null
        }

    private fun InputStream.readUpTo(limit: Int): ByteArray {
        val result = ByteArrayOutputStream()
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        while (result.size() < limit) {
            val count = read(buffer, 0, minOf(buffer.size, limit - result.size()))
            if (count == -1) break
            result.write(buffer, 0, count)
        }
        return result.toByteArray()
    }
}
