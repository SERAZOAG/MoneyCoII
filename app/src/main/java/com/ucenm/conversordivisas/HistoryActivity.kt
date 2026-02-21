package com.ucenm.conversordivisas

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/**
 * Esta pantalla muestra el historial de todas las conversiones realizadas
 * Utiliza un RecyclerView para mostrar la lista de forma eficiente
 */
class HistoryActivity : AppCompatActivity() {

    // Variables para los componentes de la pantalla
    private lateinit var historyRecyclerView: RecyclerView // La lista visual
    private lateinit var historyAdapter: HistoryAdapter     // El "traductor" de datos a lista
    private lateinit var currencyDao: CurrencyDao           // Para pedirle los datos a la DB
    private lateinit var emptyHistoryTextView: TextView    // Texto que sale si no hay datos

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history) // Conectamos con el diseño XML

        //↓↓ Inicializamos el DAO y pedimos todas las conversiones guardadas
        currencyDao = CurrencyDao(this)
        val conversions = currencyDao.getAllConversions()

        //Enlazamos los componentes del XML
        historyRecyclerView = findViewById(R.id.historyRecyclerView)
        emptyHistoryTextView = findViewById(R.id.emptyHistoryTextView)

        //logica de control si hay datos o esta vacio
        if (conversions.isEmpty()) {
            // Si no hay nada ocultamos la lista y mostramos el mensaje Historial vacio
            historyRecyclerView.visibility = View.GONE
            emptyHistoryTextView.visibility = View.VISIBLE
        } else {

            // Si hay datos mostramos la lista y ocultamos el mensaje de vacio
            historyRecyclerView.visibility = View.VISIBLE
            emptyHistoryTextView.visibility = View.GONE

            // Configuramos el RecyclerView:
            // El LayoutManager decide como se ven los items (en este caso, uno debajo de otro)
            historyRecyclerView.layoutManager = LinearLayoutManager(this)

            // Le pasamos la lista de conversiones al adaptador para que las dibuje
            historyAdapter = HistoryAdapter(conversions, currencyDao)
            historyRecyclerView.adapter = historyAdapter
        }
    }
}