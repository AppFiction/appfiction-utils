package com.appfiction.appfiction_utils

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import com.appfiction.appfiction_utils.tools.Dialog
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback


object InterstitialAdManager {
    private var interstitialAd: InterstitialAd? = null
    private var isLoadingAd = false
    private var defaultAdUnitId: String? = null
    private var adFrequency = 5 // Default frequency
    private lateinit var prefs: SharedPreferences
    private var hasInternet = true
    private var preloadOnInit = false

    fun initialize(c: Context, defaultAdUnitId: String, defaultFrequency: Int = 1, preload: Boolean = false) {
        this.defaultAdUnitId = defaultAdUnitId
        this.adFrequency = defaultFrequency
        this.preloadOnInit = preload
        this.prefs = c.getSharedPreferences("InterstitialAdPrefs", Context.MODE_PRIVATE)

        if (preload) preloadAd(c, defaultAdUnitId)
    }

    fun onInternetChanged(isConnected: Boolean, activity: Activity) {
        hasInternet = isConnected
        if (isConnected && preloadOnInit && interstitialAd == null) {
            preloadAd(activity)
        }
    }

    private fun preloadAd(context: Context, adUnitId: String? = defaultAdUnitId) {
        if (isLoadingAd || adUnitId == null || !hasInternet) return
        isLoadingAd = true

        val adRequest = AdRequest.Builder().build()
        InterstitialAd.load(context, adUnitId, adRequest, object : InterstitialAdLoadCallback() {
            override fun onAdFailedToLoad(adError: LoadAdError) {
                isLoadingAd = false
                interstitialAd = null
            }

            override fun onAdLoaded(ad: InterstitialAd) {
                isLoadingAd = false
                interstitialAd = ad
            }
        })
    }

    private fun shouldShowAd(eventKey: String, frequency: Int = adFrequency): Boolean {
        val actionCount = prefs.getInt("action_count_$eventKey", 0) + 1
        prefs.edit().putInt("action_count_$eventKey", actionCount).apply()
        return actionCount % frequency == 0
    }

    fun showAdIfNeeded(activity: Activity, eventKey: String, adUnitId: String? = defaultAdUnitId, frequency:Int = adFrequency, onSuccess: () -> Unit) {
        this.showAdIfNeeded(activity, eventKey, adUnitId, frequency, true, onSuccess)
    }

    fun showAdIfNeeded(activity: Activity, eventKey: String, adUnitId: String? = defaultAdUnitId, frequency:Int = adFrequency, notyCancelable: Boolean, onSuccess: () -> Unit) {
        if (!shouldShowAd(eventKey, frequency)) {
            onSuccess()
            return
        }
        showAd(activity, eventKey, adUnitId, notyCancelable, onSuccess = onSuccess)
    }

    fun showAdImmediately(activity: Activity, eventKey: String, adUnitId: String? = defaultAdUnitId, onSuccess: () -> Unit) {
        showAd(activity, eventKey, adUnitId, onSuccess = onSuccess)
    }

    private fun showAd(activity: Activity, eventKey: String, adUnitId: String? = defaultAdUnitId, notyCancelable: Boolean = true, onSuccess: () -> Unit) {
        val ad = interstitialAd
        if (ad == null) {
            if (!hasInternet || adUnitId == null) {
                onSuccess()
                return
            }

            // Show loading dialog while fetching ad
            val adNoty = Dialog.show(
                activity,
                null,
                activity.getString(R.string.loading_ad_message),
                cancelable = notyCancelable
            )

            isLoadingAd = true
            val adRequest = AdRequest.Builder().build()
            InterstitialAd.load(activity, adUnitId!!, adRequest, object : InterstitialAdLoadCallback() {
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    isLoadingAd = false
                    interstitialAd = null
                    adNoty.dismiss()
                    onSuccess()
                }

                override fun onAdLoaded(loadedAd: InterstitialAd) {
                    isLoadingAd = false
                    interstitialAd = null
                    adNoty.dismiss()

                    prefs.edit().putInt("action_count_$eventKey", 0).apply()

                    loadedAd.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            if (preloadOnInit) preloadAd(activity, adUnitId)
                            onSuccess()
                        }

                        override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                            if (preloadOnInit) preloadAd(activity, adUnitId)
                            onSuccess()
                        }
                    }

                    loadedAd.show(activity)
                }
            })

            return
        }

        prefs.edit().putInt("action_count_$eventKey", 0).apply()

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                if (preloadOnInit) preloadAd(activity)
                onSuccess()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                interstitialAd = null
                if (preloadOnInit) preloadAd(activity)
                onSuccess()
            }
        }

        interstitialAd = null
        ad.show(activity)
    }
}