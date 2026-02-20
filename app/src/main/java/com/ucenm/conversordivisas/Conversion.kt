package com.ucenm.conversordivisas

// Define una clase de datos para representar una conversión de moneda.
data class Conversion(
    // ID único para la conversión.
    val id: Long,
    // Código de la moneda de origen (por ejemplo, "USD").
    val fromCode: String,
    // Código de la moneda de destino (por ejemplo, "EUR").
    val toCode: String,
    // La cantidad que se convierte.
    val amount: Double,
    // El resultado de la conversión.
    val result: Double,
    // La fecha en que se realizó la conversión.
    val date: String,
    // Un indicador de si la conversión está marcada como favorita.
    var isFavorite: Boolean = false
)
