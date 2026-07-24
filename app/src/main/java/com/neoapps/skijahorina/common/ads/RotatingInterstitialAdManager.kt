package com.neoapps.skijahorina.common.ads

import android.app.Activity
import android.content.Context
import android.os.Build
import android.webkit.WebView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.neoapps.skijahorina.common.AppAnalytics

/**
 * Loads one interstitial at a time, rotating through [unitIds] so all AdMob units stay in use.
 * Preloads the next ad after each show or failed load.
 *
 * Show path is fail-open: any OEMs/WebView/AdMob crashes return false so callers still navigate.
 */
class RotatingInterstitialAdManager(
    private val appContext: Context,
    private val unitIds: List<String>,
) {
    private var loadedAd: InterstitialAd? = null
    private var rotationIndex = 0
    private var isLoading = false

    val isReady: Boolean
        get() = loadedAd != null

    fun preload() {
        if (loadedAd != null || isLoading || unitIds.isEmpty()) return
        if (!isWebViewUsable()) return

        isLoading = true
        val unitId = unitIds[rotationIndex % unitIds.size]

        try {
            InterstitialAd.load(
                appContext,
                unitId,
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(interstitialAd: InterstitialAd) {
                        isLoading = false
                        loadedAd = interstitialAd
                    }

                    override fun onAdFailedToLoad(adError: LoadAdError) {
                        isLoading = false
                        loadedAd = null
                        advanceRotation()
                        // Don't recursively hammer preload on hard failures.
                    }
                }
            )
        } catch (e: Exception) {
            isLoading = false
            loadedAd = null
            AppAnalytics.recordException(e, "interstitial_preload_failed")
        }
    }

    /**
     * Shows a loaded ad if available. [onAfterAd] runs after dismiss or if show fails.
     * @return true if an ad was shown, false if nothing was ready (caller should navigate immediately).
     */
    fun show(activity: Activity, onAfterAd: () -> Unit): Boolean {
        if (activity.isFinishing ||
            (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1 && activity.isDestroyed)
        ) {
            return false
        }
        if (!isWebViewUsable()) {
            loadedAd = null
            return false
        }

        val ad = loadedAd ?: return false
        loadedAd = null

        return try {
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    ad.fullScreenContentCallback = null
                    advanceRotation()
                    preload()
                    onAfterAd()
                }

                override fun onAdFailedToShowFullScreenContent(
                    adError: com.google.android.gms.ads.AdError
                ) {
                    ad.fullScreenContentCallback = null
                    advanceRotation()
                    preload()
                    onAfterAd()
                }
            }

            ad.show(activity)
            true
        } catch (e: Exception) {
            ad.fullScreenContentCallback = null
            AppAnalytics.recordException(e, "interstitial_show_failed")
            advanceRotation()
            preload()
            false
        }
    }

    fun release() {
        loadedAd?.fullScreenContentCallback = null
        loadedAd = null
        isLoading = false
    }

    private fun advanceRotation() {
        if (unitIds.isEmpty()) return
        rotationIndex = (rotationIndex + 1) % unitIds.size
    }

    private fun isWebViewUsable(): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WebView.getCurrentWebViewPackage() != null
            } else {
                true
            }
        } catch (e: Exception) {
            AppAnalytics.recordException(e, "webview_unavailable")
            false
        }
    }

    companion object {
        val HUB_UNIT_IDS = listOf(
            "ca-app-pub-7130760675198405/2157972704",
            "ca-app-pub-7130760675198405/4592564355",
            "ca-app-pub-7130760675198405/8365994691",
        )
    }
}
