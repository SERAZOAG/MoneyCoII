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

// La actividad principal de la aplicación, donde los usuarios pueden convertir monedas.
class MainActivity : AppCompatActivity() {

    // Vistas para la entrada del usuario.
    private lateinit var amountEditText: EditText
    private lateinit var fromCurrencySpinner: Spinner
    private lateinit var toCurrencySpinner: Spinner
    // Botones para acciones del usuario.
    private lateinit var convertButton: Button
    private lateinit var historyButton: Button
    private lateinit var addCustomRateButton: Button
    // Objeto de acceso a datos para interactuar con la base de datos de divisas.
    private lateinit var currencyDao: CurrencyDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Habilita el modo de borde a borde para la interfaz de usuario.
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        // Configura el relleno para las barras del sistema.
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Inicializa las vistas desde el diseño.
        amountEditText = findViewById(R.id.amountEditText)
        fromCurrencySpinner = findViewById(R.id.fromCurrencySpinner)
        toCurrencySpinner = findViewById(R.id.toCurrencySpinner)
        convertButton = findViewById(R.id.convertButton)
        historyButton = findViewById(R.id.historyButton)
        addCustomRateButton = findViewById(R.id.addCustomRateButton)

        // Inicializa el DAO de divisas.
        currencyDao = CurrencyDao(this)

        // Configura los selectores de moneda con una lista de monedas.
        val currencies = arrayOf("USD", "GTQ", "SVC", "HNL", "NIO", "CRC", "PAB", "BZD")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, currencies)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        fromCurrencySpinner.adapter = adapter
        toCurrencySpinner.adapter = adapter
        toCurrencySpinner.setSelection(0) // Moneda de destino predeterminada a USD

        // Configura el detector de clics para el botón de conversión.
        convertButton.setOnClickListener {
            val amount = amountEditText.text.toString().toDoubleOrNull()
            if (amount == null) {
                // Podrías mostrar un mensaje de error aquí si la cantidad no es válida.
                return@setOnClickListener
            }

            val fromCurrency = fromCurrencySpinner.selectedItem.toString()
            val toCurrency = toCurrencySpinner.selectedItem.toString()

            // Obtiene la tasa de cambio de la base de datos.
            val rate = currencyDao.getRate(fromCurrency, toCurrency)

            if (rate != null) {
                // Calcula el resultado y guarda la conversión.
                val result = amount * rate
                currencyDao.saveConversion(fromCurrency, toCurrency, amount, result)

                // Inicia ResultActivity para mostrar el resultado.
                val intent = Intent(this, ResultActivity::class.java).apply {
                    putExtra("result", result)
                    putExtra("from_currency", fromCurrency)
                    putExtra("to_currency", toCurrency)
                    putExtra("rate", rate)
                    putExtra("amount", amount)
                }
                startActivity(intent)
            } else {
                // Podrías mostrar un mensaje de error aquí si no se encuentra la tasa.
            }
        }

        // Configura el detector de clics para el botón de historial.
        historyButton.setOnClickListener {
            val intent = Intent(this, HistoryActivity::class.java)
            startActivity(intent)
        }

        // Configura el detector de clics para el botón de agregar tasa personalizada.
        addCustomRateButton.setOnClickListener {
            val intent = Intent(this, CustomRateActivity::class.java)
            startActivity(intent)
        }
    }
}