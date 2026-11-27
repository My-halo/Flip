package com.example.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Locale

enum class PriceDropAlertStatus(val wireValue: String, val label: String) {
    MONITORING("MONITORING", "Monitoring"),
    THRESHOLD_HIT("THRESHOLD_HIT", "Threshold Hit"),
    PAUSED("PAUSED", "Paused");

    companion object {
        fun fromWire(value: String?): PriceDropAlertStatus =
            entries.firstOrNull { it.wireValue == value } ?: MONITORING
    }
}

@IgnoreExtraProperties
data class PriceDropAlert(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemName: String = "",
    val brand: String = "",
    val category: String = "Vintage / Collectible",
    val baselineMarketValue: Double = 0.0,
    val currentMarketValue: Double = 0.0,
    val targetThresholdPrice: Double = 0.0,
    val fcmToken: String = "",
    val fcmTopic: String = "",
    val enabled: Boolean = true,
    val triggered: Boolean = false,
    val triggeredCount: Int = 0,
    val status: String = PriceDropAlertStatus.MONITORING.wireValue,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "itemName" to itemName.trim().ifEmpty { "Tracked Collectible" }.take(120),
        "brand" to brand.trim().take(80),
        "category" to category.trim().ifEmpty { "Vintage / Collectible" }.take(60),
        "baselineMarketValue" to baselineMarketValue.coerceIn(0.0, 1_000_000.0),
        "currentMarketValue" to currentMarketValue.coerceIn(0.0, 1_000_000.0),
        "targetThresholdPrice" to targetThresholdPrice.coerceIn(0.0, 1_000_000.0),
        "fcmToken" to fcmToken.take(512),
        "fcmTopic" to fcmTopic.ifBlank { defaultTopicForUser(userId) }.take(128),
        "enabled" to enabled,
        "triggered" to triggered,
        "triggeredCount" to triggeredCount.coerceIn(0, 100_000),
        "status" to status,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun dropPercentageFromBaseline(): Int {
        if (baselineMarketValue <= 0.0 || currentMarketValue >= baselineMarketValue) return 0
        return (((baselineMarketValue - currentMarketValue) / baselineMarketValue) * 100.0)
            .toInt()
            .coerceIn(0, 100)
    }

    companion object {
        fun defaultTopicForUser(userId: String): String {
            val clean = userId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(64).ifEmpty { "collector" }
            return "price_drop_$clean"
        }

        fun fromSnapshot(doc: DocumentSnapshot): PriceDropAlert? {
            if (!doc.exists()) return null
            return PriceDropAlert(
                id = doc.id,
                userId = doc.getString("userId") ?: "",
                itemName = doc.getString("itemName") ?: "",
                brand = doc.getString("brand") ?: "",
                category = doc.getString("category") ?: "Vintage / Collectible",
                baselineMarketValue = doc.getDouble("baselineMarketValue") ?: 0.0,
                currentMarketValue = doc.getDouble("currentMarketValue") ?: 0.0,
                targetThresholdPrice = doc.getDouble("targetThresholdPrice") ?: 0.0,
                fcmToken = doc.getString("fcmToken") ?: "",
                fcmTopic = doc.getString("fcmTopic") ?: "",
                enabled = doc.getBoolean("enabled") ?: true,
                triggered = doc.getBoolean("triggered") ?: false,
                triggeredCount = (doc.getLong("triggeredCount") ?: 0L).toInt(),
                status = doc.getString("status") ?: PriceDropAlertStatus.MONITORING.wireValue,
                createdAt = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                updatedAt = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            )
        }
    }
}

data class PriceDropPushMessage(
    val alertId: String,
    val itemName: String,
    val currentValuation: Double,
    val targetThreshold: Double,
    val title: String,
    val body: String,
    val viaFcmRemote: Boolean = true,
    val receivedAtMillis: Long = System.currentTimeMillis()
)

data class PriceDropTriggerResult(
    val alert: PriceDropAlert,
    val previousValuation: Double,
    val newValuation: Double
)

object PriceDropMonitorEngine {
    fun shouldTriggerThreshold(alert: PriceDropAlert, candidateValuation: Double): Boolean {
        if (!alert.enabled) return false
        if (candidateValuation <= 0.0 || alert.targetThresholdPrice <= 0.0) return false
        return candidateValuation <= alert.targetThresholdPrice
    }

    fun matchesAlertItem(
        alert: PriceDropAlert,
        itemName: String,
        brand: String,
        category: String
    ): Boolean {
        val alertItem = alert.itemName.trim().lowercase(Locale.US)
        val candidateItem = itemName.trim().lowercase(Locale.US)
        if (alertItem.isEmpty() || candidateItem.isEmpty()) return false
        if (alertItem == candidateItem) return true
        if (alertItem.contains(candidateItem) || candidateItem.contains(alertItem)) return true

        val alertTokens = alertItem.split(Regex("\\s+")).filter { it.length >= 3 }.toSet()
        val candidateTokens = candidateItem.split(Regex("\\s+")).filter { it.length >= 3 }.toSet()
        val overlap = alertTokens.intersect(candidateTokens).size
        val sameBrand = alert.brand.isNotBlank() &&
            brand.isNotBlank() &&
            alert.brand.equals(brand, ignoreCase = true)
        val sameCategory = alert.category.equals(category, ignoreCase = true)
        return (overlap >= 2 && (sameBrand || sameCategory)) || (overlap >= 3)
    }

    fun evaluateValuationUpdate(
        alerts: List<PriceDropAlert>,
        itemName: String,
        brand: String,
        category: String,
        newValuation: Double
    ): List<PriceDropTriggerResult> {
        if (newValuation <= 0.0) return emptyList()
        return alerts.mapNotNull { alert ->
            if (!matchesAlertItem(alert, itemName, brand, category)) return@mapNotNull null
            val hitThreshold = shouldTriggerThreshold(alert, newValuation)
            val isNewlyCrossedOrLower = !alert.triggered || newValuation < alert.currentMarketValue
            if (hitThreshold && isNewlyCrossedOrLower) {
                PriceDropTriggerResult(
                    alert = alert,
                    previousValuation = alert.currentMarketValue,
                    newValuation = newValuation
                )
            } else {
                null
            }
        }
    }
}
