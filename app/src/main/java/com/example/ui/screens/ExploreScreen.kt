package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.R
import com.example.domain.model.BusinessPromo
import com.example.domain.model.PromoCategory
import com.example.ui.components.PromoFeedCard
import com.example.ui.components.visuals
import com.example.ui.theme.ClosedRed
import com.example.ui.theme.ClosedRedSoft
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CoralSoftContainer
import com.example.ui.theme.EmeraldOpen
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.LogoMagenta
import com.example.ui.theme.LogoOrange
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.BarrioPromoUiState
import com.example.ui.viewmodel.UserSession

@Composable
fun ExploreScreen(
    uiState: BarrioPromoUiState,
    onLoginClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (PromoCategory?) -> Unit,
    onToggleOpenNow: (Boolean) -> Unit,
    onPromoVisible: (String) -> Unit,
    onClaimCoupon: (String) -> Unit,
    onWhatsappClick: (BusinessPromo) -> Unit,
    onDirectionsClick: (BusinessPromo) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("explore_feed_list"),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Branded Neighborhood Header & Search / Filters
        item(key = "explore_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ViruBusinessLogoSlot()

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Virú Business",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MyLocation,
                                    contentDescription = null,
                                    tint = CoralPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = uiState.neighborhoodLabel,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    ExploreAccountAction(
                        user = uiState.currentUser,
                        onLoginClick = onLoginClick,
                        onSignOutClick = onSignOutClick
                    )
                }

                // Search Bar
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("explore_search_input"),
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Buscar",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Limpiar búsqueda"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = CoralPrimary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                // Category Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(end = 8.dp)
                ) {
                    item(key = "cat_all") {
                        val selected = uiState.selectedCategory == null
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectCategory(null) },
                            modifier = Modifier.testTag("filter_chip_all"),
                            label = {
                                Text(
                                    text = "Todos",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = InkCharcoal,
                                selectedLabelColor = PureWhite,
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        )
                    }

                    items(PromoCategory.entries, key = { it.name }) { category ->
                        val selected = uiState.selectedCategory == category
                        val visuals = category.visuals()
                        FilterChip(
                            selected = selected,
                            onClick = {
                                onSelectCategory(if (selected) null else category)
                            },
                            modifier = Modifier.testTag("filter_chip_${category.name}"),
                            leadingIcon = {
                                Icon(
                                    imageVector = visuals.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (selected) PureWhite else visuals.badgeText
                                )
                            },
                            label = {
                                Text(
                                    text = category.displayName,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = visuals.badgeText,
                                selectedLabelColor = PureWhite,
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        )
                    }
                }

                // "Abierto ahora" Toggle Row + Offer Count Pill
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldOpen)
                            )
                            Text(
                                text = stringResource(R.string.filter_open_now),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = CoralSoftContainer
                            ) {
                                Text(
                                    text = "${uiState.filteredPromos.size} ofertas",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CoralPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Switch(
                            checked = uiState.onlyOpenNow,
                            onCheckedChange = onToggleOpenNow,
                            modifier = Modifier.testTag("open_now_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = PureWhite,
                                checkedTrackColor = EmeraldOpen
                            )
                        )
                    }
                }
            }
        }

        if (uiState.streamError != null) {
            item(key = "explore_error") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ClosedRedSoft,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = uiState.streamError,
                        style = MaterialTheme.typography.bodySmall,
                        color = ClosedRed,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        if (uiState.isLoading && uiState.promos.isEmpty()) {
            item(key = "explore_loading") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(color = CoralPrimary)
                    Text(
                        text = "Sincronizando promociones de Virú...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else if (uiState.filteredPromos.isEmpty()) {
            item(key = "explore_empty") {
                val hasNoPromosAtAll = uiState.promos.isEmpty()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp, vertical = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SearchOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = if (hasNoPromosAtAll) {
                            "Aún no hay promociones activas en la nube"
                        } else {
                            stringResource(R.string.empty_explore_title)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (hasNoPromosAtAll) {
                            "Abre la pestaña Modo Comercio para publicar un anuncio o cargar promociones de ejemplo de Virú."
                        } else {
                            stringResource(R.string.empty_explore_subtitle)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    if (!hasNoPromosAtAll) {
                        TextButton(
                            onClick = {
                                onSearchChange("")
                                onSelectCategory(null)
                                onToggleOpenNow(false)
                            }
                        ) {
                            Text("Restablecer filtros", color = CoralPrimary)
                        }
                    }
                }
            }
        } else {
            items(uiState.filteredPromos, key = { it.id }) { promo ->
                LaunchedEffect(promo.id, uiState.currentUser?.uid) {
                    onPromoVisible(promo.id)
                }

                PromoFeedCard(
                    promo = promo,
                    isAlreadyClaimed = promo.id in uiState.claimedPromoIds,
                    onClaimCoupon = { onClaimCoupon(promo.id) },
                    onWhatsappClick = { onWhatsappClick(promo) },
                    onDirectionsClick = { onDirectionsClick(promo) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun ExploreAccountAction(
    user: UserSession?,
    onLoginClick: () -> Unit,
    onSignOutClick: () -> Unit
) {
    if (user == null) {
        Surface(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(50))
                .clickable(role = Role.Button, onClick = onLoginClick)
                .testTag("explore_login_button"),
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.55f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AccountCircle,
                    contentDescription = null,
                    tint = CoralPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Entrar",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = CoralPrimary
                )
            }
        }
    } else {
        var menuExpanded by remember { mutableStateOf(false) }

        Box(contentAlignment = Alignment.Center) {
            Surface(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(
                        role = Role.Button,
                        onClickLabel = "Abrir cuenta y cerrar sesión",
                        onClick = { menuExpanded = true }
                    )
                    .testTag("explore_profile_button"),
                shape = CircleShape,
                border = BorderStroke(1.5.dp, CoralPrimary),
                color = CoralSoftContainer
            ) {
                val photoUrl = user.photoUrl
                if (!photoUrl.isNullOrBlank()) {
                    SubcomposeAsyncImage(
                        model = photoUrl,
                        contentDescription = "Foto de perfil de ${user.label}",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        loading = {
                            AvatarInitialFallback(initial = user.initial)
                        },
                        error = {
                            AvatarInitialFallback(initial = user.initial)
                        }
                    )
                } else {
                    AvatarInitialFallback(initial = user.initial)
                }
            }

            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false }
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = user.label,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!user.email.isNullOrBlank() && user.email != user.label) {
                        Text(
                            text = user.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                HorizontalDivider()
                DropdownMenuItem(
                    text = { Text("Cerrar sesión") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = null,
                            tint = CoralPrimary
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onSignOutClick()
                    },
                    modifier = Modifier.testTag("explore_sign_out_menu_item")
                )
            }
        }
    }
}

@Composable
private fun AvatarInitialFallback(initial: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(colors = listOf(LogoOrange, LogoMagenta))
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = PureWhite
        )
    }
}

/**
 * Contenedor limpio con el isotipo oficial de Virú Business sobre fondo blanco redondeado
 * para que los degradados azul, morado, naranja y magenta resalten sobre cualquier tema.
 */
@Composable
fun ViruBusinessLogoSlot(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .size(46.dp)
            .testTag("viru_business_logo_slot"),
        shape = RoundedCornerShape(14.dp),
        color = PureWhite,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(5.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo_viru_symbol),
                contentDescription = "Logotipo de Virú Business",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }
    }
}
