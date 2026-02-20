package com.ucenm.conversordivisas

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

// Muestra una lista del historial de conversiones de moneda.
class HistoryActivity : AppCompatActivity() {

    // Vistas para mostrar el historial.
    private lateinit var historyRecyclerView: RecyclerView
    private lateinit var historyAdapter: HistoryAdapter
    private lateinit var emptyHistoryTextView: TextView
    // Objeto de acceso a datos para interactuar con la base de datos de divisas.
    private lateinit var currencyDao: CurrencyDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        // Inicializa el DAO de divisas.
        currencyDao = CurrencyDao(this)
        // Obtiene todas las conversiones de la base de datos.
        val conversions = currencyDao.getAllConversions()

        // Inicializa las vistas desde el diseño.
        historyRecyclerView = findViewById(R.id.historyRecyclerView)
        emptyHistoryTextView = findViewById(R.id.emptyHistoryTextView)

        // Comprueba si la lista de conversiones está vacía.
        if (conversions.isEmpty()) {
            // Muestra un mensaje de que no hay historial y oculta el RecyclerView.
            historyRecyclerView.visibility = View.GONE
            emptyHistoryTextView.visibility = View.VISIBLE
        } else {
            // Muestra el RecyclerView y oculta el mensaje de historial vacío.
            historyRecyclerView.visibility = View.VISIBLE
            emptyHistoryTextView.visibility = View.GONE
            // Configura el RecyclerView con un LinearLayoutManager y el HistoryAdapter.
            historyRecyclerView.layoutManager = LinearLayoutManager(this)
            historyAdapter = HistoryAdapter(conversions, currencyDao)
            historyRecyclerView.adapter = historyAdapter
        }
    }
}