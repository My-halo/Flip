package com.example.data.model

data class GarageCluster(
    val id: String,
    val neighborhoodName: String,
    val activeHomesCount: Int,
    val distanceMiles: Double,
    val timeWindow: String,
    val topCategories: List<String>,
    val addressSummary: String,
    val isVerifiedCluster: Boolean = true,
    val specialHighlight: String,
    val pickerScore: Int,
    val walkRouteEstimatedMins: Int = 35
)
