package com.mrmd.homeworkout

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Gravity
import android.widget.FrameLayout
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import java.util.concurrent.atomic.AtomicBoolean

/**
 * All AdMob logic lives here.
 * The ad unit IDs come from app/build.gradle.kts (BuildConfig) so they are edited in ONE place.
 */
object AdsManager {
    /** Minimum time between two interstitial ads. */
    private const val INTERSTITIAL_COOLDOWN_MS = 60_000L

    private val initStarted = AtomicBoolean(false)
    var sdkReady: Boolean = false
        private set

    private var interstitial: InterstitialAd? = null
    private var interstitialLoading = false
    private var lastInterstitialAt = 0L
    private val readyCallbacks = ArrayList<() -> Unit>()
    private val mainHandler = Handler(Looper.getMainLooper())

    private fun consentInfo(context: Context): ConsentInformation =
        UserMessagingPlatform.getConsentInformation(context)

    fun canRequestAds(context: Context): Boolean = consentInfo(context).canRequestAds()

    fun privacyOptionsRequired(context: Context): Boolean =
        consentInfo(context).privacyOptionsRequirementStatus ==
            ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED

    fun showPrivacyOptions(activity: Activity) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { _ -> }
    }

    /** Call from the main screen: asks for consent (EU/UK users) then starts the Ads SDK. */
    fun gatherConsentAndInit(activity: Activity) {
        val info = consentInfo(activity)
        val params = ConsentRequestParameters.Builder().build()
        info.requestConsentInfoUpdate(
            activity,
            params,
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { _ ->
                    if (info.canRequestAds()) initSdk(activity.applicationContext)
                }
            },
            { _ ->
                if (info.canRequestAds()) initSdk(activity.applicationContext)
            }
        )
        if (info.canRequestAds()) initSdk(activity.applicationContext)
    }

    /** Starts the SDK if consent already allows it (used by secondary screens). */
    fun ensureInit(context: Context) {
        if (canRequestAds(context)) initSdk(context.applicationContext)
    }

    private fun initSdk(appContext: Context) {
        if (!initStarted.compareAndSet(false, true)) return
        MobileAds.initialize(appContext) { _ ->
            mainHandler.post {
                sdkReady = true
                val list = ArrayList(readyCallbacks)
                readyCallbacks.clear()
                for (cb in list) cb()
                preloadInterstitial(appContext)
            }
        }
    }

    private fun whenReady(action: () -> Unit) {
        if (sdkReady) action() else readyCallbacks.add(action)
    }

    // ---------------- Banner ----------------

    /** Loads an adaptive banner into [container]. Returns the AdView so the screen can pause/resume/destroy it. */
    fun loadBanner(activity: Activity, container: FrameLayout, onCreated: (AdView) -> Unit) {
        ensureInit(activity)
        whenReady {
            if (activity.isFinishing || activity.isDestroyed) return@whenReady
            if (container.childCount > 0) return@whenReady
            val metrics = activity.resources.displayMetrics
            val widthDp = (metrics.widthPixels / metrics.density).toInt()
            val adView = AdView(activity)
            adView.adUnitId = BuildConfig.AD_BANNER_ID
            adView.setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(activity, widthDp))
            container.addView(adView, FrameLayout.LayoutParams(MATCH, WRAP, Gravity.CENTER))
            adView.loadAd(AdRequest.Builder().build())
            onCreated(adView)
        }
    }

    // ---------------- Interstitial ----------------

    fun preloadInterstitial(context: Context) {
        if (!sdkReady || interstitial != null || interstitialLoading) return
        interstitialLoading = true
        InterstitialAd.load(
            context.applicationContext,
            BuildConfig.AD_INTERSTITIAL_ID,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitial = ad
                    interstitialLoading = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitial = null
                    interstitialLoading = false
                }
            }
        )
    }

    /**
     * Shows an interstitial at a natural break (after a workout), then runs [after].
     * If no ad is ready, [after] runs immediately.
     */
    fun showInterstitial(activity: Activity, after: () -> Unit) {
        val ad = interstitial
        val now = SystemClock.elapsedRealtime()
        if (ad == null || (lastInterstitialAt != 0L && now - lastInterstitialAt < INTERSTITIAL_COOLDOWN_MS)) {
            preloadInterstitial(activity)
            after()
            return
        }
        var done = false
        fun finish() {
            if (done) return
            done = true
            after()
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitial = null
                preloadInterstitial(activity)
                finish()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                interstitial = null
                preloadInterstitial(activity)
                finish()
            }

            override fun onAdShowedFullScreenContent() {
                lastInterstitialAt = SystemClock.elapsedRealtime()
            }
        }
        ad.show(activity)
    }
}
