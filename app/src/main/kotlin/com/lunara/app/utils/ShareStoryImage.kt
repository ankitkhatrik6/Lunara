/**
 * Ankit Khatri KC (C) 2026
 * Licensed under GPL-3.0
 */

package com.lunara.app.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.TextPaint
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.createBitmap
import androidx.core.graphics.drawable.toBitmap
import androidx.core.graphics.withClip
import coil3.ImageLoader
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.toBitmap
import com.lunara.app.R
import com.lunara.app.ui.utils.resize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/**
 * Draws the picture a share produces: an Instagram-story-sized card, the way Spotify wraps a song
 * before it goes out. The artwork fills the frame — a big cover up top, the same art blown up
 * behind a dark veil — with the title, the artist, the Lunara icon and a "Listen on Lunara"
 * sign-off. No QR, no link text: the link already travels with the picture when it is sent.
 *
 * Everything is drawn onto a plain [Canvas] rather than composed, because the result has to exist
 * as a PNG on disk that another app (Instagram, WhatsApp) can pick up - there is no view to
 * screenshot. The dimensions are the story ratio, 1080x1920, fixed so the output is identical on
 * every phone.
 */
object ShareStoryImage {

    data class Entry(
        val title: String,
        val subtitle: String,
        val coverArtUrl: String?,
    )

    private const val WIDTH = 1080
    private const val HEIGHT = 1920
        entries: List<Entry> = emptyList(),
        wrappedFooterLabel: String? = null,

