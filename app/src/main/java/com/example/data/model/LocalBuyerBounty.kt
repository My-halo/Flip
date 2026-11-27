package com.example.data.model

data class LocalBuyerBounty(
    val id: String,
    val buyerName: String,
    val buyerAvatarInitial: String,
    val itemWanted: String,
    val category: String,
    val offeringPriceRange: String,
    val maxBudget: Double,
    val distanceMiles: Double,
    val timeRemaining: String,
    val notes: String,
    val urgency: String = "High Demand ⚡",
    val isFulfilled: Boolean = false
)

data class LiveYardSaleStream(
    val id: String,
    val hostName: String,
    val saleTitle: String,
    val viewerCount: Int,
    val currentItemTitle: String,
    val currentItemPrice: Double,
    val distanceMiles: Double,
    val pickupCity: String,
    val totalItemsLeft: Int,
    val isLiveNow: Boolean = true,
    val recentChatSnippet: String = "Sarah: Can you show the tag?"
)

data class PackRatMembership(
    val tierName: String,
    val priceText: String,
    val badge: String,
    val description: String,
    val benefits: List<String>,
    val isCurrent: Boolean = false
)
