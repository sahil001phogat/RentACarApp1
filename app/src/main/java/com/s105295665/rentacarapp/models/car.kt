package com.s105295665.rentacarapp.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Car(
    val id: Int,
    val name: String,
    val model: String,
    val year: Int,
    val rating: Float,
    val kilometers: Int,
    val dailyCost: Int,
    val imageResourceId: Int,
    var isRented: Boolean = false,
    var isFavorite: Boolean = false
) : Parcelable
