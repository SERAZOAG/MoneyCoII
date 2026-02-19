package com.ucenm.conversordivisas

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CurrencyDao(context: Context) {

    private val dbHelper = DatabaseHelper(context)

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

    fun updateConversionFavoriteStatus(conversionId: Long, isFavorite: Boolean) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("is_favorite", if (isFavorite) 1 else 0)
        }
        db.update("conversions", values, "id = ?", arrayOf(conversionId.toString()))
        db.close()
    }
}
