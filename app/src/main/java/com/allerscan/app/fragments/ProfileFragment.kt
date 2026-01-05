package com.allerscan.app.fragments

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.allerscan.app.SignInActivity
import com.allerscan.app.databinding.FragmentProfileBinding

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadUserInfo()

        binding.logoutButton.setOnClickListener {
            handleLogout()
        }
    }

    private fun loadUserInfo() {

        if (!isAdded || _binding == null) return

        try {
            val prefs = requireActivity().getSharedPreferences("AllerScan", Activity.MODE_PRIVATE)
            val userName = prefs.getString("userName", "User") ?: "User"
            val userEmail = prefs.getString("userEmail", "user@email.com") ?: "user@email.com"


            binding.userNameText?.text = userName
            binding.userEmailText?.text = userEmail
        } catch (e: Exception) {
            Log.e("ProfileFragment", "Error loading user info", e)
        }
    }

    private fun handleLogout() {
        AlertDialog.Builder(requireContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Yes") { _, _ ->
                val prefs = requireActivity().getSharedPreferences("AllerScan", Activity.MODE_PRIVATE)
                prefs.edit().clear().apply()

                val intent = Intent(requireActivity(), SignInActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                requireActivity().finish()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}