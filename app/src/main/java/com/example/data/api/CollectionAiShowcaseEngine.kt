package com.example.data.api

import android.graphics.Bitmap
import android.util.Log
import com.example.data.model.CollectionOwnedPiece
import com.example.data.model.CollectionSetAppraisal
import com.example.data.model.CollectorCollection
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.AspectRatio
import com.google.firebase.ai.type.ImageConfig
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.ImageSize
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

enum class StagingBackdropStyle(val label: String, val sceneDescription: String) {
    FARMHOUSE_HUTCH(
        label = "Farmhouse Hutch",
        sceneDescription = "a weathered oak rustic farmhouse hutch with warm aged parchment backdrop and soft tungsten gallery light"
    ),
    MAHOGANY_MANTEL(
        label = "Mahogany Mantel",
        sceneDescription = "an antique dark mahogany fireplace mantel with aged brass sconces and warm candlelight shadows"
    ),
    MCM_CREDENZA(
        label = "Mid-Century Credenza",
        sceneDescription = "a walnut mid-century credenza in a warm sunlit vintage collector study with subtle linen texture"
    ),
    VELVET_CABINET(
        label = "Curio Cabinet",
        sceneDescription = "a dark saddle-leather and glass-front antique mercantile curio display shelf with warm brass trim"
    )
}

/**
 * Firebase AI Logic engine for:
 * 1) Structured Complete-Set Value Uplift & ROI appraisal (`gemini-3.8-flash`)
 * 2) AI-Generated Staged Showcase Composite image (`gemini-nano-banana-2.1`)
 */
object CollectionAiShowcaseEngine {
    private const val TAG = "CollectionAiShowcase"
    private const val APPRAISAL_MODEL = "gemini-3.8-flash"
    private const val IMAGE_GEN_MODEL = "gemini-nano-banana-2.1"
    private const val APPRAISAL_TIMEOUT_MS = 30_000L
    private const val IMAGE_GEN_TIMEOUT_MS = 60_000L
    private const val MAX_INPUT_EDGE_PX = 768

    private val setAppraisalSchema = Schema.obj(
        properties = mapOf(
            "individualSumUsd" to Schema.double("Sum of individual piece market values in USD"),
            "completeSetValueUsd" to Schema.double("Estimated combined market value when displayed/sold as a set in USD"),
            "upliftDollars" to Schema.double("Dollar value bonus gained from assembling the set"),
            "upliftPercent" to Schema.double("Percentage premium over individual piece sum"),
            "projectedNetReturnUsd" to Schema.double("Projected net return in USD after total acquisition cost"),
            "projectedRoiPercent" to Schema.double("Projected return on investment percentage"),
            "collectorRationale" to Schema.string("Concise 1-2 sentence explanation of why grouping or completing this set adds collector value")
        )
    )

    private val appraisalModel by lazy {
        Firebase.ai.generativeModel(
            modelName = APPRAISAL_MODEL,
            generationConfig = generationConfig {
                temperature = 0.25f
                responseMimeType = "application/json"
                responseSchema = setAppraisalSchema
            }
        )
    }

