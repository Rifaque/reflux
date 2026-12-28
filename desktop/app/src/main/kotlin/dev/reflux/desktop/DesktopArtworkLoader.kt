package dev.reflux.desktop

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asComposeImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import dev.reflux.core.model.SourceId
import dev.reflux.core.source.MediaSource
import dev.reflux.library.ArtworkCache
import dev.reflux.ui.state.ArtworkMemory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.FilterMipmap
import org.jetbrains.skia.FilterMode
import org.jetbrains.skia.Image
import org.jetbrains.skia.MipmapMode
import java.nio.file.Files
import java.nio.file.Path

/** Artwork from the disk cache, decoded with Skia at the size it is shown at, and kept in an [ArtworkMemory]. */
internal fun desktopArtwork(cache: ArtworkCache, sources: (SourceId) -> MediaSource?): ArtworkMemory<Path> = ArtworkMemory(
    scope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
    budgetBytes = 192L * 1024 * 1024,
    atOnce = 6,
    kept = cache::cached,
    fetch = { cache.get(it, sources) },
    decode = ::decodeArtwork,
)

private fun decodeArtwork(file: Path, widthPx: Int): ImageBitmap {
    val image = Image.makeFromEncoded(Files.readAllBytes(file)) // a corrupt or unsupported image throws, and the placeholder is shown
    if (image.width <= widthPx) return image.toComposeImageBitmap()
    val height = (image.height.toLong() * widthPx / image.width).toInt().coerceAtLeast(1)
    val bitmap = Bitmap().apply { allocN32Pixels(widthPx, height) }
    val pixels = bitmap.peekPixels() ?: return image.toComposeImageBitmap()
    image.scalePixels(pixels, FilterMipmap(FilterMode.LINEAR, MipmapMode.LINEAR), false)
    bitmap.setImmutable()
    return bitmap.asComposeImageBitmap()
}
