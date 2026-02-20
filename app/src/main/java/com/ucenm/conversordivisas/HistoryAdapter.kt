package com.ucenm.conversordivisas

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

// Adaptador para el RecyclerView que muestra el historial de conversiones.
class HistoryAdapter(private val conversions: List<Conversion>, private val currencyDao: CurrencyDao) : RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    // Crea nuevas vistas (invocado por el administrador de diseño).
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.history_item, parent, false)
        return ViewHolder(view)
    }

    // Reemplaza el contenido de una vista (invocado por el administrador de diseño).
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val conversion = conversions[position]
        // Formatea y muestra los detalles de la conversión.
        holder.conversionTextView.text = String.format(Locale.US, "%.2f %s -> %.2f %s", conversion.amount, conversion.fromCode, conversion.result, conversion.toCode)
        // Muestra la fecha de la conversión.
        holder.dateTextView.text = conversion.date
        // Establece el estado de la casilla de verificación de favorito.
        holder.favoriteCheckBox.isChecked = conversion.isFavorite

        // Configura el detector de clics para la casilla de verificación de favorito.
        holder.favoriteCheckBox.setOnClickListener {
            // Alterna el estado de favorito de la conversión.
            conversion.isFavorite = !conversion.isFavorite
            // Actualiza el estado de favorito en la base de datos.
            currencyDao.updateConversionFavoriteStatus(conversion.id, conversion.isFavorite)
        }
    }

    // Devuelve el tamaño de tu conjunto de datos (invocado por el administrador de diseño).
    override fun getItemCount() = conversions.size

    // Proporciona una referencia a las vistas para cada elemento de datos.
    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val conversionTextView: TextView = itemView.findViewById(R.id.conversionTextView)
        val dateTextView: TextView = itemView.findViewById(R.id.dateTextView)
        val favoriteCheckBox: CheckBox = itemView.findViewById(R.id.favoriteCheckBox)
    }
}
