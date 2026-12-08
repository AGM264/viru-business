package com.example.data.repository

import com.example.domain.model.BusinessPromo
import com.example.domain.model.Coupon
import com.example.domain.model.CouponRedeemResult
import com.example.domain.model.MerchantMetrics
import com.example.domain.model.PublishPromoInput
import kotlinx.coroutines.flow.Flow

interface PromoRepository {
    fun observePromos(): Flow<List<BusinessPromo>>
    fun observeCoupons(): Flow<List<Coupon>>
    fun observeMerchantMetrics(): Flow<MerchantMetrics>

    suspend fun publishPromo(input: PublishPromoInput): Result<BusinessPromo>
    suspend fun loadSampleViruPromos(): Result<Int>
    suspend fun claimCoupon(promoId: String): Result<Coupon>
    suspend fun redeemCouponByCode(rawCode: String): Result<CouponRedeemResult>
    suspend fun trackPromoView(promoId: String): Result<Unit>
    suspend fun trackWhatsappClick(promoId: String): Result<Unit>
}
