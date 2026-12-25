package com.example.freshfactory.DataBase

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "addresses")
data class AddressEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val phoneNumber: String,
    val addressLine: String,
    val city: String,
    val pincode: String,
    val addressType: String = "Home",
    val isDefault: Boolean = false
) {
    val fullAddress: String
        get() = "$addressLine, $city, $pincode"
}
