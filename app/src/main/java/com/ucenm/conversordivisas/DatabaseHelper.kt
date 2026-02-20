package com.ucenm.conversordivisas

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

// Ayudante para crear y administrar la base de datos de la aplicación.
class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        // El nombre del archivo de la base de datos.
        private const val DATABASE_NAME = "currency_converter.db"
        // La versión de la base de datos. Incrementar para activar onUpgrade.
        private const val DATABASE_VERSION = 2

        // Tabla de tasas: almacena las tasas de cambio.
        private const val TABLE_RATES = "rates"
        private const val COL_RATE_ID = "id"
        private const val COL_FROM_CODE = "from_code"
        private const val COL_TO_CODE = "to_code"
        private const val COL_RATE = "rate"

        // Tabla de conversiones: almacena el historial de conversiones.
        private const val TABLE_CONVERSIONS = "conversions"
        private const val COL_CONVERSION_ID = "id"
        private const val COL_CONV_FROM_CODE = "from_code"
        private const val COL_CONV_TO_CODE = "to_code"
        private const val COL_AMOUNT = "amount"
        private const val COL_RESULT = "result"
        private const val COL_DATE = "date"
        private const val COL_IS_FAVORITE = "is_favorite"
    }

    // Se llama cuando se crea la base de datos por primera vez.
    override fun onCreate(db: SQLiteDatabase) {
        // Crea la tabla de tasas.
        val createRatesTable = ("CREATE TABLE " + TABLE_RATES + "("
                + COL_RATE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_FROM_CODE + " TEXT, "
                + COL_TO_CODE + " TEXT, "
                + COL_RATE + " REAL)")
        db.execSQL(createRatesTable)

        // Crea la tabla de conversiones.
        val createConversionsTable = ("CREATE TABLE " + TABLE_CONVERSIONS + "("
                + COL_CONVERSION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_CONV_FROM_CODE + " TEXT, "
                + COL_CONV_TO_CODE + " TEXT, "
                + COL_AMOUNT + " REAL, "
                + COL_RESULT + " REAL, "
                + COL_DATE + " TEXT, "
                + COL_IS_FAVORITE + " INTEGER NOT NULL DEFAULT 0)") // 0 para falso, 1 para verdadero
        db.execSQL(createConversionsTable)

        // Inserta las tasas de cambio iniciales en la base de datos.
        insertInitialRates(db)
    }

    // Se llama cuando la base de datos necesita ser actualizada.
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Si la versión anterior es menor que 2, agrega la columna is_favorite a la tabla de conversiones.
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE $TABLE_CONVERSIONS ADD COLUMN $COL_IS_FAVORITE INTEGER NOT NULL DEFAULT 0")
        }
    }

    // Inserta un conjunto predefinido de tasas de cambio en la tabla de tasas.
    private fun insertInitialRates(db: SQLiteDatabase) {
        val rates = listOf(
            // Centroamérica a USD
            Rate(fromCode = "GTQ", toCode = "USD", rate = 0.13),
            Rate(fromCode = "SVC", toCode = "USD", rate = 0.11),
            Rate(fromCode = "HNL", toCode = "USD", rate = 0.041),
            Rate(fromCode = "NIO", toCode = "USD", rate = 0.027),
            Rate(fromCode = "CRC", toCode = "USD", rate = 0.0019),
            Rate(fromCode = "PAB", toCode = "USD", rate = 1.0),
            Rate(fromCode = "BZD", toCode = "USD", rate = 0.50),
            // USD a Centroamérica
            Rate(fromCode = "USD", toCode = "GTQ", rate = 7.75),
            Rate(fromCode = "USD", toCode = "SVC", rate = 8.75),
            Rate(fromCode = "USD", toCode = "HNL", rate = 24.5),
            Rate(fromCode = "USD", toCode = "NIO", rate = 36.5),
            Rate(fromCode = "USD", toCode = "CRC", rate = 530.0),
            Rate(fromCode = "USD", toCode = "PAB", rate = 1.0),
            Rate(fromCode = "USD", toCode = "BZD", rate = 2.0)

        )

        for (rate in rates) {
            val values = ContentValues().apply {
                put(COL_FROM_CODE, rate.fromCode)
                put(COL_TO_CODE, rate.toCode)
                put(COL_RATE, rate.rate)
            }
            db.insert(TABLE_RATES, null, values)
        }
    }

    // Clase de datos simple para contener la información de una tasa.
    data class Rate(val fromCode: String, val toCode: String, val rate: Double)
}
