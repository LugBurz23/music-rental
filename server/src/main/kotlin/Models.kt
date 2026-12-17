package com.example

import kotlinx.serialization.Serializable

@Serializable
data class Instrument(
    val id: Int,
    val name: String,
    val category: String,
    val pricePerDay: Double,
    val available: Boolean = true
)

@Serializable
data class CreateInstrumentRequest(
    val name: String,
    val category: String,
    val pricePerDay: Double
)

@Serializable
data class Rental(
    val id: Int,
    val instrumentId: Int,
    val customerName: String,
    val days: Int,
    val totalPrice: Double,
    val active: Boolean = true
)

@Serializable
data class CreateRentalRequest(
    val instrumentId: Int,
    val customerName: String,
    val days: Int
)

@Serializable
data class ErrorResponse(
    val message: String
)