package com.example.netpulse

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams

/** Pure entitlement helper for deterministic unit testing without Android mocks. */
internal object PremiumEntitlementPolicy {
    fun isPurchasedEntitlement(
        products: List<String>,
        purchaseState: Int,
        targetProductId: String = PremiumBilling.PRODUCT_ID
    ): Boolean =
        products.contains(targetProductId) &&
            purchaseState == Purchase.PurchaseState.PURCHASED
}

/**
 * One-time Play Billing Library 8.x purchase handler for `netpulse_premium`.
 *
 * PBL 8.x migration highlights:
 * - Uses native `enableAutoServiceReconnection()` instead of custom reconnect/retry logic.
 * - Uses PBL 8.x `QueryProductDetailsResult` (`productDetailsList`) callback signature.
 * - Keeps `PendingPurchasesParams.enableOneTimeProducts()` and mandatory acknowledgement.
 */
class PremiumBilling(
    context: Context,
    private val onPremiumChanged: (Boolean) -> Unit
) {
    private val appContext = context.applicationContext

    @Volatile
    private var productDetails: ProductDetails? = null

    private val client: BillingClient = BillingClient.newBuilder(appContext)
        .setListener { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
                handlePurchases(purchases)
            }
        }
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder().enableOneTimeProducts().build()
        )
        .enableAutoServiceReconnection()
        .build()

    fun connect() {
        if (client.isReady) {
            queryProduct()
            refreshPurchases()
            return
        }

        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    queryProduct()
                    refreshPurchases()
                }
            }

            override fun onBillingServiceDisconnected() {
                // Reconnection is handled natively by BillingClient via enableAutoServiceReconnection().
            }
        })
    }

    private fun queryProduct() {
        val product = QueryProductDetailsParams.Product.newBuilder()
            .setProductId(PRODUCT_ID)
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(listOf(product))
            .build()

        client.queryProductDetailsAsync(params) { result, queryProductDetailsResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val fetched = queryProductDetailsResult.productDetailsList
                productDetails = fetched.firstOrNull { it.productId == PRODUCT_ID }
                    ?: fetched.firstOrNull()
            }
        }
    }

    fun launchPurchase(activity: Activity): Boolean {
        val details = productDetails
        if (details == null) {
            // Attempt a fresh product query so a retry succeeds once Billing is ready.
            if (client.isReady) {
                queryProduct()
            } else {
                connect()
            }
            return false
        }

        val productParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
            .build()

        val params = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParams))
            .build()

        val launchResult = client.launchBillingFlow(activity, params)
        return launchResult.responseCode == BillingClient.BillingResponseCode.OK
    }

    fun refreshPurchases() {
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        client.queryPurchasesAsync(params) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val owned = purchases.filter(::isPremiumPurchase)
                owned.forEach(::acknowledgeIfNeeded)
                onPremiumChanged(owned.isNotEmpty())
            }
        }
    }

    private fun handlePurchases(purchases: List<Purchase>) {
        val owned = purchases.filter(::isPremiumPurchase)
        owned.forEach(::acknowledgeIfNeeded)
        if (owned.isNotEmpty()) {
            onPremiumChanged(true)
        }
    }

    private fun isPremiumPurchase(purchase: Purchase): Boolean =
        PremiumEntitlementPolicy.isPurchasedEntitlement(
            products = purchase.products,
            purchaseState = purchase.purchaseState
        )

    private fun acknowledgeIfNeeded(purchase: Purchase) {
        if (purchase.isAcknowledged) return

        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()

        client.acknowledgePurchase(params) { }
    }

    fun close() {
        client.endConnection()
    }

    companion object {
        const val PRODUCT_ID = "netpulse_premium"
    }
}
