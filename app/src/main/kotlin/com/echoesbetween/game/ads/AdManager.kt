package com.echoesbetween.game.ads

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manages AdMob interstitial ads for level completion screens.
 * Uses Google's official test ad unit IDs for development.
 */
class AdManager(private val context: Context) {
    
    companion object {
        // Google's official test interstitial ad unit ID
        private const val TEST_INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
    }
    
    private var interstitialAd: InterstitialAd? = null
    
    private val _adState = MutableStateFlow<AdState>(AdState.NotLoaded)
    val adState: StateFlow<AdState> = _adState.asStateFlow()
    
    private var isInitialized = false
    
    /**
     * Initializes the Mobile Ads SDK.
     */
    fun initialize() {
        if (isInitialized) return
        
        MobileAds.initialize(context) {
            isInitialized = true
            loadInterstitialAd()
        }
    }
    
    /**
     * Loads an interstitial ad.
     */
    fun loadInterstitialAd() {
        if (_adState.value == AdState.Loading) return
        
        _adState.value = AdState.Loading
        
        val adRequest = AdRequest.Builder().build()
        
        InterstitialAd.load(
            context,
            TEST_INTERSTITIAL_AD_UNIT_ID,
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    _adState.value = AdState.Loaded
                    setupFullScreenContentCallback()
                }
                
                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitialAd = null
                    _adState.value = AdState.Failed(error.message)
                }
            }
        )
    }
    
    /**
     * Shows the interstitial ad if one is loaded.
     * Only call this on level completion screens.
     */
    fun showInterstitialAd(activity: Activity, onAdDismissed: () -> Unit) {
        val ad = interstitialAd
        if (ad != null) {
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    interstitialAd = null
                    _adState.value = AdState.NotLoaded
                    loadInterstitialAd() // Preload next ad
                    onAdDismissed()
                }
                
                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    interstitialAd = null
                    _adState.value = AdState.NotLoaded
                    loadInterstitialAd()
                    onAdDismissed()
                }
                
                override fun onAdShowedFullScreenContent() {
                    _adState.value = AdState.Showing
                }
            }
            ad.show(activity)
        } else {
            // No ad available, proceed without showing
            onAdDismissed()
        }
    }
    
    /**
     * Checks if an ad is ready to be shown.
     */
    fun isAdReady(): Boolean = interstitialAd != null
    
    private fun setupFullScreenContentCallback() {
        interstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                _adState.value = AdState.NotLoaded
            }
        }
    }
}

/**
 * Represents the current state of ad loading.
 */
sealed class AdState {
    data object NotLoaded : AdState()
    data object Loading : AdState()
    data object Loaded : AdState()
    data object Showing : AdState()
    data class Failed(val message: String) : AdState()
}
