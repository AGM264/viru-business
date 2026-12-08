package com.example.data.repository

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Modular geolocation contract ready to be backed by Google Maps / FusedLocationProviderClient
 * in future releases without altering ViewModels or UI components.
 */
interface LocationService {
    fun currentNeighborhoodLabel(): String
    fun currentCoordinates(): Pair<Double, Double>
    fun estimateDistanceMeters(targetLat: Double, targetLng: Double): Int
}

class SimulatedNeighborhoodLocationService : LocationService {
    // Reference point in Centro de Virú, La Libertad
    private val userLat = -8.4167
    private val userLng = -78.7500

    override fun currentNeighborhoodLabel(): String = "Virú · Comercios y ofertas locales"

    override fun currentCoordinates(): Pair<Double, Double> = userLat to userLng

    override fun estimateDistanceMeters(targetLat: Double, targetLng: Double): Int {
        val earthRadius = 6371000.0
        val dLat = Math.toRadians(targetLat - userLat)
        val dLng = Math.toRadians(targetLng - userLng)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(userLat)) * cos(Math.toRadians(targetLat)) *
            sin(dLng / 2) * sin(dLng / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return (earthRadius * c).roundToInt().coerceAtLeast(80)
    }
}
