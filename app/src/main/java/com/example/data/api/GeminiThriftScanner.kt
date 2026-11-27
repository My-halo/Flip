package com.example.data.api

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageFormat
import android.graphics.Matrix
import android.util.Log
import androidx.camera.core.ImageProxy
import com.example.util.PerformanceOptimizer
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.URLEncoder
import kotlin.math.roundToInt

enum class BufferCaptureRole {
    PRIMARY_ITEM,
    TAG_OR_HALLMARK
}

/**
 * Encapsulates a captured camera image buffer (from CameraX [ImageProxy] or photo picker)
 * along with orientation and capture role metadata.
 */
data class CapturedImageBuffer(
    val bytes: ByteArray,
    val width: Int,
    val height: Int,
    val rotationDegrees: Int = 0,
    val mimeType: String = "image/jpeg",
    val role: BufferCaptureRole = BufferCaptureRole.PRIMARY_ITEM
) {
    /**
     * Decodes, rotates, and scales the buffer into a Gemini-ready [Bitmap] well under the
     * 20 MB inline multimodal payload cap.
     */
    fun toPreparedBitmap(maxDimension: Int = 1024): Bitmap? {
        val decoded = PerformanceOptimizer.decodeSampledBitmap(
            bytes = bytes,
            maxDimension = maxDimension,
            preferRgb565 = true
        ) ?: return null
        val rotated = if (rotationDegrees != 0) {
            val matrix = Matrix().apply { postRotate(rotationDegrees.toFloat()) }
            val transformed = Bitmap.createBitmap(
                decoded,
                0,
                0,
                decoded.width,
                decoded.height,
                matrix,
                true
            )
            if (transformed != decoded) decoded.recycle()
            transformed
        } else {
            decoded
        }

        if (rotated.width <= maxDimension && rotated.height <= maxDimension) {
            return rotated
        }

        val ratio = rotated.width.toFloat() / rotated.height.toFloat()
        val targetWidth: Int
        val targetHeight: Int
        if (ratio >= 1f) {
            targetWidth = maxDimension
            targetHeight = (maxDimension / ratio).roundToInt().coerceAtLeast(1)
        } else {
            targetHeight = maxDimension
            targetWidth = (maxDimension * ratio).roundToInt().coerceAtLeast(1)
        }
        val scaled = Bitmap.createScaledBitmap(rotated, targetWidth, targetHeight, true)
        if (scaled != rotated) rotated.recycle()
        return scaled
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is CapturedImageBuffer) return false
        return width == other.width &&
            height == other.height &&
            rotationDegrees == other.rotationDegrees &&
            mimeType == other.mimeType &&
            role == other.role &&
            bytes.contentEquals(other.bytes)
    }

    override fun hashCode(): Int {
        var result = bytes.contentHashCode()
        result = 31 * result + width
        result = 31 * result + height
        result = 31 * result + rotationDegrees
        result = 31 * result + mimeType.hashCode()
        result = 31 * result + role.hashCode()
        return result
    }

    companion object {
        fun fromBitmap(
            bitmap: Bitmap,
            role: BufferCaptureRole = BufferCaptureRole.PRIMARY_ITEM,
            quality: Int = 88
        ): CapturedImageBuffer {
            val output = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, output)
            return CapturedImageBuffer(
                bytes = output.toByteArray(),
                width = bitmap.width,
                height = bitmap.height,
                rotationDegrees = 0,
                mimeType = "image/jpeg",
                role = role
            )
        }

        /**
         * Safely reads pixel/compressed bytes from a CameraX [ImageProxy] buffer.
         * Caller remains responsible for calling `image.close()` in a `finally` block.
         */
        fun fromImageProxy(
            image: ImageProxy,
            role: BufferCaptureRole = BufferCaptureRole.PRIMARY_ITEM
        ): CapturedImageBuffer? {
            return try {
                val rotation = image.imageInfo.rotationDegrees
                if (image.format == ImageFormat.JPEG) {
                    val plane = image.planes.firstOrNull() ?: return null
                    val byteBuffer = plane.buffer
                    byteBuffer.rewind()
                    val bytes = ByteArray(byteBuffer.remaining())
                    byteBuffer.get(bytes)
                    CapturedImageBuffer(
                        bytes = bytes,
                        width = image.width,
                        height = image.height,
                        rotationDegrees = rotation,
                        mimeType = "image/jpeg",
                        role = role
                    )
                } else {
                    // Convert YUV_420_888 or RGBA_8888 ImageAnalysis frame buffer to JPEG bytes
                    val rawBitmap = image.toBitmap()
                    val output = ByteArrayOutputStream()
                    rawBitmap.compress(Bitmap.CompressFormat.JPEG, 82, output)
                    val buffer = CapturedImageBuffer(
                        bytes = output.toByteArray(),
                        width = rawBitmap.width,
                        height = rawBitmap.height,
                        rotationDegrees = rotation,
                        mimeType = "image/jpeg",
                        role = role
                    )
                    rawBitmap.recycle()
                    buffer
                }
            } catch (e: Exception) {
                Log.e("CapturedImageBuffer", "Failed extracting buffer from ImageProxy", e)
                null
            }
        }
    }
}

