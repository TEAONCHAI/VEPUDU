package com.example.data.model

data class PlacePrediction(
    val placeId: String,
    val primaryText: String,
    val secondaryText: String,
    val fullText: String
)

data class GeocodedLocation(
    val formattedAddress: String,
    val street: String,
    val city: String,
    val state: String,
    val postalCode: String,
    val latitude: Double,
    val longitude: Double
)
