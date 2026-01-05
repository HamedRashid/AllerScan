package com.allerscan.app.fragments

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.allerscan.app.adapters.ResultsAdapter
import com.allerscan.app.databinding.FragmentHistoryBinding
import com.allerscan.app.repository.PredictionRepository

class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!

    private lateinit var predictionRepository: PredictionRepository

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        predictionRepository = PredictionRepository(requireContext())
        loadHistory()
    }

    private fun loadHistory() {

        if (!isAdded || _binding == null) return

        try {
            val prefs = requireActivity().getSharedPreferences("AllerScan", Activity.MODE_PRIVATE)
            val userId = prefs.getInt("userId", -1)

            if (userId == -1) return

            val history = predictionRepository.getUserScanHistory(userId)

            if (history.isNotEmpty()) {
                binding.historyRecyclerView.visibility = View.VISIBLE
                binding.emptyText.visibility = View.GONE

                binding.historyRecyclerView.layoutManager = LinearLayoutManager(requireContext())
                binding.historyRecyclerView.adapter = ResultsAdapter(history)
            } else {
                binding.historyRecyclerView.visibility = View.GONE
                binding.emptyText.visibility = View.VISIBLE
            }
        } catch (e: Exception) {
            Log.e("HistoryFragment", "Error loading history", e)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}