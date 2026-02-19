package com.ucenm.conversordivisas

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

class HistoryAdapter(private val conversions: List<Conversion>, private val currencyDao: CurrencyDao) : RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.history_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val conversion = conversions[position]
        holder.conversionTextView.text = String.format(Locale.US, "%.2f %s -> %.2f %s", conversion.amount, conversion.fromCode, conversion.result, conversion.toCode)
        holder.dateTextView.text = conversion.date
        holder.favoriteCheckBox.isChecked = conversion.isFavorite

        holder.favoriteCheckBox.setOnClickListener {
            conversion.isFavorite = !conversion.isFavorite
            currencyDao.updateConversionFavoriteStatus(conversion.id, conversion.isFavorite)
        }
    }

    override fun getItemCount() = conversions.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val conversionTextView: TextView = itemView.findViewById(R.id.conversionTextView)
        val dateTextView: TextView = itemView.findViewById(R.id.dateTextView)
        val favoriteCheckBox: CheckBox = itemView.findViewById(R.id.favoriteCheckBox)
    }
}
