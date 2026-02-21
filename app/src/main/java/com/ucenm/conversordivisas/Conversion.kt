package com.ucenm.conversordivisas

data class Conversion( //esta clase es el molde de las conversiones y nor sirve para mover toda
                       //la informacion ordenada en la app
    val id: Long, //este es el num de id unico en la base de datos
    val fromCode: String, //cod de la moneda que el usuario tiene ej: HNL, GTQ
    val toCode: String, //cod de la moneda a la que quiere llegar ej: "USD
    val amount: Double, //cantidad de dinero que el escribimos para convertir
    val result: Double, //resultado final que dio la cuenta Monto * Tasa
    val date: String, //El texto que guarda el dia y la hora en que se hizo el calculo
    var isFavorite: Boolean = false //interruptor para saber si el usuario marca esto como Fav (estrellita)
)
