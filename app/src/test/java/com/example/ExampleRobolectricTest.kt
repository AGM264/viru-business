package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.firebase.FirestoreCupon
import com.example.data.firebase.FirestorePromocion
import com.example.data.local.SeedData
import com.example.data.repository.PromoRepository
import com.example.data.repository.SimulatedNeighborhoodLocationService
import com.example.domain.model.BusinessPromo
import com.example.domain.model.Coupon
import com.example.domain.model.CouponRedeemResult
import com.example.domain.model.MerchantMetrics
import com.example.domain.model.PromoCategory
import com.example.domain.model.PublishPromoInput
import com.example.ui.viewmodel.BarrioPromoViewModel
import com.example.ui.viewmodel.UserSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setupDispatcher() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDownDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun `read string and firestore database id from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Virú Business", context.getString(R.string.app_name))
        assertTrue(context.getString(R.string.firestore_database_id).isNotBlank())
    }

    @Test
    fun `firestore dto mapping preserves promo and coupon fields`() {
        val promoDto = FirestorePromocion(
            id = "promo_1",
            ownerId = "merchant_1",
            negocio = "El Muelle Viruñero",
            subcategoria = "Cevichería",
            zona = "Virú Centro",
            categoria = "COMIDA",
            titulo = "30% OFF en Ceviche",
            descripcion = "Promoción válida hoy",
            porcentajeDescuento = 30L,
            imagenUrl = "ceviche",
            whatsapp = "+51949101001",
            direccion = "Av. Virú 452",
            distanciaMetros = 180L,
            vigenciaHoras = 8L,
            vistas = 10L,
            clicsWhatsapp = 3L,
            cuponesReclamados = 2L,
            cuponesCanjeados = 1L,
            activo = true,
            abiertoAhora = true
        )
        val domainPromo = promoDto.toDomain(currentUid = "merchant_1")
        assertTrue(domainPromo.isMerchantCreated)
        assertEquals(PromoCategory.COMIDA, domainPromo.category)
        assertEquals(30, domainPromo.discountPercent)

        val couponDto = FirestoreCupon(
            id = "cup_1",
            userId = "user_1",
            promoOwnerId = "merchant_1",
            codigoUnico = "VB-ABCD-12",
            promocionId = "promo_1",
            negocioNombre = "El Muelle Viruñero",
            tituloOferta = "30% OFF en Ceviche",
            porcentajeDescuento = 30L,
            categoria = "COMIDA",
            vigenciaHoras = 8L,
            qrPayload = "VIRUBUSINESS|VB-ABCD-12|promo_1|30OFF",
            estado = "activo"
        )
        val domainCoupon = couponDto.toDomain()
        assertFalse(domainCoupon.isRedeemed)
        assertEquals("VB-ABCD-12", domainCoupon.code)
    }

    @Test
    fun `visitor sees promos and on-demand sign-in automatically claims pending coupon`() = runTest(testDispatcher) {
        val fakeRepo = FakePromoRepository()
        fakeRepo.loadSampleViruPromos().getOrThrow()
        val authFlow = MutableStateFlow<UserSession?>(null)

        val viewModel = BarrioPromoViewModel(
            repository = fakeRepo,
            locationService = SimulatedNeighborhoodLocationService(),
            authSessionFlow = authFlow
        )

        val collectJob = backgroundScope.launch(testDispatcher) {
            viewModel.uiState.collect {}
        }

        // Visitor sees all active promos immediately
        val visitorState = viewModel.uiState.value
        assertNull(visitorState.currentUser)
        assertEquals(6, visitorState.promos.size)

        // Clicking Obtener Cupón opens the on-demand auth modal
        val targetPromo = visitorState.promos.first()
        viewModel.claimOrOpenCoupon(targetPromo.id)
        assertTrue(viewModel.uiState.value.isAuthModalOpen)
        assertEquals(targetPromo.id, viewModel.uiState.value.authPromptPromo?.id)
        assertNull(viewModel.uiState.value.activeQrCoupon)

        // Signing in automatically dismisses the modal and claims the coupon
        authFlow.value = UserSession(
            uid = "user_1",
            displayName = "Cliente Virú",
            email = "cliente@viru.pe"
        )

        val signedInState = viewModel.uiState.value
        assertFalse(signedInState.isAuthModalOpen)
        assertNotNull(signedInState.activeQrCoupon)
        assertEquals(targetPromo.id, signedInState.activeQrCoupon?.promoId)

        val coupons = fakeRepo.observeCoupons().first()
        assertEquals(1, coupons.size)

        val redeemResult = fakeRepo.redeemCouponByCode(coupons.first().code).getOrThrow()
        assertTrue(redeemResult is CouponRedeemResult.Success)
        collectJob.cancel()
    }

    private class FakePromoRepository : PromoRepository {
        private val promosFlow = MutableStateFlow<List<BusinessPromo>>(emptyList())
        private val couponsFlow = MutableStateFlow<List<Coupon>>(emptyList())

        override fun observePromos(): Flow<List<BusinessPromo>> = promosFlow
        override fun observeCoupons(): Flow<List<Coupon>> = couponsFlow
        override fun observeMerchantMetrics(): Flow<MerchantMetrics> = promosFlow.map { list ->
            MerchantMetrics(
                totalViews = list.sumOf { it.viewsCount },
                totalWhatsappClicks = list.sumOf { it.whatsappClicks },
                totalCouponsClaimed = list.sumOf { it.couponsClaimed },
                totalCouponsRedeemed = list.sumOf { it.couponsRedeemed },
                activePromosCount = list.size
            )
        }

        override suspend fun publishPromo(input: PublishPromoInput): Result<BusinessPromo> {
            val promo = BusinessPromo(
                id = "custom_${promosFlow.value.size + 1}",
                ownerId = "user_1",
                businessName = input.businessName,
                subcategory = input.category.shortBadge,
                neighborhood = "Virú Centro",
                category = input.category,
                offerTitle = input.offerTitle,
                description = input.description,
                discountPercent = input.discountPercent,
                validHours = input.validHours,
                createdAtMillis = System.currentTimeMillis(),
                expiresAtMillis = System.currentTimeMillis() + input.validHours * 3_600_000L,
                distanceMeters = 220,
                isOpenNow = true,
                address = input.address,
                latitude = -8.4167,
                longitude = -78.7500,
                whatsappPhone = input.whatsappPhone,
                imageKey = input.imageUrl.ifBlank { input.category.defaultImageKey },
                viewsCount = 0,
                whatsappClicks = 0,
                couponsClaimed = 0,
                couponsRedeemed = 0,
                isMerchantCreated = true
            )
            promosFlow.value = listOf(promo) + promosFlow.value
            return Result.success(promo)
        }

        override suspend fun loadSampleViruPromos(): Result<Int> {
            val samples = SeedData.initialPromos().map { it.copy(ownerId = "user_1") }
            promosFlow.value = samples
            return Result.success(samples.size)
        }

        override suspend fun claimCoupon(promoId: String): Result<Coupon> {
            val promo = promosFlow.value.first { it.id == promoId }
            val coupon = Coupon(
                id = "cup_${couponsFlow.value.size + 1}",
                promoId = promoId,
                promoOwnerId = promo.ownerId,
                businessName = promo.businessName,
                offerTitle = promo.offerTitle,
                discountPercent = promo.discountPercent,
                category = promo.category,
                code = "VB-TEST-01",
                qrPayload = "VIRUBUSINESS|VB-TEST-01|$promoId|30OFF",
                claimedAtMillis = System.currentTimeMillis(),
                expiresAtMillis = promo.expiresAtMillis,
                isRedeemed = false,
                redeemedAtMillis = null
            )
            couponsFlow.value = listOf(coupon) + couponsFlow.value
            return Result.success(coupon)
        }

        override suspend fun redeemCouponByCode(rawCode: String): Result<CouponRedeemResult> {
            val current = couponsFlow.value.firstOrNull { it.code == rawCode }
                ?: return Result.success(CouponRedeemResult.NotFound(rawCode))
            if (current.isRedeemed) {
                return Result.success(CouponRedeemResult.AlreadyRedeemed(current))
            }
            val updated = current.copy(isRedeemed = true, redeemedAtMillis = System.currentTimeMillis())
            couponsFlow.value = couponsFlow.value.map { if (it.id == current.id) updated else it }
            return Result.success(CouponRedeemResult.Success(updated))
        }

        override suspend fun trackPromoView(promoId: String): Result<Unit> = Result.success(Unit)
        override suspend fun trackWhatsappClick(promoId: String): Result<Unit> = Result.success(Unit)
    }
}
