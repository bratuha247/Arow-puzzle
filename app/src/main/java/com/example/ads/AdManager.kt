package com.example.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Pure frequency-cap policy engine, easily unit tested on JVM.
 */
object InterstitialPolicy {
    fun shouldShowInterstitial(
        completedLevelsCount: Int,
        lastShownTimestampMs: Long,
        nowMs: Long,
        isAdReady: Boolean,
    ): Boolean {
        if (!isAdReady) return false
        if (completedLevelsCount <= 0) return false
        if (completedLevelsCount % AdMobConfig.LEVELS_BETWEEN_INTERSTITIALS != 0) return false
        if (lastShownTimestampMs > 0L && (nowMs - lastShownTimestampMs) < AdMobConfig.INTERSTITIAL_COOLDOWN_MS) {
            return false
        }
        return true
    }
}

/**
 * Manages Google Mobile Ads SDK initialization, UMP consent flow,
 * preloaded interstitials, and rewarded ad callbacks.
 * Gracefully handles offline mode so gameplay is never blocked.
 */
class AdManager(private val appContext: Context) {
    private val isMobileAdsInitialized = AtomicBoolean(false)
    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var lastInterstitialShownMs: Long = 0L

    private val _isRewardedReady = MutableStateFlow(false)
    val isRewardedReady: StateFlow<Boolean> = _isRewardedReady.asStateFlow()

    private val _canRequestAds = MutableStateFlow(false)
    val canRequestAds: StateFlow<Boolean> = _canRequestAds.asStateFlow()

    private val _isPrivacyOptionsRequired = MutableStateFlow(false)
    val isPrivacyOptionsRequired: StateFlow<Boolean> = _isPrivacyOptionsRequired.asStateFlow()

    private var consentInformation: ConsentInformation? = null

    fun gatherConsentAndInitialize(activity: Activity) {
        try {
            val info = UserMessagingPlatform.getConsentInformation(activity)
            consentInformation = info
            _isPrivacyOptionsRequired.value =
                info.privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED

            val params = ConsentRequestParameters.Builder().build()
            info.requestConsentInfoUpdate(
                activity,
                params,
                {
                    UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { loadError ->
                        if (loadError != null) {
                            Log.w(TAG, "UMP consent form skipped: ${loadError.message}")
                        }
                        _isPrivacyOptionsRequired.value =
                            info.privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
                        if (info.canRequestAds()) {
                            initializeMobileAds()
                        }
                    }
                },
                { requestError ->
                    Log.w(TAG, "UMP request failed (offline safe): ${requestError.message}")
                    if (info.canRequestAds()) {
                        initializeMobileAds()
                    }
                },
            )

            // Initialize immediately if prior consent already permits ad requests
            if (info.canRequestAds()) {
                initializeMobileAds()
            }
        } catch (t: Throwable) {
            Log.w(TAG, "Ad consent init error (offline safe): ${t.message}")
        }
    }

    fun showPrivacyOptionsForm(activity: Activity, onDismissed: (String?) -> Unit) {
        try {
            UserMessagingPlatform.showPrivacyOptionsForm(activity) { formError ->
                consentInformation?.let { info ->
                    _isPrivacyOptionsRequired.value =
                        info.privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
                    _canRequestAds.value = info.canRequestAds()
                }
                onDismissed(formError?.message)
            }
        } catch (t: Throwable) {
            onDismissed("Privacy form unavailable offline.")
        }
    }

    private fun initializeMobileAds() {
        if (!isMobileAdsInitialized.compareAndSet(false, true)) return
        try {
            if (AdMobConfig.TEST_DEVICE_IDS.isNotEmpty()) {
                val requestConfig = RequestConfiguration.Builder()
                    .setTestDeviceIds(AdMobConfig.TEST_DEVICE_IDS)
                    .build()
                MobileAds.setRequestConfiguration(requestConfig)
            }
            val mainHandler = android.os.Handler(android.os.Looper.getMainLooper())
            Thread {
                try {
                    MobileAds.initialize(appContext) {
                        mainHandler.post {
                            _canRequestAds.value = true
                            loadInterstitial()
                            loadRewarded()
                        }
                    }
                } catch (t: Throwable) {
                    Log.w(TAG, "MobileAds background init skipped: ${t.message}")
                    isMobileAdsInitialized.set(false)
                }
            }.start()
        } catch (t: Throwable) {
            Log.w(TAG, "MobileAds init skipped: ${t.message}")
            isMobileAdsInitialized.set(false)
        }
    }

