package com.example.netpulse

import com.android.billingclient.api.Purchase
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PremiumEntitlementPolicyTest {

    @Test
    fun isPurchasedEntitlement_returnsTrueForPurchasedPremiumProduct() {
        assertTrue(
            PremiumEntitlementPolicy.isPurchasedEntitlement(
                products = listOf(PremiumBilling.PRODUCT_ID),
                purchaseState = Purchase.PurchaseState.PURCHASED
            )
        )
    }

    @Test
    fun isPurchasedEntitlement_returnsFalseForPendingOrUnspecifiedPurchase() {
        assertFalse(
            PremiumEntitlementPolicy.isPurchasedEntitlement(
                products = listOf(PremiumBilling.PRODUCT_ID),
                purchaseState = Purchase.PurchaseState.PENDING
            )
        )
        assertFalse(
            PremiumEntitlementPolicy.isPurchasedEntitlement(
                products = listOf(PremiumBilling.PRODUCT_ID),
                purchaseState = Purchase.PurchaseState.UNSPECIFIED_STATE
            )
        )
    }

    @Test
    fun isPurchasedEntitlement_returnsFalseForDifferentProductId() {
        assertFalse(
            PremiumEntitlementPolicy.isPurchasedEntitlement(
                products = listOf("other_product_id"),
                purchaseState = Purchase.PurchaseState.PURCHASED
            )
        )
    }
}
