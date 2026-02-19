package com.ucenm.conversordivisas

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HistoryActivity : AppCompatActivity() {

    private lateinit var historyRecyclerView: RecyclerView
    private lateinit var historyAdapter: HistoryAdapter
    private lateinit var currencyDao: CurrencyDao
    private lateinit var emptyHistoryTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        currencyDao = CurrencyDao(this)
        val conversions = currencyDao.getAllConversions()

        historyRecyclerView = findViewById(R.id.historyRecyclerView)
        emptyHistoryTextView = findViewById(R.id.emptyHistoryTextView)

        if (conversions.isEmpty()) {
            historyRecyclerView.visibility = View.GONE
            emptyHistoryTextView.visibility = View.VISIBLE
        } else {
            historyRecyclerView.visibility = View.VISIBLE
            emptyHistoryTextView.visibility = View.GONE
            historyRecyclerView.layoutManager = LinearLayoutManager(this)
            historyAdapter = HistoryAdapter(conversions, currencyDao)
            historyRecyclerView.adapter = historyAdapter
        }
    }
}