enum class TrendDirection(val label: String) {
    RISING("Rising Trend"),
    STABLE("Holding Steady"),
    COOLING("Cooling / Softening"),
    SEASONAL("Seasonal / Event Cycle");

    companion object {
        fun fromWire(value: String?): TrendDirection {
            val normalized = value?.trim()?.uppercase().orEmpty()
            return when {
                normalized.contains("RIS") || normalized.contains("UP") || normalized.contains("SURGE") -> RISING
                normalized.contains("COOL") || normalized.contains("DROP") || normalized.contains("DOWN") -> COOLING
                normalized.contains("SEASON") || normalized.contains("EVENT") || normalized.contains("CYCL") -> SEASONAL
                else -> STABLE
            }
        }
    }
}

data class GroundingSource(
    val title: String,
    val url: String
)

data class PriceTrajectoryPoint(
    val label: String,
    val price: Double,
    val isProjected: Boolean = false
)

enum class PartnerConnectorType(val badgeLabel: String) {
    WARNER_PROMO("Warner / Media Promo Partner"),
    MARKETPLACE("Partner Sales App"),
    LOCAL_DIRECT("Direct Local Network")
}

data class PartnerAppConnector(
    val id: String,
    val appName: String,
    val connectorType: PartnerConnectorType,
    val feePercent: Double,
    val promoBoostPercent: Double,
    val estimatedNetPayout: Double,
    val pitchHeadline: String,
    val deepLinkUrl: String
)

data class AutoRadarPreview(
    val itemName: String,
    val estimatedLow: Double,
    val estimatedHigh: Double,
    val fairMarketValue: Double,
    val trendDirection: TrendDirection,
    val trendCue: String,
    val buffer: CapturedImageBuffer,
    val previewBitmap: Bitmap?
)

