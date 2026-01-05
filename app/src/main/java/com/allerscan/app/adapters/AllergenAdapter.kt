package com.allerscan.app.adapters

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.allerscan.app.R
import com.allerscan.app.models.Allergen

class AllergenAdapter(
    private val allergens: List<Allergen>
) : RecyclerView.Adapter<AllergenAdapter.AllergenViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AllergenViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_allergen, parent, false)
        return AllergenViewHolder(view)
    }

    override fun onBindViewHolder(holder: AllergenViewHolder, position: Int) {
        holder.bind(allergens[position])
    }

    override fun getItemCount() = allergens.size

    class AllergenViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val allergenName: TextView = itemView.findViewById(R.id.allergenName)
        private val severityBadge: TextView = itemView.findViewById(R.id.severityBadge)

        fun bind(allergen: Allergen) {
            try {
                allergenName.text = allergen.name
                severityBadge.text = allergen.severity


                val color = when (allergen.severity.lowercase()) {
                    "critical" -> R.color.danger
                    "high" -> R.color.warning
                    "medium" -> R.color.cyan
                    else -> R.color.cyan
                }
                severityBadge.setBackgroundColor(itemView.context.getColor(color))

                Log.d("AllergenAdapter", "Displayed: ${allergen.name} (${allergen.severity})")
            } catch (e: Exception) {
                Log.e("AllergenAdapter", "Error binding allergen", e)
            }
        }
    }
}