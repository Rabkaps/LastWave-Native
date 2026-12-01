package com.lastwave.wear.ui.screens

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w227dp-h227dp-round-xhdpi", application = Application::class)
class WearScreenPreviewRenderTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun renderPreview(name: String, content: @Composable () -> Unit) {
        composeRule.setContent(content)
        composeRule.waitForIdle()
        val raw = composeRule.onRoot().captureToImage().asAndroidBitmap()
        val circular = applyRoundWatchMask(raw)

        val outDir = File("build/outputs/previews").apply { mkdirs() }
        val outFile = File(outDir, "$name.png")
        outFile.outputStream().use { stream ->
            circular.compress(Bitmap.CompressFormat.PNG, 100, stream)
        }
    }

    private fun applyRoundWatchMask(source: Bitmap): Bitmap {
        val size = minOf(source.width, source.height)
        val output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        canvas.drawColor(Color.rgb(18, 18, 22))

        val path = Path().apply {
            addOval(0f, 0f, size.toFloat(), size.toFloat(), Path.Direction.CW)
        }
        canvas.save()
        canvas.clipPath(path)
        canvas.drawBitmap(source, 0f, 0f, Paint(Paint.ANTI_ALIAS_FLAG))
        canvas.restore()

        val bezelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.rgb(62, 67, 77)
        }
        canvas.drawOval(1.5f, 1.5f, size - 1.5f, size - 1.5f, bezelPaint)
        return output
    }

    @Test
    fun renderNowPlaying() = renderPreview("now_playing") { NowPlayingScreenPreview() }

    @Test
    fun renderBrowse() = renderPreview("browse") { BrowseScreenPreview() }

    @Test
    fun renderPlaylistDetail() = renderPreview("playlist_detail") { PlaylistDetailScreenPreview() }

    @Test
    fun renderQueue() = renderPreview("queue") { QueueScreenPreview() }

    @Test
    fun renderLyrics() = renderPreview("lyrics") { LyricsScreenPreview() }

    @Test
    fun renderSettings() = renderPreview("settings") { SettingsScreenPreview() }

    @Test
    fun renderSearch() = renderPreview("search") { SearchScreenPreview() }
}
