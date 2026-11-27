package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Room Database entity representing scanned/captured treasures and found items.
 * Includes pre-existing damage notes and timestamp for accurate transport insurance baseline.
 */
@Entity(tableName = "found_items")
data class FoundItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val estimatedPrice: Double,
    val rarityScore: Double,
    val timestamp: Long,
    val imageUrl: String,
    val preExistingDamageNotes: String = "",
    val damageLoggedTimestamp: Long = 0L,
    val brand: String = "",
    val category: String = "",
    val era: String = "",
    val thriftPrice: Double = 0.0,
    val gripScore: Int = 0,
    val verdict: String = "",
    val recommendedPlatform: String = "",
    val flipTip: String = "",
    val storeType: String = "Thrift Shop",
    val isStashed: Boolean = false,
    val sourceMode: String = "THRIFT",
    val isAiGenerated: Boolean = true,
    val aiDescription: String = ""
) {
    val hasPreExistingDamage: Boolean
        get() = preExistingDamageNotes.isNotBlank()

    val effectiveAiDescription: String
        get() = aiDescription.ifBlank { flipTip }

    val estimatedProfit: Double
        get() = (estimatedPrice - thriftPrice).coerceAtLeast(0.0)

    val effectiveGripScore: Int
        get() = if (gripScore > 0) gripScore else rarityScore.toInt()

    fun formattedScanDate(): String {
        val sdf = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.US)
        return sdf.format(Date(timestamp))
    }

    fun formattedDamageLoggedDate(): String {
        return if (damageLoggedTimestamp > 0L) {
            val sdf = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.US)
            sdf.format(Date(damageLoggedTimestamp))
        } else {
            "Not Recorded"
        }
    }
}