data class ThriftScanResult(
    val itemName: String,
    val brand: String,
    val category: String,
    val era: String,
    val estimatedThriftPrice: Double,
    val estimatedMarketPrice: Double,
    val gripScore: Int,
    val verdict: String, // "INSTANT GRIP 🔥", "SOLID FLIP 💰", "MARGINAL ⚖️", "PASS 🛑"
    val verdictReason: String,
    val keyDetails: List<String>,
    val recommendedPlatform: String,
    val flipTip: String,
    val isAiGenerated: Boolean = true,
    // Arbitrage & locality metrics
    val storeType: String = "Thrift Shop",
    val authenticityRating: String = "100% Authentic Verified",
    val rarityTier: String = "Rare",
    val rarityScore: Int = 85,
    val localBuyersNearCount: Int = 4,
    val localTopCashOffer: Double = 0.0,
    // Grounded market range, promotional sales comparison, and non-guaranteed cultural trend outlook
    val estimatedValueLow: Double = estimatedMarketPrice * 0.80,
    val estimatedValueHigh: Double = estimatedMarketPrice * 1.25,
    val confidenceLevel: String = "High",
    val detectedStickerPrice: Double? = null,
    val publicCompsSummary: String = "",
    val promoSalesComparison: String = "",
    val trendDirection: TrendDirection = TrendDirection.STABLE,
    val trendCatalystSummary: String = "",
    val trendDisclaimer: String = DEFAULT_TREND_DISCLAIMER,
    val groundingSources: List<GroundingSource> = emptyList(),
    val webSearchQueries: List<String> = emptyList(),
    val priceTrajectoryPoints: List<PriceTrajectoryPoint> = emptyList(),
    val sellUrgencyNote: String = ""
) {
    val estimatedProfit: Double
        get() = (estimatedMarketPrice - estimatedThriftPrice).coerceAtLeast(0.0)

    val roiPercent: Double
        get() = if (estimatedThriftPrice > 0.0) {
            ((estimatedMarketPrice - estimatedThriftPrice) / estimatedThriftPrice) * 100.0
        } else {
            0.0
        }

    val isGoodItem: Boolean
        get() = gripScore >= 75 || estimatedProfit >= 25.0

    fun resolvedPriceTrajectory(): List<PriceTrajectoryPoint> {
        if (priceTrajectoryPoints.size >= 4) return priceTrajectoryPoints
        val fair = estimatedMarketPrice.coerceAtLeast(1.0)
        val low = estimatedValueLow.coerceAtLeast(1.0)
        val high = estimatedValueHigh.coerceAtLeast(fair)
        return when (trendDirection) {
            TrendDirection.COOLING -> listOf(
                PriceTrajectoryPoint("-90d", (high * 1.06).coerceAtLeast(fair), false),
                PriceTrajectoryPoint("-60d", high, false),
                PriceTrajectoryPoint("-30d", (fair + high) * 0.52, false),
                PriceTrajectoryPoint("Now", fair, false),
                PriceTrajectoryPoint("+30d", (fair * 0.86).coerceAtLeast(low), true),
                PriceTrajectoryPoint("+60d", (low * 0.92).coerceAtLeast(1.0), true)
            )
            TrendDirection.RISING -> listOf(
                PriceTrajectoryPoint("-90d", low, false),
                PriceTrajectoryPoint("-60d", (low + fair) * 0.48, false),
                PriceTrajectoryPoint("-30d", fair * 0.92, false),
                PriceTrajectoryPoint("Now", fair, false),
                PriceTrajectoryPoint("+30d", (fair + high) * 0.54, true),
                PriceTrajectoryPoint("+60d", high, true)
            )
            TrendDirection.SEASONAL -> listOf(
                PriceTrajectoryPoint("-90d", low * 1.05, false),
                PriceTrajectoryPoint("-60d", fair * 0.94, false),
                PriceTrajectoryPoint("-30d", high * 0.98, false),
                PriceTrajectoryPoint("Now", fair, false),
                PriceTrajectoryPoint("+30d", fair * 0.88, true),
                PriceTrajectoryPoint("+60d", low, true)
            )
            TrendDirection.STABLE -> listOf(
                PriceTrajectoryPoint("-90d", fair * 0.97, false),
                PriceTrajectoryPoint("-60d", fair * 1.02, false),
                PriceTrajectoryPoint("-30d", fair * 0.99, false),
                PriceTrajectoryPoint("Now", fair, false),
                PriceTrajectoryPoint("+30d", fair * 0.99, true),
                PriceTrajectoryPoint("+60d", fair * 1.01, true)
            )
        }
    }

    val isPriceDropping: Boolean
        get() {
            if (trendDirection == TrendDirection.COOLING) return true
            val points = resolvedPriceTrajectory()
            val nowPoint = points.firstOrNull { !it.isProjected && it.label == "Now" }
                ?: points.lastOrNull { !it.isProjected }
                ?: return false
            val endProjected = points.lastOrNull { it.isProjected } ?: return false
            return endProjected.price < nowPoint.price * 0.95
        }

    fun recommendedPartnerConnectors(): List<PartnerAppConnector> {
        val encodedQuery = runCatching {
            URLEncoder.encode("$brand $itemName".trim(), "UTF-8")
        }.getOrDefault(itemName.replace(" ", "+"))

        val base = estimatedMarketPrice.coerceAtLeast(1.0)
        val combinedText = "$itemName $brand $category $trendCatalystSummary".lowercase()
        val isMediaOrThrowbackFit = listOf(
            "movie", "film", "warner", "dc", "batman", "looney", "harry", "vintage",
            "tee", "retro", "toy", "band", "promo", "game", "collectible", "90s", "80s"
        ).any { combinedText.contains(it) }

        val warnerBoostPct = if (isMediaOrThrowbackFit) 18.0 else 10.0
        val connectors = mutableListOf(
            PartnerAppConnector(
                id = "warner-promo-hub",
                appName = "Warner & Studio Promo Hub",
                connectorType = PartnerConnectorType.WARNER_PROMO,
                feePercent = 8.0,
                promoBoostPercent = warnerBoostPct,
                estimatedNetPayout = base * (1.0 + warnerBoostPct / 100.0) * (1.0 - 0.08),
                pitchHeadline = if (isPriceDropping) {
                    "Tie listing to studio throwback & promotional campaigns before resale prices cool."
                } else {
                    "Bundle with partner media promo keywords for +${warnerBoostPct.toInt()}% collector visibility."
                },
                deepLinkUrl = "https://www.ebay.com/sch/i.html?_nkw=$encodedQuery+promo"
            ),
            PartnerAppConnector(
                id = "ebay-connect",
                appName = "eBay Sales Connector",
                connectorType = PartnerConnectorType.MARKETPLACE,
                feePercent = 13.25,
                promoBoostPercent = 6.0,
                estimatedNetPayout = base * 1.06 * (1.0 - 0.1325),
                pitchHeadline = "Push Buy-It-Now + Promoted Listing rate before competing stock undercuts.",
                deepLinkUrl = "https://www.ebay.com/sch/i.html?_nkw=$encodedQuery"
            ),
            PartnerAppConnector(
                id = "mercari-connect",
                appName = "Mercari Rapid Cross-List",
                connectorType = PartnerConnectorType.MARKETPLACE,
                feePercent = 10.0,
                promoBoostPercent = 4.0,
                estimatedNetPayout = base * 1.04 * (1.0 - 0.10),
                pitchHeadline = "Zero seller insertion fee; fast drop-window notifications to watchers.",
                deepLinkUrl = "https://www.mercari.com/search/?keyword=$encodedQuery"
            ),
            PartnerAppConnector(
                id = "depop-posh-connect",
                appName = if (category.contains("Cloth", ignoreCase = true)) "Depop / Poshmark Promo Feed" else "Etsy Curio & Vintage Connect",
                connectorType = PartnerConnectorType.MARKETPLACE,
                feePercent = 12.0,
                promoBoostPercent = 8.0,
                estimatedNetPayout = base * 1.08 * (1.0 - 0.12),
                pitchHeadline = "Target style-throwback & nostalgia shoppers paying premium boutique rates.",
                deepLinkUrl = if (category.contains("Cloth", ignoreCase = true)) {
                    "https://www.depop.com/search/?q=$encodedQuery"
                } else {
                    "https://www.etsy.com/search?q=$encodedQuery"
                }
            )
        )
        return connectors.sortedByDescending { it.estimatedNetPayout }
    }

    fun withAskingPrice(newAskingPrice: Double): ThriftScanResult {
        val sanitizedAsk = newAskingPrice.coerceAtLeast(0.0)
        val newProfit = (estimatedMarketPrice - sanitizedAsk).coerceAtLeast(0.0)
        val newRoi = if (sanitizedAsk > 0.0) (newProfit / sanitizedAsk) * 100.0 else 0.0
        val recalculatedScore = when {
            newProfit >= 60.0 || newRoi >= 300.0 -> maxOf(gripScore, 90)
            newProfit >= 25.0 || newRoi >= 120.0 -> maxOf(gripScore.coerceAtMost(89), 78)
            newProfit > 8.0 -> gripScore.coerceIn(55, 74)
            else -> minOf(gripScore, 45)
        }
        val recalculatedVerdict = when {
            recalculatedScore >= 88 -> "INSTANT GRIP 🔥"
            recalculatedScore >= 75 -> "SOLID FLIP 💰"
            recalculatedScore >= 55 -> "MARGINAL ⚖️"
            else -> "PASS 🛑"
        }
        return copy(
            estimatedThriftPrice = sanitizedAsk,
            gripScore = recalculatedScore,
            verdict = recalculatedVerdict
        )
    }

    companion object {
        const val DEFAULT_TREND_DISCLAIMER =
            "Estimated market trend only — not guaranteed and not financial advice."
    }
}

