package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.SelectedBundleItem
import com.example.data.StylistAdvice
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.i18n.CatalogLocalizer
import com.example.i18n.stringsFor
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.AspectRatio
import com.google.firebase.ai.type.ImageConfig
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.ImageSize
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "RoomAiService"
private const val IMAGE_TIMEOUT_MS = 65_000L
private const val PRIMARY_TEXT_TIMEOUT_MS = 25_000L
private const val FALLBACK_TEXT_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class RoomAiService {
    private val stylistSchema = Schema.obj(
        properties = mapOf(
            "harmonyScore" to Schema.integer(description = "Overall design harmony score from 60 to 100"),
            "headline" to Schema.string(description = "Short refined headline in the requested language"),
            "summary" to Schema.string(description = "Concise 2-3 sentence evaluation in the requested language"),
            "layoutTips" to Schema.array(
                items = Schema.string(),
                description = "2 to 3 concrete placement and circulation tips in the requested language"
            ),
            "lightingTip" to Schema.string(description = "One lighting or colour coordination tip in the requested language"),
            "recommendedItemNames" to Schema.array(
                items = Schema.string(),
                description = "1 to 2 optional complementary decor or furniture items in the requested language"
            )
        )
    )

    private fun buildImageModel(aspectRatio: AspectRatio?): GenerativeModel {
        val config = generationConfig {
            responseModalities = listOf(ResponseModality.IMAGE)
            if (aspectRatio != null) {
                imageConfig = ImageConfig.builder()
                    .setAspectRatio(aspectRatio)
                    .setImageSize(ImageSize.SIZE_1K)
                    .build()
            }
        }
        return Firebase.ai.generativeModel(
            modelName = "gemini-nano-banana-2.1",
            generationConfig = config
        )
    }

    private fun buildStylistModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = stylistSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryStylistModel by lazy {
        buildStylistModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackStylistModel by lazy {
        buildStylistModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun chooseClosestAspectRatio(bitmap: Bitmap): AspectRatio {
        val ratio = bitmap.width.toFloat() / bitmap.height.coerceAtLeast(1).toFloat()
        return when {
            ratio >= 1.55f -> AspectRatio.LANDSCAPE_16x9
            ratio >= 1.18f -> AspectRatio.LANDSCAPE_4x3
            ratio >= 0.85f -> AspectRatio.SQUARE_1x1
            ratio >= 0.65f -> AspectRatio.PORTRAIT_3x4
            else -> AspectRatio.PORTRAIT_9x16
        }
    }

    suspend fun clearFurnitureFromRoom(
        originalBitmap: Bitmap,
        language: AppLanguage = AppLanguage.EN_GB
    ): Bitmap {
        val s = stringsFor(language)
        val model = buildImageModel(chooseClosestAspectRatio(originalBitmap))
        val instruction = """
            Remove ALL existing movable furniture, appliances, clutter, and soft decor from this interior room photograph so the room is completely empty and unfurnished.
            Specifically remove: sofas, armchairs, dining chairs, stools, coffee tables, dining tables, desks, beds, mattresses, nightstands, cabinets, shelves, wardrobes, TV stands, TVs, rugs, carpets, floor lamps, table lamps, potted plants, vases, pillows, blankets, boxes, cables, clothes, and loose personal objects.
            Strictly PRESERVE the exact architectural shell: keep the exact walls, wall color/texture, ceiling, ceiling light fixtures/recessed lights, flooring material and grain direction, baseboards, doors, door frames, windows, window frames, exterior view, natural sunlight, shadows, camera angle, focal length, and perspective unchanged.
            Seamlessly reconstruct any floor and wall surfaces revealed behind the removed furniture so the room looks like a clean, photorealistic, freshly vacated empty home photo ready for new furniture staging. Do NOT add any new furniture or text.
        """.trimIndent()

        return try {
            withTimeout(IMAGE_TIMEOUT_MS) {
                val response = model.generateContent(
                    content {
                        image(originalBitmap)
                        text(instruction)
                    }
                )
                val imagePart = response.candidates.firstOrNull()
                    ?.content?.parts?.filterIsInstance<ImagePart>()
                    ?.firstOrNull()
                imagePart?.image ?: throw IllegalStateException(s.errClearEmpty)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "clearFurnitureFromRoom timed out", e)
            throw IllegalStateException(s.errClearTimeout, e)
        } catch (e: QuotaExceededException) {
            Log.e(TAG, "clearFurnitureFromRoom quota exceeded", e)
            throw IllegalStateException(s.errClearQuota, e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "clearFurnitureFromRoom failed", e)
            throw IllegalStateException(
                mapFriendlyError(e, s.errClearFailedPrefix, s),
                e
            )
        }
    }

    suspend fun stageFurnitureBundle(
        clearedRoomBitmap: Bitmap,
        bundle: List<SelectedBundleItem>,
        placementNotes: String,
        language: AppLanguage = AppLanguage.EN_GB
    ): Bitmap {
        val s = stringsFor(language)
        require(bundle.isNotEmpty()) { s.snackNeedItemsForStaging }
        val model = buildImageModel(chooseClosestAspectRatio(clearedRoomBitmap))
        val hasCustomPlacements = bundle.any { it.placement != null }
        val itemsDescription = bundle.mapIndexed { idx, entry ->
            val baseDesc = "- Quantity ${entry.quantity}x: ${entry.item.promptDescription}, finished in ${entry.finish.promptDescriptor}, style ${CatalogLocalizer.styleLabel(entry.item.style, AppLanguage.EN_GB)}, approx size ${CatalogLocalizer.itemDimensions(entry.item, AppLanguage.EN_GB)}"
            val p = entry.placement
            if (p != null) {
                val hZone = when {
                    p.x < 0.28f -> "far left"
                    p.x < 0.42f -> "left-of-centre"
                    p.x <= 0.58f -> "centre"
                    p.x <= 0.72f -> "right-of-centre"
                    else -> "far right"
                }
                val vZone = when {
                    p.y < 0.40f -> "back wall / background"
                    p.y <= 0.66f -> "mid-room / middle ground"
                    else -> "foreground / nearer the camera"
                }
                val scaleDesc = when {
                    p.scale < 0.85f -> "slightly compact scale (~${(p.scale * 100).toInt()}%)"
                    p.scale > 1.15f -> "slightly larger / prominent scale (~${(p.scale * 100).toInt()}%)"
                    else -> "standard natural scale"
                }
                val px = (p.x * 100).toInt()
                val py = (p.y * 100).toInt()
                "$baseDesc\n  → EXACT CUSTOMER POSITION #${idx + 1}: place at $hZone, $vZone (image coordinate x=${px}%, y=${py}%), ${p.facing.promptDescriptor}, $scaleDesc."
            } else {
                baseDesc
            }
        }.joinToString(separator = "\n")

        val placementDirective = if (hasCustomPlacements) {
            "CRITICAL PLACEMENT RULE: Strictly respect the customer's exact dragged positions above (horizontal x% from left=0% to right=100%, vertical y% from top=0% to bottom=100%), facing orientations, and relative scales. Keep items grounded naturally on the floor without overlapping awkwardly."
        } else {
            "Arrange the furniture naturally with comfortable walkways, balanced spacing, and clear sightlines."
        }

        val notesLine = if (placementNotes.isNotBlank()) {
            "Customer placement & styling preferences: $placementNotes"
        } else {
            ""
        }

        val instruction = """
            Stage this EMPTY, unfurnished interior room photograph by placing ONLY the following curated furniture bundle realistically inside the room:
            $itemsDescription

            $placementDirective
            $notesLine

            Critical realism requirements:
            - Strictly PRESERVE the exact existing walls, wall textures, floor material, baseboards, ceiling, doors, windows, exterior view, natural light direction, camera angle, and perspective of the empty room.
            - Match real-world scale and proportions accurately relative to the room's ceiling height, doors, and windows.
            - Render physically accurate contact shadows, soft ambient occlusion under furniture legs/bases, realistic wood grain, woven boucle/linen fabric textures, leather sheen, and natural window-light reflections.
            - Output a photorealistic architectural interior photograph with zero watermarks, zero labels, zero pins, and zero text.
        """.trimIndent()

        return try {
            withTimeout(IMAGE_TIMEOUT_MS) {
                val response = model.generateContent(
                    content {
                        image(clearedRoomBitmap)
                        text(instruction)
                    }
                )
                val imagePart = response.candidates.firstOrNull()
                    ?.content?.parts?.filterIsInstance<ImagePart>()
                    ?.firstOrNull()
                imagePart?.image ?: throw IllegalStateException(s.errStageEmpty)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "stageFurnitureBundle timed out", e)
            throw IllegalStateException(s.errStageTimeout, e)
        } catch (e: QuotaExceededException) {
            Log.e(TAG, "stageFurnitureBundle quota exceeded", e)
            throw IllegalStateException(s.errStageQuota, e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "stageFurnitureBundle failed", e)
            throw IllegalStateException(
                mapFriendlyError(e, s.errStageFailedPrefix, s),
                e
            )
        }
    }

    suspend fun analyzeBundleForRoom(
        clearedRoomBitmap: Bitmap?,
        bundle: List<SelectedBundleItem>,
        placementNotes: String,
        language: AppLanguage = AppLanguage.EN_GB
    ): StylistAdvice {
        val s = stringsFor(language)
        val bundleSummary = bundle.joinToString("\n") { entry ->
            val name = CatalogLocalizer.itemName(entry.item, language)
            val finish = CatalogLocalizer.finishName(entry.finish, language)
            val material = CatalogLocalizer.itemMaterial(entry.item, language)
            val dims = CatalogLocalizer.itemDimensions(entry.item, language)
            val style = CatalogLocalizer.styleLabel(entry.item.style, language)
            "- $name x${entry.quantity} (finish: $finish, material: $material, size: $dims, style: $style)"
        }
        val notesPart = if (placementNotes.isNotBlank()) {
            "Customer placement preferences: $placementNotes"
        } else {
            "No extra placement notes provided."
        }
        val prompt = """
            You are a senior interior designer and furniture stylist for LEEFONG DESIGN.
            Based on the cleared room photograph (if attached) and the customer's selected furniture package, provide practical, refined, warm, and professional styling advice.

            Selected furniture package:
            $bundleSummary
            $notesPart

            IMPORTANT: Write ALL text values strictly in ${language.promptLanguageName}.
            Return structured JSON with:
            - harmonyScore: integer from 60 to 100
            - headline: concise refined title (max 8 words / 12 CJK characters)
            - summary: 2-3 sentences evaluating colour palette, materials, and spatial proportion
            - layoutTips: 2-3 specific furniture placement and circulation tips
            - lightingTip: 1 lighting and material harmony recommendation
            - recommendedItemNames: 1-2 optional complementary decor or lighting items
        """.trimIndent()

        val jsonText = runWithTextFallback { model ->
            val buffer = StringBuilder()
            val req = content {
                if (clearedRoomBitmap != null) {
                    image(clearedRoomBitmap)
                }
                text(prompt)
            }
            model.generateContentStream(req).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException(s.errStylistEmpty)
        }

        val json = JSONObject(jsonText)
        val layoutArray = json.optJSONArray("layoutTips")
        val layoutTips = buildList {
            if (layoutArray != null) {
                for (i in 0 until layoutArray.length()) {
                    val value = layoutArray.optString(i)
                    if (value.isNotBlank()) add(value)
                }
            }
        }
        val recArray = json.optJSONArray("recommendedItemNames")
        val recItems = buildList {
            if (recArray != null) {
                for (i in 0 until recArray.length()) {
                    val value = recArray.optString(i)
                    if (value.isNotBlank()) add(value)
                }
            }
        }

        return StylistAdvice(
            harmonyScore = json.optInt("harmonyScore", 88).coerceIn(60, 100),
            headline = json.optString("headline", ""),
            summary = json.optString("summary", ""),
            layoutTips = layoutTips,
            lightingTip = json.optString("lightingTip", ""),
            recommendedItemNames = recItems
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithTextFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TEXT_TIMEOUT_MS) { block(primaryStylistModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary stylist model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary stylist model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TEXT_TIMEOUT_MS) { block(fallbackStylistModel) }
    }

    private fun mapFriendlyError(e: Exception, prefix: String, s: AppStrings): String {
        val raw = e.localizedMessage.orEmpty()
        val lower = raw.lowercase()
        return when {
            "app check" in lower || "403" in lower ->
                "$prefix: ${s.errAppCheckSuffix} ($raw)"
            "billing" in lower || "blaze" in lower || "quota" in lower ->
                "$prefix: ${s.errBillingSuffix} ($raw)"
            else -> if (raw.isNotBlank()) "$prefix: $raw" else "$prefix. ${s.errRetryGeneric}"
        }
    }
}
