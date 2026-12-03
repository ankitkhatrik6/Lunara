/**
 * Ankit Khatri KC (C) 2026
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0
 */

package com.lunara.app.ui.screens.wrapped

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.widget.Toast
import androidx.core.content.FileProvider
import com.lunara.app.R
import com.lunara.app.utils.ShareLinks
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.util.Locale

enum class WrappedShareKind(val label: String) {
    Minutes("Minutes Listened"),
    ListeningAge("Listening Age"),
    TopSongs("Top Songs"),
    TopArtists("Top Artists"),
    Overview("Your Year in Music"),
}

object WrappedStoryShare {
    private const val WIDTH = 1080
    private const val HEIGHT = 1920
    private const val FILE_NAME = "lunara_wrapped_story.png"

    fun share(host: Activity, state: WrappedState, kind: WrappedShareKind = WrappedShareKind.Overview) {
        val card = createCard(state, kind)
        val bitmap = renderCard(card)
        val file = File(host.cacheDir, FILE_NAME)
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()

        val options = arrayOf(
            host.getString(R.string.wrapped_share_instagram_story),
            host.getString(R.string.wrapped_share_download_device),
            host.getString(R.string.wrapped_share_copy_link),
        )
        android.app.AlertDialog.Builder(host)
            .setTitle(R.string.wrapped_share_title)
            .setItems(options) { _, choice ->
                when (choice) {
                    0 -> shareToInstagram(host, file, card.link)
                    1 -> download(host, file)
                    2 -> copyLink(host, card.link)
                }
            }
            .show()
    }

    private data class ShareCard(
        val kind: WrappedShareKind,
        val year: Int,
        val value: String,
        val details: List<String>,
        val link: String,
    )

    private fun createCard(state: WrappedState, kind: WrappedShareKind): ShareCard {
        val year = WrappedConstants.year()
        val value: String
        val details: List<String>
        when (kind) {
            WrappedShareKind.Minutes -> {
                value = NumberFormat.getNumberInstance().format(state.totalMinutes)
                details = listOf("minutes of music", "My year sounded like this.")
            }
            WrappedShareKind.ListeningAge -> {
                value = if (state.listeningAgeYears == 0) "<1" else NumberFormat.getIntegerInstance().format(state.listeningAgeYears)
                details = listOf(
                    if (state.listeningAgeYears == 0) "year of listening" else "years of listening",
                    "Measured in hours spent with music.",
                )
            }
            WrappedShareKind.TopSongs -> {
                value = "MY TOP SONGS"
                details = state.topSongs.take(5).mapIndexed { index, song ->
                    "${index + 1}. ${song.title}  /  ${song.artists.joinToString(", ") { it.name }.ifBlank { song.artistName.orEmpty() }}"
                }.ifEmpty { listOf("A new soundtrack starts here.") }
            }
            WrappedShareKind.TopArtists -> {
                value = "MY TOP ARTISTS"
                details = state.topArtists.take(5).mapIndexed { index, artist ->
                    "${index + 1}. ${artist.artist.name}"
                }.ifEmpty { listOf("More music discoveries ahead.") }
            }
            WrappedShareKind.Overview -> {
                value = NumberFormat.getNumberInstance().format(state.totalMinutes)
                details = buildList {
                    add("minutes listened")
                    state.topSongs.firstOrNull()?.let { add("Top song: ${it.title}") }
                    state.topArtists.firstOrNull()?.let { add("Top artist: ${it.artist.name}") }
                }
            }
        }
        val link = Uri.parse("${ShareLinks.SITE}/wrapped").buildUpon()
            .appendQueryParameter("kind", kind.name.lowercase())
            .appendQueryParameter("year", year.toString())
            .appendQueryParameter("value", value)
            .appendQueryParameter("details", details.joinToString("\n"))
            .build()
            .toString()
        return ShareCard(kind, year, value, details, link)
    }

