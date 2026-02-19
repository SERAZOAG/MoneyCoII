package com.ucenm.conversordivisas

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class CustomRateActivity : AppCompatActivity() {

    private lateinit var fromCurrencyEditText: EditText
    private lateinit var toCurrencyEditText: EditText
    private lateinit var rateEditText: EditText
    private lateinit var saveRateButton: Button
    private lateinit var currencyDao: CurrencyDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_custom_rate)

        currencyDao = CurrencyDao(this)

        fromCurrencyEditText = findViewById(R.id.fromCurrencyEditText)
        toCurrencyEditText = findViewById(R.id.toCurrencyEditText)
        rateEditText = findViewById(R.id.rateEditText)
        saveRateButton = findViewById(R.id.saveRateButton)

        saveRateButton.setOnClickListener {
            val fromCode = fromCurrencyEditText.text.toString().uppercase()
            val toCode = toCurrencyEditText.text.toString().uppercase()
            val rate = rateEditText.text.toString().toDoubleOrNull()

            if (fromCode.isNotEmpty() && toCode.isNotEmpty() && rate != null) {
                currencyDao.addRate(fromCode, toCode, rate)
                Toast.makeText(this, getString(R.string.rate_saved), Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, getString(R.string.fill_all_fields), Toast.LENGTH_SHORT).show()
            }
        }
    }
}