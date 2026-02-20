package com.ucenm.conversordivisas

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

// Muestra el resultado de una conversión de moneda.
class ResultActivity : AppCompatActivity() {

    // Se llama cuando se crea la actividad.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Establece el diseño de la actividad.
        setContentView(R.layout.activity_result)

        // Inicializa las vistas de texto del diseño.
        val resultAmountTextView = findViewById<TextView>(R.id.resultAmountTextView)
        val fromCurrencyTextView = findViewById<TextView>(R.id.fromCurrencyTextView)
        val toCurrencyTextView = findViewById<TextView>(R.id.toCurrencyTextView)
        val rateTextView = findViewById<TextView>(R.id.rateTextView)

        // Obtiene los datos de conversión del Intent que inició esta actividad.
        val result = intent.getDoubleExtra("result", 0.0)
        val fromCurrency = intent.getStringExtra("from_currency")
        val toCurrency = intent.getStringExtra("to_currency")
        val rate = intent.getDoubleExtra("rate", 0.0)
        val amount = intent.getDoubleExtra("amount", 0.0)

        // Muestra los detalles de la conversión en las vistas de texto.
        resultAmountTextView.text = String.format(Locale.US, "%.2f %s", result, toCurrency)
        fromCurrencyTextView.text = getString(R.string.from_currency_format, amount, fromCurrency)
        toCurrencyTextView.text = getString(R.string.to_currency_format, toCurrency)
        rateTextView.text = getString(R.string.rate_format, fromCurrency, rate, toCurrency)
    }
}