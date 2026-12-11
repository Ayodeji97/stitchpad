package com.danzucker.stitchpad.navigation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DeepLinkParserTest {

    @Test
    fun paymentReturn_customSchemeWithPaidFlag_isRecognised() {
        assertTrue(DeepLinkParser.isPaymentReturn("stitchpad://upgrade?paid=1"))
    }

    @Test
    fun paymentReturn_paystackCallbackWithReference_isRecognised() {
        assertTrue(
            DeepLinkParser.isPaymentReturn(
                "https://link.getstitchpad.com/upgrade?trxref=sp_abc_123&reference=sp_abc_123",
            ),
        )
    }

    @Test
    fun paymentReturn_trxrefAlone_isRecognised() {
        assertTrue(DeepLinkParser.isPaymentReturn("https://link.getstitchpad.com/upgrade?trxref=sp_abc_123"))
    }

    @Test
    fun paymentReturn_plainRenewLink_isNotAPaymentReturn() {
        assertFalse(DeepLinkParser.isPaymentReturn("stitchpad://upgrade"))
        assertFalse(DeepLinkParser.isPaymentReturn("https://link.getstitchpad.com/upgrade?tier=pro&cadence=monthly"))
    }

    @Test
    fun paymentReturn_blankOrOtherValues_areNotAPaymentReturn() {
        assertFalse(DeepLinkParser.isPaymentReturn("stitchpad://upgrade?paid=0"))
        assertFalse(DeepLinkParser.isPaymentReturn("stitchpad://upgrade?paid="))
        assertFalse(DeepLinkParser.isPaymentReturn("https://link.getstitchpad.com/upgrade?reference="))
    }

    @Test
    fun paymentReturn_otherRoutesAndNull_areNotAPaymentReturn() {
        assertFalse(DeepLinkParser.isPaymentReturn("https://link.getstitchpad.com/claim?reference=abc"))
        assertFalse(DeepLinkParser.isPaymentReturn("https://getstitchpad.com/upgrade?reference=abc"))
        assertFalse(DeepLinkParser.isPaymentReturn(null))
    }

    @Test
    fun customScheme_withoutQuery_isUpgradeWithEmptyPreselect() {
        assertEquals(UpgradePreselect(null, null), DeepLinkParser.parseUpgrade("stitchpad://upgrade"))
    }

    @Test
    fun customScheme_withQuery_parsesTierAndCadence() {
        assertEquals(
            UpgradePreselect("pro", "monthly"),
            DeepLinkParser.parseUpgrade("stitchpad://upgrade?tier=pro&cadence=monthly"),
        )
    }

    @Test
    fun universalLink_withQuery_parsesTierAndCadence() {
        assertEquals(
            UpgradePreselect("atelier", "annual"),
            DeepLinkParser.parseUpgrade("https://link.getstitchpad.com/upgrade?tier=atelier&cadence=annual"),
        )
    }

    @Test
    fun universalLink_withoutQuery_isUpgradeWithEmptyPreselect() {
        assertEquals(
            UpgradePreselect(null, null),
            DeepLinkParser.parseUpgrade("https://link.getstitchpad.com/upgrade"),
        )
    }

    @Test
    fun unrelatedHttpsPath_isNotAnUpgradeLink() {
        assertNull(DeepLinkParser.parseUpgrade("https://link.getstitchpad.com/something-else"))
    }

    @Test
    fun lookalikePath_doesNotMatchByPrefix() {
        // "/upgradezzz" must NOT be treated as the upgrade route.
        assertNull(DeepLinkParser.parseUpgrade("https://link.getstitchpad.com/upgradezzz"))
    }

    @Test
    fun otherCustomScheme_isNotAnUpgradeLink() {
        assertNull(DeepLinkParser.parseUpgrade("stitchpad://something"))
    }

    @Test
    fun wrongHost_isNotAnUpgradeLink() {
        assertNull(DeepLinkParser.parseUpgrade("https://getstitchpad.com/upgrade"))
    }

    @Test
    fun nullUrl_isNotAnUpgradeLink() {
        assertNull(DeepLinkParser.parseUpgrade(null))
    }

    // ── Gift-claim links ─────────────────────────────────────────────────────

    @Test
    fun claim_universalLink_withCode_parsesCode() {
        assertEquals(
            "ABC234",
            DeepLinkParser.parseClaimGift("https://link.getstitchpad.com/claim?code=ABC234"),
        )
    }

    @Test
    fun claim_customScheme_withCode_parsesCode() {
        assertEquals("XYZ789", DeepLinkParser.parseClaimGift("stitchpad://claim?code=XYZ789"))
    }

    @Test
    fun claim_withoutCode_isNull() {
        assertNull(DeepLinkParser.parseClaimGift("https://link.getstitchpad.com/claim"))
    }

    @Test
    fun claim_lookalikePath_doesNotMatchByPrefix() {
        assertNull(DeepLinkParser.parseClaimGift("https://link.getstitchpad.com/claimzzz?code=X"))
    }

    @Test
    fun upgradeLink_isNotAClaimLink() {
        assertNull(DeepLinkParser.parseClaimGift("https://link.getstitchpad.com/upgrade?tier=pro"))
    }

    @Test
    fun claimLink_isNotAnUpgradeLink() {
        assertNull(DeepLinkParser.parseUpgrade("https://link.getstitchpad.com/claim?code=ABC234"))
    }

    @Test
    fun claim_nullUrl_isNull() {
        assertNull(DeepLinkParser.parseClaimGift(null))
    }
}
