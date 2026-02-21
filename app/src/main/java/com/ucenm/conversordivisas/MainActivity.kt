package com.ucenm.conversordivisas

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Locale

/**
 * Esta es la pantalla principal. Aqui el usuario ingresa los datos,
 * elige las monedas y decide a que otra pantalla quiere ir.
 */
class MainActivity : AppCompatActivity() {

    // Declaramos los elementos de la interfaz (botones, cuadros de texto, listas)
    private lateinit var amountEditText: EditText
    private lateinit var fromCurrencySpinner: Spinner // Lista desplegable origen
    private lateinit var toCurrencySpinner: Spinner   // Lista desplegable destino
    private lateinit var convertButton: Button
    private lateinit var historyButton: Button
    private lateinit var addCustomRateButton: Button
    private lateinit var currencyDao: CurrencyDao      // Para hablar con la base de datos

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // Hace que la app use toda la pantalla (hasta la barra de estado)
        setContentView(R.layout.activity_main)
        // Ajuste automatico para que el diseño no choque con la camara o botones del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        //"Enchufamos" las variables con los elementos del diseño XML
        amountEditText = findViewById(R.id.amountEditText)
        fromCurrencySpinner = findViewById(R.id.fromCurrencySpinner)
        toCurrencySpinner = findViewById(R.id.toCurrencySpinner)
        convertButton = findViewById(R.id.convertButton)
        historyButton = findViewById(R.id.historyButton)
        addCustomRateButton = findViewById(R.id.addCustomRateButton)

        currencyDao = CurrencyDao(this)

        //Configuramos las listas desplegables (Spinners) con las monedas
        val currencies = arrayOf("USD", "GTQ", "SVC", "HNL", "NIO", "CRC", "PAB", "BZD")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, currencies)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        fromCurrencySpinner.adapter = adapter
        toCurrencySpinner.adapter = adapter
        toCurrencySpinner.setSelection(0) // Por defecto ponemos USD en el destino

        //boton convertir: logica principal
        convertButton.setOnClickListener {
            // Validamos que el usuario haya escrito un num
            val amount = amountEditText.text.toString().toDoubleOrNull()
            if (amount == null) { return@setOnClickListener }

            // Leemos que monedas seleccionó el usuario
            val fromCurrency = fromCurrencySpinner.selectedItem.toString()
            val toCurrency = toCurrencySpinner.selectedItem.toString()

            // Buscamos en la base de datos la tasa de cambio para esas monedas
            val rate = currencyDao.getRate(fromCurrency, toCurrency)

            if (rate != null) {
                // Hacemos el calculo matematico
                val result = amount * rate

                // Guardamos esta conversión en el historial automáticamente
                currencyDao.saveConversion(fromCurrency, toCurrency, amount, result)

                // Nos preparamos para ir a la pantalla de Resultado y le pasamos los datos
                val intent = Intent(this, ResultActivity::class.java).apply {
                    putExtra("result", result)
                    putExtra("from_currency", fromCurrency)
                    putExtra("to_currency", toCurrency)
                    putExtra("rate", rate)
                    putExtra("amount", amount)
                }
                startActivity(intent)
            }
        }

        //boton historial: Nos lleva a la lista de conversiones pasadas
        historyButton.setOnClickListener {
            val intent = Intent(this, HistoryActivity::class.java)
            startActivity(intent)
        }

        //boton agregar tasa: Nos lleva a la pantalla del reto adicional
        addCustomRateButton.setOnClickListener {
            val intent = Intent(this, CustomRateActivity::class.java)
            startActivity(intent)
        }
    }
}