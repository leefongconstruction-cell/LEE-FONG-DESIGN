package com.example.data

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.i18n.LanguagePrefs
import com.example.i18n.stringsFor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object ImageStorage {
    private const val ROOMS_DIR = "rooms"
    private const val CAMERA_DIR = "camera"
    private const val MAX_DIMENSION_PX = 1280
    private const val JPEG_QUALITY = 90

    private fun roomsDir(context: Context): File =
        File(context.filesDir, ROOMS_DIR).apply { mkdirs() }

    private fun cameraDir(context: Context): File =
        File(context.cacheDir, CAMERA_DIR).apply { mkdirs() }

    fun createCameraCaptureUri(context: Context): Uri {
        val photoFile = File(cameraDir(context), "capture_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            photoFile
        )
    }

    suspend fun importRoomPhoto(context: Context, sourceUri: Uri): String =
        withContext(Dispatchers.IO) {
            val bitmap = decodeAndNormalizeBitmap(context, sourceUri)
                ?: throw IllegalStateException(stringsFor(LanguagePrefs.load(context)).errReadPhoto)
            val outFile = File(roomsDir(context), "room_${UUID.randomUUID()}_orig.jpg")
            saveJpeg(bitmap, outFile)
            bitmap.recycle()
            outFile.absolutePath
        }

    suspend fun importPhotoToFile(
        context: Context,
        sourceUri: Uri,
        outFile: File
    ): String = withContext(Dispatchers.IO) {
        val bitmap = decodeAndNormalizeBitmap(context, sourceUri)
            ?: throw IllegalStateException(stringsFor(LanguagePrefs.load(context)).errReadPhoto)
        outFile.parentFile?.mkdirs()
        saveJpeg(bitmap, outFile)
        bitmap.recycle()
        outFile.absolutePath
    }

    suspend fun saveGeneratedBitmap(
        context: Context,
        bitmap: Bitmap,
        tag: String
    ): String = withContext(Dispatchers.IO) {
        val normalized = scaleDownIfNeeded(bitmap, MAX_DIMENSION_PX)
        val outFile = File(roomsDir(context), "room_${UUID.randomUUID()}_$tag.jpg")
        saveJpeg(normalized, outFile)
        if (normalized !== bitmap) {
            normalized.recycle()
        }
        outFile.absolutePath
    }

    suspend fun loadBitmap(path: String): Bitmap? = withContext(Dispatchers.IO) {
        val file = File(path)
        if (!file.exists()) return@withContext null
        BitmapFactory.decodeFile(file.absolutePath)
    }

    suspend fun deleteFileQuietly(path: String?) = withContext(Dispatchers.IO) {
        if (path.isNullOrBlank()) return@withContext
        runCatching {
            val file = File(path)
            if (file.exists()) file.delete()
        }
    }

    suspend fun saveImageToGallery(
        context: Context,
        sourcePath: String,
        displayName: String
    ): Boolean = withContext(Dispatchers.IO) {
        val src = File(sourcePath)
        if (!src.exists()) return@withContext false
        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "$displayName.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/LEEFONG DESIGN")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            ?: return@withContext false
        return@withContext runCatching {
            resolver.openOutputStream(uri)?.use { out ->
                src.inputStream().use { input -> input.copyTo(out) }
            } ?: return@runCatching false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val completeValues = ContentValues().apply {
                    put(MediaStore.Images.Media.IS_PENDING, 0)
                }
                resolver.update(uri, completeValues, null, null)
            }
            true
        }.getOrElse {
            resolver.delete(uri, null, null)
            false
        }
    }

    private fun decodeAndNormalizeBitmap(context: Context, uri: Uri): Bitmap? {
        val resolver = context.contentResolver
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, boundsOpts) }
        if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) return null

        val sampleSize = calculateInSampleSize(boundsOpts.outWidth, boundsOpts.outHeight, MAX_DIMENSION_PX)
        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val raw = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, decodeOpts)
        } ?: return null

        val rotated = applyExifRotation(context, uri, raw)
        val finalBitmap = scaleDownIfNeeded(rotated, MAX_DIMENSION_PX)
        if (finalBitmap !== rotated && rotated !== raw) rotated.recycle()
        if (rotated !== raw) raw.recycle()
        return finalBitmap
    }

    private fun applyExifRotation(context: Context, uri: Uri, bitmap: Bitmap): Bitmap {
        val orientation = runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            }
        }.getOrNull() ?: ExifInterface.ORIENTATION_NORMAL

        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            else -> return bitmap
        }
        return runCatching {
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        }.getOrDefault(bitmap)
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val maxCurrent = maxOf(bitmap.width, bitmap.height)
        if (maxCurrent <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / maxCurrent.toFloat()
        val targetW = (bitmap.width * ratio).toInt().coerceAtLeast(1)
        val targetH = (bitmap.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }

    private fun calculateInSampleSize(width: Int, height: Int, reqMax: Int): Int {
        var inSampleSize = 1
        var curW = width
        var curH = height
        while (curW > reqMax * 2 || curH > reqMax * 2) {
            curW /= 2
            curH /= 2
            inSampleSize *= 2
        }
        return inSampleSize
    }

    private fun saveJpeg(bitmap: Bitmap, file: File) {
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
        }
    }
}
