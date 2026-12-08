package com.example.ui.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.LocationService
import com.example.data.repository.PromoRepository
import com.example.domain.model.BusinessPromo
import com.example.domain.model.Coupon
import com.example.domain.model.CouponRedeemResult
import com.example.domain.model.MerchantMetrics
import com.example.domain.model.PromoCategory
import com.example.domain.model.PublishPromoInput
import com.example.ui.utils.compressPickedImageToDataUrl
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab {
    EXPLORE,
    COUPONS,
    MERCHANT
}

enum class CouponFilterTab {
    ACTIVE,
    REDEEMED
}

data class UserSession(
    val uid: String,
    val displayName: String? = null,
    val email: String? = null,
    val photoUrl: String? = null
) {
    val label: String
        get() = displayName?.takeIf { it.isNotBlank() }
            ?: email?.takeIf { it.isNotBlank() }
            ?: "Usuario Virú"

    val accountLine: String
        get() = email?.takeIf { it.isNotBlank() }
            ?: displayName?.takeIf { it.isNotBlank() }
            ?: "Sesión de Google activa"

    val initial: String
        get() = label.firstOrNull()?.uppercaseChar()?.toString() ?: "V"
}

data class MerchantFormState(
    val businessName: String = "",
    val category: PromoCategory = PromoCategory.COMIDA,
    val offerTitle: String = "",
    val description: String = "",
    val discountPercent: Int = 25,
    val validHours: Int = 12,
    val imageUrl: String = "",
    val isCompressingImage: Boolean = false,
    val isPublishing: Boolean = false,
    val isSeedingSamples: Boolean = false,
    val whatsappPhone: String = "+51949101999",
    val address: String = "Av. Virú, 320",
    val errorMessage: String? = null
)

data class BarrioPromoUiState(
    val selectedTab: AppTab = AppTab.EXPLORE,
    val currentUser: UserSession? = null,
    val neighborhoodLabel: String = "Virú · Comercios y ofertas locales",
    val searchQuery: String = "",
    val selectedCategory: PromoCategory? = null,
    val onlyOpenNow: Boolean = false,
    val promos: List<BusinessPromo> = emptyList(),
    val filteredPromos: List<BusinessPromo> = emptyList(),
    val claimedPromoIds: Set<String> = emptySet(),
    val coupons: List<Coupon> = emptyList(),
    val activeCoupons: List<Coupon> = emptyList(),
    val redeemedCoupons: List<Coupon> = emptyList(),
    val selectedCouponFilter: CouponFilterTab = CouponFilterTab.ACTIVE,
    val merchantMetrics: MerchantMetrics = MerchantMetrics(0, 0, 0, 0, 0),
    val activeQrCoupon: Coupon? = null,
    val isAuthModalOpen: Boolean = false,
    val authPromptPromo: BusinessPromo? = null,
    val isValidatorDialogOpen: Boolean = false,
    val validatorCodeInput: String = "",
    val validatorResult: CouponRedeemResult? = null,
    val merchantForm: MerchantFormState = MerchantFormState(),
    val isLoading: Boolean = true,
    val streamError: String? = null
)

