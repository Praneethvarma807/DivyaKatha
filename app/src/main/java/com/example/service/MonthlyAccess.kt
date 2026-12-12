package com.example.service

import android.app.Activity
import com.example.data.StoryParts
import android.content.Context
import com.android.billingclient.api.*
import kotlinx.coroutines.flow.MutableStateFlow
import java.security.MessageDigest

class MonthlyAccess(context: Context) : BillingClientStateListener {
    private val product = "divyakatha_premium_monthly"
    val owner = MutableStateFlow<String?>(null)
    val message = MutableStateFlow("")
    val price = MutableStateFlow("")
    val show = MutableStateFlow(false)
    private var details: ProductDetails? = null
    private var connecting = false
    private var closed = false
    private var account: String? = null
    private val billing = lazy { BillingClient.newBuilder(context.applicationContext)
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
        .enableAutoServiceReconnection()
        .setListener { result, _ ->
            if (result.responseCode == BillingClient.BillingResponseCode.USER_CANCELED) message.value = ""
            else refresh()
        }.build() }
    private val client by billing

    private fun id(user: String) = MessageDigest.getInstance("SHA-256")
        .digest(user.toByteArray()).joinToString("") { "%02x".format(it) }

    fun session(user: String?) {
        if (account == user) return
        message.value = ""
        price.value = ""
        details = null
        owner.value = null
        show.value = false
        account = user
        if (user != null) refresh()
    }

    fun refresh() {
        if (!StoryParts.subscriptionsEnabled) return
        val user = account ?: return
        if (closed) return
        if (!client.isReady) {
            if (!connecting) {
                connecting = true
                client.startConnection(this)
            }
            return
        }
        message.value = ""
        val query = QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build()
        client.queryPurchasesAsync(query) { result, purchases ->
            if (closed || account != user) return@queryPurchasesAsync
            if (result.responseCode != 0) {
                message.value = "Could not check subscriptions. Retry in Google Play."
                return@queryPurchasesAsync
            }
            val purchase = purchases.firstOrNull { product in it.products &&
                it.accountIdentifiers?.obfuscatedAccountId == id(user) &&
                it.purchaseState == Purchase.PurchaseState.PURCHASED }
            owner.value = if (purchase != null) user else null
            if (purchase != null) {
                show.value = false
                if (!purchase.isAcknowledged) {
                    client.acknowledgePurchase(AcknowledgePurchaseParams.newBuilder()
                        .setPurchaseToken(purchase.purchaseToken).build()) { response ->
                        if (response.responseCode != 0) message.value = "Retry purchase confirmation in Google Play."
                    }
                }
            } else if (purchases.any { product in it.products && it.purchaseState == Purchase.PurchaseState.PENDING }) {
                message.value = "Payment pending. Access starts after confirmation."
            }
        }
        val item = QueryProductDetailsParams.Product.newBuilder().setProductId(product)
            .setProductType(BillingClient.ProductType.SUBS).build()
        client.queryProductDetailsAsync(QueryProductDetailsParams.newBuilder().setProductList(listOf(item)).build()) { result, data ->
            if (closed || account != user) return@queryProductDetailsAsync
            details = data.productDetailsList.firstOrNull { it.productId == product }
            price.value = offer()?.pricingPhases?.pricingPhaseList?.lastOrNull()?.formattedPrice.orEmpty()
            if (price.value.isBlank() || result.responseCode != 0) message.value = "Monthly plan unavailable. Check Google Play and retry."
        }
    }

    private fun offer() = details?.subscriptionOfferDetails?.firstOrNull {
        it.offerId == null && it.pricingPhases.pricingPhaseList.lastOrNull()?.billingPeriod == "P1M"
    }

    fun subscribe(activity: Activity) {
        if (!StoryParts.subscriptionsEnabled) return
        val user = account ?: return
        val plan = offer() ?: return refresh()
        val item = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details ?: return).setOfferToken(plan.offerToken).build()
        val result = client.launchBillingFlow(activity, BillingFlowParams.newBuilder()
            .setObfuscatedAccountId(id(user)).setProductDetailsParamsList(listOf(item)).build())
        if (result.responseCode != 0) message.value = "Google Play unavailable. Please retry."
    }
    override fun onBillingSetupFinished(result: BillingResult) {
        connecting = false
        if (result.responseCode == 0) refresh() else message.value = "Google Play is unavailable."
    }
    override fun onBillingServiceDisconnected() { connecting = false }
    fun close() { closed = true; if (billing.isInitialized()) client.endConnection() }
}
