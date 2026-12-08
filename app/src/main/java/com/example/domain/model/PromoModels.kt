package com.example.domain.model

enum class PromoCategory(
    val displayName: String,
    val shortBadge: String,
    val defaultImageKey: String
) {
    FARMACIA(
        displayName = "Farmacias",
        shortBadge = "Farmacia",
        defaultImageKey = "farmacia"
    ),
    BAR_DISCOTECA(
        displayName = "Bares y Discotecas",
        shortBadge = "Bar & Club",
        defaultImageKey = "bar"
    ),
    COMIDA(
        displayName = "Comida",
        shortBadge = "Comida",
        defaultImageKey = "comida"
    ),
    TIENDA(
        displayName = "Tiendas",
        shortBadge = "Tiendas",
        defaultImageKey = "tienda"
    );

    companion object {
        fun fromString(value: String): PromoCategory =
            entries.firstOrNull { it.name == value } ?: TIENDA
    }
}

data class BusinessPromo(
    val id: String,
    val ownerId: String = "",
    val businessName: String,
    val subcategory: String,
    val neighborhood: String,
    val category: PromoCategory,
    val offerTitle: String,
    val description: String,
    val discountPercent: Int,
    val validHours: Int,
    val createdAtMillis: Long,
    val expiresAtMillis: Long,
    val distanceMeters: Int,
    val isOpenNow: Boolean,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val whatsappPhone: String,
    val imageKey: String,
    val viewsCount: Int,
    val whatsappClicks: Int,
    val couponsClaimed: Int,
    val couponsRedeemed: Int,
    val isMerchantCreated: Boolean
)

data class Coupon(
    val id: String,
    val promoId: String,
    val promoOwnerId: String = "",
    val businessName: String,
    val offerTitle: String,
    val discountPercent: Int,
    val category: PromoCategory,
    val code: String,
    val qrPayload: String,
    val claimedAtMillis: Long,
    val expiresAtMillis: Long,
    val isRedeemed: Boolean,
    val redeemedAtMillis: Long?
)

data class MerchantMetrics(
    val totalViews: Int,
    val totalWhatsappClicks: Int,
    val totalCouponsClaimed: Int,
    val totalCouponsRedeemed: Int,
    val activePromosCount: Int
)

data class PublishPromoInput(
    val businessName: String,
    val category: PromoCategory,
    val offerTitle: String,
    val description: String,
    val discountPercent: Int,
    val validHours: Int,
    val imageUrl: String = "",
    val whatsappPhone: String = "+51949101999",
    val address: String = "Av. Virú, 320"
)

sealed interface CouponRedeemResult {
    data class Success(val coupon: Coupon) : CouponRedeemResult
    data class AlreadyRedeemed(val coupon: Coupon) : CouponRedeemResult
    data class NotFound(val code: String) : CouponRedeemResult
}
