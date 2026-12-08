package com.example.data.firebase

import androidx.annotation.Keep
import com.example.domain.model.BusinessPromo
import com.example.domain.model.Coupon
import com.example.domain.model.PromoCategory
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties

@Keep
@IgnoreExtraProperties
data class FirestorePromocion(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val negocio: String = "",
    val subcategoria: String = "",
    val zona: String = "",
    val categoria: String = PromoCategory.TIENDA.name,
    val titulo: String = "",
    val descripcion: String = "",
    val porcentajeDescuento: Long = 0L,
    val imagenUrl: String = "tienda",
    val whatsapp: String = "",
    val direccion: String = "",
    val latitud: Double = -8.4167,
    val longitud: Double = -78.7500,
    val distanciaMetros: Long = 250L,
    val vigenciaHoras: Long = 12L,
    val vistas: Long = 0L,
    val clicsWhatsapp: Long = 0L,
    val cuponesReclamados: Long = 0L,
    val cuponesCanjeados: Long = 0L,
    val activo: Boolean = true,
    val abiertoAhora: Boolean = true,
    val fechaCreacion: Timestamp? = null
) {
    fun toDomain(currentUid: String): BusinessPromo {
        val createdMillis = fechaCreacion?.toDate()?.time ?: System.currentTimeMillis()
        val hours = vigenciaHoras.toInt().coerceIn(1, 168)
        return BusinessPromo(
            id = id,
            ownerId = ownerId,
            businessName = negocio,
            subcategory = subcategoria,
            neighborhood = zona,
            category = PromoCategory.fromString(categoria),
            offerTitle = titulo,
            description = descripcion,
            discountPercent = porcentajeDescuento.toInt().coerceIn(5, 90),
            validHours = hours,
            createdAtMillis = createdMillis,
            expiresAtMillis = createdMillis + hours * 3_600_000L,
            distanceMeters = distanciaMetros.toInt().coerceAtLeast(50),
            isOpenNow = abiertoAhora,
            address = direccion,
            latitude = latitud,
            longitude = longitud,
            whatsappPhone = whatsapp,
            imageKey = imagenUrl,
            viewsCount = vistas.toInt().coerceAtLeast(0),
            whatsappClicks = clicsWhatsapp.toInt().coerceAtLeast(0),
            couponsClaimed = cuponesReclamados.toInt().coerceAtLeast(0),
            couponsRedeemed = cuponesCanjeados.toInt().coerceAtLeast(0),
            isMerchantCreated = ownerId == currentUid
        )
    }

    fun toCreateMap(): Map<String, Any> = mapOf(
        "ownerId" to ownerId,
        "negocio" to negocio,
        "subcategoria" to subcategoria,
        "zona" to zona,
        "categoria" to categoria,
        "titulo" to titulo,
        "descripcion" to descripcion,
        "porcentajeDescuento" to porcentajeDescuento,
        "imagenUrl" to imagenUrl,
        "whatsapp" to whatsapp,
        "direccion" to direccion,
        "latitud" to latitud,
        "longitud" to longitud,
        "distanciaMetros" to distanciaMetros,
        "vigenciaHoras" to vigenciaHoras,
        "vistas" to vistas,
        "clicsWhatsapp" to clicsWhatsapp,
        "cuponesReclamados" to cuponesReclamados,
        "cuponesCanjeados" to cuponesCanjeados,
        "activo" to activo,
        "abiertoAhora" to abiertoAhora,
        "fechaCreacion" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class FirestoreCupon(
    @DocumentId val id: String = "",
    val userId: String = "",
    val promoOwnerId: String = "",
    val codigoUnico: String = "",
    val promocionId: String = "",
    val negocioNombre: String = "",
    val tituloOferta: String = "",
    val porcentajeDescuento: Long = 0L,
    val categoria: String = PromoCategory.TIENDA.name,
    val vigenciaHoras: Long = 12L,
    val qrPayload: String = "",
    val estado: String = "activo",
    val fechaReclamo: Timestamp? = null,
    val fechaCanje: Timestamp? = null
) {
    fun toDomain(): Coupon {
        val claimedMillis = fechaReclamo?.toDate()?.time ?: System.currentTimeMillis()
        val hours = vigenciaHoras.toInt().coerceIn(1, 168)
        return Coupon(
            id = id,
            promoId = promocionId,
            promoOwnerId = promoOwnerId,
            businessName = negocioNombre,
            offerTitle = tituloOferta,
            discountPercent = porcentajeDescuento.toInt().coerceIn(5, 90),
            category = PromoCategory.fromString(categoria),
            code = codigoUnico,
            qrPayload = qrPayload,
            claimedAtMillis = claimedMillis,
            expiresAtMillis = claimedMillis + hours * 3_600_000L,
            isRedeemed = estado == "canjeado",
            redeemedAtMillis = fechaCanje?.toDate()?.time
        )
    }

    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "promoOwnerId" to promoOwnerId,
        "codigoUnico" to codigoUnico,
        "promocionId" to promocionId,
        "negocioNombre" to negocioNombre,
        "tituloOferta" to tituloOferta,
        "porcentajeDescuento" to porcentajeDescuento,
        "categoria" to categoria,
        "vigenciaHoras" to vigenciaHoras,
        "qrPayload" to qrPayload,
        "estado" to "activo",
        "fechaReclamo" to FieldValue.serverTimestamp()
    )
}