    fun loadInterstitial() {
        if (!_canRequestAds.value || interstitialAd != null) return
        try {
            InterstitialAd.load(
                appContext,
                AdMobConfig.INTERSTITIAL_UNIT_ID,
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        interstitialAd = ad
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        interstitialAd = null
                        Log.d(TAG, "Interstitial failed to load: ${error.message}")
                    }
                },
            )
        } catch (t: Throwable) {
            Log.d(TAG, "Interstitial load error: ${t.message}")
        }
    }

    fun loadRewarded() {
        if (!_canRequestAds.value || rewardedAd != null) return
        try {
            RewardedAd.load(
                appContext,
                AdMobConfig.REWARDED_UNIT_ID,
                AdRequest.Builder().build(),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        rewardedAd = ad
                        _isRewardedReady.value = true
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        rewardedAd = null
                        _isRewardedReady.value = false
                        Log.d(TAG, "Rewarded failed to load: ${error.message}")
                    }
                },
            )
        } catch (t: Throwable) {
            _isRewardedReady.value = false
            Log.d(TAG, "Rewarded load error: ${t.message}")
        }
    }

    /**
     * Attempts to show an interstitial ONLY after exiting the level-complete screen,
     * honoring frequency capping (every 3rd level) and cooldown.
     */
    fun maybeShowInterstitialAfterCompletion(
        activity: Activity?,
        completedLevelsCount: Int,
        onComplete: () -> Unit,
    ) {
        val ad = interstitialAd
        val now = System.currentTimeMillis()
        if (activity == null || !InterstitialPolicy.shouldShowInterstitial(
                completedLevelsCount = completedLevelsCount,
                lastShownTimestampMs = lastInterstitialShownMs,
                nowMs = now,
                isAdReady = ad != null,
            )
        ) {
            onComplete()
            loadInterstitial()
            return
        }

        ad?.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                lastInterstitialShownMs = System.currentTimeMillis()
            }

            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                loadInterstitial()
                onComplete()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                interstitialAd = null
                loadInterstitial()
                onComplete()
            }
        }
        try {
            ad?.show(activity)
        } catch (t: Throwable) {
            interstitialAd = null
            onComplete()
        }
    }

    /**
     * Shows an optional rewarded ad.
     * STRICT RULE: onRewardEarned is invoked ONLY inside Google Mobile Ads SDK's
     * official OnUserEarnedRewardListener callback.
     */
    fun showRewardedAd(
        activity: Activity?,
        onRewardEarned: () -> Unit,
        onUnavailable: () -> Unit,
        onClosed: () -> Unit = {},
    ) {
        val ad = rewardedAd
        if (activity == null || ad == null) {
            loadRewarded()
            onUnavailable()
            return
        }

        var earned = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                _isRewardedReady.value = false
                loadRewarded()
                if (earned) onRewardEarned()
                onClosed()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                rewardedAd = null
                _isRewardedReady.value = false
                loadRewarded()
                onUnavailable()
            }
        }

        try {
            ad.show(activity) {
                // Official SDK confirmation that the user earned the reward
                earned = true
            }
        } catch (t: Throwable) {
            rewardedAd = null
            _isRewardedReady.value = false
            onUnavailable()
        }
    }

    companion object {
        private const val TAG = "ArrowMindAds"
    }
}

/**
 * Adaptive AdMob Banner strictly intended for non-gameplay screens (Main Menu & Shop bottom).
 * Collapses cleanly to 0 height when offline or ad failed to load.
 */
@Composable
fun AdaptiveBannerAd(
    canRequestAds: Boolean,
    modifier: Modifier = Modifier,
) {
    if (!canRequestAds) return
    val context = LocalContext.current
    var isLoaded by remember { mutableStateOf(false) }

    val adView = remember(context) {
        runCatching {
            AdView(context).apply {
                adUnitId = AdMobConfig.BANNER_UNIT_ID
                setAdSize(AdSize.BANNER)
                adListener = object : AdListener() {
                    override fun onAdLoaded() {
                        isLoaded = true
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        isLoaded = false
                    }
                }
            }
        }.getOrNull()
    } ?: return

    DisposableEffect(adView) {
        try {
            adView.loadAd(AdRequest.Builder().build())
        } catch (_: Throwable) {
            isLoaded = false
        }
        onDispose {
            try {
                adView.destroy()
            } catch (_: Throwable) {
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(if (isLoaded) Modifier.heightIn(min = 50.dp) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        if (isLoaded) {
            AndroidView(factory = { adView })
        }
    }
}
