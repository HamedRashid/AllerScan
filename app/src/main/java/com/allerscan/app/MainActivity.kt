package com.allerscan.app

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.allerscan.app.databinding.ActivityMainBinding
import com.allerscan.app.fragments.HomeFragment
import com.allerscan.app.fragments.HistoryFragment
import com.allerscan.app.fragments.ProfileFragment
import com.allerscan.app.fragments.ScanFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var currentFragment: Fragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupBottomNavigation()
        loadFragment(HomeFragment(), binding.navHome)
    }

    private fun setupBottomNavigation() {
        binding.navHome.setOnClickListener {
            loadFragment(HomeFragment(), it)
        }

        binding.navHistory.setOnClickListener {
            loadFragment(HistoryFragment(), it)
        }

        binding.navScan.setOnClickListener {
            loadFragment(ScanFragment(), it)
        }

        binding.navProfile.setOnClickListener {
            loadFragment(ProfileFragment(), it)
        }


        binding.navLogout.setOnClickListener {
            handleLogout()
        }
    }

    private fun loadFragment(fragment: Fragment, selectedView: View) {
        if (currentFragment?.javaClass == fragment.javaClass) return

        supportFragmentManager.beginTransaction().apply {
            setCustomAnimations(
                R.anim.fade_in,
                R.anim.fade_out
            )
            replace(R.id.fragmentContainer, fragment)
            commit()
        }

        currentFragment = fragment
        updateBottomNavSelection(selectedView)
    }

    private fun updateBottomNavSelection(selectedView: View) {
        resetNavItem(binding.iconHome, binding.labelHome)
        resetNavItem(binding.iconHistory, binding.labelHistory)
        resetNavItem(binding.iconProfile, binding.labelProfile)

        when (selectedView.id) {
            R.id.navHome -> highlightNavItem(binding.iconHome, binding.labelHome)
            R.id.navHistory -> highlightNavItem(binding.iconHistory, binding.labelHistory)
            R.id.navProfile -> highlightNavItem(binding.iconProfile, binding.labelProfile)
        }
    }

    private fun resetNavItem(icon: View, label: View) {
        icon.alpha = 0.5f
        label.alpha = 0.5f
    }

    private fun highlightNavItem(icon: View, label: View) {
        icon.alpha = 1.0f
        label.alpha = 1.0f
    }


    private fun handleLogout() {
        android.app.AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Yes") { _, _ ->

                getSharedPreferences("AllerScan", MODE_PRIVATE).edit().clear().apply()


                val intent = android.content.Intent(this, SignInActivity::class.java)
                intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or
                        android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
