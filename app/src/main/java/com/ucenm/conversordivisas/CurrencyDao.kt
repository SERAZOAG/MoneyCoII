package com.ucenm.conversordivisas

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// DAO (Objeto de acceso a datos) para interactuar con la base de datos de divisas.
class CurrencyDao(context: Context) {

    // Instancia de DatabaseHelper para administrar la base de datos.
    private val dbHelper = DatabaseHelper(context)

    // Obtiene la tasa de cambio entre dos monedas de la base de datos.
    fun getRate(fromCode: String, toCode: String): Double? {
        val db = dbHelper.readableDatabase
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
        if (cursor.moveToFirst()) {
            rate = cursor.getDouble(cursor.getColumnIndexOrThrow("rate"))
        }
        cursor.close()
        db.close()
        return rate
    }

    // Guarda una nueva conversión en la base de datos.
    fun saveConversion(fromCode: String, toCode: String, amount: Double, result: Double) {
        val db = dbHelper.writableDatabase
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val currentDate = sdf.format(Date())

        val values = ContentValues().apply {
            put("from_code", fromCode)
            put("to_code", toCode)
            put("amount", amount)
            put("result", result)
            put("date", currentDate)
        }
        db.insert("conversions", null, values)
        db.close()
    }

    // Obtiene todas las conversiones de la base de datos, ordenadas por fecha descendente.
    @SuppressLint("Range")
    fun getAllConversions(): List<Conversion> {
        val conversions = mutableListOf<Conversion>()
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM conversions ORDER BY date DESC", null)

        if (cursor.moveToFirst()) {
            do {
                val conversion = Conversion(
                    id = cursor.getLong(cursor.getColumnIndex("id")),
                    fromCode = cursor.getString(cursor.getColumnIndex("from_code")),
                    toCode = cursor.getString(cursor.getColumnIndex("to_code")),
                    amount = cursor.getDouble(cursor.getColumnIndex("amount")),
                    result = cursor.getDouble(cursor.getColumnIndex("result")),
                    date = cursor.getString(cursor.getColumnIndex("date")),
                    isFavorite = cursor.getInt(cursor.getColumnIndex("is_favorite")) == 1
                )
                conversions.add(conversion)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return conversions
    }

    // Agrega una nueva tasa de cambio a la base de datos.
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

    // Actualiza el estado de favorito de una conversión.
    fun updateConversionFavoriteStatus(conversionId: Long, isFavorite: Boolean) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("is_favorite", if (isFavorite) 1 else 0)
        }
        db.update("conversions", values, "id = ?", arrayOf(conversionId.toString()))
        db.close()
    }
}
