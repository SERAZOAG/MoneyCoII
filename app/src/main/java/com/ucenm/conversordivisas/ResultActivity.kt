package com.ucenm.conversordivisas

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class ResultActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        val resultAmountTextView = findViewById<TextView>(R.id.resultAmountTextView)
        val fromCurrencyTextView = findViewById<TextView>(R.id.fromCurrencyTextView)
        val toCurrencyTextView = findViewById<TextView>(R.id.toCurrencyTextView)
        val rateTextView = findViewById<TextView>(R.id.rateTextView)

        val result = intent.getDoubleExtra("result", 0.0)
        val fromCurrency = intent.getStringExtra("from_currency")
        val toCurrency = intent.getStringExtra("to_currency")
        val rate = intent.getDoubleExtra("rate", 0.0)
        val amount = intent.getDoubleExtra("amount", 0.0)

        resultAmountTextView.text = String.format(Locale.US, "%.2f %s", result, toCurrency)
        fromCurrencyTextView.text = getString(R.string.from_currency_format, amount, fromCurrency)
        toCurrencyTextView.text = getString(R.string.to_currency_format, toCurrency)
        rateTextView.text = getString(R.string.rate_format, fromCurrency, rate, toCurrency)
    }
}