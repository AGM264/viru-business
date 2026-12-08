package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.local.SeedData
import com.example.data.repository.LocationService
import com.example.data.repository.PromoRepository
import com.example.domain.model.BusinessPromo
import com.example.domain.model.Coupon
import com.example.domain.model.CouponRedeemResult
import com.example.domain.model.MerchantMetrics
import com.example.domain.model.PublishPromoInput
import com.example.ui.auth.authStateFlow
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

@OptIn(ExperimentalCoroutinesApi::class)
class FirestorePromoRepository(
    private val db: FirebaseFirestore,
    private val locationService: LocationService,
    private val auth: FirebaseAuth = Firebase.auth
) : PromoRepository {

    constructor(
        context: Context,
        locationService: LocationService
    ) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        locationService = locationService
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        check(!uid.isNullOrBlank()) { "Debes iniciar sesión con Google para continuar." }
        return uid
    }

    override fun observePromos(): Flow<List<BusinessPromo>> {
        val path = COLLECTION_PROMOCIONES
        val promosSnapshotFlow = db.collection(path)
            .whereEqualTo("activo", true)
            .snapshots()
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null) {
                    handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                }
                throw error
            }

        val uidFlow = auth.authStateFlow()
            .map { it?.uid.orEmpty() }
            .distinctUntilChanged()

        return combine(promosSnapshotFlow, uidFlow) { snapshot, uid ->
            snapshot.toObjects(
                FirestorePromocion::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
                .map { it.toDomain(uid) }
                .sortedByDescending { it.createdAtMillis }
        }
    }

    override fun observeCoupons(): Flow<List<Coupon>> = auth.authStateFlow()
        .map { it?.uid }
        .distinctUntilChanged()
        .flatMapLatest { uid ->
            if (uid.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                val path = COLLECTION_CUPONES
                db.collection(path)
                    .whereEqualTo("userId", uid)
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(
                            FirestoreCupon::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                            .map { it.toDomain() }
                            .sortedWith(
                                compareBy<Coupon> { it.isRedeemed }
                                    .thenByDescending { it.claimedAtMillis }
                            )
                    }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val exceptionToLog = firestoreError ?: (error as? Exception)
                        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                        }
                        throw error
                    }
            }
        }

    override fun observeMerchantMetrics(): Flow<MerchantMetrics> =
        observePromos().map { promos ->
            val currentUid = auth.currentUser?.uid.orEmpty()
            val owned = if (currentUid.isNotBlank()) {
                promos.filter { it.ownerId == currentUid }
            } else {
                emptyList()
            }
            val source = if (owned.isNotEmpty()) owned else promos
            MerchantMetrics(
                totalViews = source.sumOf { it.viewsCount },
                totalWhatsappClicks = source.sumOf { it.whatsappClicks },
                totalCouponsClaimed = source.sumOf { it.couponsClaimed },
                totalCouponsRedeemed = source.sumOf { it.couponsRedeemed },
                activePromosCount = source.size
            )
        }

    override suspend fun publishPromo(input: PublishPromoInput): Result<BusinessPromo> {
        var docPath = COLLECTION_PROMOCIONES
        return try {
            val uid = requireUserId()
            val cleanName = input.businessName.trim().take(100)
            val cleanTitle = input.offerTitle.trim().take(140)
            val cleanDesc = input.description.trim()
                .ifEmpty { "Promoción exclusiva publicada para clientes en Virú." }
                .take(500)
            val cleanImage = input.imageUrl.trim()
                .ifEmpty { input.category.defaultImageKey }
                .take(740_000)
            val cleanWhatsapp = input.whatsappPhone.trim().ifEmpty { "+51949101999" }.take(30)
            val cleanAddress = input.address.trim().ifEmpty { "Av. Virú, 320" }.take(160)

            require(cleanName.isNotEmpty()) { "Ingresa el nombre del negocio." }
            require(cleanTitle.isNotEmpty()) { "Ingresa el título de la oferta." }
            require(cleanWhatsapp.length >= 6) { "Ingresa un WhatsApp válido (mín. 6 caracteres)." }

            val (baseLat, baseLng) = locationService.currentCoordinates()
            val jitterLat = baseLat + Random.nextDouble(-0.003, 0.003)
            val jitterLng = baseLng + Random.nextDouble(-0.003, 0.003)
            val distance = locationService.estimateDistanceMeters(jitterLat, jitterLng)

            val docRef = db.collection(COLLECTION_PROMOCIONES).document()
            docPath = docRef.path

            val model = FirestorePromocion(
                id = docRef.id,
                ownerId = uid,
                negocio = cleanName,
                subcategoria = "${input.category.shortBadge} · Comercio de Virú",
                zona = "Virú Centro",
                categoria = input.category.name,
                titulo = cleanTitle,
                descripcion = cleanDesc,
                porcentajeDescuento = input.discountPercent.coerceIn(5, 90).toLong(),
                imagenUrl = cleanImage,
                whatsapp = cleanWhatsapp,
                direccion = cleanAddress,
                latitud = jitterLat,
                longitud = jitterLng,
                distanciaMetros = distance.toLong(),
                vigenciaHoras = input.validHours.coerceIn(1, 168).toLong(),
                vistas = 0L,
                clicsWhatsapp = 0L,
                cuponesReclamados = 0L,
                cuponesCanjeados = 0L,
                activo = true,
                abiertoAhora = true
            )

            docRef.set(model.toCreateMap()).await()
            Result.success(model.toDomain(uid))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun loadSampleViruPromos(): Result<Int> {
        var docPath = COLLECTION_PROMOCIONES
        return try {
            val uid = requireUserId()
            val samples = SeedData.initialPromos()
            val batch = db.batch()
            samples.forEach { sample ->
                val docRef = db.collection(COLLECTION_PROMOCIONES).document()
                docPath = docRef.path
                val model = FirestorePromocion(
                    id = docRef.id,
                    ownerId = uid,
                    negocio = sample.businessName,
                    subcategoria = sample.subcategory,
                    zona = sample.neighborhood,
                    categoria = sample.category.name,
                    titulo = sample.offerTitle,
                    descripcion = sample.description,
                    porcentajeDescuento = sample.discountPercent.toLong(),
                    imagenUrl = sample.imageKey,
                    whatsapp = sample.whatsappPhone,
                    direccion = sample.address,
                    latitud = sample.latitude,
                    longitud = sample.longitude,
                    distanciaMetros = sample.distanceMeters.toLong(),
                    vigenciaHoras = sample.validHours.toLong(),
                    vistas = sample.viewsCount.toLong(),
                    clicsWhatsapp = sample.whatsappClicks.toLong(),
                    cuponesReclamados = sample.couponsClaimed.toLong(),
                    cuponesCanjeados = sample.couponsRedeemed.toLong(),
                    activo = true,
                    abiertoAhora = sample.isOpenNow
                )
                batch.set(docRef, model.toCreateMap())
            }
            batch.commit().await()
            Result.success(samples.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun claimCoupon(promoId: String): Result<Coupon> {
        var docPath = COLLECTION_CUPONES
        return try {
            val uid = requireUserId()
            require(promoId.isNotBlank()) { "ID de promoción inválido" }

            val existing = db.collection(COLLECTION_CUPONES)
                .whereEqualTo("userId", uid)
                .whereEqualTo("promocionId", promoId)
                .whereEqualTo("estado", "activo")
                .limit(1)
                .get()
                .await()
                .toObjects(
                    FirestoreCupon::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                .firstOrNull()

            if (existing != null) {
                return Result.success(existing.toDomain())
            }

            val promoRef = db.collection(COLLECTION_PROMOCIONES).document(promoId)
            val promoSnap = promoRef.get().await()
            val promo = promoSnap.toObject(
                FirestorePromocion::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: throw IllegalStateException("La promoción ya no está disponible.")

            val code = generateUniqueCode()
            val couponRef = db.collection(COLLECTION_CUPONES).document()
            docPath = couponRef.path

            val cupon = FirestoreCupon(
                id = couponRef.id,
                userId = uid,
                promoOwnerId = promo.ownerId,
                codigoUnico = code,
                promocionId = promo.id,
                negocioNombre = promo.negocio,
                tituloOferta = promo.titulo,
                porcentajeDescuento = promo.porcentajeDescuento,
                categoria = promo.categoria,
                vigenciaHoras = promo.vigenciaHoras,
                qrPayload = "VIRUBUSINESS|$code|${promo.id}|${promo.porcentajeDescuento}OFF",
                estado = "activo"
            )

            couponRef.set(cupon.toCreateMap()).await()
            promoRef.update("cuponesReclamados", FieldValue.increment(1L)).await()

            Result.success(cupon.toDomain())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun redeemCouponByCode(rawCode: String): Result<CouponRedeemResult> {
        var docPath = COLLECTION_CUPONES
        return try {
            val uid = requireUserId()
            val normalized = rawCode.trim().uppercase()
            if (normalized.isEmpty()) return Result.success(CouponRedeemResult.NotFound(""))

            val extractedCode = if (normalized.startsWith("VIRUBUSINESS|") || normalized.startsWith("BARRIOPROMO|")) {
                normalized.split("|").getOrNull(1) ?: normalized
            } else {
                normalized
            }

            val matchByOwner = db.collection(COLLECTION_CUPONES)
                .whereEqualTo("promoOwnerId", uid)
                .whereEqualTo("codigoUnico", extractedCode)
                .limit(1)
                .get()
                .await()
                .toObjects(
                    FirestoreCupon::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                .firstOrNull()

            val match = matchByOwner ?: db.collection(COLLECTION_CUPONES)
                .whereEqualTo("userId", uid)
                .whereEqualTo("codigoUnico", extractedCode)
                .limit(1)
                .get()
                .await()
                .toObjects(
                    FirestoreCupon::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                .firstOrNull()

            if (match == null) {
                return Result.success(CouponRedeemResult.NotFound(extractedCode))
            }

            if (match.estado == "canjeado") {
                return Result.success(CouponRedeemResult.AlreadyRedeemed(match.toDomain()))
            }

            val couponRef = db.collection(COLLECTION_CUPONES).document(match.id)
            docPath = couponRef.path
            couponRef.update(
                mapOf(
                    "estado" to "canjeado",
                    "fechaCanje" to FieldValue.serverTimestamp()
                )
            ).await()

            val promoRef = db.collection(COLLECTION_PROMOCIONES).document(match.promocionId)
            promoRef.update("cuponesCanjeados", FieldValue.increment(1L)).await()

            Result.success(
                CouponRedeemResult.Success(
                    match.toDomain().copy(
                        isRedeemed = true,
                        redeemedAtMillis = System.currentTimeMillis()
                    )
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun trackPromoView(promoId: String): Result<Unit> {
        if (auth.currentUser == null) return Result.success(Unit)
        val docPath = "$COLLECTION_PROMOCIONES/$promoId"
        return try {
            require(promoId.isNotBlank())
            db.collection(COLLECTION_PROMOCIONES)
                .document(promoId)
                .update("vistas", FieldValue.increment(1L))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun trackWhatsappClick(promoId: String): Result<Unit> {
        if (auth.currentUser == null) return Result.success(Unit)
        val docPath = "$COLLECTION_PROMOCIONES/$promoId"
        return try {
            require(promoId.isNotBlank())
            db.collection(COLLECTION_PROMOCIONES)
                .document(promoId)
                .update("clicsWhatsapp", FieldValue.increment(1L))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    private fun generateUniqueCode(): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val part1 = (1..4).map { alphabet[Random.nextInt(alphabet.length)] }.joinToString("")
        val part2 = (1..2).map { alphabet[Random.nextInt(alphabet.length)] }.joinToString("")
        return "VB-$part1-$part2"
    }

    private companion object {
        const val COLLECTION_PROMOCIONES = "promociones"
        const val COLLECTION_CUPONES = "cupones"
    }
}
