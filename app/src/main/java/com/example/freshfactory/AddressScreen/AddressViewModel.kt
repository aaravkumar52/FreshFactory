package com.example.freshfactory.AddressScreen

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.freshfactory.DataBase.AddressEntity
import com.example.freshfactory.DataBase.AppDatabase
import com.example.freshfactory.Network.AddressNetworkDto
import com.example.freshfactory.Network.NetworkClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AddressViewModel(application: Application) : AndroidViewModel(application) {
    private val addressDao = AppDatabase.getDatabase(application).addressDao

    val addresses: StateFlow<List<AddressEntity>> = addressDao.getAllAddresses().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val defaultAddress: StateFlow<AddressEntity?> = addressDao.getDefaultAddress().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    init {
        seedInitialMockAddressIfEmpty()
        syncAddressesWithBackend()
    }

    private fun seedInitialMockAddressIfEmpty() {
        viewModelScope.launch(Dispatchers.IO) {
            val existing = addressDao.getAllAddresses().firstOrNull()
            if (existing.isNullOrEmpty()) {
                val initialAddress = AddressEntity(
                    id = 1,
                    name = "John Doe",
                    phoneNumber = "+91 9876543210",
                    addressLine = "123 Green Avenue, Flat 4B",
                    city = "City",
                    pincode = "110001",
                    addressType = "Home",
                    isDefault = true
                )
                addressDao.insertAddress(initialAddress)
            }
        }
    }

    private fun syncAddressesWithBackend() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val remoteAddresses = NetworkClient.apiService.getAddresses()
                if (remoteAddresses.isNotEmpty()) {
                    remoteAddresses.forEach { dto ->
                        val localAddress = AddressEntity(
                            id = dto.id,
                            name = dto.name,
                            phoneNumber = dto.phoneNumber,
                            addressLine = dto.addressLine,
                            city = dto.city,
                            pincode = dto.pincode,
                            addressType = dto.addressType,
                            isDefault = dto.isDefault
                        )
                        addressDao.insertAddress(localAddress)
                    }
                }
            } catch (e: Exception) {
                Log.e("AddressViewModel", "Failed to sync addresses from backend API: ${e.message}")
            }
        }
    }

    fun saveAddress(address: AddressEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            // 1. Save locally to Room DB immediately for instant UI update
            val addressToSave = if (address.isDefault || addresses.value.isEmpty()) {
                addressDao.resetDefaultAddresses()
                address.copy(isDefault = true)
            } else {
                address
            }
            addressDao.insertAddress(addressToSave)

            // 2. Sync to backend API
            try {
                val networkDto = AddressNetworkDto(
                    id = addressToSave.id,
                    name = addressToSave.name,
                    phoneNumber = addressToSave.phoneNumber,
                    addressLine = addressToSave.addressLine,
                    city = addressToSave.city,
                    pincode = addressToSave.pincode,
                    addressType = addressToSave.addressType,
                    isDefault = addressToSave.isDefault
                )
                val savedDto = NetworkClient.apiService.saveAddress(networkDto)
                val updatedLocal = AddressEntity(
                    id = savedDto.id,
                    name = savedDto.name,
                    phoneNumber = savedDto.phoneNumber,
                    addressLine = savedDto.addressLine,
                    city = savedDto.city,
                    pincode = savedDto.pincode,
                    addressType = savedDto.addressType,
                    isDefault = savedDto.isDefault
                )
                addressDao.insertAddress(updatedLocal)
            } catch (e: Exception) {
                Log.e("AddressViewModel", "Failed to save address to backend server: ${e.message}")
            }
        }
    }

    fun setDefaultAddress(addressId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            addressDao.setDefaultAddress(addressId)
            val current = addresses.value.find { it.id == addressId }
            if (current != null) {
                saveAddress(current.copy(isDefault = true))
            }
        }
    }

    fun deleteAddress(address: AddressEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            // 1. Delete locally from Room DB
            addressDao.deleteAddress(address)

            // 2. Sync deletion to backend API
            try {
                NetworkClient.apiService.deleteAddress(address.id)
            } catch (e: Exception) {
                Log.e("AddressViewModel", "Failed to delete address on backend server: ${e.message}")
            }
        }
    }
}
