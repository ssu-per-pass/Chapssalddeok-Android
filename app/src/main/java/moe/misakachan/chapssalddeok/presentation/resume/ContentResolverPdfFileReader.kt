package moe.misakachan.chapssalddeok.presentation.resume

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** [PdfFileReader]의 안드로이드 구현. 입출력은 IO 스레드에서 한다. */
class ContentResolverPdfFileReader(private val context: Context) : PdfFileReader {
    override suspend fun info(uri: String): PdfFileInfo = withContext(Dispatchers.IO) {
        val target = Uri.parse(uri)
        var name: String? = null
        var size: Long? = null
        context.contentResolver.query(target, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME).takeIf { it >= 0 && !cursor.isNull(it) }?.let { name = cursor.getString(it) }
                cursor.getColumnIndex(OpenableColumns.SIZE).takeIf { it >= 0 && !cursor.isNull(it) }?.let { size = cursor.getLong(it) }
            }
        }
        PdfFileInfo(name ?: target.lastPathSegment ?: "resume.pdf", size)
    }

    override suspend fun readBytes(uri: String, maxBytes: Long): ByteArray = withContext(Dispatchers.IO) {
        val input = context.contentResolver.openInputStream(Uri.parse(uri)) ?: throw IOException("파일을 열 수 없어요.")
        input.use { stream ->
            val out = java.io.ByteArrayOutputStream()
            val buffer = ByteArray(16 * 1024)
            var total = 0L
            while (true) {
                val n = stream.read(buffer)
                if (n < 0) break
                total += n
                if (total > maxBytes) throw PdfTooLargeException()
                out.write(buffer, 0, n)
            }
            out.toByteArray()
        }
    }
}
