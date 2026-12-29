package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.SelectedBundleItem
import com.example.data.StylistAdvice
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
            "headline" to Schema.string(description = "Short poetic headline in Simplified Chinese"),
            "summary" to Schema.string(description = "Concise 2-3 sentence evaluation in Simplified Chinese"),
            "layoutTips" to Schema.array(
                items = Schema.string(),
                description = "2 to 3 concrete placement tips in Simplified Chinese"
            ),
            "lightingTip" to Schema.string(description = "One lighting or color coordination tip in Simplified Chinese"),
            "recommendedItemNames" to Schema.array(
                items = Schema.string(),
                description = "1 to 2 optional complementary furniture items in Simplified Chinese"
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

    suspend fun clearFurnitureFromRoom(originalBitmap: Bitmap): Bitmap {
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
                imagePart?.image ?: throw IllegalStateException("AI 未能返回清空后的房间图片，请重试。")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "clearFurnitureFromRoom timed out", e)
            throw IllegalStateException("AI 清空房间超时（超过 65 秒），请检查网络后重试。", e)
        } catch (e: QuotaExceededException) {
            Log.e(TAG, "clearFurnitureFromRoom quota exceeded", e)
            throw IllegalStateException("当前 AI 图片编辑配额已满，请稍后再试或检查账单方案。", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "clearFurnitureFromRoom failed", e)
            throw IllegalStateException(
                mapFriendlyError(e, "AI 清空旧家具失败"),
                e
            )
        }
    }

    suspend fun stageFurnitureBundle(
        clearedRoomBitmap: Bitmap,
        bundle: List<SelectedBundleItem>,
        placementNotes: String
    ): Bitmap {
        require(bundle.isNotEmpty()) { "请至少选择一件家具再生成搭配效果。" }
        val model = buildImageModel(chooseClosestAspectRatio(clearedRoomBitmap))
        val itemsDescription = bundle.joinToString(separator = "\n") { entry ->
            "- Quantity ${entry.quantity}x: ${entry.item.promptDescription}, finished in ${entry.finish.promptDescriptor}, style ${entry.item.style.label}, approx size ${entry.item.dimensions}"
        }
        val notesLine = if (placementNotes.isNotBlank()) {
            "Customer placement & styling preferences: $placementNotes"
        } else {
            "Arrange the furniture naturally with comfortable walkways, balanced spacing, and clear sightlines."
        }

        val instruction = """
            Stage this EMPTY, unfurnished interior room photograph by placing ONLY the following curated furniture bundle realistically inside the room:
            $itemsDescription

            $notesLine

            Critical realism requirements:
            - Strictly PRESERVE the exact existing walls, wall textures, floor material, baseboards, ceiling, doors, windows, exterior view, natural light direction, camera angle, and perspective of the empty room.
            - Match real-world scale and proportions accurately relative to the room's ceiling height, doors, and windows.
            - Render physically accurate contact shadows, soft ambient occlusion under furniture legs/bases, realistic wood grain, woven boucle/linen fabric textures, leather sheen, and natural window-light reflections.
            - Output a photorealistic architectural interior photograph with zero watermarks, zero labels, and zero text.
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
                imagePart?.image ?: throw IllegalStateException("AI 未能返回实景搭配图片，请重试。")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "stageFurnitureBundle timed out", e)
            throw IllegalStateException("AI 生成实景搭配超时（超过 65 秒），请重试。", e)
        } catch (e: QuotaExceededException) {
            Log.e(TAG, "stageFurnitureBundle quota exceeded", e)
            throw IllegalStateException("当前 AI 图片生成配额已满，请稍后再试或检查账单方案。", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "stageFurnitureBundle failed", e)
            throw IllegalStateException(
                mapFriendlyError(e, "AI 生成实景搭配失败"),
                e
            )
        }
    }

    suspend fun analyzeBundleForRoom(
        clearedRoomBitmap: Bitmap?,
        bundle: List<SelectedBundleItem>,
        placementNotes: String
    ): StylistAdvice {
        val bundleSummary = bundle.joinToString("\n") { entry ->
            "- ${entry.item.name} ×${entry.quantity}（配色：${entry.finish.name}，材质：${entry.item.material}，尺寸：${entry.item.dimensions}，风格：${entry.item.style.label}）"
        }
        val notesPart = if (placementNotes.isNotBlank()) "顾客摆放偏好：$placementNotes" else "顾客暂无额外摆放备注"
        val prompt = """
            你是一位专业的室内软装与家具搭配顾问。请根据提供的已清空房间照片（如有）与顾客自选家具配套，给出实用、简洁、温暖且专业的搭配建议。
            顾客当前所选配套：
            $bundleSummary
            $notesPart

            请用简体中文返回结构化 JSON：
            - harmonyScore: 60-100 的和谐度评分
            - headline: 一句精炼主题短标题（12 字以内）
            - summary: 2-3 句整体色彩与比例评价
            - layoutTips: 2-3 条具体摆位与动线建议
            - lightingTip: 1 条灯光与材质呼应建议
            - recommendedItemNames: 1-2 件可锦上添花的补充软装或单品名称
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
            throw IllegalStateException("AI 顾问未返回有效内容，请稍后再试。")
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
            headline = json.optString("headline", "空间比例协调"),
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

    private fun mapFriendlyError(e: Exception, prefix: String): String {
        val raw = e.localizedMessage.orEmpty()
        val lower = raw.lowercase()
        return when {
            "app check" in lower || "403" in lower ->
                "$prefix：App Check 校验未通过或服务未授权（$raw）"
            "billing" in lower || "blaze" in lower || "quota" in lower ->
                "$prefix：当前项目配额不足或需开启 Blaze 账单计费（$raw）"
            else -> if (raw.isNotBlank()) "$prefix：$raw" else "$prefix，请稍后重试。"
        }
    }
}
