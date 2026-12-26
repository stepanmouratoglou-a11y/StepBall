package com.stepan.stepball.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object ProfileImageStorage {

    private const val DIR_NAME = "profile_images"
    private const val AVATAR_MAX_PX = 512
    private const val BANNER_MAX_PX = 1280
    private const val JPEG_QUALITY = 88

    private fun imagesDir(context: Context): File =
        File(context.filesDir, DIR_NAME).apply { mkdirs() }

    suspend fun saveProfilePhoto(context: Context, sourceUri: Uri, previousPath: String?): String? =
        saveImage(context, sourceUri, "avatar", AVATAR_MAX_PX, previousPath)

    suspend fun saveBannerImage(context: Context, sourceUri: Uri, previousPath: String?): String? =
        saveImage(context, sourceUri, "banner", BANNER_MAX_PX, previousPath)

    private suspend fun saveImage(
        context: Context,
        sourceUri: Uri,
        prefix: String,
        maxDimension: Int,
        previousPath: String?
    ): String? = withContext(Dispatchers.IO) {
        val bitmap = decodeSampledBitmapFromUri(context, sourceUri, maxDimension) ?: return@withContext null
        val dir = imagesDir(context)
        val outFile = File(dir, "${prefix}_${System.currentTimeMillis()}.jpg")

        val saved = runCatching {
            FileOutputStream(outFile).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, stream)
            }
        }.getOrDefault(false)

        bitmap.recycle()

        if (!saved) {
            outFile.delete()
            return@withContext null
        }

        if (!previousPath.isNullOrBlank() && previousPath != outFile.absolutePath) {
            deleteIfManaged(context, previousPath)
        }

        outFile.absolutePath
    }

    fun deleteIfManaged(context: Context, path: String?) {
        if (path.isNullOrBlank()) return
        val dir = imagesDir(context)
        val file = File(path)
        if (file.parentFile?.absolutePath == dir.absolutePath && file.exists()) {
            file.delete()
        }
    }

    suspend fun loadBitmapFromPath(path: String?): ImageBitmap? = withContext(Dispatchers.IO) {
        if (path.isNullOrBlank()) return@withContext null
        val file = File(path)
        if (!file.exists()) return@withContext null
        runCatching {
            BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
        }.getOrNull()
    }

    suspend fun loadBitmapFromUri(context: Context, uri: Uri?, maxDimension: Int): ImageBitmap? =
        withContext(Dispatchers.IO) {
            if (uri == null) return@withContext null
            decodeSampledBitmapFromUri(context, uri, maxDimension)?.asImageBitmap()
        }

    private fun decodeSampledBitmapFromUri(
        context: Context,
        uri: Uri,
        maxDimension: Int
    ): Bitmap? = runCatching {
        val resolver = context.contentResolver

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sampleSize = 1
        val largestSide = maxOf(bounds.outWidth, bounds.outHeight)
        while (largestSide / sampleSize > maxDimension * 2) {
            sampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOptions)
        } ?: return null

        val orientation = resolver.openInputStream(uri)?.use { stream ->
            runCatching {
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
        } ?: ExifInterface.ORIENTATION_NORMAL

        val oriented = applyExifOrientation(decoded, orientation)
        if (oriented !== decoded) decoded.recycle()

        val scaled = scaleDownIfNeeded(oriented, maxDimension)
        if (scaled !== oriented) oriented.recycle()

        scaled
    }.getOrNull()

    private fun applyExifOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(270f)
                matrix.postScale(-1f, 1f)
            }
            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val largestSide = maxOf(bitmap.width, bitmap.height)
        if (largestSide <= maxDimension) return bitmap
        val scale = maxDimension.toFloat() / largestSide.toFloat()
        val newWidth = (bitmap.width * scale).toInt().coerceAtLeast(1)
        val newHeight = (bitmap.height * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }
}

@Composable
fun rememberProfileImageBitmap(
    path: String?,
    pendingUri: Uri? = null,
    maxDimension: Int = 1280
): State<ImageBitmap?> {
    val context = LocalContext.current
    return produceState<ImageBitmap?>(initialValue = null, key1 = path, key2 = pendingUri) {
        value = if (pendingUri != null) {
            ProfileImageStorage.loadBitmapFromUri(context, pendingUri, maxDimension)
        } else {
            ProfileImageStorage.loadBitmapFromPath(path)
        }
    }
}
