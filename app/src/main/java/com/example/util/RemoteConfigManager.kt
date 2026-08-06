package com.example.util

import android.util.Log
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class RemoteConfigManager {

    private val remoteConfig: FirebaseRemoteConfig = FirebaseRemoteConfig.getInstance()
    
    private val _deliveryFee = MutableStateFlow(30.0)
    val deliveryFee: StateFlow<Double> = _deliveryFee.asStateFlow()

    private val _minimumOrderAmount = MutableStateFlow(149.0)
    val minimumOrderAmount: StateFlow<Double> = _minimumOrderAmount.asStateFlow()

    private val _promotionalBannerUrl = MutableStateFlow<String?>(null)
    val promotionalBannerUrl: StateFlow<String?> = _promotionalBannerUrl.asStateFlow()

    init {
        val configSettings = FirebaseRemoteConfigSettings.Builder()
            .setMinimumFetchIntervalInSeconds(3600)
            .build()
        try {
            remoteConfig.setConfigSettingsAsync(configSettings)
            remoteConfig.setDefaultsAsync(
                mapOf(
                    KEY_DELIVERY_FEE to 30.0,
                    KEY_MINIMUM_ORDER_AMOUNT to 149.0,
                    KEY_PROMOTIONAL_BANNER_URL to ""
                )
            ).addOnCompleteListener {
                updateValues()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to set default remote config settings", e)
        }
        updateValues()
        fetchAndActivate()
    }

    fun fetchAndActivate() {
        try {
            remoteConfig.fetchAndActivate()
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val updated = task.result
                        Log.d(TAG, "Config params updated: $updated")
                        updateValues()
                    } else {
                        Log.w(TAG, "RemoteConfig fetch info: using local defaults (${task.exception?.message})")
                        updateValues() // Use local defaults
                    }
                }
        } catch (e: Exception) {
            Log.w(TAG, "RemoteConfig fetch exception: using local defaults", e)
            updateValues()
        }
    }

    private fun updateValues() {
        _deliveryFee.value = remoteConfig.getDouble(KEY_DELIVERY_FEE)
        _minimumOrderAmount.value = remoteConfig.getDouble(KEY_MINIMUM_ORDER_AMOUNT)
        val bannerUrl = remoteConfig.getString(KEY_PROMOTIONAL_BANNER_URL)
        _promotionalBannerUrl.value = bannerUrl.takeIf { it.isNotBlank() }
    }

    companion object {
        private const val TAG = "RemoteConfigManager"
        const val KEY_DELIVERY_FEE = "delivery_fee"
        const val KEY_MINIMUM_ORDER_AMOUNT = "minimum_order_amount"
        const val KEY_PROMOTIONAL_BANNER_URL = "promotional_banner_url"
    }
}
