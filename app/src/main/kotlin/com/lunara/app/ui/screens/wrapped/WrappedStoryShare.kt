/**
 * Ankit Khatri KC (C) 2026
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0
 */

package com.lunara.app.ui.screens.wrapped

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.os.Environment
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.core.content.FileProvider
import com.lunara.app.R
import com.lunara.app.ui.screens.wrapped.pages.WrappedStoryScreen
import java.io.File
import java.io.FileOutputStream

object WrappedStoryShare {

    private const val FILE_NAME = "lunara_wrapped_story.png"

    fun share(host: Activity, state: WrappedState) {
        val bitmap = renderStoryToBitmap(host, state)
        val file = File(host.cacheDir, FILE_NAME)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 92, out)
        }
        bitmap.recycle()
        showShareOptions(host, bitmap)
    }

    private fun showShareOptions(host: Activity, bitmap: Bitmap) {
        val options = arrayOf(
            host.getString(R.string.wrapped_share_instagram_story),
            host.getString(R.string.wrapped_share_download_device),
            host.getString(R.string.wrapped_share_copy_link)
        )
        val firstOption = options[0]
        when (firstOption) {
            host.getString(R.string.wrapped_share_instagram_story) -> shareToInstagramStory(host, bitmap)
            host.getString(R.string.wrapped_share_download_device) -> downloadToDevice(host, bitmap)
            host.getString(R.string.wrapped_share_copy_link) -> copyLink(host)
        }
    }

    private fun shareToInstagramStory(host: Activity, bitmap: Bitmap) {
        val file = File(host.cacheDir, FILE_NAME)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 92, out)
        }
        bitmap.recycle()
        val uri = FileProvider.getUriForFile(host, "${host.packageName}.FileProvider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, host.getString(R.string.wrapped_story_share))
        host.startActivity(chooser)
    }

    private fun downloadToDevice(host: Activity, bitmap: Bitmap) {
        val file = File(host.cacheDir, FILE_NAME)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 92, out)
        }
        bitmap.recycle()
        val downloadsDir = host.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
        val destinationFile = if (downloadsDir != null) {
            File(downloadsDir, "lunara_wrapped_story_${System.currentTimeMillis()}.png")
        } else {
            file
        }
        file.copyTo(destinationFile, overwrite = true)
    }

    private fun copyLink(host: Activity) {
        val link = host.getString(R.string.wrapped_link_base)
        val clipboard = host.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
        clipboard.setText(link)
    }

    private fun renderStoryToBitmap(context: Context, state: WrappedState): Bitmap {
        val width = 1080
        val height = 1920
        val composeView = ComposeView(context).apply {
            layoutParams = ViewGroup.LayoutParams(width, height)
            setContent {
                WrappedStoryScreen(
                    state = state,
                    onShare = {},
                    onClose = {}
                )
            }
        }
        val spec = View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY)
        composeView.measure(spec, spec)
        composeView.layout(0, 0, width, height)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        composeView.draw(Canvas(bitmap))
        return bitmap
    }
}
