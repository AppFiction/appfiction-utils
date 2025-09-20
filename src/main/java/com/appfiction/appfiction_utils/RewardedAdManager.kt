package com.appfiction.appfiction_utils

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import com.appfiction.appfiction_utils.tools.Dialog
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.OnUserEarnedRewardListener
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import java.util.LinkedList
import java.util.Queue

/**
 * RewardedAdManager handles the loading, displaying, and tracking of rewarded ads.
 *
 * Features:
 * - Preloads rewarded ads for smoother experience.
 * - Supports frequency-based ad display.
 * - Supports "strict" mode, where success is only granted if a user watches the ad.
 * - Handles internet connectivity changes.
 */
object RewardedAdManager {
    private val adQueue: Queue<RewardedAd?> = LinkedList()
    private var isLoadingAd = false
    private var maxPreloadedAds = 1
    private var adUnitId: String? = null
    private var adFrequency = 1
    private var hasInternet = true
    private var preloadOnInit = false
    private lateinit var prefs: SharedPreferences

    fun initialize(
        context: Context,
        defaultAdUnitId: String,
        defaultFrequency: Int = 1,
        preload: Boolean = false,
        maxAds: Int = 1
    ) {
        this.adUnitId = defaultAdUnitId
        this.adFrequency = defaultFrequency
        this.preloadOnInit = preload
        this.maxPreloadedAds = maxAds
        this.prefs = context.getSharedPreferences("RewardedAdPrefs", Context.MODE_PRIVATE)

        if (preload) preloadAds(context, defaultAdUnitId)
    }

    fun onInternetChanged(isConnected: Boolean, activity: Activity) {
        hasInternet = isConnected
        if (isConnected && preloadOnInit && adQueue.isEmpty()) {
            preloadAds(activity)
        }
    }

    private fun preloadAds(context: Context, adUnit: String? = adUnitId) {
        if (isLoadingAd || adQueue.size >= maxPreloadedAds || adUnit == null || !hasInternet) return

        isLoadingAd = true
        val adRequest = AdRequest.Builder().build()
        RewardedAd.load(context, adUnit, adRequest, object : RewardedAdLoadCallback() {
            override fun onAdFailedToLoad(adError: LoadAdError) {
                isLoadingAd = false
            }

            override fun onAdLoaded(loadedAd: RewardedAd) {
                isLoadingAd = false
                adQueue.add(loadedAd)
                if (adQueue.size < maxPreloadedAds) preloadAds(context, adUnit)
            }
        })
    }

    private fun shouldShowAd(eventKey: String, frequency: Int = adFrequency): Boolean {
        val actionCount = prefs.getInt("action_count_$eventKey", 0) + 1
        prefs.edit().putInt("action_count_$eventKey", actionCount).apply()
        return actionCount % frequency == 0
    }

    fun showAdIfNeeded(
        activity: Activity,
        eventKey: String,
        adUnit: String? = adUnitId,
        frequency: Int = adFrequency,
        strict: Boolean = false,
        notyCancelable: Boolean = true,
        onFinish: (Boolean) -> Unit
    ) {
        if (!shouldShowAd(eventKey, frequency)) {
            onFinish(false)
            return
        }
        showAd(activity, eventKey, adUnit, strict, notyCancelable, onFinish)
    }

    fun showAdImmediately(
        activity: Activity,
        eventKey: String,
        adUnit: String? = adUnitId,
        strict: Boolean = false,
        notyCancelable: Boolean = true,
        onFinish: (Boolean) -> Unit
    ) {
        showAd(activity, eventKey, adUnit, strict, notyCancelable, onFinish)
    }

    private fun showAd(
        activity: Activity,
        eventKey: String,
        adUnit: String? = adUnitId,
        strict: Boolean,
        notyCancelable: Boolean,
        onFinish: (Boolean) -> Unit
    ) {
        val ad = adQueue.poll()
        if (ad == null) {
            if (!hasInternet || adUnit == null) {
                if (!strict) onFinish(false)
                return
            }

            // Show loading dialog while fetching
            val adNoty = Dialog.show(
                activity,
                null,
                activity.getString(R.string.loading_ad_message),
                cancelable = notyCancelable
            )

            isLoadingAd = true
            val adRequest = AdRequest.Builder().build()
            RewardedAd.load(activity, adUnit, adRequest, object : RewardedAdLoadCallback() {
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    isLoadingAd = false
                    adNoty.dismiss()
                    if (!strict) onFinish(false)
                }

                override fun onAdLoaded(loadedAd: RewardedAd) {
                    isLoadingAd = false
                    adNoty.dismiss()
                    prefs.edit().putInt("action_count_$eventKey", 0).apply()

                    loadedAd.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            if (preloadOnInit) preloadAds(activity, adUnit)
                            if (!strict) onFinish(false)
                        }

                        override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                            if (preloadOnInit) preloadAds(activity, adUnit)
                            if (!strict) onFinish(false)
                        }
                    }

                    loadedAd.show(activity) { rewardItem ->
                        if (rewardItem.amount > 0) {
                            onFinish(true)
                        } else if (!strict) {
                            onFinish(false)
                        }
                    }
                }
            })
            return
        }

        // Reset counter for this event
        prefs.edit().putInt("action_count_$eventKey", 0).apply()

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                if (preloadOnInit) preloadAds(activity)
                if (!strict) onFinish(false)
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                if (preloadOnInit) preloadAds(activity)
                if (!strict) onFinish(false)
            }
        }

        ad.show(activity) { rewardItem ->
            if (rewardItem.amount > 0) {
                onFinish(true)
            } else if (!strict) {
                onFinish(false)
            }
        }
    }
}
