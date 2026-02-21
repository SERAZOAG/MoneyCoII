package com.ucenm.conversordivisas

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

/**
 * El Adaptador es el puente entre la base de datos y la pantalla.
 * Se encarga de llenar cada fila del historial con la información correcta.
 */
class HistoryAdapter(private val conversions: List<Conversion>, private val currencyDao: CurrencyDao) : RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {


     // Esta funcion "infla" o crea el diseño visual para cada fila.
     //Usa el archivo history_item.xml que creamos antes.

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.history_item, parent, false)
        return ViewHolder(view)
    }

    //Aqu es donde se pone la informacion real en los textos de cada fila.
    //Se ejecuta por cada elemento que aparece en la lista.
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val conversion = conversions[position]

        // Formateamos el texto para que se vea así: "100.00 HNL -> 4.10 USD"
        holder.conversionTextView.text = String.format(Locale.US, "%.2f %s -> %.2f %s", conversion.amount, conversion.fromCode, conversion.result, conversion.toCode)
        // Ponemos la fecha en su lugar
        holder.dateTextView.text = conversion.date
        // Marcamos si la casilla de favorito debe estar activada o no
        holder.favoriteCheckBox.isChecked = conversion.isFavorite
        // Programamos que pasa cuando el usuario toca el cuadrito de favorito (CheckBox)
        holder.favoriteCheckBox.setOnClickListener {
            conversion.isFavorite = !conversion.isFavorite
            // Le avisamos a la base de datos para que guarde el cambio permanentemente
            currencyDao.updateConversionFavoriteStatus(conversion.id, conversion.isFavorite)
        }
    }

    //Simplemente le dice a la app cuantos elementos hay en total en el historial.
    override fun getItemCount() = conversions.size

    //Esta clase es como una "caja" que guarda las referencias a los elementos visuales.
    // Ayuda a que la lista sea rapida y no se trabe el celular.
    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val conversionTextView: TextView = itemView.findViewById(R.id.conversionTextView)
        val dateTextView: TextView = itemView.findViewById(R.id.dateTextView)
        val favoriteCheckBox: CheckBox = itemView.findViewById(R.id.favoriteCheckBox)
    }
}
