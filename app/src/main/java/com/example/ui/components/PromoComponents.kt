package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.LocalBar
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.model.BusinessPromo
import com.example.domain.model.Coupon
import com.example.domain.model.PromoCategory
import com.example.ui.utils.decodeDataUrlBitmap
import com.example.ui.theme.BarViolet
import com.example.ui.theme.BarVioletBg
import com.example.ui.theme.ClosedRed
import com.example.ui.theme.ClosedRedSoft
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldOpen
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.FoodOrange
import com.example.ui.theme.FoodOrangeBg
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LogoMagenta
import com.example.ui.theme.LogoOrange
import com.example.ui.theme.MapsBlue
import com.example.ui.theme.OnEmeraldSoft
import com.example.ui.theme.PharmacyTeal
import com.example.ui.theme.PharmacyTealBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StoreBlue
import com.example.ui.theme.StoreBlueBg
import com.example.ui.theme.WhatsappGreen
import java.util.concurrent.TimeUnit

data class CategoryVisuals(
    val icon: ImageVector,
    val badgeBg: Color,
    val badgeText: Color
)

fun PromoCategory.visuals(): CategoryVisuals = when (this) {
    PromoCategory.FARMACIA -> CategoryVisuals(Icons.Rounded.LocalPharmacy, PharmacyTealBg, PharmacyTeal)
    PromoCategory.BAR_DISCOTECA -> CategoryVisuals(Icons.Rounded.LocalBar, BarVioletBg, BarViolet)
    PromoCategory.COMIDA -> CategoryVisuals(Icons.Rounded.Restaurant, FoodOrangeBg, FoodOrange)
    PromoCategory.TIENDA -> CategoryVisuals(Icons.Rounded.Storefront, StoreBlueBg, StoreBlue)
}

fun promoDrawableRes(imageKey: String): Int = when (imageKey) {
    "ceviche" -> R.drawable.img_promo_ceviche
    "comida" -> R.drawable.img_promo_comida
    "bar" -> R.drawable.img_promo_bar
    "farmacia" -> R.drawable.img_promo_farmacia
    else -> R.drawable.img_promo_tienda
}

@Composable
fun PromoImageBanner(
    imageKeyOrUrl: String,
    fallbackCategory: PromoCategory,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val fallbackRes = promoDrawableRes(fallbackCategory.defaultImageKey)
    val trimmed = imageKeyOrUrl.trim()

    when {
        trimmed.startsWith("data:image", ignoreCase = true) -> {
            val bitmap = remember(trimmed) { decodeDataUrlBitmap(trimmed) }
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = contentDescription,
                    modifier = modifier,
                    contentScale = ContentScale.Crop
                )
            } else {
                Image(
                    painter = painterResource(id = fallbackRes),
                    contentDescription = contentDescription,
                    modifier = modifier,
                    contentScale = ContentScale.Crop
                )
            }
        }
        trimmed.startsWith("http://", ignoreCase = true) || trimmed.startsWith("https://", ignoreCase = true) -> {
            AsyncImage(
                model = trimmed,
                contentDescription = contentDescription,
                placeholder = painterResource(id = fallbackRes),
                error = painterResource(id = fallbackRes),
                modifier = modifier,
                contentScale = ContentScale.Crop
            )
        }
        else -> {
            Image(
                painter = painterResource(id = promoDrawableRes(trimmed.ifEmpty { fallbackCategory.defaultImageKey })),
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = ContentScale.Crop
            )
        }
    }
}

fun formatDistance(meters: Int): String =
    if (meters < 1000) "$meters m" else String.format("%.1f km", meters / 1000f)

fun formatRemainingHours(expiresAtMillis: Long): String {
    val diff = (expiresAtMillis - System.currentTimeMillis()).coerceAtLeast(0L)
    val hours = TimeUnit.MILLISECONDS.toHours(diff)
    return when {
        hours >= 24 -> "Vigente ${hours / 24}d"
        hours >= 1 -> "Vigente ${hours}h"
        else -> "Últimos min"
    }
}

@Composable
fun ViruGradientButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp),
    content: @Composable () -> Unit
) {
    val brush = if (enabled) {
        Brush.horizontalGradient(colors = listOf(LogoOrange, LogoMagenta))
    } else {
        Brush.horizontalGradient(
            colors = listOf(
                LogoOrange.copy(alpha = 0.4f),
                LogoMagenta.copy(alpha = 0.4f)
            )
        )
    }

    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(brush),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            contentColor = PureWhite,
            disabledContentColor = PureWhite.copy(alpha = 0.7f)
        ),
        contentPadding = contentPadding
    ) {
        content()
    }
}

