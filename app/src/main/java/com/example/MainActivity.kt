package com.example

import android.app.Application
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.FirestorePromoRepository
import com.example.data.repository.SimulatedNeighborhoodLocationService
import com.example.domain.model.BusinessPromo
import com.example.ui.auth.MerchantAuthGate
import com.example.ui.auth.OnDemandCouponAuthDialog
import com.example.ui.auth.authStateFlow
import com.example.ui.auth.signOut
import com.example.ui.components.CouponQrDialog
import com.example.ui.screens.CouponValidatorDialog
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.MerchantScreen
import com.example.ui.screens.MyCouponsScreen
import com.example.ui.theme.BarrioPromoTheme
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CoralSoftContainer
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.BarrioPromoViewModel
import com.example.ui.viewmodel.UserSession
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.map

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BarrioPromoTheme {
                ViruBusinessRoot()
            }
        }
    }
}

private fun FirebaseUser.toUserSession(): UserSession = UserSession(
    uid = uid,
    displayName = displayName,
    email = email,
    photoUrl = photoUrl?.toString()
)

@Composable
private fun ViruBusinessRoot() {
    val viewModel: BarrioPromoViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as Application
                val locationService = SimulatedNeighborhoodLocationService()
                val repository = FirestorePromoRepository(
                    context = app,
                    locationService = locationService
                )
                val authSessionFlow = Firebase.auth.authStateFlow().map { it?.toUserSession() }
                BarrioPromoViewModel(
                    repository = repository,
                    locationService = locationService,
                    authSessionFlow = authSessionFlow
                )
            }
        }
    )
    BarrioPromoApp(viewModel = viewModel)
}

