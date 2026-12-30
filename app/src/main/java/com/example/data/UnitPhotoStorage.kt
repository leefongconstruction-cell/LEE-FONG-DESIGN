package com.example.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class UnitPhotoRecord(
    val path: String,
    val capturedAtMillis: Long
)

data class UnitPhotoSummary(
    val count: Int,
    val latestPath: String
)

object UnitPhotoStorage {
    private const val ROOT_DIR = "unit_photos"

    private fun rootDir(context: Context): File =
        File(context.filesDir, ROOT_DIR).apply { mkdirs() }

    private fun unitDir(context: Context, unitId: String): File {
        val safeId = unitId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        return File(rootDir(context), safeId).apply { mkdirs() }
    }

    suspend fun saveUnitPhoto(
        context: Context,
        unitId: String,
        sourceUri: Uri
    ): UnitPhotoRecord = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val outFile = File(unitDir(context, unitId), "photo_$now.jpg")
        val savedPath = ImageStorage.importPhotoToFile(context, sourceUri, outFile)
        UnitPhotoRecord(path = savedPath, capturedAtMillis = now)
    }

    suspend fun listPhotos(context: Context, unitId: String): List<UnitPhotoRecord> =
        withContext(Dispatchers.IO) {
            val dir = unitDir(context, unitId)
            val files = dir.listFiles { file ->
                file.isFile && file.extension.equals("jpg", ignoreCase = true)
            } ?: return@withContext emptyList()

            files
                .map { file ->
                    val ts = file.nameWithoutExtension
                        .removePrefix("photo_")
                        .toLongOrNull() ?: file.lastModified()
                    UnitPhotoRecord(path = file.absolutePath, capturedAtMillis = ts)
                }
                .sortedByDescending { it.capturedAtMillis }
        }

    suspend fun loadAllSummaries(context: Context): Map<String, UnitPhotoSummary> =
        withContext(Dispatchers.IO) {
            val root = rootDir(context)
            val dirs = root.listFiles { file -> file.isDirectory } ?: return@withContext emptyMap()
            buildMap {
                dirs.forEach { dir ->
                    val photos = dir.listFiles { file ->
                        file.isFile && file.extension.equals("jpg", ignoreCase = true)
                    } ?: return@forEach
                    if (photos.isNotEmpty()) {
                        val latest = photos.maxByOrNull { file ->
                            file.nameWithoutExtension.removePrefix("photo_").toLongOrNull()
                                ?: file.lastModified()
                        } ?: return@forEach
                        put(
                            dir.name,
                            UnitPhotoSummary(
                                count = photos.size,
                                latestPath = latest.absolutePath
                            )
                        )
                    }
                }
            }
        }

    suspend fun deletePhoto(path: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(path)
            if (file.exists()) file.delete() else false
        }.getOrDefault(false)
    }
}
