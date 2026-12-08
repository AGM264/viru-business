package com.example.ui.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

suspend fun compressPickedImageToDataUrl(
    context: Context,
    uri: Uri,
    maxWidthPx: Int = 800
): String? = withContext(Dispatchers.IO) {
    try {
        val resolver = context.applicationContext.contentResolver
        val original = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        } ?: return@withContext null

        val scaled = if (original.width > maxWidthPx) {
            val aspectRatio = original.height.toFloat() / original.width.toFloat()
            val targetHeight = (maxWidthPx * aspectRatio).toInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(original, maxWidthPx, targetHeight, true).also {
                if (it != original) original.recycle()
            }
        } else {
            original
        }

        val output = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 72, output)
        var bytes = output.toByteArray()

        // Ensure payload stays comfortably below Firestore's 1MB document cap (<= 650KB base64)
        if (bytes.size > 480_000) {
            output.reset()
            scaled.compress(Bitmap.CompressFormat.JPEG, 52, output)
            bytes = output.toByteArray()
        }
        scaled.recycle()

        val encoded = Base64.encodeToString(bytes, Base64.NO_WRAP)
        "data:image/jpeg;base64,$encoded"
    } catch (_: Exception) {
        null
    }
}

fun decodeDataUrlBitmap(dataUrl: String): ImageBitmap? {
    return try {
        val commaIndex = dataUrl.indexOf(',')
        if (commaIndex == -1) return null
        val base64Part = dataUrl.substring(commaIndex + 1)
        val decoded = Base64.decode(base64Part, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(decoded, 0, decoded.size)?.asImageBitmap()
    } catch (_: Exception) {
        null
    }
}
