package com.example.freshfactory.OrdersScreen

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.freshfactory.DataBase.AppDatabase
import com.example.freshfactory.DataBase.OrderEntity
import com.example.freshfactory.Network.NetworkClient
import com.example.freshfactory.Network.OrderRequestNetworkDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface OrdersUiState {
    data object Loading : OrdersUiState
    data class Success(
        val orders: List<OrderEntity>,
        val selectedFilter: String? = null
    ) : OrdersUiState
}

class OrdersViewModel(application: Application) : AndroidViewModel(application) {
    private val orderDao = AppDatabase.getDatabase(application).orderDao

    private val _selectedFilter = MutableStateFlow<String?>(null)
    val selectedFilter: StateFlow<String?> = _selectedFilter.asStateFlow()

    val uiState: StateFlow<OrdersUiState> = combine(
        orderDao.getAllOrders(),
        _selectedFilter
    ) { orders, filter ->
        val filteredList = if (filter.isNullOrEmpty() || filter.equals("All", ignoreCase = true)) {
            orders
        } else {
            orders.filter { it.status.equals(filter, ignoreCase = true) }
        }
        OrdersUiState.Success(orders = filteredList, selectedFilter = filter)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = OrdersUiState.Loading
    )

    init {
        seedInitialMockOrdersIfEmpty()
        syncOrdersWithBackend()
    }

    private fun seedInitialMockOrdersIfEmpty() {
        viewModelScope.launch(Dispatchers.IO) {
            val existingOrders = orderDao.getAllOrders().firstOrNull()
            if (existingOrders.isNullOrEmpty()) {
                val now = System.currentTimeMillis()
                val mockOrders = listOf(
                    OrderEntity(
                        id = "ORD-98422",
                        orderDate = "25 Oct 2024, 07:15 AM",
                        totalAmount = 240.0,
                        status = "Out for Delivery",
                        deliveryAddress = "123 Green Avenue, Flat 4B, City",
                        paymentMethod = "Cash on Delivery",
                        itemsCount = 2,
                        itemsSummary = "1x Cow Ghee 500ml, 1x Buffalo Milk 1L",
                        timestamp = now - 100000
                    ),
                    OrderEntity(
                        id = "ORD-98421",
                        orderDate = "24 Oct 2024, 08:30 AM",
                        totalAmount = 180.0,
                        status = "Delivered",
                        deliveryAddress = "123 Green Avenue, Flat 4B, City",
                        paymentMethod = "UPI / PhonePe",
                        itemsCount = 3,
                        itemsSummary = "2x Fresh Cow Milk 1L, 1x Fresh Paneer 200g",
                        timestamp = now - 200000
                    )
                )
                orderDao.insertOrders(mockOrders)
            }
        }
    }

    private fun syncOrdersWithBackend() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val remoteOrders = NetworkClient.apiService.getOrders()
                if (remoteOrders.isNotEmpty()) {
                    val localOrders = remoteOrders.map { dto ->
                        OrderEntity(
                            id = dto.id,
                            orderDate = dto.orderDate,
                            totalAmount = dto.totalAmount,
                            status = dto.status,
                            deliveryAddress = dto.deliveryAddress,
                            paymentMethod = dto.paymentMethod,
                            itemsCount = dto.itemsCount,
                            itemsSummary = dto.itemsSummary,
                            timestamp = dto.timestamp
                        )
                    }
                    orderDao.insertOrders(localOrders)
                }
            } catch (e: Exception) {
                Log.e("OrdersViewModel", "Failed to sync orders from backend API: ${e.message}")
            }
        }
    }

    fun setFilter(filter: String?) {
        _selectedFilter.value = filter
    }

    fun placeOrder(order: OrderEntity) {
        _selectedFilter.value = null // Reset filter to "All" so the newly placed order is immediately visible
        viewModelScope.launch(Dispatchers.IO) {
            // 1. Save locally to Room DB immediately for instant UI responsiveness
            orderDao.insertOrder(order)

            // 2. Post to backend API
            try {
                val requestDto = OrderRequestNetworkDto(
                    itemsSummary = order.itemsSummary,
                    itemsCount = order.itemsCount,
                    totalAmount = order.totalAmount,
                    deliveryAddress = order.deliveryAddress,
                    paymentMethod = order.paymentMethod
                )
                val responseDto = NetworkClient.apiService.placeOrder(requestDto)
                val serverOrder = OrderEntity(
                    id = responseDto.id,
                    orderDate = responseDto.orderDate,
                    totalAmount = responseDto.totalAmount,
                    status = responseDto.status,
                    deliveryAddress = responseDto.deliveryAddress,
                    paymentMethod = responseDto.paymentMethod,
                    itemsCount = responseDto.itemsCount,
                    itemsSummary = responseDto.itemsSummary,
                    timestamp = responseDto.timestamp
                )
                orderDao.insertOrder(serverOrder)
            } catch (e: Exception) {
                Log.e("OrdersViewModel", "Failed to post order to backend server: ${e.message}")
            }
        }
    }

    fun cancelOrder(orderId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            // 1. Update Room DB locally
            orderDao.updateOrderStatus(orderId, "Cancelled")

            // 2. Post cancellation to backend API
            try {
                NetworkClient.apiService.cancelOrder(orderId)
            } catch (e: Exception) {
                Log.e("OrdersViewModel", "Failed to cancel order on backend server: ${e.message}")
            }
        }
    }

    fun reorder(order: OrderEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val newOrderId = "ORD-${System.currentTimeMillis().toString().takeLast(5)}"
            val newOrder = order.copy(
                id = newOrderId,
                orderDate = "Just now",
                status = "Placed",
                timestamp = System.currentTimeMillis()
            )
            placeOrder(newOrder)
        }
    }
}
