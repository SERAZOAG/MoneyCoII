package com.ucenm.conversordivisas

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Esta clase crea y administra la base de datos de la app.
 * SQLiteOpenHelper es la herramienta de Android que nos permite manejar tablas.
 */
class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    //↓↓ Aqui definimos los nombre oficiales de nuestra base de datos y sus columnas
    companion object {
        private const val DATABASE_NAME = "currency_converter.db" // Nombre del archivo
        private const val DATABASE_VERSION = 2 //Version (subio a 2 cuando agregamos favoritos)
                                                //actualiza los "planos" de la base de datos para que
                                                // soporte nuevas funciones (como los favoritos)
                                                // sin arruinar lo que el usuario ya tenía guardado.\

        //// Tabla de Tasas (Precios de monedas)
        private const val TABLE_RATES = "rates"
        private const val COL_RATE_ID = "id"
        private const val COL_FROM_CODE = "from_code"
        private const val COL_TO_CODE = "to_code"
        private const val COL_RATE = "rate"

        // Tabla de Historial (Lo que el usuario convierte)
        private const val TABLE_CONVERSIONS = "conversions"
        private const val COL_CONVERSION_ID = "id"
        private const val COL_CONV_FROM_CODE = "from_code"
        private const val COL_CONV_TO_CODE = "to_code"
        private const val COL_AMOUNT = "amount"
        private const val COL_RESULT = "result"
        private const val COL_DATE = "date"
        private const val COL_IS_FAVORITE = "is_favorite" // Columna para la estrellita
    }

    /**
     * Esta funcion se ejecuta UNA SOLA VEZ cuando se instala la app.
     * Aqui es donde se crean las tablas vacias.
     */

    override fun onCreate(db: SQLiteDatabase) {

        // SQL para crear la tabla de tasas de cambio
        val createRatesTable = ("CREATE TABLE " + TABLE_RATES + "("
                + COL_RATE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_FROM_CODE + " TEXT, "
                + COL_TO_CODE + " TEXT, "
                + COL_RATE + " REAL)")
        db.execSQL(createRatesTable)

        // SQL para crear la tabla de historial de conversiones
        val createConversionsTable = ("CREATE TABLE " + TABLE_CONVERSIONS + "("
                + COL_CONVERSION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_CONV_FROM_CODE + " TEXT, "
                + COL_CONV_TO_CODE + " TEXT, "
                + COL_AMOUNT + " REAL, "
                + COL_RESULT + " REAL, "
                + COL_DATE + " TEXT, "
                + COL_IS_FAVORITE + " INTEGER NOT NULL DEFAULT 0)")
        db.execSQL(createConversionsTable)

        // Una vez creadas las tablas, les metemos los precios iniciales
        insertInitialRates(db)
    }

    /**
     * Si actualizamos la app y necesitamos cambiar la base de datos (como agregar una columna),
     * esta funcion se encarga de hacerlo sin borrar los datos del usuario.
     */
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {

            // Agregamos la columna de favoritos si el usuario tiene una version vieja
            db.execSQL("ALTER TABLE $TABLE_CONVERSIONS ADD COLUMN $COL_IS_FAVORITE INTEGER NOT NULL DEFAULT 0")
        }
    }

    /**
     * Estos son los datos "de fabrica" que trae la app para que funcione desde el primer segundo.
     */
    private fun insertInitialRates(db: SQLiteDatabase) {
        val rates = listOf(
            // Conversiones de Centroamerica a Dolar (USD)
            Rate(fromCode = "GTQ", toCode = "USD", rate = 0.13),
            Rate(fromCode = "SVC", toCode = "USD", rate = 0.11),
            Rate(fromCode = "HNL", toCode = "USD", rate = 0.041),
            Rate(fromCode = "NIO", toCode = "USD", rate = 0.027),
            Rate(fromCode = "CRC", toCode = "USD", rate = 0.0019),
            Rate(fromCode = "PAB", toCode = "USD", rate = 1.0),
            Rate(fromCode = "BZD", toCode = "USD", rate = 0.50),
            // Conversiones de Dolar (USD) a Centroamerica
            Rate(fromCode = "USD", toCode = "GTQ", rate = 7.75),
            Rate(fromCode = "USD", toCode = "SVC", rate = 8.75),
            Rate(fromCode = "USD", toCode = "HNL", rate = 24.5),
            Rate(fromCode = "USD", toCode = "NIO", rate = 36.5),
            Rate(fromCode = "USD", toCode = "CRC", rate = 530.0),
            Rate(fromCode = "USD", toCode = "PAB", rate = 1.0),
            Rate(fromCode = "USD", toCode = "BZD", rate = 2.0)

        )

        // Metemos cada uno de estos precios en la tabla 'rates'
        for (rate in rates) {
            val values = ContentValues().apply {
                put(COL_FROM_CODE, rate.fromCode)
                put(COL_TO_CODE, rate.toCode)
                put(COL_RATE, rate.rate)
            }
            db.insert(TABLE_RATES, null, values)
        }
    }

    // Una clase pequeñita para organizar los datos antes de insertarlos
    data class Rate(val fromCode: String, val toCode: String, val rate: Double)
}
