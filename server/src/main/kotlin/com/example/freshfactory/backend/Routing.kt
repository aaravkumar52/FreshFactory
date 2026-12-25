package com.example.freshfactory.backend

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

object MockDataRepository {
    val products = listOf(
        ProductDto("1", "Fresh Cow Milk 1L", "Milk", 60.0, 4.8f, "milk_bottle"),
        ProductDto("2", "Fresh Curd 500g", "Curd", 45.0, 4.7f, "curd_pack"),
        ProductDto("3", "Fresh Paneer 200g", "Paneer", 90.0, 4.9f, "paneer_pack"),
        ProductDto("4", "Pure Cow Ghee 500ml", "Ghee", 320.0, 5.0f, "ghee_jar"),
        ProductDto("5", "Fresh Butter 200g", "Butter", 110.0, 4.6f, "butter_pack"),
        ProductDto("6", "Buffalo Milk 1L", "Milk", 70.0, 4.9f, "buffalo_milk")
    )

    val addresses = ConcurrentHashMap<Int, AddressDto>().apply {
        put(1, AddressDto(1, "John Doe", "+91 9876543210", "123 Green Avenue, Flat 4B", "City", "110001", "Home", true))
        put(2, AddressDto(2, "John Doe", "+91 9876543210", "Tech Park Tower 2, Sector 5", "City", "110002", "Work", false))
    }

    val orders = ConcurrentHashMap<String, OrderResponseDto>().apply {
        val now = System.currentTimeMillis()
        put("ORD-98422", OrderResponseDto("ORD-98422", "25 Oct 2024, 07:15 AM", 240.0, "Out for Delivery", "123 Green Avenue, Flat 4B, City", "Cash on Delivery", 2, "1x Cow Ghee 500ml, 1x Buffalo Milk 1L", now - 100000))
        put("ORD-98421", OrderResponseDto("ORD-98421", "24 Oct 2024, 08:30 AM", 180.0, "Delivered", "123 Green Avenue, Flat 4B, City", "UPI / PhonePe", 3, "2x Fresh Cow Milk 1L, 1x Fresh Paneer 200g", now - 200000))
    }
}

fun Application.configureRouting() {
    routing {
        get("/") {
            call.respondText("🚀 FreshFactory Ktor Backend Server Running at http://localhost:8081")
        }

        route("/api/v1") {
            // Products Endpoints
            get("/products") {
                val category = call.request.queryParameters["category"]
                val filtered = if (category.isNullOrBlank() || category == "All") {
                    MockDataRepository.products
                } else {
                    MockDataRepository.products.filter { it.category.equals(category, ignoreCase = true) }
                }
                call.respond(filtered)
            }

            // Addresses Endpoints
            get("/addresses") {
                call.respond(MockDataRepository.addresses.values.sortedByDescending { it.isDefault })
            }

            post("/addresses") {
                val newAddress = call.receive<AddressDto>()
                val generatedId = if (newAddress.id == 0) (MockDataRepository.addresses.keys.maxOrNull() ?: 0) + 1 else newAddress.id
                val addressToSave = newAddress.copy(id = generatedId)

                if (addressToSave.isDefault || MockDataRepository.addresses.isEmpty()) {
                    MockDataRepository.addresses.forEach { (key, addr) ->
                        MockDataRepository.addresses[key] = addr.copy(isDefault = false)
                    }
                    MockDataRepository.addresses[generatedId] = addressToSave.copy(isDefault = true)
                } else {
                    MockDataRepository.addresses[generatedId] = addressToSave
                }
                call.respond(HttpStatusCode.Created, MockDataRepository.addresses[generatedId]!!)
            }

            delete("/addresses/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                if (id != null && MockDataRepository.addresses.containsKey(id)) {
                    MockDataRepository.addresses.remove(id)
                    call.respond(HttpStatusCode.OK, mapOf("status" to "deleted", "id" to id.toString()))
                } else {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "Address not found"))
                }
            }

            // Orders Endpoints
            get("/orders") {
                call.respond(MockDataRepository.orders.values.sortedByDescending { it.timestamp })
            }

            post("/orders") {
                val request = call.receive<OrderRequestDto>()
                val orderId = "ORD-${(10000..99999).random()}"
                val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date())
                val timestamp = System.currentTimeMillis()

                val newOrder = OrderResponseDto(
                    id = orderId,
                    orderDate = dateStr,
                    totalAmount = request.totalAmount,
                    status = "Placed",
                    deliveryAddress = request.deliveryAddress,
                    paymentMethod = request.paymentMethod,
                    itemsCount = request.itemsCount,
                    itemsSummary = request.itemsSummary,
                    timestamp = timestamp
                )
                MockDataRepository.orders[orderId] = newOrder
                call.respond(HttpStatusCode.Created, newOrder)
            }

            put("/orders/{id}/cancel") {
                val id = call.parameters["id"]
                val existing = id?.let { MockDataRepository.orders[it] }
                if (existing != null) {
                    val updated = existing.copy(status = "Cancelled")
                    MockDataRepository.orders[id] = updated
                    call.respond(HttpStatusCode.OK, updated)
                } else {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "Order not found"))
                }
            }
        }
    }
}
