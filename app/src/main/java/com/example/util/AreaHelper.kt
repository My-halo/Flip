package com.example.util

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.R

data class CoarseZoneEstimate(
    val zoneLabel: String,
    val mapX: Double,
    val mapY: Double,
    val latitude: Double,
    val longitude: Double
)

object AreaHelper {
    private const val CHANNEL_ID = "thrift_grip_area_alerts"
    private const val WISHLIST_CHANNEL_ID = "thrift_grip_wishlist_matches"
    private const val COLLECTION_CHANNEL_ID = "thrift_grip_collection_matches"
    const val PRICE_DROP_CHANNEL_ID = "thrift_grip_price_drop_alerts"

    fun fireCollectionMatchNotification(
        context: Context,
        collectionName: String,
        matchedSlot: String,
        candidateTitle: String,
        upliftDollars: Double,
        willCompleteSet: Boolean
    ) {
        if (!hasNotificationPermission(context)) return

        ensureNotificationChannel(
            context = context,
            channelId = COLLECTION_CHANNEL_ID,
            name = "Collection Set Completion Matches",
            importance = NotificationManager.IMPORTANCE_HIGH
        )
        val title = if (willCompleteSet) {
            "Completes Set: $collectionName!"
        } else {
            "Collection Piece Match: $collectionName"
        }
        val body = "$candidateTitle fits slot '$matchedSlot' (+$${String.format("%.0f", upliftDollars)} set uplift). Open to preview Photo Board & AI Showcase."
        val notification = NotificationCompat.Builder(context, COLLECTION_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(("col_" + collectionName + matchedSlot).hashCode(), notification)
        } catch (_: SecurityException) {
            // Ignored gracefully when permission unavailable
        }
    }

    fun firePriceDropPushNotification(
        context: Context,
        alertId: String,
        itemName: String,
        currentValuation: Double,
        targetThreshold: Double,
        customTitle: String? = null,
        customBody: String? = null,
        viaFcmRemote: Boolean = false
    ) {
        if (!hasNotificationPermission(context)) return

        ensureNotificationChannel(
            context = context,
            channelId = PRICE_DROP_CHANNEL_ID,
            name = "Price Drop Alerts (FCM)",
            importance = NotificationManager.IMPORTANCE_HIGH
        )

        val title = customTitle ?: "Price Drop Alert: $itemName"
        val body = customBody ?: buildString {
            append("Market value fell to $").append(String.format("%.2f", currentValuation))
            append(" (target ≤ $").append(String.format("%.2f", targetThreshold)).append(")")
            append(if (viaFcmRemote) " • Delivered via FCM Push" else " • FCM Monitor Triggered")
        }

        val launchIntent = Intent(context, com.example.MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_price_drop_alert_id", alertId)
        }
        val pendingIntent = android.app.PendingIntent.getActivity(
            context,
            alertId.hashCode(),
            launchIntent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, PRICE_DROP_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(("pda_" + alertId).hashCode(), notification)
        } catch (_: SecurityException) {
            // Ignored gracefully when permission unavailable
        }
    }

    fun fireAreaMatchNotification(
        context: Context,
        title: String,
        body: String
    ) {
        if (!hasNotificationPermission(context)) return

        ensureNotificationChannel(context, CHANNEL_ID, "Nearby Collector Alerts", NotificationManager.IMPORTANCE_DEFAULT)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(title.hashCode(), notification)
        } catch (_: SecurityException) {
            // Ignored gracefully when permission unavailable
        }
    }

    fun fireWishlistScanNotification(
        context: Context,
        itemTitle: String,
        matchedTags: List<String>,
        thriftPrice: Double,
        gripScore: Int
    ) {
        if (!hasNotificationPermission(context)) return

        ensureNotificationChannel(context, WISHLIST_CHANNEL_ID, "Wishlist Scan Matches", NotificationManager.IMPORTANCE_HIGH)
        val tagLine = matchedTags.take(3).joinToString(", ")
        val body = "Matched tags [$tagLine] • Shelf price $${String.format("%.2f", thriftPrice)} • Appraisal ${gripScore}pt"
        val notification = NotificationCompat.Builder(context, WISHLIST_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Wishlist Hit: $itemTitle")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(("wl_" + itemTitle).hashCode(), notification)
        } catch (_: SecurityException) {
            // Ignored gracefully when permission unavailable
        }
    }

    private fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        }
        return true
    }

    private fun ensureNotificationChannel(
        context: Context,
        channelId: String,
        name: String,
        importance: Int
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            val existing = manager?.getNotificationChannel(channelId)
            if (existing == null) {
                val channel = NotificationChannel(channelId, name, importance).apply {
                    description = "Alerts when scanned items or area listings match your stored wishlist preferences."
                }
                manager?.createNotificationChannel(channel)
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun resolveCoarseZone(context: Context): CoarseZoneEstimate? {
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasCoarse) return null

        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val loc = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
            .firstNotNullOfOrNull { provider ->
                try {
                    lm.getLastKnownLocation(provider)
                } catch (_: Exception) {
                    null
                }
            }

        return if (loc != null) {
            val xNorm = (((loc.longitude % 0.1) + 0.1) % 0.1) / 0.1
            val yNorm = (((loc.latitude % 0.1) + 0.1) % 0.1) / 0.1
            val bucket = ((Math.abs(loc.latitude * 100).toInt() + Math.abs(loc.longitude * 100).toInt()) % ZONES.size)
            CoarseZoneEstimate(
                zoneLabel = ZONES[bucket],
                mapX = xNorm.coerceIn(0.12, 0.88),
                mapY = yNorm.coerceIn(0.14, 0.86),
                latitude = loc.latitude,
                longitude = loc.longitude
            )
        } else {
            CoarseZoneEstimate(
                zoneLabel = "Northside Thrift District",
                mapX = 0.44,
                mapY = 0.48,
                latitude = 45.5231,
                longitude = -122.6765
            )
        }
    }

    fun openExternalMap(context: Context, latitude: Double, longitude: Double, label: String) {
        val encoded = Uri.encode(label)
        val uri = if (latitude != 0.0 || longitude != 0.0) {
            Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude($encoded)")
        } else {
            Uri.parse("geo:0,0?q=$encoded")
        }
        val intent = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            val webIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://maps.google.com/?q=$encoded")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(webIntent) }
        }
    }

    fun openExternalListingUrl(context: Context, url: String) {
        val clean = url.trim().let {
            if (it.startsWith("http://") || it.startsWith("https://")) it else "https://$it"
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(clean)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    fun shareCrossPostListing(
        context: Context,
        itemTitle: String,
        price: Double,
        venueZone: String,
        damageNotes: String,
        memberCodeId: String
    ) {
        val summary = buildString {
            append("Thrift & Grip Area Find: ").append(itemTitle)
            if (price > 0) append(" ($").append(String.format("%.2f", price)).append(")")
            append("\nZone: ").append(venueZone)
            append("\nFinder Code: ").append(memberCodeId)
            if (damageNotes.isNotBlank()) {
                append("\nCondition Baseline: ").append(damageNotes)
            }
            append("\nEncrypted P.O.-to-P.O. shipping & local notary available.")
        }
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Thrift & Grip Find: $itemTitle")
            putExtra(Intent.EXTRA_TEXT, summary)
        }
        val chooser = Intent.createChooser(sendIntent, "Cross-post to Linked Apps").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(chooser) }
    }

    private val ZONES = listOf(
        "Northside Thrift District",
        "Sunrise Hills Estate Corridor",
        "Old Mill Vintage Row",
        "Maple Street Flea Commons",
        "Oakridge Collector Quarter"
    )
}
