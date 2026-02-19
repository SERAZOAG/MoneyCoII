package com.ucenm.conversordivisas

data class Conversion(
    val id: Long,
    val fromCode: String,
    val toCode: String,
    val amount: Double,
    val result: Double,
    val date: String,
    var isFavorite: Boolean = false
)