object GeminiThriftScanner {
    private const val TAG = "GeminiThriftScanner"
    private const val FULL_APPRAISAL_MODEL = "gemini-3.8-flash"
    private const val AUTO_RADAR_MODEL = "gemini-3.5-flash-lite"
    private const val FULL_TIMEOUT_MS = 60_000L
    private const val AUTO_RADAR_TIMEOUT_MS = 25_000L

    private val autoRadarSchema = Schema.obj(
        properties = mapOf(
            "itemName" to Schema.string("Short item title"),
            "estimatedLow" to Schema.double("Conservative low resale comp in USD"),
            "estimatedFairValue" to Schema.double("Estimated fair market value in USD"),
            "estimatedHigh" to Schema.double("High collector comp in USD"),
            "trendDirection" to Schema.enumeration(
                values = listOf("RISING", "STABLE", "COOLING", "SEASONAL"),
                description = "Projected directional trend"
            ),
            "trendCue" to Schema.string("Short 4-8 word reason for value or trend")
        )
    )

    private val fullGroundedModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FULL_APPRAISAL_MODEL,
            tools = listOf(Tool.googleSearch()),
            generationConfig = generationConfig {
                temperature = 0.25f
            }
        )
    }

    private val quickRadarModel by lazy {
        Firebase.ai.generativeModel(
            modelName = AUTO_RADAR_MODEL,
            generationConfig = generationConfig {
                temperature = 0.2f
                responseMimeType = "application/json"
                responseSchema = autoRadarSchema
            }
        )
    }

    fun isApiKeyConfigured(): Boolean = true

    /**
     * Analyzes one or two captured image buffers using Firebase AI Logic (`gemini-3.8-flash`)
     * grounded with live Google Search to estimate fair market value, compare public resale comps
     * against advertised retail/promotional sale flyers, and project a non-guaranteed cultural trend outlook.
     */
    suspend fun analyzeImageBuffer(
        primaryBuffer: CapturedImageBuffer,
        secondaryTagBuffer: CapturedImageBuffer? = null,
        mode: String = "THRIFT",
        askingPriceOverride: Double? = null
    ): ThriftScanResult = withContext(Dispatchers.IO) {
        val primaryBitmap = primaryBuffer.toPreparedBitmap(maxDimension = 1280)
            ?: throw IllegalArgumentException("Captured image buffer could not be decoded.")
        val secondaryBitmap = secondaryTagBuffer?.toPreparedBitmap(maxDimension = 1280)

        try {
            val prompt = buildFullAppraisalPrompt(
                mode = mode,
                hasSecondaryTagPhoto = secondaryBitmap != null,
                askingPriceOverride = askingPriceOverride
            )

            val response = withTimeout(FULL_TIMEOUT_MS) {
                fullGroundedModel.generateContent(
                    content {
                        image(primaryBitmap)
                        if (secondaryBitmap != null) {
                            image(secondaryBitmap)
                        }
                        text(prompt)
                    }
                )
            }

            val rawText = response.text?.trim()
                ?: throw IllegalStateException("Gemini returned an empty valuation response.")

            val queries = response.candidates.firstOrNull()?.groundingMetadata?.webSearchQueries.orEmpty()
            val sources = extractGroundingSources(response)

            val parsed = parseFullAppraisalResponse(
                rawText = rawText,
                mode = mode,
                sources = sources,
                queries = queries
            )

            if (askingPriceOverride != null && askingPriceOverride >= 0.0) {
                parsed.withAskingPrice(askingPriceOverride)
            } else {
                parsed
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini buffer appraisal timed out after ${FULL_TIMEOUT_MS}ms", e)
            throw IllegalStateException(
                "Market valuation timed out after 60 seconds. Check your connection and retry.",
                e
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI Logic buffer valuation failed", e)
            throw IllegalStateException(
                e.localizedMessage ?: "Unable to analyze captured image buffer.",
                e
            )
        } finally {
            if (!primaryBitmap.isRecycled) primaryBitmap.recycle()
            if (secondaryBitmap != null && !secondaryBitmap.isRecycled) secondaryBitmap.recycle()
        }
    }

    /**
     * Fast periodic Auto-Radar evaluation on a live CameraX [ImageAnalysis] frame buffer
     * using `gemini-3.5-flash-lite` and structured JSON schema output.
     */
    suspend fun analyzeAutoRadarBuffer(
        frameBuffer: CapturedImageBuffer,
        mode: String = "THRIFT"
    ): AutoRadarPreview = withContext(Dispatchers.IO) {
        val frameBitmap = frameBuffer.toPreparedBitmap(maxDimension = 768)
            ?: throw IllegalArgumentException("Auto-Radar frame buffer could not be decoded.")

        try {
            val guidance = if (mode == "GROCERY") {
                "Identify any retail, clearance, viral grocery drop, or packaged collectible item in frame."
            } else {
                "Identify any thrift, vintage clothing, antique, curio, retro tech, or collectible item in frame."
            }

            val response = withTimeout(AUTO_RADAR_TIMEOUT_MS) {
                quickRadarModel.generateContent(
                    content {
                        image(frameBitmap)
                        text(
                            "$guidance Estimate realistic USD resale range (low, fair, high) and trend direction. " +
                                "Keep itemName concise (under 6 words) and trendCue concise (under 8 words)."
                        )
                    }
                )
            }

            val jsonText = response.text?.trim()
                ?: throw IllegalStateException("Auto-Radar returned empty response.")
            val json = JSONObject(jsonText)
            val fair = json.optDouble("estimatedFairValue", 0.0).coerceAtLeast(0.0)
            val low = json.optDouble("estimatedLow", fair * 0.8).coerceAtLeast(0.0)
            val high = json.optDouble("estimatedHigh", fair * 1.25).coerceAtLeast(low)

            AutoRadarPreview(
                itemName = json.optString("itemName", "Detected Item").ifBlank { "Detected Item" },
                estimatedLow = low,
                estimatedHigh = high,
                fairMarketValue = fair,
                trendDirection = TrendDirection.fromWire(json.optString("trendDirection")),
                trendCue = json.optString("trendCue", "Tap for grounded comps"),
                buffer = frameBuffer,
                previewBitmap = frameBitmap
            )
        } catch (e: TimeoutCancellationException) {
            if (!frameBitmap.isRecycled) frameBitmap.recycle()
            throw IllegalStateException("Auto-Radar frame check timed out.", e)
        } catch (e: CancellationException) {
            if (!frameBitmap.isRecycled) frameBitmap.recycle()
            throw e
        } catch (e: Exception) {
            if (!frameBitmap.isRecycled) frameBitmap.recycle()
            Log.e(TAG, "Auto-Radar frame analysis failed", e)
            throw IllegalStateException(e.localizedMessage ?: "Auto-Radar check failed.", e)
        }
    }

    /**
     * Convenience wrapper for single [Bitmap] scans (e.g., photo picker uploads).
     */
    suspend fun scanItem(bitmap: Bitmap, mode: String = "THRIFT"): ThriftScanResult {
        val buffer = withContext(Dispatchers.Default) {
            CapturedImageBuffer.fromBitmap(bitmap)
        }
        return analyzeImageBuffer(primaryBuffer = buffer, mode = mode)
    }

    /**
     * Re-checks current secondary-market valuation for a monitored Price Drop Alert item
     * using Gemini + Google Search grounding.
     */
    suspend fun checkLiveMarketValuation(
        itemName: String,
        brand: String,
        category: String,
        baselineValue: Double
    ): Result<Double> = withContext(Dispatchers.IO) {
        return@withContext try {
            val prompt = """
                Check the current fair resale market price in USD for:
                Item: "$itemName"
                Brand: "$brand"
                Category: "$category"
                Previous recorded valuation: $${String.format("%.2f", baselineValue)}
                Use current sold/active comps and promotional markdowns.
                Reply ONLY with raw JSON: {"currentMarketPrice": 49.99}
            """.trimIndent()
            val response = withTimeout(18_000L) {
                fullGroundedModel.generateContent(content { text(prompt) })
            }
            val raw = response.text ?: throw IllegalStateException("Empty market check response")
            val json = JSONObject(extractJsonObject(raw))
            val price = json.optDouble("currentMarketPrice", -1.0)
            if (price > 0.0) {
                Result.success(price)
            } else {
                Result.failure(IllegalStateException("Invalid market price returned"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Live market recheck failed for $itemName", e)
            Result.failure(e)
        }
    }

    private fun buildFullAppraisalPrompt(
        mode: String,
        hasSecondaryTagPhoto: Boolean,
        askingPriceOverride: Double?
    ): String {
        val modeGuidance = if (mode == "GROCERY") {
            "Focus on grocery/retail arbitrage: limited drops, discontinued SKUs, viral snacks, promotional store ads, clearance tags, and collectibles."
        } else {
            "Focus on thrift, estate, garage sale, and antique appraisal: stitching, garment tags, maker hallmarks, ceramics stamps, electronics model numbers, wear, and patina."
        }

        val multiShotHint = if (hasSecondaryTagPhoto) {
            "Two images are attached: Image 1 is the overall item; Image 2 is a close-up of its tag, hallmark, copyright, or price sticker. Cross-reference both carefully."
        } else {
            "One image buffer is attached. Inspect visible labels, tags, materials, condition, and any price sticker."
        }

        val askingHint = if (askingPriceOverride != null) {
            "The shopper entered an asking/sticker price of $${String.format("%.2f", askingPriceOverride)}. Use that for estimatedThriftPrice and deal scoring."
        } else {
            "If a thrift/retail price sticker is visible, capture it as detectedStickerPrice and use it for estimatedThriftPrice; otherwise estimate typical shelf price."
        }

        return """
            You are 'Thrift & Grip AI', a master reseller, antique appraiser, and retail arbitrage analyst.
            $modeGuidance
            $multiShotHint
            $askingHint

            Use Google Search grounding to check:
            1. Current secondary-market comps (eBay sold/active, Grailed, Mercari, Etsy, Depop, specialist auctions).
            2. Current advertised retail prices, store promotional circulars, sales letters, clearance markdowns, or seasonal retailer promos for comparable/new items.
            3. Current cultural and market catalysts that could push value UP, HOLD, or DROP (e.g. a throwback style revival, recent passing of a designer/artist/celebrity, an upcoming movie/TV/game tie-in, viral social media drop, or oversupply/post-promo fade). Explicitly treat any future price trend as an unguaranteed estimate, never a promise.

            Respond ONLY with valid raw JSON (no markdown fences) matching this exact structure:
            {
              "itemName": "Specific item title with era/variant",
              "brand": "Brand or maker name",
              "category": "Category name",
              "era": "Era or release year",
              "detectedStickerPrice": null,
              "estimatedThriftPrice": 9.99,
              "estimatedValueLow": 38.00,
              "estimatedMarketPrice": 52.00,
              "estimatedValueHigh": 70.00,
              "confidenceLevel": "High" or "Medium" or "Low",
              "gripScore": 86,
              "verdict": "INSTANT GRIP 🔥" or "SOLID FLIP 💰" or "MARGINAL ⚖️" or "PASS 🛑",
              "verdictReason": "Concise 1-2 sentence valuation explanation",
              "publicCompsSummary": "Summary of recent secondary-market sold & asking comps found",
              "promoSalesComparison": "Comparison against current retail listings, store promo flyers, or sales letters",
              "trendDirection": "RISING" or "STABLE" or "COOLING" or "SEASONAL",
              "trendCatalystSummary": "Estimated outlook based on cultural throwbacks, creator/celebrity news, upcoming media/movie tie-ins, or retail promo cycles (explicitly unguaranteed)",
              "sellUrgencyNote": "Short action advice on whether price is dropping and how partner marketplaces or Warner/media promotional tie-ins can lift profit",
              "priceTrajectory": [
                {"label": "-90d", "price": 58.00, "isProjected": false},
                {"label": "-60d", "price": 62.00, "isProjected": false},
                {"label": "-30d", "price": 56.00, "isProjected": false},
                {"label": "Now", "price": 52.00, "isProjected": false},
                {"label": "+30d", "price": 46.00, "isProjected": true},
                {"label": "+60d", "price": 42.00, "isProjected": true}
              ],
              "keyDetails": ["Signal 1", "Signal 2", "Signal 3"],
              "recommendedPlatform": "Local Buyer / Cash" or "eBay" or "Depop" or "Mercari" or "Etsy",
              "flipTip": "Actionable selling or condition-check tip",
              "authenticityRating": "100% Authentic" or "Verified Clearance" or "Needs Tag Check" or "High Risk Repro",
              "rarityTier": "Ultra Grail 🔥" or "Rare" or "Uncommon" or "Common",
              "rarityScore": 82,
              "localBuyersNearCount": 4,
              "localTopCashOffer": 40.00
            }
        """.trimIndent()
    }

    private fun extractGroundingSources(response: com.google.firebase.ai.type.GenerateContentResponse): List<GroundingSource> {
        val chunks = response.candidates.firstOrNull()?.groundingMetadata?.groundingChunks.orEmpty()
        return chunks.mapNotNull { chunk ->
            val web = chunk.web ?: return@mapNotNull null
            val url = web.uri?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val title = web.title?.takeIf { it.isNotBlank() } ?: url
            GroundingSource(title = title, url = url)
        }.distinctBy { it.url }.take(6)
    }

    private fun parseFullAppraisalResponse(
        rawText: String,
        mode: String,
        sources: List<GroundingSource>,
        queries: List<String>
    ): ThriftScanResult {
        val jsonPayload = extractJsonObject(rawText)
        val itemJson = JSONObject(jsonPayload)

        val detailsList = mutableListOf<String>()
        val detailsArray = itemJson.optJSONArray("keyDetails")
        if (detailsArray != null) {
            for (i in 0 until detailsArray.length()) {
                val entry = detailsArray.optString(i).trim()
                if (entry.isNotEmpty()) detailsList.add(entry)
            }
        }

        val fairPrice = itemJson.optDouble("estimatedMarketPrice", 0.0).coerceAtLeast(0.0)
        val lowPrice = itemJson.optDouble("estimatedValueLow", fairPrice * 0.80).coerceAtLeast(0.0)
        val highPrice = itemJson.optDouble("estimatedValueHigh", fairPrice * 1.25).coerceAtLeast(lowPrice)
        val stickerRaw = if (itemJson.has("detectedStickerPrice") && !itemJson.isNull("detectedStickerPrice")) {
            itemJson.optDouble("detectedStickerPrice", -1.0).takeIf { it >= 0.0 }
        } else {
            null
        }
        val thriftPrice = stickerRaw ?: itemJson.optDouble("estimatedThriftPrice", 6.99).coerceAtLeast(0.0)
        val gripScore = itemJson.optInt("gripScore", 70).coerceIn(0, 100)
        val verdict = itemJson.optString(
            "verdict",
            if (gripScore >= 85) "INSTANT GRIP 🔥" else if (gripScore >= 70) "SOLID FLIP 💰" else "MARGINAL ⚖️"
        )

        val trajectoryList = mutableListOf<PriceTrajectoryPoint>()
        val trajectoryArray = itemJson.optJSONArray("priceTrajectory")
        if (trajectoryArray != null) {
            for (i in 0 until trajectoryArray.length()) {
                val obj = trajectoryArray.optJSONObject(i) ?: continue
                val label = obj.optString("label").trim()
                val price = obj.optDouble("price", -1.0)
                if (label.isNotEmpty() && price >= 0.0) {
                    trajectoryList.add(
                        PriceTrajectoryPoint(
                            label = label,
                            price = price,
                            isProjected = obj.optBoolean("isProjected", false)
                        )
                    )
                }
            }
        }

        return ThriftScanResult(
            itemName = itemJson.optString("itemName", "Appraised Find").ifBlank { "Appraised Find" },
            brand = itemJson.optString("brand", "Unmarked / Heritage").ifBlank { "Unmarked / Heritage" },
            category = itemJson.optString("category", if (mode == "GROCERY") "Grocery & Arbitrage" else "Vintage / Collectible"),
            era = itemJson.optString("era", "Contemporary / Vintage"),
            estimatedThriftPrice = thriftPrice,
            estimatedMarketPrice = fairPrice,
            gripScore = gripScore,
            verdict = verdict,
            verdictReason = itemJson.optString("verdictReason", "Grounded resale valuation based on visible markings and market comps."),
            keyDetails = if (detailsList.isNotEmpty()) detailsList else listOf("Visual inspection complete", "Grounded comp check applied"),
            recommendedPlatform = itemJson.optString("recommendedPlatform", "eBay / Local Cash"),
            flipTip = itemJson.optString("flipTip", "Photograph any stamps, labels, or flaws cleanly before listing."),
            isAiGenerated = true,
            storeType = if (mode == "GROCERY") "Grocery & Arbitrage" else "Thrift Shop",
            authenticityRating = itemJson.optString("authenticityRating", "Needs Tag Check"),
            rarityTier = itemJson.optString("rarityTier", "Uncommon"),
            rarityScore = itemJson.optInt("rarityScore", 75).coerceIn(0, 100),
            localBuyersNearCount = itemJson.optInt("localBuyersNearCount", 3).coerceAtLeast(0),
            localTopCashOffer = itemJson.optDouble("localTopCashOffer", (fairPrice * 0.78).coerceAtLeast(0.0)),
            estimatedValueLow = lowPrice,
            estimatedValueHigh = highPrice,
            confidenceLevel = itemJson.optString("confidenceLevel", "Medium"),
            detectedStickerPrice = stickerRaw,
            publicCompsSummary = itemJson.optString("publicCompsSummary", ""),
            promoSalesComparison = itemJson.optString("promoSalesComparison", ""),
            trendDirection = TrendDirection.fromWire(itemJson.optString("trendDirection")),
            trendCatalystSummary = itemJson.optString("trendCatalystSummary", ""),
            trendDisclaimer = ThriftScanResult.DEFAULT_TREND_DISCLAIMER,
            groundingSources = sources,
            webSearchQueries = queries,
            priceTrajectoryPoints = trajectoryList,
            sellUrgencyNote = itemJson.optString("sellUrgencyNote", "")
        )
    }

    private fun extractJsonObject(raw: String): String {
        val trimmed = raw.trim()
        val start = trimmed.indexOf('{')
        val end = trimmed.lastIndexOf('}')
        if (start >= 0 && end > start) {
            return trimmed.substring(start, end + 1)
        }
        throw IllegalStateException("Gemini response did not include structured JSON valuation fields.")
    }
}
