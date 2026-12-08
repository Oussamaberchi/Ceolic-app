package com.example.core.constants

/**
 * Responsible ad pacing & reward configuration.
 * - Enforces a strict minimum 4-minute cooldown between interstitial transitions.
 * - Automatically disables ads when the user has active 7-day referral ad-free days.
 * - Strictly excludes Tab 3 (Personal Health Tracker) from any interstitial interruption.
 */
object AdConfig {
    // Official Google AdMob Android Test Unit IDs (safe for development & Play policy review)
    const val TEST_NATIVE_AD_UNIT_ID = "ca-app-pub-3940256099942544/2247696110"
    const val TEST_INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"

    const val INTERSTITIAL_COOLDOWN_MILLIS = 4 * 60 * 1000L // 4 minutes minimum
    const val COMMUNITY_NATIVE_INTERVAL = 6
    const val PRODUCT_NATIVE_INTERVAL = 8
    const val REFERRAL_REWARD_DAYS = 7L
}

class AdExperienceManager {
    private var lastInterstitialShownAtMillis: Long = 0L

    fun isAdFreeActive(adFreeUntilMillis: Long, nowMillis: Long = System.currentTimeMillis()): Boolean {
        return adFreeUntilMillis > nowMillis
    }

    fun remainingAdFreeDays(adFreeUntilMillis: Long, nowMillis: Long = System.currentTimeMillis()): Int {
        if (adFreeUntilMillis <= nowMillis) return 0
        val diff = adFreeUntilMillis - nowMillis
        val dayMs = 24L * 60L * 60L * 1000L
        return ((diff + dayMs - 1) / dayMs).toInt().coerceAtLeast(1)
    }

    fun canShowInterstitial(
        isHealthTab: Boolean,
        adFreeUntilMillis: Long,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        if (isHealthTab) return false
        if (isAdFreeActive(adFreeUntilMillis, nowMillis)) return false
        return (nowMillis - lastInterstitialShownAtMillis) >= AdConfig.INTERSTITIAL_COOLDOWN_MILLIS
    }

    fun markInterstitialShown(nowMillis: Long = System.currentTimeMillis()) {
        lastInterstitialShownAtMillis = nowMillis
    }
}
