package com.allerscan.app.adapters

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.allerscan.app.R
import com.allerscan.app.models.ScanResult

class ResultsAdapter(
    private val results: List<ScanResult>
) : RecyclerView.Adapter<ResultsAdapter.ResultViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ResultViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_scan_result, parent, false)
        return ResultViewHolder(view)
    }

    override fun onBindViewHolder(holder: ResultViewHolder, position: Int) {
        holder.bind(results[position])
    }

    override fun getItemCount() = results.size

    class ResultViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val foodNameText: TextView = itemView.findViewById(R.id.foodNameText)
        private val confidenceText: TextView = itemView.findViewById(R.id.confidenceText)
        private val allergensRecycler: RecyclerView = itemView.findViewById(R.id.allergensRecycler)

        fun bind(result: ScanResult) {
            try {
                foodNameText.text = result.foodName
                confidenceText.text = "${(result.confidence * 100).toInt()}%"


                if (result.allergens.isNotEmpty()) {
                    allergensRecycler.visibility = View.VISIBLE
                    allergensRecycler.layoutManager = LinearLayoutManager(itemView.context)
                    allergensRecycler.adapter = AllergenAdapter(result.allergens)

                    Log.d("ResultsAdapter", "${result.foodName}: Found ${result.allergens.size} allergens")
                } else {
                    allergensRecycler.visibility = View.GONE
                    Log.d("ResultsAdapter", "${result.foodName}: No allergens found")
                }
            } catch (e: Exception) {
                Log.e("ResultsAdapter", "Error binding result", e)
            }
        }
    }
}