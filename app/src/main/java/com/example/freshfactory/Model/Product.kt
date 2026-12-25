package com.example.freshfactory.Model

import androidx.annotation.DrawableRes
import com.example.freshfactory.CartScreen.CartItem

data class Product(
    val id: Int,
    val name: String,
    val category: String,
    val price: String,
    val rating: Double,
    @DrawableRes val imageRes: Int,
    val originalPrice: String? = null,
    val description: String? = null
)

fun Product.toCartItem(): CartItem {
    return CartItem(
        id = this.id,
        name = this.name,
        price = this.price,
        originalPrice = this.originalPrice ?: this.price,
        imageResId = this.imageRes,
        quantity = 1
    )
}
