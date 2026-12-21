package network.download

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentLength
import io.ktor.http.isSuccess
import io.ktor.utils.io.readAvailable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.io.buffered
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem

class DownloadException(message: String) : Exception(message)

@Inject
@SingleIn(AppScope::class)
class FileDownloader(
    private val client: HttpClient,
) {
    // Downloads url to path. If path already has the start of the file, the rest is fetched and
    // added to it, so an interrupted download carries on. Returns the full size of the file.
    suspend fun download(
        url: String,
        path: String,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit,
    ): Long = withContext(Dispatchers.IO) {
        val file = Path(path)
        val have = SystemFileSystem.metadataOrNull(file)?.size ?: 0L

        client.prepareGet(url) {
            if (have > 0) header(HttpHeaders.Range, "bytes=$have-")
        }.execute { response ->
            // The server says the file is already complete.
            if (have > 0 && response.status == HttpStatusCode.RequestedRangeNotSatisfiable) return@execute have
            if (!response.status.isSuccess()) throw DownloadException("The server answered ${response.status.value}")

            val resuming = response.status == HttpStatusCode.PartialContent
            val start = if (resuming) have else 0L
            val total = start + (response.contentLength() ?: throw DownloadException("The size of the file is unknown"))
            var done = start
            onProgress(done, total)

            val channel = response.bodyAsChannel()
            SystemFileSystem.sink(file, append = resuming).buffered().use { sink ->
                val buffer = ByteArray(BUFFER_SIZE)
                while (true) {
                    ensureActive()
                    val read = channel.readAvailable(buffer, 0, buffer.size)
                    if (read == -1) break
                    sink.write(buffer, 0, read)
                    done += read
                    onProgress(done, total)
                }
            }
            if (done != total) throw DownloadException("The download stopped early")
            total
        }
    }
}

private const val BUFFER_SIZE = 256 * 1024
