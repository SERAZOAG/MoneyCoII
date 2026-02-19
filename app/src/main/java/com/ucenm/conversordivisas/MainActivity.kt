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

class MainActivity : AppCompatActivity() {

    private lateinit var amountEditText: EditText
    private lateinit var fromCurrencySpinner: Spinner
    private lateinit var toCurrencySpinner: Spinner
    private lateinit var convertButton: Button
    private lateinit var historyButton: Button
    private lateinit var addCustomRateButton: Button
    private lateinit var currencyDao: CurrencyDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        amountEditText = findViewById(R.id.amountEditText)
        fromCurrencySpinner = findViewById(R.id.fromCurrencySpinner)
        toCurrencySpinner = findViewById(R.id.toCurrencySpinner)
        convertButton = findViewById(R.id.convertButton)
        historyButton = findViewById(R.id.historyButton)
        addCustomRateButton = findViewById(R.id.addCustomRateButton)

        currencyDao = CurrencyDao(this)

        val currencies = arrayOf("USD", "GTQ", "SVC", "HNL", "NIO", "CRC", "PAB", "BZD")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, currencies)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        fromCurrencySpinner.adapter = adapter
        toCurrencySpinner.adapter = adapter
        toCurrencySpinner.setSelection(0) // Default to USD

        convertButton.setOnClickListener {
            val amount = amountEditText.text.toString().toDoubleOrNull()
            if (amount == null) {
                // You might want to show an error message here
                return@setOnClickListener
            }

            val fromCurrency = fromCurrencySpinner.selectedItem.toString()
            val toCurrency = toCurrencySpinner.selectedItem.toString()

            val rate = currencyDao.getRate(fromCurrency, toCurrency)

            if (rate != null) {
                val result = amount * rate
                currencyDao.saveConversion(fromCurrency, toCurrency, amount, result)

                val intent = Intent(this, ResultActivity::class.java).apply {
                    putExtra("result", result)
                    putExtra("from_currency", fromCurrency)
                    putExtra("to_currency", toCurrency)
                    putExtra("rate", rate)
                    putExtra("amount", amount)
                }
                startActivity(intent)
            } else {
                // You might want to show an error message here
            }
        }

        historyButton.setOnClickListener {
            val intent = Intent(this, HistoryActivity::class.java)
            startActivity(intent)
        }

        addCustomRateButton.setOnClickListener {
            val intent = Intent(this, CustomRateActivity::class.java)
            startActivity(intent)
        }
    }
}