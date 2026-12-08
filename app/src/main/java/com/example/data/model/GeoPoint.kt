package com.example.data.model

import kotlinx.serialization.Serializable

@Serializable
data class GeoPoint(
    val latitude: Double,
    val longitude: Double,
    val elevationMeters: Double = 0.0
)
