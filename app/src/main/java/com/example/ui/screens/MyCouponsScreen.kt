package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.Coupon
import com.example.ui.auth.GoogleSignInButton
import com.example.ui.components.CategoryBadge
import com.example.ui.components.ViruGradientButton
import com.example.ui.components.formatRemainingHours
import com.example.ui.theme.ClosedRed
import com.example.ui.theme.ClosedRedSoft
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CoralSoftContainer
import com.example.ui.theme.EmeraldOpen
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OnEmeraldSoft
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.BarrioPromoUiState
import com.example.ui.viewmodel.CouponFilterTab

@Composable
fun MyCouponsScreen(
    uiState: BarrioPromoUiState,
    onSelectFilter: (CouponFilterTab) -> Unit,
    onOpenCouponQr: (Coupon) -> Unit,
    onNavigateToExplore: () -> Unit,
    onAuthSuccess: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val displayedCoupons = when (uiState.selectedCouponFilter) {
        CouponFilterTab.ACTIVE -> uiState.activeCoupons
        CouponFilterTab.REDEEMED -> uiState.redeemedCoupons
    }

    if (uiState.currentUser == null) {
        var authError by remember { mutableStateOf<String?>(null) }

        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .testTag("my_coupons_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "coupons_guest_header") {
                Column {
                    Text(
                        text = stringResource(R.string.tab_coupons),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Presenta tu código QR en caja para aplicar el descuento",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item(key = "coupons_auth_prompt_card") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .testTag("coupons_auth_card"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(CoralSoftContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ConfirmationNumber,
                                contentDescription = null,
                                tint = CoralPrimary,
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        Text(
                            text = "Guarda tus cupones QR",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "Inicia sesión con Google para guardar tus cupones reclamados, revisar su vigencia y mostrarlos al pagar en los comercios de Virú.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        if (authError != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ClosedRedSoft,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = authError!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ClosedRed,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        GoogleSignInButton(
                            onAuthSuccess = onAuthSuccess,
                            onError = { authError = it },
                            testTag = "coupons_google_sign_in_button"
                        )
                    }
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("my_coupons_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "coupons_header") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.tab_coupons),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Presenta tu código QR en caja para aplicar el descuento",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CoralSoftContainer
                    ) {
                        Text(
                            text = "${uiState.activeCoupons.size} activos",
                            style = MaterialTheme.typography.labelMedium,
                            color = CoralPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(
                        selected = uiState.selectedCouponFilter == CouponFilterTab.ACTIVE,
                        onClick = { onSelectFilter(CouponFilterTab.ACTIVE) },
                        modifier = Modifier.testTag("coupons_tab_active"),
                        label = {
                            Text("Activos (${uiState.activeCoupons.size})")
                        },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = InkCharcoal,
                            selectedLabelColor = PureWhite
                        )
                    )
                    FilterChip(
                        selected = uiState.selectedCouponFilter == CouponFilterTab.REDEEMED,
                        onClick = { onSelectFilter(CouponFilterTab.REDEEMED) },
                        modifier = Modifier.testTag("coupons_tab_redeemed"),
                        label = {
                            Text("Canjeados (${uiState.redeemedCoupons.size})")
                        },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldOpen,
                            selectedLabelColor = PureWhite
                        )
                    )
                }
            }
        }

        if (displayedCoupons.isEmpty()) {
            item(key = "coupons_empty") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(CoralSoftContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ConfirmationNumber,
                                contentDescription = null,
                                tint = CoralPrimary,
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        Text(
                            text = if (uiState.selectedCouponFilter == CouponFilterTab.ACTIVE) {
                                stringResource(R.string.empty_coupons_title)
                            } else {
                                "Aún no has canjeado cupones"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = if (uiState.selectedCouponFilter == CouponFilterTab.ACTIVE) {
                                stringResource(R.string.empty_coupons_subtitle)
                            } else {
                                "Cuando un comercio valide tu cupón QR en caja, aparecerá aquí tu historial."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        if (uiState.selectedCouponFilter == CouponFilterTab.ACTIVE) {
                            Spacer(modifier = Modifier.height(4.dp))
                            ViruGradientButton(
                                onClick = onNavigateToExplore,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("empty_coupons_explore_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Explore,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Explorar ofertas", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        } else {
            items(displayedCoupons, key = { it.id }) { coupon ->
                WalletCouponCard(
                    coupon = coupon,
                    onClick = { onOpenCouponQr(coupon) }
                )
            }
        }
    }
}

@Composable
private fun WalletCouponCard(
    coupon: Coupon,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (coupon.isRedeemed) 0.78f else 1f)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("wallet_coupon_card_${coupon.code}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = if (coupon.isRedeemed) 0.dp else 2.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (coupon.isRedeemed) MaterialTheme.colorScheme.outlineVariant else CoralPrimary.copy(alpha = 0.25f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CategoryBadge(category = coupon.category)

                if (coupon.isRedeemed) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = EmeraldSoft
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = EmeraldOpen,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Canjeado",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnEmeraldSoft
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CoralPrimary
                    ) {
                        Text(
                            text = "-${coupon.discountPercent}% OFF",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = coupon.businessName,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = coupon.offerTitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "CÓDIGO",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = coupon.code,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (!coupon.isRedeemed) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccessTime,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = formatRemainingHours(coupon.expiresAtMillis),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Button(
                    onClick = onClick,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("open_qr_btn_${coupon.code}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (coupon.isRedeemed) MaterialTheme.colorScheme.surfaceVariant else InkCharcoal,
                        contentColor = if (coupon.isRedeemed) MaterialTheme.colorScheme.onSurface else PureWhite
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QrCode2,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (coupon.isRedeemed) "Ver detalle" else "Mostrar QR",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}
