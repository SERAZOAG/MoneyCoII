package com.ucenm.conversordivisas

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

// Permite a los usuarios agregar una tasa de cambio personalizada a la base de datos.
class CustomRateActivity : AppCompatActivity() {

    // Vistas para la entrada del usuario.
    private lateinit var fromCurrencyEditText: EditText
    private lateinit var toCurrencyEditText: EditText
    private lateinit var rateEditText: EditText
    private lateinit var saveRateButton: Button
    // Objeto de acceso a datos para interactuar con la base de datos de divisas.
    private lateinit var currencyDao: CurrencyDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_custom_rate)

        // Inicializa el DAO de divisas.
        currencyDao = CurrencyDao(this)

        // Inicializa las vistas desde el diseño.
        fromCurrencyEditText = findViewById(R.id.fromCurrencyEditText)
        toCurrencyEditText = findViewById(R.id.toCurrencyEditText)
        rateEditText = findViewById(R.id.rateEditText)
        saveRateButton = findViewById(R.id.saveRateButton)

        // Configura el detector de clics para el botón de guardar tasa.
        saveRateButton.setOnClickListener {
            // Obtiene la entrada del usuario y la convierte a mayúsculas.
            val fromCode = fromCurrencyEditText.text.toString().uppercase()
            val toCode = toCurrencyEditText.text.toString().uppercase()
            val rate = rateEditText.text.toString().toDoubleOrNull()

            // Valida que todos los campos estén llenos.
            if (fromCode.isNotEmpty() && toCode.isNotEmpty() && rate != null) {
                // Agrega la nueva tasa a la base de datos.
                currencyDao.addRate(fromCode, toCode, rate)
                // Muestra un mensaje de confirmación.
                Toast.makeText(this, getString(R.string.rate_saved), Toast.LENGTH_SHORT).show()
                // Cierra la actividad.
                finish()
            } else {
                // Muestra un mensaje de error si algún campo está vacío.
                Toast.makeText(this, getString(R.string.fill_all_fields), Toast.LENGTH_SHORT).show()
            }
        }
    }
}