    private val showcaseImageModel by lazy {
        Firebase.ai.generativeModel(
            modelName = IMAGE_GEN_MODEL,
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.IMAGE)
                imageConfig = ImageConfig.builder()
                    .setAspectRatio(AspectRatio.LANDSCAPE_16x9)
                    .setImageSize(ImageSize.SIZE_1K)
                    .build()
            }
        )
    }

    suspend fun appraiseCollectionCompletion(
        collection: CollectorCollection,
        candidateName: String,
        candidateMarketPrice: Double,
        candidateBuyPrice: Double
    ): Result<CollectionSetAppraisal> {
        val ownedSum = collection.ownedPieces.sumOf { it.estimatedValue }.coerceAtLeast(0.0)
        val ownedCost = collection.ownedPieces.sumOf { it.buyCost }.coerceAtLeast(0.0)
        val totalPartsSum = (ownedSum + candidateMarketPrice).coerceAtLeast(10.0)
        val totalCost = (ownedCost + candidateBuyPrice).coerceAtLeast(1.0)
        val missingAfterCandidate = (collection.missingSlotLabels().size - 1).coerceAtLeast(0)

        val prompt = buildString {
            appendLine("You are an antique and vintage collector set appraiser.")
            appendLine("Collection Name: ${collection.collectionName} (${collection.category}, Era/Maker: ${collection.eraOrMaker})")
            appendLine("Total Target Slots: ${collection.targetSlotLabels.joinToString(", ")}")
            appendLine("Currently Owned Pieces (${collection.ownedPieces.size}):")
            if (collection.ownedPieces.isEmpty()) {
                appendLine("- None linked yet")
            } else {
                collection.ownedPieces.forEach { p ->
                    appendLine("- ${p.slotLabel}: ${p.title} (Est $${String.format("%.2f", p.estimatedValue)}, Cost $${String.format("%.2f", p.buyCost)})")
                }
            }
            appendLine("Candidate Piece Being Evaluated: $candidateName (Est Market $${String.format("%.2f", candidateMarketPrice)}, Store Asking $${String.format("%.2f", candidateBuyPrice)})")
            appendLine("Remaining Missing Pieces After Adding Candidate: $missingAfterCandidate")
            appendLine("Known Individual Pieces Market Sum: $${String.format("%.2f", totalPartsSum)}")
            appendLine("Known Total Acquisition Cost: $${String.format("%.2f", totalCost)}")
            appendLine("Estimate the realistic combined set value, dollar uplift from set synergy/completion, uplift percentage, projected net return ($), ROI %, and a concise collector rationale.")
        }

        return try {
            val rawJson = withTimeout(APPRAISAL_TIMEOUT_MS) {
                appraisalModel.generateContent(prompt).text.orEmpty()
            }
            val parsed = JSONObject(rawJson)
            val indSum = parsed.optDouble("individualSumUsd", totalPartsSum).coerceAtLeast(1.0)
            val setVal = parsed.optDouble("completeSetValueUsd", indSum * 1.2).coerceAtLeast(indSum)
            val uplift = parsed.optDouble("upliftDollars", (setVal - indSum).coerceAtLeast(0.0)).coerceAtLeast(0.0)
            val upliftPct = parsed.optDouble("upliftPercent", (uplift / indSum) * 100.0).coerceAtLeast(0.0)
            val netReturn = parsed.optDouble("projectedNetReturnUsd", (setVal - totalCost).coerceAtLeast(0.0))
            val roiPct = parsed.optDouble("projectedRoiPercent", ((setVal - totalCost) / totalCost) * 100.0)
            val rationale = parsed.optString(
                "collectorRationale",
                "Matching authentic pieces in this set typically commands a collector completion premium."
            )

            Result.success(
                CollectionSetAppraisal(
                    individualSumUsd = indSum,
                    completeSetValueUsd = setVal,
                    upliftDollars = uplift,
                    upliftPercent = upliftPct,
                    projectedNetReturnUsd = netReturn,
                    projectedRoiPercent = roiPct,
                    collectorRationale = rationale,
                    isAiGrounded = true
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Set appraisal failed", e)
            Result.failure(e)
        }
    }

    suspend fun generateStagedCollectionShowcase(
        collectionName: String,
        eraOrMaker: String,
        stagingStyle: StagingBackdropStyle,
        ownedPiecesWithBitmaps: List<Pair<CollectionOwnedPiece, Bitmap?>>,
        candidateTitle: String,
        candidateBitmap: Bitmap?
    ): Result<Bitmap> {
        val ownedValid = ownedPiecesWithBitmaps.take(3)
        val prompt = buildString {
            appendLine("Create a realistic, warm editorial product photograph showing these vintage collectible pieces arranged together as a cohesive display set.")
            appendLine("Collection Set: $collectionName ($eraOrMaker)")
            appendLine("Staging Environment: ${stagingStyle.sceneDescription}.")
            appendLine("Pieces to arrange harmoniously side by side in the scene:")
            ownedValid.forEachIndexed { index, (piece, bmp) ->
                val photoRef = if (bmp != null) "(reference image ${index + 1} attached)" else "(describe authentically to match set)"
                appendLine("- Owned Piece: ${piece.title} [Slot: ${piece.slotLabel}] $photoRef")
            }
            val candidateRef = if (candidateBitmap != null) "(final reference image attached)" else "(match set era and maker)"
            appendLine("- Candidate Joining Piece: $candidateTitle $candidateRef")
            appendLine("Preserve the authentic colors, patina, materials, and proportions of each piece. Natural museum-grade photography, no text overlays, no price tags, no watermarks.")
        }

        return try {
            val response = withTimeout(IMAGE_GEN_TIMEOUT_MS) {
                showcaseImageModel.generateContent(
                    content {
                        ownedValid.forEach { (_, bmp) ->
                            if (bmp != null && !bmp.isRecycled) {
                                image(scaleForAiInput(bmp))
                            }
                        }
                        if (candidateBitmap != null && !candidateBitmap.isRecycled) {
                            image(scaleForAiInput(candidateBitmap))
                        }
                        text(prompt)
                    }
                )
            }
            val imagePart = response.candidates.firstOrNull()
                ?.content?.parts?.filterIsInstance<ImagePart>()
                ?.firstOrNull()
            val generatedBitmap = imagePart?.image
            if (generatedBitmap != null) {
                Result.success(generatedBitmap)
            } else {
                Result.failure(IllegalStateException("Gemini image model returned no image output."))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI showcase image generation timed out after 60s", e)
            Result.failure(IllegalStateException("Showcase image generation timed out after 60 seconds. Please retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI showcase image generation failed", e)
            Result.failure(e)
        }
    }

    private fun scaleForAiInput(source: Bitmap): Bitmap {
        val w = source.width
        val h = source.height
        if (w <= MAX_INPUT_EDGE_PX && h <= MAX_INPUT_EDGE_PX) return source
        val scale = MAX_INPUT_EDGE_PX.toFloat() / maxOf(w, h).toFloat()
        return Bitmap.createScaledBitmap(
            source,
            (w * scale).toInt().coerceAtLeast(1),
            (h * scale).toInt().coerceAtLeast(1),
            true
        )
    }
}
