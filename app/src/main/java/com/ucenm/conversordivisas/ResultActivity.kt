package com.ucenm.conversordivisas

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

/**
 * Esta pantalla se encarga de mostrar el "recibo" detallado de la conversión.
 * Recibe la información que le envió la MainActivity y la acomoda en etiquetas de texto.
 */
class ResultActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result) // Conectamos con el diseño de resultados

        //Enlazamos los TextViews donde vamos a imprimir los datos
        val resultAmountTextView = findViewById<TextView>(R.id.resultAmountTextView)
        val fromCurrencyTextView = findViewById<TextView>(R.id.fromCurrencyTextView)
        val toCurrencyTextView = findViewById<TextView>(R.id.toCurrencyTextView)
        val rateTextView = findViewById<TextView>(R.id.rateTextView)

        //recuperamos los datos: Abrimos el "paquete" (Intent) que mando la MainActivity
        // Usamos valores por defecto (0.0) por si algo llegara a fallar
        val result = intent.getDoubleExtra("result", 0.0)
        val fromCurrency = intent.getStringExtra("from_currency")
        val toCurrency = intent.getStringExtra("to_currency")
        val rate = intent.getDoubleExtra("rate", 0.0)
        val amount = intent.getDoubleExtra("amount", 0.0)

        //mostrar los datos:

        // Mostramos el resultado final con 2 decimales y el cod de moneda (ej: 4.10 USD)
        resultAmountTextView.text = String.format(Locale.US, "%.2f %s", result, toCurrency)

        // Para los siguientes, usamos formatos guardados en el archivo 'strings.xml'
        // Esto ayuda a que el texto sea fácil de traducir o cambiar después
        fromCurrencyTextView.text = getString(R.string.from_currency_format, amount, fromCurrency)
        toCurrencyTextView.text = getString(R.string.to_currency_format, toCurrency)
        rateTextView.text = getString(R.string.rate_format, fromCurrency, rate, toCurrency)
    }
}