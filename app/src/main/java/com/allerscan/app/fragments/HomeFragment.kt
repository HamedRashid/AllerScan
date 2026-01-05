package com.allerscan.app.fragments

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.allerscan.app.MainActivity
import com.allerscan.app.R
import com.allerscan.app.databinding.FragmentHomeBinding
import com.allerscan.app.repository.PredictionRepository

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    companion object {
        private const val TAG = "HomeFragment"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        loadStats()


        setupClickListeners()
    }

    private fun setupClickListeners() {
        try {

            if (_binding == null || !isAdded) return

            binding.quickScanCard?.setOnClickListener {
                navigateToScanFragment()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error setting up click listeners", e)
        }
    }

    private fun navigateToScanFragment() {
        try {
            (activity as? MainActivity)?.let { mainActivity ->
                mainActivity.supportFragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainer, ScanFragment())
                    .addToBackStack(null)
                    .commit()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error navigating to scan fragment", e)
            if (isAdded) {
                Toast.makeText(requireContext(), "Unable to open scanner", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadStats() {

        if (!isAdded || _binding == null) {
            Log.w(TAG, "Fragment not attached, skipping loadStats")
            return
        }

        try {
            val prefs = requireActivity().getSharedPreferences("AllerScan", Activity.MODE_PRIVATE)
            val userName = prefs.getString("userName", "User") ?: "User"
            val userId = prefs.getInt("userId", -1)


            updateGreeting(userName)


            if (userId != -1) {
                loadUserStatistics(userId)
            } else {
                Log.w(TAG, "User not logged in, showing default stats")
                setDefaultStats()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error loading stats", e)
            setDefaultStats()
        }
    }

    private fun updateGreeting(userName: String) {

        if (!isAdded || _binding == null || context == null) return

        try {
            binding.greetingText?.text = "Hello, $userName!"
            Log.d(TAG, "Updated greeting for: $userName")
        } catch (e: Exception) {
            Log.e(TAG, "Error updating greeting", e)
        }
    }

    private fun loadUserStatistics(userId: Int) {

        if (!isAdded || _binding == null) return

        try {
            val repository = PredictionRepository(requireContext())
            val history = repository.getUserScanHistory(userId)


            val totalScans = history?.size ?: 0


            val totalAllergens = history?.sumOf { scan ->
                scan.allergens?.size ?: 0
            } ?: 0


            updateStatsUI(totalScans, totalAllergens)

            Log.d(TAG, "Loaded stats: $totalScans scans, $totalAllergens allergens")
        } catch (e: Exception) {
            Log.e(TAG, "Error loading user statistics", e)
            setDefaultStats()
            if (isAdded) {
                Toast.makeText(requireContext(), "Unable to load statistics", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateStatsUI(totalScans: Int, totalAllergens: Int) {

        if (!isAdded || _binding == null || context == null) return

        try {
            binding.totalScansCount?.text = totalScans.toString()
            binding.allergensCount?.text = totalAllergens.toString()
        } catch (e: Exception) {
            Log.e(TAG, "Error updating stats UI", e)
        }
    }

    private fun setDefaultStats() {

        if (!isAdded || _binding == null) return

        try {
            binding.totalScansCount?.text = "0"
            binding.allergensCount?.text = "0"
        } catch (e: Exception) {
            Log.e(TAG, "Error setting default stats", e)
        }
    }

    override fun onResume() {
        super.onResume()

        loadStats()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}