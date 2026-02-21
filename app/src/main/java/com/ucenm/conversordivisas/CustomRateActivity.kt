package com.ucenm.conversordivisas

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

//Esta pantalla permite al usuario agregar manualmente nuevas tasas de cambio.
// Es muy util si una moneda cambia de precio y el usuario quiere actualizarla.
class CustomRateActivity : AppCompatActivity() {

    //Declaramos las variables para los cuadros de texto y el boton
    private lateinit var fromCurrencyEditText: EditText //Moneda origen (ej: HNL)
    private lateinit var toCurrencyEditText: EditText //Moneda destino (ej: USD)
    private lateinit var rateEditText: EditText //El valor de la tasa
    private lateinit var saveRateButton: Button //El boton de guardar
    private lateinit var currencyDao: CurrencyDao //Nuestro administrador de base de datos

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_custom_rate) // Conectamos con el diseño XML

        // Inicializamos el DAO para poder guardar datos despues
        currencyDao = CurrencyDao(this)

        //// Enlazamos las variables con los componentes visuales del XML
        fromCurrencyEditText = findViewById(R.id.fromCurrencyEditText)
        toCurrencyEditText = findViewById(R.id.toCurrencyEditText)
        rateEditText = findViewById(R.id.rateEditText)
        saveRateButton = findViewById(R.id.saveRateButton)

        // Programamos lo que pasa al hacer clic en "Guardar"
        saveRateButton.setOnClickListener {

            //// Obtenemos lo que el usuario escribio y lo pasamos a mayusculas
            val fromCode = fromCurrencyEditText.text.toString().uppercase()
            val toCode = toCurrencyEditText.text.toString().uppercase()

            // Intentamos convertir el texto de la tasa a un número decimal
            val rate = rateEditText.text.toString().toDoubleOrNull()

            //Revisamos que nada este vacio y que la tasa sea un num válido
            if (fromCode.isNotEmpty() && toCode.isNotEmpty() && rate != null) {

                //Sitodo esta bien le pedimos al DAO que lo guarde en la base de datos
                currencyDao.addRate(fromCode, toCode, rate)

                //// Avisamos al usuario que se guardó con éxito
                Toast.makeText(this, getString(R.string.rate_saved), Toast.LENGTH_SHORT).show()
                // Cerramos esta pantalla y regresamos a la anterior
                finish()
            } else {

                // Si falta algo, mostramos un mensaje de error
                Toast.makeText(this, getString(R.string.fill_all_fields), Toast.LENGTH_SHORT).show()
            }
        }
    }
}