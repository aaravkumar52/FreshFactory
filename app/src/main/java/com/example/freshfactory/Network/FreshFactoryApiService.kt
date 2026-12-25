package com.example.freshfactory.Network

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface FreshFactoryApiService {

    @GET("products")
    suspend fun getProducts(
        @Query("category") category: String? = null
    ): List<ProductNetworkDto>

    @GET("addresses")
    suspend fun getAddresses(): List<AddressNetworkDto>

    @POST("addresses")
    suspend fun saveAddress(
        @Body address: AddressNetworkDto
    ): AddressNetworkDto

    @DELETE("addresses/{id}")
    suspend fun deleteAddress(
        @Path("id") id: Int
    )

    @GET("orders")
    suspend fun getOrders(): List<OrderResponseNetworkDto>

    @POST("orders")
    suspend fun placeOrder(
        @Body request: OrderRequestNetworkDto
    ): OrderResponseNetworkDto

    @PUT("orders/{id}/cancel")
    suspend fun cancelOrder(
        @Path("id") id: String
    ): OrderResponseNetworkDto
}