    private fun renderCard(card: ShareCard): Bitmap {
        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val background = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = android.graphics.LinearGradient(
                0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(),
                intArrayOf(0xFF163A2B.toInt(), 0xFF101A20.toInt(), 0xFF433018.toInt()),
                null,
                android.graphics.Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(), background)
        canvas.drawCircle(910f, 310f, 310f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x44C9F36B })
        canvas.drawCircle(70f, 1560f, 330f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x3363D8C6 })
        canvas.drawRoundRect(RectF(54f, 54f, 1026f, 1866f), 44f, 44f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x22FFFFFF
            style = Paint.Style.STROKE
            strokeWidth = 3f
        })

        drawText(canvas, "LUNARA  /  ${card.year}", 78f, 170f, 42f, 0xFFC9F36B.toInt(), bold = true)
        drawText(canvas, card.kind.label.uppercase(Locale.getDefault()), 78f, 520f, 46f, 0xFFE5F3E9.toInt(), bold = true)
        val valueSize = if (card.value.length > 14) 68f else 112f
        drawParagraph(canvas, card.value, 78f, 600f, 900, valueSize, 0xFFFFFFFF.toInt(), bold = true, maxLines = 4)
        drawParagraph(canvas, card.details.joinToString("\n"), 78f, 990f, 900, 48f, 0xFFE1E9E2.toInt(), maxLines = 8)
        drawText(canvas, "YOUR YEAR, IN YOUR OWN SOUND.", 78f, 1710f, 33f, 0xFFC9F36B.toInt(), bold = true)
        drawText(canvas, "lunara.ankitak.com.np", 78f, 1780f, 32f, 0xDDFFFFFF.toInt())
        return bitmap
    }

    private fun drawText(canvas: Canvas, text: String, x: Float, y: Float, size: Float, color: Int, bold: Boolean = false) {
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size
            this.color = color
            typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
        }
        canvas.drawText(text, x, y, paint)
    }

    private fun drawParagraph(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        width: Int,
        size: Float,
        color: Int,
        bold: Boolean = false,
        maxLines: Int,
    ) {
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size
            this.color = color
            typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
        }
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setIncludePad(false)
            .setMaxLines(maxLines)
            .build()
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun shareToInstagram(host: Activity, file: File, link: String) {
        val uri = FileProvider.getUriForFile(host, "${host.packageName}.FileProvider", file)
        val storyIntent = Intent("com.instagram.share.ADD_TO_STORY").apply {
            setPackage("com.instagram.android")
            type = "image/png"
            putExtra("interactive_asset_uri", uri)
            putExtra("content_url", link)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            clipData = ClipData.newUri(host.contentResolver, "Lunara Wrapped", uri)
        }
        if (storyIntent.resolveActivity(host.packageManager) != null) {
            host.startActivity(storyIntent)
        } else {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, link)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                clipData = ClipData.newUri(host.contentResolver, "Lunara Wrapped", uri)
            }
            host.startActivity(Intent.createChooser(shareIntent, host.getString(R.string.wrapped_story_share)))
        }
    }

    private fun download(host: Activity, file: File) {
        val name = "Lunara-Wrapped-${System.currentTimeMillis()}.png"
        val saved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, name)
                put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            host.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)?.let { uri ->
                val output = host.contentResolver.openOutputStream(uri)
                if (output == null) {
                    host.contentResolver.delete(uri, null, null)
                    false
                } else {
                    output.use { file.inputStream().use { it.copyTo(output) } }
                    true
                }
            } ?: false
        } else {
            val directory = host.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            directory?.let { file.copyTo(File(it, name), overwrite = true); true } ?: false
        }
        Toast.makeText(host, if (saved) R.string.wrapped_share_downloaded else R.string.wrapped_share_download_failed, Toast.LENGTH_SHORT).show()
    }

    private fun copyLink(host: Activity, link: String) {
        val clipboard = host.getSystemService(ClipboardManager::class.java)
        clipboard.setPrimaryClip(ClipData.newPlainText("Lunara Wrapped", link))
        Toast.makeText(host, R.string.wrapped_share_link_copied, Toast.LENGTH_SHORT).show()
    }
}
