package com.danzucker.stitchpad.navigation

import org.koin.mp.KoinPlatform

/**
 * Entry point for iOS deep links, called from iOSApp.swift for both the custom-scheme open
 * (`.onOpenURL`) and the https Universal Link (`.onContinueUserActivity` browsing-web). The
 * renewal-reminder email "Renew" button uses the https form (`https://link.getstitchpad.com/
 * upgrade`) because Gmail's iOS app refuses custom-scheme links; the `stitchpad://upgrade`
 * form is kept for Apple Mail / manual taps. Both route to the Upgrade screen once Home is
 * reached, pre-selecting the plan carried in the query.
 *
 * Returns true if the URL was a StitchPad deep link we handled, so the caller can stop (and
 * not pass it on to Google Sign-In).
 */
@Suppress("ReturnCount") // one early return per deep-link kind reads clearer than nesting
fun handleIosDeepLink(url: String): Boolean {
    val holder = KoinPlatform.getKoin().get<PendingDeepLinkHolder>()
    // Back from a completed checkout: Settings, not the Upgrade picker. Checked before
    // parseUpgrade because a payment-return URL is also a valid Upgrade link.
    if (DeepLinkParser.isPaymentReturn(url)) {
        holder.set(DeepLinkTarget.SETTINGS)
        return true
    }
    val upgrade = DeepLinkParser.parseUpgrade(url)
    if (upgrade != null) {
        holder.setUpgrade(upgrade.tier, upgrade.cadence)
        return true
    }
    val claimCode = DeepLinkParser.parseClaimGift(url)
    if (claimCode != null) {
        holder.setClaimGift(claimCode)
        return true
    }
    val joinCode = DeepLinkParser.parseStaffInvite(url)
    if (joinCode != null) {
        holder.setJoinWorkshop(joinCode)
        return true
    }
    // Referral App Link (/r/<code>). Silent capture — no navigation target; the
    // coordinator submits after the user authenticates.
    val referralCode = DeepLinkParser.parseReferral(url)
    if (referralCode != null) {
        holder.setReferralCode(referralCode)
    }
    return referralCode != null
}
