package com.example.freshfactory.Network

import kotlinx.serialization.Serializable

@Serializable
data class ProductNetworkDto(
    val id: String,
    val name: String,
    val category: String,
    val price: Double,
    val rating: Float,
    val imageResUrl: String
)

@Serializable
data class AddressNetworkDto(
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
data class OrderRequestNetworkDto(
    val itemsSummary: String,
    val itemsCount: Int,
    val totalAmount: Double,
    val deliveryAddress: String,
    val paymentMethod: String
)

@Serializable
data class OrderResponseNetworkDto(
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
