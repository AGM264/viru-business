package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AddBusiness
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.domain.model.Coupon
import com.example.domain.model.CouponRedeemResult
import com.example.domain.model.PromoCategory
import com.example.ui.components.PromoImageBanner
import com.example.ui.components.ViruGradientButton
import com.example.ui.components.visuals
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.ClosedRed
import com.example.ui.theme.ClosedRedSoft
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CoralSoftContainer
import com.example.ui.theme.EmeraldOpen
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.IndigoAnalytics
import com.example.ui.theme.IndigoSoft
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OnEmeraldSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WhatsappGreen
import com.example.ui.viewmodel.BarrioPromoUiState
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MerchantScreen(
    uiState: BarrioPromoUiState,
    userDisplayNameOrEmail: String,
    onSignOut: () -> Unit,
    onOpenValidator: () -> Unit,
    onBusinessNameChange: (String) -> Unit,
    onCategoryChange: (PromoCategory) -> Unit,
    onOfferTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onImageUrlChange: (String) -> Unit,
    onPickDeviceImage: (Uri) -> Unit,
    onClearImage: () -> Unit,
    onWhatsappChange: (String) -> Unit,
    onAddressChange: (String) -> Unit,
    onDiscountChange: (Int) -> Unit,
    onValidHoursChange: (Int) -> Unit,
    onPublishPromo: () -> Unit,
    onLoadSamplePromos: () -> Unit,
    modifier: Modifier = Modifier
) {
    val form = uiState.merchantForm
    val metrics = uiState.merchantMetrics

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickDeviceImage(uri)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("merchant_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header + Authenticated Account Row
        item(key = "merchant_header") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Modo Comercio",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Publica promociones en Firestore y valida cupones en caja",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(IndigoSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Storefront,
                            contentDescription = null,
                            tint = IndigoAnalytics,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // Signed-in Account Bar
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountCircle,
                                contentDescription = null,
                                tint = CoralPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = userDisplayNameOrEmail,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        TextButton(
                            onClick = onSignOut,
                            modifier = Modifier.testTag("merchant_sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = null,
                                tint = CoralPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Salir",
                                style = MaterialTheme.typography.labelMedium,
                                color = CoralPrimary
                            )
                        }
                    }
                }
            }
        }

        // Mini Analytics Dashboard
        item(key = "merchant_metrics") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Rendimiento en Virú",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        title = "Vistas",
                        value = metrics.totalViews.toString(),
                        icon = Icons.Rounded.Visibility,
                        accentColor = IndigoAnalytics,
                        accentBg = IndigoSoft,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "WhatsApp",
                        value = metrics.totalWhatsappClicks.toString(),
                        icon = Icons.AutoMirrored.Rounded.Chat,
                        accentColor = WhatsappGreen,
                        accentBg = EmeraldSoft,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Canjeados",
                        value = metrics.totalCouponsRedeemed.toString(),
                        icon = Icons.Rounded.ConfirmationNumber,
                        accentColor = CoralPrimary,
                        accentBg = CoralSoftContainer,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Scan / Validate Coupon CTA Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = InkCharcoal)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Validar cupón en caja",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite
                            )
                            Text(
                                text = "Escanea o ingresa el código QR del cliente",
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite.copy(alpha = 0.78f)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        ViruGradientButton(
                            onClick = onOpenValidator,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("open_qr_validator_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.QrCodeScanner,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Validar", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Quick Publish Form
        item(key = "merchant_publish_form") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddBusiness,
                            contentDescription = null,
                            tint = CoralPrimary
                        )
                        Text(
                            text = "Publicar nuevo anuncio",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    OutlinedTextField(
                        value = form.businessName,
                        onValueChange = onBusinessNameChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("merchant_business_name_input"),
                        label = { Text("Nombre del negocio *") },
                        placeholder = { Text("Ej. Cevichería Virú o Ferretería El Sol") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Categoría del comercio",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PromoCategory.entries.forEach { category ->
                                val selected = form.category == category
                                val vis = category.visuals()
                                FilterChip(
                                    selected = selected,
                                    onClick = { onCategoryChange(category) },
                                    modifier = Modifier.testTag("merchant_cat_${category.name}"),
                                    leadingIcon = {
                                        Icon(
                                            imageVector = vis.icon,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                            tint = if (selected) PureWhite else vis.badgeText
                                        )
                                    },
                                    label = { Text(category.displayName) },
                                    shape = RoundedCornerShape(50),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = vis.badgeText,
                                        selectedLabelColor = PureWhite
                                    )
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = form.offerTitle,
                        onValueChange = onOfferTitleChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("merchant_offer_title_input"),
                        label = { Text("Título de la oferta *") },
                        placeholder = { Text("Ej. 2x1 en café de especialidad y medialunas") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )

                    OutlinedTextField(
                        value = form.description,
                        onValueChange = onDescriptionChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("merchant_description_input"),
                        label = { Text("Descripción y condiciones") },
                        placeholder = { Text("Detalla qué incluye la promoción y cómo aprovecharla...") },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp)
                    )

                    // Image URL or Device Photo Upload (compressed to max 800px Data URL)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Imagen de la promoción (URL o galería)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        val isDataUrl = form.imageUrl.startsWith("data:image", ignoreCase = true)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = if (isDataUrl) "" else form.imageUrl,
                                onValueChange = onImageUrlChange,
                                enabled = !isDataUrl && !form.isCompressingImage,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("merchant_image_url_input"),
                                label = {
                                    Text(if (isDataUrl) "Foto optimizada adjunta" else "URL de imagen (opcional)")
                                },
                                placeholder = { Text("https://...") },
                                singleLine = true,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Image,
                                        contentDescription = null
                                    )
                                },
                                shape = RoundedCornerShape(14.dp)
                            )

                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                enabled = !form.isCompressingImage && !form.isPublishing,
                                modifier = Modifier
                                    .height(54.dp)
                                    .testTag("upload_device_photo_button"),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) {
                                if (form.isCompressingImage) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.AddPhotoAlternate,
                                        contentDescription = "Subir foto desde dispositivo",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Subir foto", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }

                        if (form.imageUrl.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            ) {
                                PromoImageBanner(
                                    imageKeyOrUrl = form.imageUrl,
                                    fallbackCategory = form.category,
                                    contentDescription = "Vista previa de imagen promocional",
                                    modifier = Modifier.fillMaxSize()
                                )
                                IconButton(
                                    onClick = onClearImage,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(InkCharcoal.copy(alpha = 0.72f))
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Quitar imagen",
                                        tint = PureWhite,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = form.whatsappPhone,
                            onValueChange = onWhatsappChange,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("merchant_whatsapp_input"),
                            label = { Text("WhatsApp") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp)
                        )
                        OutlinedTextField(
                            value = form.address,
                            onValueChange = onAddressChange,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("merchant_address_input"),
                            label = { Text("Dirección") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp)
                        )
                    }

                    // Discount Percentage Picker
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Porcentaje de descuento",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = CoralSoftContainer
                            ) {
                                Text(
                                    text = "${form.discountPercent}% OFF",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CoralPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Slider(
                            value = form.discountPercent.toFloat(),
                            onValueChange = { onDiscountChange((it / 5f).roundToInt() * 5) },
                            valueRange = 5f..70f,
                            colors = SliderDefaults.colors(
                                thumbColor = CoralPrimary,
                                activeTrackColor = CoralPrimary
                            )
                        )
                    }

                    // Validity Hours Quick Chips
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Horas de vigencia",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(4, 8, 12, 24, 48).forEach { hours ->
                                val selected = form.validHours == hours
                                FilterChip(
                                    selected = selected,
                                    onClick = { onValidHoursChange(hours) },
                                    label = { Text("${hours}h") },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = InkCharcoal,
                                        selectedLabelColor = PureWhite
                                    )
                                )
                            }
                        }
                    }

                    if (form.errorMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ClosedRedSoft,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = form.errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = ClosedRed,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    ViruGradientButton(
                        onClick = onPublishPromo,
                        enabled = !form.isPublishing && !form.isCompressingImage,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("publish_promo_button")
                    ) {
                        if (form.isPublishing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = PureWhite,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Publicando...",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        } else {
                            Text(
                                text = "Publicar en Explorar",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }

        // Discrete initial sample loader when promociones collection is empty
        if (uiState.promos.isEmpty() && !uiState.isLoading) {
            item(key = "merchant_seed_samples") {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    TextButton(
                        onClick = onLoadSamplePromos,
                        enabled = !form.isSeedingSamples,
                        modifier = Modifier.testTag("load_sample_viru_promos_button")
                    ) {
                        if (form.isSeedingSamples) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            text = if (form.isSeedingSamples) {
                                "Cargando ejemplos..."
                            } else {
                                "Cargar promociones de ejemplo de Virú"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    accentColor: Color,
    accentBg: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CouponValidatorDialog(
    codeInput: String,
    activeCoupons: List<Coupon>,
    result: CouponRedeemResult?,
    onCodeChange: (String) -> Unit,
    onValidate: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("coupon_validator_dialog"),
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QrCodeScanner,
                            contentDescription = null,
                            tint = CoralPrimary
                        )
                        Text(
                            text = "Validar Cupón",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Cerrar validador"
                        )
                    }
                }

                // Visual Scanner Frame
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = InkCharcoal
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QrCodeScanner,
                            contentDescription = null,
                            tint = CoralPrimary,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = "Ingresa el código del cliente o selecciona uno activo",
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.85f)
                        )
                    }
                }

                OutlinedTextField(
                    value = codeInput,
                    onValueChange = onCodeChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("validator_code_input"),
                    label = { Text("Código de cupón (ej. VB-XXXX-XX)") },
                    textStyle = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                if (activeCoupons.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Cupones activos listos para probar:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            activeCoupons.take(4).forEach { coupon ->
                                SuggestionChip(
                                    onClick = { onValidate(coupon.code) },
                                    label = {
                                        Text(
                                            text = "${coupon.code} (${coupon.discountPercent}%)",
                                            fontFamily = JetBrainsMonoFamily,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                )
                            }
                        }
                    }
                }

                // Validation Feedback Banner
                when (result) {
                    is CouponRedeemResult.Success -> {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = EmeraldSoft,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldOpen
                                )
                                Column {
                                    Text(
                                        text = "¡Cupón ${result.coupon.code} canjeado!",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = OnEmeraldSoft
                                    )
                                    Text(
                                        text = "${result.coupon.businessName} · ${result.coupon.discountPercent}% OFF aplicado.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnEmeraldSoft
                                    )
                                }
                            }
                        }
                    }
                    is CouponRedeemResult.AlreadyRedeemed -> {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = AmberSoft,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = AmberHighlight
                                )
                                Text(
                                    text = "El cupón ${result.coupon.code} ya fue canjeado anteriormente.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkCharcoal
                                )
                            }
                        }
                    }
                    is CouponRedeemResult.NotFound -> {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ClosedRedSoft,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = ClosedRed
                                )
                                Text(
                                    text = "No encontramos un cupón con código ${result.code}.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ClosedRed
                                )
                            }
                        }
                    }
                    null -> Unit
                }

                ViruGradientButton(
                    onClick = { onValidate(null) },
                    enabled = codeInput.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("confirm_validate_coupon_btn")
                ) {
                    Text("Canjear en Caja", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