    // Lunara's palette, matching the app theme. Used as the backdrop when the artwork has no
    // image to show (a blank cover, or a failed load) so the card is never a grey void.
    private const val FALLBACK_TOP = 0xFF1ED760.toInt()
    private const val FALLBACK_BOTTOM = 0xFF0A2A16.toInt()
            val cover = loadCover(context, coverArtUrl, 1080)
            val entryCovers = entries.map { loadCover(context, it.coverArtUrl, 256) }
        title: String,
        artist: String,
        kindLabel: String,
        useBrandTypography: Boolean = false,
    ): Bitmap =
        withContext(Dispatchers.Default) {
            val bitmap = createBitmap(WIDTH, HEIGHT)
            if (entries.isNotEmpty()) {
                drawWrappedEntries(canvas, title, kindLabel, entries, entryCovers, titleTypeface)
            } else {
                drawCover(canvas, cover)
                drawText(canvas, title, artist, kindLabel, titleTypeface)
            }
            if (wrappedFooterLabel != null) {
                drawWrappedFooter(canvas, context, wrappedFooterLabel)
            } else {
                drawFooter(canvas, context)
            }
            var cover: Bitmap? = null
            entryCovers.forEach { it?.recycle() }
            if (!coverArtUrl.isNullOrBlank()) {
                cover =
                    runCatching {

    private suspend fun loadCover(context: Context, url: String?, size: Int): Bitmap? {
        if (url.isNullOrBlank()) return null
        return runCatching {
            val request =
                ImageRequest.Builder(context)
                    .data(url.resize(width = size, height = size))
                    .size(size)
                    .allowHardware(false)
                    .build()
            imageLoader(context).execute(request).image?.toBitmap()?.let { scaleToCover(it, size, size) }
        }.getOrNull()
    }
                        // The raw thumbnail is ~60px, which is where the blur came from. Ask the
                        // server for the large copy (see resize()) so the card is drawn sharp.
                        val sharpUrl = coverArtUrl.resize(width = 1080, height = 1080)
                        val request =
                            ImageRequest
                                .Builder(context)
                                .data(sharpUrl)
                                .size(1080)
                                .allowHardware(false)
                                .build()
                        imageLoader(context).execute(request).image?.toBitmap()?.let { scaleToCover(it, 1080, 1080) }
                    }.getOrNull()
            }

            drawBackdrop(canvas, cover)
            drawCover(canvas, cover)
            val titleTypeface = if (useBrandTypography) {
                ResourcesCompat.getFont(context, R.font.bbh_bartle_regular)
            } else {
                null
            }
            drawText(canvas, title, artist, kindLabel, titleTypeface)
            drawFooter(canvas, context)
            cover?.recycle()

            bitmap
        }

    /** The backdrop: the artwork blown up behind a dark veil, or Lunara green on failure. */
    private fun drawBackdrop(
        canvas: Canvas,
        cover: Bitmap?,
    ) {
        val paint = Paint()
        if (cover != null) {
            val full = scaleToCover(cover, WIDTH, HEIGHT)
            canvas.drawBitmap(full, null, RectF(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat()), paint)
            if (full !== cover) full.recycle()
            paint.shader =
                LinearGradient(
                    0f, 0f, 0f, HEIGHT.toFloat(),
                    0x99000000.toInt(), 0xE6000000.toInt(),
                    Shader.TileMode.CLAMP,
                )
            canvas.drawRect(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(), paint)
        } else {
            paint.shader =
                LinearGradient(
                    0f, 0f, 0f, HEIGHT.toFloat(),
                    FALLBACK_TOP, FALLBACK_BOTTOM,
                    Shader.TileMode.CLAMP,
                )
            canvas.drawRect(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(), paint)
        }
    }

    /**
     * Scales [src] so it covers [width]x[height], cropping the overflow the way a centerCrop
     * ImageView does. Needed because the artwork arrives at its own size while the backdrop
     * needs the full card.
     */
    private fun scaleToCover(
        src: Bitmap,
        width: Int,
        height: Int,
    ): Bitmap {
        val scale = maxOf(width / src.width.toFloat(), height / src.height.toFloat())
        val scaled =
            Bitmap.createScaledBitmap(
                src,
                (src.width * scale).roundToInt().coerceAtLeast(1),
                (src.height * scale).roundToInt().coerceAtLeast(1),
                true,
            )
        val x = ((scaled.width - width) / 2).coerceAtLeast(0)
        val y = ((scaled.height - height) / 2).coerceAtLeast(0)
        val cropped = Bitmap.createBitmap(scaled, x, y, width.coerceAtMost(scaled.width), height.coerceAtMost(scaled.height))
        if (scaled !== src && scaled !== cropped) scaled.recycle()
        return cropped
    }

    /** The artwork itself: a big rounded square, high up the card. */
    private fun drawCover(
        canvas: Canvas,
        cover: Bitmap?,
    ) {
        val size = WIDTH * 0.78f
        val left = (WIDTH - size) / 2f
        val top = HEIGHT * 0.10f
        val rect = RectF(left, top, left + size, top + size)
        // A dark bed, so a failed load still reads as a deliberate panel rather than a hole.
        canvas.drawRoundRect(rect, 56f, 56f, Paint().apply { color = 0x40000000.toInt() })
        if (cover != null) {
            val paint = Paint().apply { isAntiAlias = true }
            canvas.withClip(Path().apply { addRoundRect(rect, 56f, 56f, Path.Direction.CW) }) {
                drawBitmap(cover, null, rect, paint)
            }
        }
    }

    /**
     * The pill (SONG, ALBUM, PLAYLIST, ARTIST), the title, and the artist, centred under the
     * artwork. Sized for a story viewed full-screen: readable without squinting.
     */
    private fun drawText(
        canvas: Canvas,
        title: String,
        artist: String,
        kindLabel: String,
        titleTypeface: Typeface?,
    ) {
        val center = WIDTH / 2f
        var y = HEIGHT * 0.10f + WIDTH * 0.78f + 72f

        val pillPaint =
            TextPaint().apply {
                color = INK
                textSize = 40f
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                letterSpacing = 0.22f
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
        canvas.drawText(kindLabel.uppercase(), center, y, pillPaint)
        y += 104f

        val titlePaint =
            TextPaint().apply {
                color = INK
                textSize = 76f
                typeface = titleTypeface ?: Typeface.create("sans-serif", Typeface.BOLD)
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
        y = drawCentred(canvas, title.ifBlank { "Unknown" }, titlePaint, y, maxLines = 3)

        if (artist.isNotBlank()) {
            val artistPaint =
                TextPaint().apply {
                    color = INK_SOFT
                    textSize = 52f
                    textAlign = Paint.Align.CENTER
                    isAntiAlias = true
                }
            y += 24f
            drawCentred(canvas, artist, artistPaint, y, maxLines = 2)
        }
    }

    private fun drawWrappedEntries(
        canvas: Canvas,
        title: String,
        kindLabel: String,
        entries: List<Entry>,
        covers: List<Bitmap?>,
        titleTypeface: Typeface?,
    ) {
        val center = WIDTH / 2f
        val eyebrow = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFC9F36B.toInt()
            textSize = 34f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            letterSpacing = 0.12f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(kindLabel.uppercase(), center, 152f, eyebrow)

        val heading = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = INK
            textSize = 72f
            typeface = titleTypeface ?: Typeface.create("sans-serif", Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(title, center, 270f, heading)

        val left = 74f
        val artSize = 154f
        val artX = left
        val textX = left + artSize + 28f
        val textWidth = WIDTH - textX.toInt() - 70
        val firstTop = 350f
        val rowHeight = 246f

        entries.take(5).forEachIndexed { index, entry ->
            val top = firstTop + index * rowHeight
            val artRect = RectF(artX, top, artX + artSize, top + artSize)
            val artPath = Path().apply {
                addRoundRect(artRect, 18f, 18f, Path.Direction.CW)
            }
            canvas.drawRoundRect(artRect, 18f, 18f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x44FFFFFF })
            covers.getOrNull(index)?.let { image ->
                canvas.withClip(artPath) {
                    drawBitmap(image, null, artRect, Paint(Paint.ANTI_ALIAS_FLAG).apply { isFilterBitmap = true })
                }
            }

            val numberPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFC9F36B.toInt()
                textSize = 34f
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            }
            canvas.drawText((index + 1).toString().padStart(2, '0'), textX, top + 34f, numberPaint)

            val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = INK
                textSize = 43f
                typeface = titleTypeface ?: Typeface.create("sans-serif", Typeface.BOLD)
            }
            drawLeftAligned(canvas, entry.title, namePaint, textX, top + 72f, textWidth, 2)

            if (entry.subtitle.isNotBlank()) {
                val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = INK_SOFT
                    textSize = 32f
                    typeface = Typeface.create("sans-serif", Typeface.NORMAL)
                }
                drawLeftAligned(canvas, entry.subtitle, subtitlePaint, textX, top + 180f, textWidth, 1)
            }
        }
    }

    private fun drawLeftAligned(
        canvas: Canvas,
        text: String,
        paint: TextPaint,
        x: Float,
        y: Float,
        width: Int,
        maxLines: Int,
    ) {
        val layout = android.text.StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
            .setAlignment(android.text.Layout.Alignment.ALIGN_NORMAL)
            .setIncludePad(false)
            .setMaxLines(maxLines)
            .setEllipsize(android.text.TextUtils.TruncateAt.END)
            .build()
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
    }

    /**
     * [text] wrapped to the card's width and drawn centred, up to [maxLines] with an ellipsis.
     * Returns the baseline below the last line drawn, for whatever comes next.
     */
    private fun drawCentred(
        canvas: Canvas,
        text: String,
        paint: TextPaint,
        firstBaseline: Float,
        maxLines: Int,
    ): Float {
        // Wrap by words to the card's usable width, then draw each line with a single centred
        // drawText at the card's centre. StaticLayout was tried here and shifted the block to the
        // left: its textAlign handling plus a translation offset double-counted the centring.
        val center = WIDTH / 2f
        val maxWidth = WIDTH * 0.86f
        val lines = wrapWords(text, paint, maxWidth).take(maxLines)
        var y = firstBaseline
        val lineStep = paint.textSize * 1.18f
        for (line in lines) {
            canvas.drawText(line, center, y, paint)
            y += lineStep
        }
        return y
    }

    /** [text] broken into lines that each fit [maxWidth], at this paint's size. */
    private fun wrapWords(
        text: String,
        paint: TextPaint,
        maxWidth: Float,
    ): List<String> {
        val words = text.split(' ')
        val lines = mutableListOf<String>()
        val current = StringBuilder()
        for (word in words) {
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (current.isEmpty() || paint.measureText(candidate) <= maxWidth) {
                current.clear().append(candidate)
            } else {
                lines.add(current.toString())
                current.clear().append(word)
            }
        }
        if (current.isNotEmpty()) lines.add(current.toString())
        return lines
    }

    /**
     * The foot of the card: the Lunara icon with the wordmark and "Listen on Lunara". No QR,
     * no link text — the link already travels with the picture when it is sent.
     */
    private fun drawFooter(
        canvas: Canvas,
        context: Context,
    ) {
        val center = WIDTH / 2f
        val baseLine = HEIGHT * 0.885f

        val icon =
            runCatching { ContextCompat.getDrawable(context, R.drawable.small_icon)?.toBitmap(224, 224) }.getOrNull()
        val iconSize = 168f
        if (icon != null) {
            canvas.drawBitmap(
                icon, null,
                RectF(center - iconSize / 2f, baseLine - iconSize, center + iconSize / 2f, baseLine),
                Paint().apply { isAntiAlias = true },
            )
        }

        val namePaint =
            TextPaint().apply {
                color = INK
                textSize = 64f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                letterSpacing = 0.04f
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
        canvas.drawText(context.getString(R.string.app_name), center, baseLine + 84f, namePaint)

        val tagPaint =
            TextPaint().apply {
                color = INK_SOFT
                textSize = 40f
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
        canvas.drawText("Listen on Lunara", center, baseLine + 148f, tagPaint)
    }

    private fun drawWrappedFooter(
        canvas: Canvas,
        context: Context,
        label: String,
    ) {
        val iconSize = 92f
        val icon = runCatching {
            ContextCompat.getDrawable(context, R.drawable.small_icon)?.toBitmap(192, 192)
        }.getOrNull()
        if (icon != null) {
            canvas.drawBitmap(
                icon,
                null,
                RectF(70f, HEIGHT - 150f, 70f + iconSize, HEIGHT - 58f),
                Paint(Paint.ANTI_ALIAS_FLAG).apply { isFilterBitmap = true },
            )
            icon.recycle()
        }
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = INK
            textSize = 34f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(label, WIDTH - 70f, HEIGHT - 88f, paint)
    }
}