class BarrioPromoViewModel(
    private val repository: PromoRepository,
    private val locationService: LocationService,
    authSessionFlow: Flow<UserSession?>
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(AppTab.EXPLORE)
    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow<PromoCategory?>(null)
    private val _onlyOpenNow = MutableStateFlow(false)
    private val _couponFilterTab = MutableStateFlow(CouponFilterTab.ACTIVE)
    private val _activeQrCoupon = MutableStateFlow<Coupon?>(null)
    private val _isAuthModalOpen = MutableStateFlow(false)
    private val _authPromptPromo = MutableStateFlow<BusinessPromo?>(null)
    private val _isValidatorOpen = MutableStateFlow(false)
    private val _validatorCodeInput = MutableStateFlow("")
    private val _validatorResult = MutableStateFlow<CouponRedeemResult?>(null)
    private val _merchantForm = MutableStateFlow(MerchantFormState())
    private val _currentUser = MutableStateFlow<UserSession?>(null)

    private val _snackbarEvents = MutableSharedFlow<String>()
    val snackbarEvents = _snackbarEvents.asSharedFlow()

    private val trackedViewIds = mutableSetOf<String>()

    init {
        viewModelScope.launch {
            var lastUid: String? = null
            authSessionFlow.distinctUntilChanged().collect { session ->
                val newUid = session?.uid
                _currentUser.value = session
                if (newUid == null || (lastUid != null && lastUid != newUid)) {
                    // Clear user-scoped state cleanly on sign-out or account switch
                    _activeQrCoupon.value = null
                    _isValidatorOpen.value = false
                    _validatorCodeInput.value = ""
                    _validatorResult.value = null
                    _merchantForm.value = MerchantFormState()
                    trackedViewIds.clear()
                }
                if (session != null) {
                    val pendingPromo = _authPromptPromo.value
                    _authPromptPromo.value = null
                    _isAuthModalOpen.value = false
                    if (pendingPromo != null) {
                        claimCouponAuthenticated(pendingPromo.id)
                    }
                }
                lastUid = newUid
            }
        }
    }

    private sealed interface StreamState<out T> {
        data object Loading : StreamState<Nothing>
        data class Data<T>(val value: T) : StreamState<T>
        data class Error(val message: String) : StreamState<Nothing>
    }

    private val promosStream = repository.observePromos()
        .map<List<BusinessPromo>, StreamState<List<BusinessPromo>>> { StreamState.Data(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing promos", rootError)
            emit(StreamState.Error(rootError.localizedMessage ?: "No se pudieron sincronizar las promociones."))
        }

    private val couponsStream = repository.observeCoupons()
        .map<List<Coupon>, StreamState<List<Coupon>>> { StreamState.Data(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing coupons", rootError)
            emit(StreamState.Error(rootError.localizedMessage ?: "No se pudieron sincronizar tus cupones."))
        }

    private val filterFlow = combine(
        _searchQuery,
        _selectedCategory,
        _onlyOpenNow,
        _selectedTab,
        _couponFilterTab
    ) { query, category, onlyOpen, tab, couponFilter ->
        FilterParams(query, category, onlyOpen, tab, couponFilter)
    }

    private val authModalFlow = combine(
        _currentUser,
        _isAuthModalOpen,
        _authPromptPromo
    ) { user, modalOpen, promptPromo ->
        AuthModalParams(user, modalOpen, promptPromo)
    }

    private val modalFlow = combine(
        _activeQrCoupon,
        _isValidatorOpen,
        _validatorCodeInput,
        _validatorResult,
        _merchantForm
    ) { qrCoupon, validatorOpen, codeInput, result, form ->
        ModalParams(qrCoupon, validatorOpen, codeInput, result, form)
    }

    val uiState: StateFlow<BarrioPromoUiState> = combine(
        promosStream,
        couponsStream,
        filterFlow,
        modalFlow,
        authModalFlow
    ) { promosState, couponsState, filters, modals, authParams ->
        val promos = (promosState as? StreamState.Data)?.value ?: emptyList()
        val coupons = (couponsState as? StreamState.Data)?.value ?: emptyList()
        val isLoading = promosState is StreamState.Loading
        val streamError = (promosState as? StreamState.Error)?.message
            ?: (couponsState as? StreamState.Error)?.message

        val query = filters.query.trim().lowercase()
        val filtered = promos.filter { promo ->
            val matchesCategory = filters.category == null || promo.category == filters.category
            val matchesOpen = !filters.onlyOpen || promo.isOpenNow
            val matchesSearch = query.isEmpty() ||
                promo.businessName.lowercase().contains(query) ||
                promo.offerTitle.lowercase().contains(query) ||
                promo.description.lowercase().contains(query) ||
                promo.subcategory.lowercase().contains(query) ||
                promo.neighborhood.lowercase().contains(query)
            matchesCategory && matchesOpen && matchesSearch
        }

        val activeCoupons = coupons.filter { !it.isRedeemed }
        val redeemedCoupons = coupons.filter { it.isRedeemed }

        val currentUid = authParams.user?.uid
        val ownedPromos = if (currentUid != null) {
            promos.filter { it.ownerId == currentUid }
        } else {
            emptyList()
        }
        val metricSource = if (ownedPromos.isNotEmpty()) ownedPromos else promos
        val metrics = MerchantMetrics(
            totalViews = metricSource.sumOf { it.viewsCount },
            totalWhatsappClicks = metricSource.sumOf { it.whatsappClicks },
            totalCouponsClaimed = metricSource.sumOf { it.couponsClaimed },
            totalCouponsRedeemed = metricSource.sumOf { it.couponsRedeemed },
            activePromosCount = metricSource.size
        )

        BarrioPromoUiState(
            selectedTab = filters.tab,
            currentUser = authParams.user,
            neighborhoodLabel = locationService.currentNeighborhoodLabel(),
            searchQuery = filters.query,
            selectedCategory = filters.category,
            onlyOpenNow = filters.onlyOpen,
            promos = promos,
            filteredPromos = filtered,
            claimedPromoIds = activeCoupons.map { it.promoId }.toSet(),
            coupons = coupons,
            activeCoupons = activeCoupons,
            redeemedCoupons = redeemedCoupons,
            selectedCouponFilter = filters.couponFilter,
            merchantMetrics = metrics,
            activeQrCoupon = modals.qrCoupon,
            isAuthModalOpen = authParams.isModalOpen,
            authPromptPromo = authParams.promptPromo,
            isValidatorDialogOpen = modals.validatorOpen,
            validatorCodeInput = modals.codeInput,
            validatorResult = modals.result,
            merchantForm = modals.form,
            isLoading = isLoading,
            streamError = streamError
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = BarrioPromoUiState()
    )

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: PromoCategory?) {
        _selectedCategory.value = category
    }

    fun toggleOpenNow(enabled: Boolean) {
        _onlyOpenNow.value = enabled
    }

    fun selectCouponFilter(tab: CouponFilterTab) {
        _couponFilterTab.value = tab
    }

    fun openGeneralAuthModal() {
        _authPromptPromo.value = null
        _isAuthModalOpen.value = true
    }

    fun dismissAuthModal() {
        _isAuthModalOpen.value = false
        _authPromptPromo.value = null
    }

    fun onPromoVisible(promoId: String) {
        if (_currentUser.value == null) return
        if (trackedViewIds.add(promoId)) {
            viewModelScope.launch {
                repository.trackPromoView(promoId)
            }
        }
    }

    fun claimOrOpenCoupon(promoId: String) {
        if (_currentUser.value == null) {
            val targetPromo = uiState.value.promos.firstOrNull { it.id == promoId }
            _authPromptPromo.value = targetPromo
            _isAuthModalOpen.value = true
            return
        }
        viewModelScope.launch {
            claimCouponAuthenticated(promoId)
        }
    }

    private suspend fun claimCouponAuthenticated(promoId: String) {
        repository.claimCoupon(promoId)
            .onSuccess { coupon -> _activeQrCoupon.value = coupon }
            .onFailure { _snackbarEvents.emit("No se pudo generar el cupón en la nube.") }
    }

    fun openCouponQr(coupon: Coupon) {
        _activeQrCoupon.value = coupon
    }

    fun dismissCouponQr() {
        _activeQrCoupon.value = null
    }

    fun onWhatsappClicked(promoId: String) {
        if (_currentUser.value == null) return
        viewModelScope.launch {
            repository.trackWhatsappClick(promoId)
        }
    }

    fun openValidatorDialog() {
        _validatorCodeInput.value = ""
        _validatorResult.value = null
        _isValidatorOpen.value = true
    }

    fun dismissValidatorDialog() {
        _isValidatorOpen.value = false
        _validatorResult.value = null
    }

    fun updateValidatorCode(code: String) {
        _validatorCodeInput.value = code.uppercase()
        _validatorResult.value = null
    }

    fun validateCouponCode(codeOverride: String? = null) {
        val codeToValidate = (codeOverride ?: _validatorCodeInput.value).trim()
        if (codeToValidate.isEmpty()) return
        _validatorCodeInput.value = codeToValidate.uppercase()
        viewModelScope.launch {
            repository.redeemCouponByCode(codeToValidate)
                .onSuccess { result -> _validatorResult.value = result }
                .onFailure { _snackbarEvents.emit("Error al validar el cupón en Firestore.") }
        }
    }

    fun updateMerchantBusinessName(value: String) {
        _merchantForm.update { it.copy(businessName = value, errorMessage = null) }
    }

    fun updateMerchantCategory(category: PromoCategory) {
        _merchantForm.update { it.copy(category = category) }
    }

    fun updateMerchantOfferTitle(value: String) {
        _merchantForm.update { it.copy(offerTitle = value, errorMessage = null) }
    }

    fun updateMerchantDescription(value: String) {
        _merchantForm.update { it.copy(description = value) }
    }

    fun updateMerchantImageUrl(value: String) {
        _merchantForm.update { it.copy(imageUrl = value, errorMessage = null) }
    }

    fun updateMerchantWhatsapp(value: String) {
        _merchantForm.update { it.copy(whatsappPhone = value) }
    }

    fun updateMerchantAddress(value: String) {
        _merchantForm.update { it.copy(address = value) }
    }

    fun onPickDeviceImage(context: Context, uri: Uri) {
        viewModelScope.launch {
            _merchantForm.update { it.copy(isCompressingImage = true, errorMessage = null) }
            val dataUrl = compressPickedImageToDataUrl(context, uri, maxWidthPx = 800)
            if (dataUrl != null) {
                _merchantForm.update { it.copy(imageUrl = dataUrl, isCompressingImage = false) }
                _snackbarEvents.emit("Foto optimizada (máx. 800px) lista para publicar.")
            } else {
                _merchantForm.update {
                    it.copy(
                        isCompressingImage = false,
                        errorMessage = "No pudimos procesar la imagen seleccionada."
                    )
                }
            }
        }
    }

    fun clearMerchantImage() {
        _merchantForm.update { it.copy(imageUrl = "") }
    }

    fun updateMerchantDiscount(percent: Int) {
        _merchantForm.update { it.copy(discountPercent = percent.coerceIn(5, 90)) }
    }

    fun updateMerchantValidHours(hours: Int) {
        _merchantForm.update { it.copy(validHours = hours.coerceIn(1, 168)) }
    }

    fun publishMerchantPromo() {
        val form = _merchantForm.value
        if (form.businessName.isBlank()) {
            _merchantForm.update { it.copy(errorMessage = "Ingresa el nombre de tu negocio.") }
            return
        }
        if (form.offerTitle.isBlank()) {
            _merchantForm.update { it.copy(errorMessage = "Ingresa el título de la oferta.") }
            return
        }
        if (form.isPublishing || form.isCompressingImage) return

        viewModelScope.launch {
            _merchantForm.update { it.copy(isPublishing = true, errorMessage = null) }
            repository.publishPromo(
                PublishPromoInput(
                    businessName = form.businessName,
                    category = form.category,
                    offerTitle = form.offerTitle,
                    description = form.description,
                    discountPercent = form.discountPercent,
                    validHours = form.validHours,
                    imageUrl = form.imageUrl,
                    whatsappPhone = form.whatsappPhone,
                    address = form.address
                )
            ).onSuccess { created ->
                _merchantForm.value = MerchantFormState()
                _selectedCategory.value = null
                _onlyOpenNow.value = false
                _searchQuery.value = ""
                _selectedTab.value = AppTab.EXPLORE
                _snackbarEvents.emit("¡Anuncio publicado en la nube! ${created.businessName} ya está en Explorar.")
            }.onFailure { err ->
                _merchantForm.update {
                    it.copy(
                        isPublishing = false,
                        errorMessage = err.localizedMessage ?: "No se pudo publicar en Firestore."
                    )
                }
            }
        }
    }

    fun loadSampleViruPromos() {
        if (_merchantForm.value.isSeedingSamples) return
        viewModelScope.launch {
            _merchantForm.update { it.copy(isSeedingSamples = true) }
            repository.loadSampleViruPromos()
                .onSuccess { count ->
                    _merchantForm.update { it.copy(isSeedingSamples = false) }
                    _snackbarEvents.emit("$count promociones de ejemplo de Virú cargadas en Firestore.")
                }
                .onFailure {
                    _merchantForm.update { it.copy(isSeedingSamples = false) }
                    _snackbarEvents.emit("No se pudieron cargar las promociones de ejemplo.")
                }
        }
    }

    fun emitMessage(message: String) {
        viewModelScope.launch {
            _snackbarEvents.emit(message)
        }
    }

    private data class FilterParams(
        val query: String,
        val category: PromoCategory?,
        val onlyOpen: Boolean,
        val tab: AppTab,
        val couponFilter: CouponFilterTab
    )

    private data class AuthModalParams(
        val user: UserSession?,
        val isModalOpen: Boolean,
        val promptPromo: BusinessPromo?
    )

    private data class ModalParams(
        val qrCoupon: Coupon?,
        val validatorOpen: Boolean,
        val codeInput: String,
        val result: CouponRedeemResult?,
        val form: MerchantFormState
    )

    private companion object {
        const val TAG = "BarrioPromoVM"
    }
}
