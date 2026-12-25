package com.example.freshfactory.backend

import kotlinx.serialization.Serializable

@Serializable
data class ProductDto(
    val id: String,
    val name: String,
    val category: String,
    val price: Double,
    val rating: Float,
    val imageResUrl: String
)

@Serializable
data class AddressDto(
    val id: Int = 0,
    val name: String,
    val phoneNumber: String,
    val addressLine: String,
    val city: String,
    val pincode: String,
    val addressType: String = "Home",
    val isDefault: Boolean = false
)

@Serializable
data class OrderRequestDto(
    val itemsSummary: String,
    val itemsCount: Int,
    val totalAmount: Double,
    val deliveryAddress: String,
    val paymentMethod: String
)

@Serializable
data class OrderResponseDto(
    val id: String,
    val orderDate: String,
    val totalAmount: Double,
    val status: String,
    val deliveryAddress: String,
    val paymentMethod: String,
    val itemsCount: Int,
    val itemsSummary: String,
    val timestamp: Long
)
