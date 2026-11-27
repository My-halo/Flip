package com.example.data.remote

import android.content.Context
import android.util.Log
import com.example.R
import com.example.data.model.PriceDropAlert
import com.example.data.model.PriceDropPushMessage
import com.example.data.repository.CommunityRepository
import com.example.util.AreaHelper
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

object PriceDropPushBus {
    private val _currentFcmToken = MutableStateFlow<String?>(null)
    val currentFcmToken: StateFlow<String?> = _currentFcmToken.asStateFlow()

    private val _topicSubscribed = MutableStateFlow(false)
    val topicSubscribed: StateFlow<Boolean> = _topicSubscribed.asStateFlow()

    private val _incomingMessages = MutableSharedFlow<PriceDropPushMessage>(extraBufferCapacity = 8)
    val incomingMessages: SharedFlow<PriceDropPushMessage> = _incomingMessages.asSharedFlow()

    private val _latestPushMessage = MutableStateFlow<PriceDropPushMessage?>(null)
    val latestPushMessage: StateFlow<PriceDropPushMessage?> = _latestPushMessage.asStateFlow()

    fun updateToken(token: String) {
        if (token.isNotBlank()) {
            _currentFcmToken.value = token
        }
    }

    fun markTopicSubscribed(subscribed: Boolean) {
        _topicSubscribed.value = subscribed
    }

    fun emitIncoming(message: PriceDropPushMessage) {
        _latestPushMessage.value = message
        _incomingMessages.tryEmit(message)
    }

    fun dismissLatestBanner() {
        _latestPushMessage.value = null
    }
}

class PriceDropMessagingService : FirebaseMessagingService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "FCM registration token refreshed")
        PriceDropPushBus.updateToken(token)
        FcmRegistrationHelper.cacheTokenLocally(applicationContext, token)

        val currentUser = runCatching { Firebase.auth.currentUser }.getOrNull() ?: return
        serviceScope.launch {
            runCatching {
                val db = FirebaseFirestore.getInstance(
                    applicationContext.getString(R.string.firestore_database_id)
                )
                CommunityRepository(db, Firebase.auth).upsertFcmDeviceToken(token)
                FirebaseMessaging.getInstance()
                    .subscribeToTopic(PriceDropAlert.defaultTopicForUser(currentUser.uid))
                    .await()
                PriceDropPushBus.markTopicSubscribed(true)
            }.onFailure { e ->
                Log.w(TAG, "Could not sync refreshed FCM token to Firestore", e)
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val data = message.data
        val alertId = data["alertId"] ?: "fcm_${System.currentTimeMillis()}"
        val itemName = data["itemName"]
            ?: message.notification?.title?.removePrefix("Price Drop Alert:")?.trim()
            ?: "Tracked Collectible"
        val currentValuation = data["currentValuation"]?.toDoubleOrNull() ?: 0.0
        val targetThreshold = data["targetThreshold"]?.toDoubleOrNull() ?: 0.0
        val title = message.notification?.title
            ?: data["title"]
            ?: "Price Drop Alert: $itemName"
        val body = message.notification?.body
            ?: data["body"]
            ?: if (currentValuation > 0.0 && targetThreshold > 0.0) {
                "Valuation dropped to $${String.format("%.2f", currentValuation)} (below your $${String.format("%.2f", targetThreshold)} target)."
            } else {
                "Your monitored collectible crossed your target price threshold."
            }

        AreaHelper.firePriceDropPushNotification(
            context = applicationContext,
            alertId = alertId,
            itemName = itemName,
            currentValuation = currentValuation,
            targetThreshold = targetThreshold,
            customTitle = title,
            customBody = body,
            viaFcmRemote = true
        )

        PriceDropPushBus.emitIncoming(
            PriceDropPushMessage(
                alertId = alertId,
                itemName = itemName,
                currentValuation = currentValuation,
                targetThreshold = targetThreshold,
                title = title,
                body = body,
                viaFcmRemote = true
            )
        )
    }

    private companion object {
        const val TAG = "PriceDropFCMService"
    }
}

object FcmRegistrationHelper {
    private const val TAG = "FcmRegHelper"
    private const val PREFS_NAME = "thrift_grip_fcm_prefs"
    private const val KEY_CACHED_TOKEN = "fcm_token"

    fun cacheTokenLocally(context: Context, token: String) {
        runCatching {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_CACHED_TOKEN, token)
                .apply()
        }
    }

    fun getCachedToken(context: Context): String? {
        return runCatching {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_CACHED_TOKEN, null)
        }.getOrNull()
    }

    suspend fun syncTokenAndTopic(
        context: Context,
        userId: String,
        repository: CommunityRepository
    ): String? {
        val topic = PriceDropAlert.defaultTopicForUser(userId)
        val cached = getCachedToken(context)
        if (!cached.isNullOrBlank()) {
            PriceDropPushBus.updateToken(cached)
        }

        val fetchedToken = runCatching {
            FirebaseMessaging.getInstance().token.await()
        }.onFailure { e ->
            Log.w(TAG, "FCM token retrieval unavailable in current environment: ${e.message}")
        }.getOrNull()

        val activeToken = fetchedToken?.takeIf { it.isNotBlank() } ?: cached
        if (!activeToken.isNullOrBlank()) {
            PriceDropPushBus.updateToken(activeToken)
            cacheTokenLocally(context, activeToken)
            repository.upsertFcmDeviceToken(activeToken)
        }

        runCatching {
            FirebaseMessaging.getInstance().subscribeToTopic(topic).await()
            PriceDropPushBus.markTopicSubscribed(true)
        }.onFailure { e ->
            Log.w(TAG, "FCM topic subscription deferred: ${e.message}")
        }

        return activeToken
    }
}