@Composable
fun CategoryBadge(
    category: PromoCategory,
    modifier: Modifier = Modifier
) {
    val vis = category.visuals()
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = vis.badgeBg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = vis.icon,
                contentDescription = null,
                tint = vis.badgeText,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = category.shortBadge,
                style = MaterialTheme.typography.labelSmall,
                color = vis.badgeText
            )
        }
    }
}

@Composable
fun PromoFeedCard(
    promo: BusinessPromo,
    isAlreadyClaimed: Boolean,
    onClaimCoupon: () -> Unit,
    onWhatsappClick: () -> Unit,
    onDirectionsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.985f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 400f),
        label = "card_press_scale"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .testTag("promo_card_${promo.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column {
            // Photo Header with Gradient Scrim, Discount Pill, Distance & Open Status
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
            ) {
                PromoImageBanner(
                    imageKeyOrUrl = promo.imageKey,
                    fallbackCategory = promo.category,
                    contentDescription = "Foto de ${promo.businessName}",
                    modifier = Modifier.fillMaxSize()
                )

                // Subtle bottom & top scrim for legibility
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.28f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.55f)
                                )
                            )
                        )
                )

                // Top Row: Discount Pill + Open/Closed Status
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CoralPrimary,
                        shadowElevation = 4.dp
                    ) {
                        Text(
                            text = "-${promo.discountPercent}% OFF",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (promo.isOpenNow) EmeraldSoft else ClosedRedSoft
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (promo.isOpenNow) EmeraldOpen else ClosedRed)
                            )
                            Text(
                                text = if (promo.isOpenNow) "Abierto ahora" else "Cerrado",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (promo.isOpenNow) OnEmeraldSoft else ClosedRed
                            )
                        }
                    }
                }

                // Bottom Overlay: Category Badge + Distance Pill
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CategoryBadge(category = promo.category)

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = InkCharcoal.copy(alpha = 0.84f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = CoralPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = formatDistance(promo.distanceMeters),
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite
                            )
                        }
                    }
                }
            }

            // Card Content Body
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = promo.businessName,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${promo.subcategory} · ${promo.neighborhood}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Validity pill
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccessTime,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = formatRemainingHours(promo.expiresAtMillis),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Text(
                    text = promo.offerTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = promo.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                // Primary CTA: Obtener Cupón / Ver mi Cupón
                if (isAlreadyClaimed) {
                    Button(
                        onClick = onClaimCoupon,
                        interactionSource = interactionSource,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("claim_coupon_btn_${promo.id}"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = PureWhite
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QrCode2,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Ver mi Cupón QR",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                } else {
                    ViruGradientButton(
                        onClick = onClaimCoupon,
                        interactionSource = interactionSource,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("claim_coupon_btn_${promo.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ConfirmationNumber,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Obtener Cupón",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                // Quick Secondary Actions: WhatsApp & Cómo llegar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onWhatsappClick,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("whatsapp_btn_${promo.id}"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, WhatsappGreen.copy(alpha = 0.45f)),
                        contentPadding = PaddingValues(horizontal = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Chat,
                            contentDescription = null,
                            tint = WhatsappGreen,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "WhatsApp",
                            style = MaterialTheme.typography.labelMedium,
                            color = WhatsappGreen
                        )
                    }

                    OutlinedButton(
                        onClick = onDirectionsClick,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("directions_btn_${promo.id}"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MapsBlue.copy(alpha = 0.4f)),
                        contentPadding = PaddingValues(horizontal = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Directions,
                            contentDescription = null,
                            tint = MapsBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Cómo llegar",
                            style = MaterialTheme.typography.labelMedium,
                            color = MapsBlue
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CouponQrDialog(
    coupon: Coupon,
    onDismiss: () -> Unit,
    onCopyCode: (String) -> Unit
) {
    val context = LocalContext.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("coupon_qr_modal"),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CategoryBadge(category = coupon.category)

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("close_qr_modal_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Cerrar modal de cupón"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = coupon.businessName,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = coupon.offerTitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                QrCodeView(
                    payload = coupon.qrPayload,
                    size = 200.dp,
                    contentDescription = "Código QR del cupón ${coupon.code}"
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Alphanumeric Code Box
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Código Virú Business", coupon.code))
                            onCopyCode(coupon.code)
                        }
                        .testTag("copy_coupon_code_button"),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "CÓDIGO PARA CAJA",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = coupon.code,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copiar código",
                            tint = CoralPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = if (coupon.isRedeemed) MaterialTheme.colorScheme.onSurfaceVariant else EmeraldOpen,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (coupon.isRedeemed) {
                            "Este cupón ya fue canjeado en caja."
                        } else {
                            "Muestra este QR o el código al pagar. Guardado en Mis Cupones."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = InkCharcoal, contentColor = PureWhite)
                ) {
                    Text("Listo", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
