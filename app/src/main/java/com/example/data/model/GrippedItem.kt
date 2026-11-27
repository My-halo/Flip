package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "gripped_items")
data class GrippedItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val brand: String,
    val category: String,
    val era: String = "Modern",
    val buyPrice: Double = 0.0,
    val estResalePrice: Double = 0.0,
    val gripScore: Int = 50,
    val verdict: String = "SOLID FLIP",
    val keyDetails: String = "",
    val recommendedPlatform: String = "eBay",
    val notes: String = "",
    val imagePath: String = "",
    val sampleImageRes: Int? = null,
    val dateScanned: Long = System.currentTimeMillis(),
    val status: String = "In Cart", // "In Cart", "Gripped", "Listed", "Sold"
    val rarityTier: String = "Rare",
    val storeType: String = "Thrift Shop", // "Thrift Shop", "Grocery & Arbitrage", "Garage Sale", "Attic Hoard"
    val localBuyersCount: Int = 3
) {
    val estimatedProfit: Double
        get() = (estResalePrice - buyPrice).coerceAtLeast(0.0)

    val roiPercentage: Double
        get() = if (buyPrice > 0) ((estResalePrice - buyPrice) / buyPrice) * 100.0 else 0.0
}
