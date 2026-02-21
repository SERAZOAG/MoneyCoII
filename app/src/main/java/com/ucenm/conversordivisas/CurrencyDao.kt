package com.ucenm.conversordivisas

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

//↓↓ el DAO (objeto de acceso de datos) funciona como admin de la BD
     //aqui se escriben las funciones para para meter, sacar o cambiar info.
class CurrencyDao(context: Context) {

    private val dbHelper = DatabaseHelper(context)//conectamos con el DataBaseHelper para poder
                                                  //poder usar la base de datos


     //↓↓Busca cuánto vale una moneda comparada con otra (la tasa de cambio).
         // Ejemplo: a cuanto esta el Quetzal frente al dolar?

    fun getRate(fromCode: String, toCode: String): Double? {
        val db = dbHelper.readableDatabase // Abrimos la base de datos solo para leer
        val cursor = db.query(
            "rates",
            arrayOf("rate"),
            "from_code = ? AND to_code = ?",
            arrayOf(fromCode, toCode),
            null,
            null,
            null
        )

        var rate: Double? = null
        // Si encontró el dato lo guarda en la variable 'rate'
        if (cursor.moveToFirst()) {
            rate = cursor.getDouble(cursor.getColumnIndexOrThrow("rate"))
        }
        cursor.close()
        db.close()
        return rate
    }

    //↓↓ Guarda un registro de la conversion que acaba de hacer el usuario
    fun saveConversion(fromCode: String, toCode: String, amount: Double, result: Double) {
        val db = dbHelper.writableDatabase

        //↓↓// Creamos un formato de fecha y hora actual ej: 2026-02-21 14:30:00
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val currentDate = sdf.format(Date())

        /// Preparamos el "paquete" de datos para insertar en la tabla
        val values = ContentValues().apply {
            put("from_code", fromCode)
            put("to_code", toCode)
            put("amount", amount)
            put("result", result)
            put("date", currentDate)
        }
        db.insert("conversions", null, values) //Metemos los datos en la tabla 'conversions'
        db.close()
    }

    // ↓↓  Trae toda la lista de conversiones guardadas para mostrar en el historial.
           //Las ordena desde la mas reciente a la mas vieja.
    @SuppressLint("Range")
    fun getAllConversions(): List<Conversion> {
        val conversions = mutableListOf<Conversion>()
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM conversions ORDER BY date DESC", null)

        if (cursor.moveToFirst()) {
            do {
                //Por cada fila que encuentre en la base de datos, crea un objeto 'Conversion'
                val conversion = Conversion(
                    id = cursor.getLong(cursor.getColumnIndex("id")),
                    fromCode = cursor.getString(cursor.getColumnIndex("from_code")),
                    toCode = cursor.getString(cursor.getColumnIndex("to_code")),
                    amount = cursor.getDouble(cursor.getColumnIndex("amount")),
                    result = cursor.getDouble(cursor.getColumnIndex("result")),
                    date = cursor.getString(cursor.getColumnIndex("date")),
                    //// En SQLite no existe "true/false", usamos 1 para favorito y 0 para no
                    isFavorite = cursor.getInt(cursor.getColumnIndex("is_favorite")) == 1
                )
                conversions.add(conversion)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return conversions
    }
    //↓↓ Permite agregar una nueva tasa de cambio manualmente
    fun addRate(fromCode: String, toCode: String, rate: Double) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("from_code", fromCode)
            put("to_code", toCode)
            put("rate", rate)
        }
        db.insert("rates", null, values)
        db.close()
    }

    //↓↓ Sirve para marcar o desmarcar una conversion como favorita
    fun updateConversionFavoriteStatus(conversionId: Long, isFavorite: Boolean) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("is_favorite", if (isFavorite) 1 else 0)
        }
        //Busca el ID especifico y actualiza solo ese registro
        db.update("conversions", values, "id = ?", arrayOf(conversionId.toString()))
        db.close()
    }
}