private data class NavDestination(
    val tab: AppTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val appDestinations = listOf(
    NavDestination(
        tab = AppTab.EXPLORE,
        label = "Explorar",
        selectedIcon = Icons.Rounded.Explore,
        unselectedIcon = Icons.Outlined.Explore,
        testTag = "nav_tab_explore"
    ),
    NavDestination(
        tab = AppTab.COUPONS,
        label = "Mis Cupones",
        selectedIcon = Icons.Rounded.ConfirmationNumber,
        unselectedIcon = Icons.Outlined.ConfirmationNumber,
        testTag = "nav_tab_coupons"
    ),
    NavDestination(
        tab = AppTab.MERCHANT,
        label = "Modo Comercio",
        selectedIcon = Icons.Rounded.Storefront,
        unselectedIcon = Icons.Outlined.Storefront,
        testTag = "nav_tab_merchant"
    )
)

@Composable
fun BarrioPromoApp(
    viewModel: BarrioPromoViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Handle system back on non-home tabs
    BackHandler(enabled = uiState.selectedTab != AppTab.EXPLORE) {
        viewModel.selectTab(AppTab.EXPLORE)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 640.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        appDestinations.forEach { dest ->
                            val selected = uiState.selectedTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                modifier = Modifier.testTag(dest.testTag),
                                icon = {
                                    NavTabIcon(
                                        dest = dest,
                                        selected = selected,
                                        activeCouponsCount = uiState.activeCoupons.size
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CoralPrimary,
                                    selectedTextColor = CoralPrimary,
                                    indicatorColor = CoralSoftContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        appDestinations.forEach { dest ->
                            val selected = uiState.selectedTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                modifier = Modifier.testTag(dest.testTag),
                                icon = {
                                    NavTabIcon(
                                        dest = dest,
                                        selected = selected,
                                        activeCouponsCount = uiState.activeCoupons.size
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = CoralPrimary,
                                    selectedTextColor = CoralPrimary,
                                    indicatorColor = CoralSoftContainer
                                )
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 680.dp)
                    ) {
                        when (uiState.selectedTab) {
                            AppTab.EXPLORE -> {
                                ExploreScreen(
                                    uiState = uiState,
                                    onLoginClick = viewModel::openGeneralAuthModal,
                                    onSignOutClick = {
                                        signOut(
                                            credentialManager = credentialManager,
                                            scope = scope
                                        )
                                    },
                                    onSearchChange = viewModel::updateSearchQuery,
                                    onSelectCategory = viewModel::selectCategory,
                                    onToggleOpenNow = viewModel::toggleOpenNow,
                                    onPromoVisible = viewModel::onPromoVisible,
                                    onClaimCoupon = viewModel::claimOrOpenCoupon,
                                    onWhatsappClick = { promo ->
                                        viewModel.onWhatsappClicked(promo.id)
                                        openWhatsapp(context, promo) { msg ->
                                            viewModel.emitMessage(msg)
                                        }
                                    },
                                    onDirectionsClick = { promo ->
                                        openMapsDirections(context, promo) { msg ->
                                            viewModel.emitMessage(msg)
                                        }
                                    }
                                )
                            }

                            AppTab.COUPONS -> {
                                MyCouponsScreen(
                                    uiState = uiState,
                                    onSelectFilter = viewModel::selectCouponFilter,
                                    onOpenCouponQr = viewModel::openCouponQr,
                                    onNavigateToExplore = { viewModel.selectTab(AppTab.EXPLORE) }
                                )
                            }

                            AppTab.MERCHANT -> {
                                val user = uiState.currentUser
                                if (user == null) {
                                    MerchantAuthGate(onAuthSuccess = {})
                                } else {
                                    MerchantScreen(
                                        uiState = uiState,
                                        userDisplayNameOrEmail = user.accountLine,
                                        onSignOut = {
                                            signOut(
                                                credentialManager = credentialManager,
                                                scope = scope
                                            )
                                        },
                                        onOpenValidator = viewModel::openValidatorDialog,
                                        onBusinessNameChange = viewModel::updateMerchantBusinessName,
                                        onCategoryChange = viewModel::updateMerchantCategory,
                                        onOfferTitleChange = viewModel::updateMerchantOfferTitle,
                                        onDescriptionChange = viewModel::updateMerchantDescription,
                                        onImageUrlChange = viewModel::updateMerchantImageUrl,
                                        onPickDeviceImage = { uri ->
                                            viewModel.onPickDeviceImage(context, uri)
                                        },
                                        onClearImage = viewModel::clearMerchantImage,
                                        onWhatsappChange = viewModel::updateMerchantWhatsapp,
                                        onAddressChange = viewModel::updateMerchantAddress,
                                        onDiscountChange = viewModel::updateMerchantDiscount,
                                        onValidHoursChange = viewModel::updateMerchantValidHours,
                                        onPublishPromo = viewModel::publishMerchantPromo,
                                        onLoadSamplePromos = viewModel::loadSampleViruPromos
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // On-Demand Google Sign-In Modal (triggered from Obtener Cupón or Entrar button)
    if (uiState.isAuthModalOpen) {
        OnDemandCouponAuthDialog(
            targetPromo = uiState.authPromptPromo,
            onAuthSuccess = { },
            onDismiss = viewModel::dismissAuthModal
        )
    }

    // Active Coupon QR Modal
    val activeQrCoupon = uiState.activeQrCoupon
    if (activeQrCoupon != null) {
        CouponQrDialog(
            coupon = activeQrCoupon,
            onDismiss = viewModel::dismissCouponQr,
            onCopyCode = { code ->
                viewModel.emitMessage("Código $code copiado al portapapeles")
            }
        )
    }

    // Merchant Coupon Validator Dialog
    if (uiState.isValidatorDialogOpen) {
        CouponValidatorDialog(
            codeInput = uiState.validatorCodeInput,
            activeCoupons = uiState.activeCoupons,
            result = uiState.validatorResult,
            onCodeChange = viewModel::updateValidatorCode,
            onValidate = viewModel::validateCouponCode,
            onDismiss = viewModel::dismissValidatorDialog
        )
    }
}

@Composable
private fun NavTabIcon(
    dest: NavDestination,
    selected: Boolean,
    activeCouponsCount: Int
) {
    val icon = if (selected) dest.selectedIcon else dest.unselectedIcon
    if (dest.tab == AppTab.COUPONS && activeCouponsCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = CoralPrimary,
                    contentColor = PureWhite
                ) {
                    Text(activeCouponsCount.toString())
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = dest.label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = dest.label)
    }
}

private fun openWhatsapp(
    context: Context,
    promo: BusinessPromo,
    onFeedback: (String) -> Unit
) {
    val digits = promo.whatsappPhone.filter { it.isDigit() }
    val message = Uri.encode("Hola ${promo.businessName}, vi su oferta '${promo.offerTitle}' en Virú Business.")
    val uri = Uri.parse("https://wa.me/$digits?text=$message")
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    } catch (_: ActivityNotFoundException) {
        onFeedback("WhatsApp listo: ${promo.whatsappPhone} (${promo.businessName})")
    }
}

private fun openMapsDirections(
    context: Context,
    promo: BusinessPromo,
    onFeedback: (String) -> Unit
) {
    val label = Uri.encode(promo.businessName)
    val geoUri = Uri.parse("geo:${promo.latitude},${promo.longitude}?q=${promo.latitude},${promo.longitude}($label)")
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, geoUri))
    } catch (_: ActivityNotFoundException) {
        val webUri = Uri.parse("https://maps.google.com/?q=${promo.latitude},${promo.longitude}")
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
        } catch (_: ActivityNotFoundException) {
            onFeedback("Dirección: ${promo.address} (${promo.distanceMeters} m)")
        }
    }
}
