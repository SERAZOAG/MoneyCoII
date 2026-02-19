package com.ucenm.conversordivisas

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "currency_converter.db"
        private const val DATABASE_VERSION = 2

        // Rates table
        private const val TABLE_RATES = "rates"
        private const val COL_RATE_ID = "id"
        private const val COL_FROM_CODE = "from_code"
        private const val COL_TO_CODE = "to_code"
        private const val COL_RATE = "rate"

        // Conversions table
        private const val TABLE_CONVERSIONS = "conversions"
        private const val COL_CONVERSION_ID = "id"
        private const val COL_CONV_FROM_CODE = "from_code"
        private const val COL_CONV_TO_CODE = "to_code"
        private const val COL_AMOUNT = "amount"
        private const val COL_RESULT = "result"
        private const val COL_DATE = "date"
        private const val COL_IS_FAVORITE = "is_favorite"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createRatesTable = ("CREATE TABLE " + TABLE_RATES + "("
                + COL_RATE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_FROM_CODE + " TEXT, "
                + COL_TO_CODE + " TEXT, "
                + COL_RATE + " REAL)")
        db.execSQL(createRatesTable)

        val createConversionsTable = ("CREATE TABLE " + TABLE_CONVERSIONS + "("
                + COL_CONVERSION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_CONV_FROM_CODE + " TEXT, "
                + COL_CONV_TO_CODE + " TEXT, "
                + COL_AMOUNT + " REAL, "
                + COL_RESULT + " REAL, "
                + COL_DATE + " TEXT, "
                + COL_IS_FAVORITE + " INTEGER NOT NULL DEFAULT 0)")
        db.execSQL(createConversionsTable)

        // Insert initial data
        insertInitialRates(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE $TABLE_CONVERSIONS ADD COLUMN $COL_IS_FAVORITE INTEGER NOT NULL DEFAULT 0")
        }
    }

    private fun insertInitialRates(db: SQLiteDatabase) {
        val rates = listOf(
            // Centroamerica to USD
            Rate(fromCode = "GTQ", toCode = "USD", rate = 0.13),
            Rate(fromCode = "SVC", toCode = "USD", rate = 0.11),
            Rate(fromCode = "HNL", toCode = "USD", rate = 0.041),
            Rate(fromCode = "NIO", toCode = "USD", rate = 0.027),
            Rate(fromCode = "CRC", toCode = "USD", rate = 0.0019),
            Rate(fromCode = "PAB", toCode = "USD", rate = 1.0),
            Rate(fromCode = "BZD", toCode = "USD", rate = 0.50),
            // USD to Centroamerica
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

    data class Rate(val fromCode: String, val toCode: String, val rate: Double)
}
