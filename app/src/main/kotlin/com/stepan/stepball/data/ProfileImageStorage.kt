package com.stepan.stepball.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap
import kotlin.coroutines.resume

object ProfileImageStorage {

    private const val DIR_NAME = "profile_images"
    private const val AVATAR_MAX_PX = 512
    private const val BANNER_MAX_PX = 1280
    private const val JPEG_QUALITY = 88

    const val CLOUD_AVATAR_MAX_PX = 256
    const val CLOUD_AVATAR_QUALITY = 74
    const val CLOUD_BANNER_MAX_PX = 720
    const val CLOUD_BANNER_QUALITY = 70
    const val BASE64_PREFIX = "b64:"

    // Lightweight in-memory decoded bitmap cache (up to 40 avatars/banners)
    private val bitmapCache = LruCache<Int, ImageBitmap>(40)

    private fun imagesDir(context: Context): File =
        File(context.filesDir, DIR_NAME).apply { mkdirs() }

    suspend fun saveProfilePhoto(context: Context, sourceUri: Uri, previousPath: String?): String? =
        saveImage(context, sourceUri, "avatar", AVATAR_MAX_PX, previousPath)

    suspend fun saveBannerImage(context: Context, sourceUri: Uri, previousPath: String?): String? =
        saveImage(context, sourceUri, "banner", BANNER_MAX_PX, previousPath)

    /**
     * Compresses a local image file (or keeps an existing cloud `b64:` string) into a compact
     * Base64-encoded JPEG string suitable for syncing inside `users/{uid}` in Firestore.
     */
    suspend fun encodeImageForCloud(
        path: String?,
        maxDimension: Int,
        quality: Int
    ): String? = withContext(Dispatchers.IO) {
        if (path.isNullOrBlank()) return@withContext null
        if (path.startsWith(BASE64_PREFIX)) return@withContext path

        val file = File(path)
        if (!file.exists()) return@withContext null

        runCatching {
            val decoded = BitmapFactory.decodeFile(file.absolutePath) ?: return@withContext null
            val scaled = scaleDownIfNeeded(decoded, maxDimension)
            if (scaled !== decoded) decoded.recycle()

            val baos = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
            scaled.recycle()

            val bytes = baos.toByteArray()
            "$BASE64_PREFIX${Base64.encodeToString(bytes, Base64.NO_WRAP)}"
        }.getOrNull()
    }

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
        if (path.isNullOrBlank() || path.startsWith(BASE64_PREFIX)) return
        val dir = imagesDir(context)
        val file = File(path)
        if (file.parentFile?.absolutePath == dir.absolutePath && file.exists()) {
            file.delete()
        }
    }

    /**
     * Loads an [ImageBitmap] from either a local file path OR a cloud-synced `b64:` string.
     */
    suspend fun loadBitmapFromPath(path: String?): ImageBitmap? = withContext(Dispatchers.IO) {
        if (path.isNullOrBlank()) return@withContext null
        val cacheKey = path.hashCode()
        bitmapCache.get(cacheKey)?.let { return@withContext it }

        val loaded = if (path.startsWith(BASE64_PREFIX)) {
            runCatching {
                val raw = path.removePrefix(BASE64_PREFIX)
                val bytes = Base64.decode(raw, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            }.getOrNull()
        } else {
            val file = File(path)
            if (!file.exists()) {
                null
            } else {
                runCatching {
                    BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
                }.getOrNull()
            }
        }

        if (loaded != null) {
            bitmapCache.put(cacheKey, loaded)
        }
        loaded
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

/**
 * In-memory cache of `uid -> profilePhotoData` fetched from `users/{uid}` in Firestore
 * so online match screens can show opponents' profile photos smoothly without duplicating
 * image blobs inside `online_rooms`.
 */
object UserPhotoCache {
    private const val EMPTY_SENTINEL = "__NO_PHOTO__"
    private val cache = ConcurrentHashMap<String, String>()

    fun put(uid: String, photoData: String?) {
        if (uid.isBlank()) return
        cache[uid] = photoData?.takeIf { it.isNotBlank() } ?: EMPTY_SENTINEL
    }

    suspend fun getOrFetch(uid: String): String? {
        if (uid.isBlank()) return null
        cache[uid]?.let { cached ->
            return if (cached == EMPTY_SENTINEL) null else cached
        }
        val fetched = fetchFromFirestore(uid)
        cache[uid] = fetched?.takeIf { it.isNotBlank() } ?: EMPTY_SENTINEL
        return fetched?.takeIf { it.isNotBlank() }
    }

    private suspend fun fetchFromFirestore(uid: String): String? =
        suspendCancellableCoroutine { continuation ->
            FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener { snap ->
                    if (continuation.isActive) {
                        continuation.resume(snap.getString("profilePhotoData"))
                    }
                }
                .addOnFailureListener {
                    if (continuation.isActive) {
                        continuation.resume(null)
                    }
                }
                .addOnCanceledListener {
                    continuation.cancel()
                }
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

@Composable
fun rememberUserAvatarBitmap(
    uid: String?,
    photoData: String? = null
): State<ImageBitmap?> {
    return produceState<ImageBitmap?>(initialValue = null, key1 = uid, key2 = photoData) {
        val resolvedData = photoData?.takeIf { it.isNotBlank() }
            ?: uid?.takeIf { it.isNotBlank() }?.let { UserPhotoCache.getOrFetch(it) }
        value = ProfileImageStorage.loadBitmapFromPath(resolvedData)
    }
}
