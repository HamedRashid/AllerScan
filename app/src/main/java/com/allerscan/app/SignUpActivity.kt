package com.allerscan.app

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.allerscan.app.databinding.ActivitySignUpBinding
import com.allerscan.app.repository.UserRepository

class SignUpActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignUpBinding
    private lateinit var userRepository: UserRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignUpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        userRepository = UserRepository(this)
        setupListeners()
    }

    private fun setupListeners() {
        binding.signUpButton.setOnClickListener {
            handleSignUp()
        }

        binding.signInLink.setOnClickListener {
            finish()
        }
    }

    private fun handleSignUp() {
        val name = binding.nameInput.text.toString().trim()
        val email = binding.emailInput.text.toString().trim()
        val password = binding.passwordInput.text.toString()

        if (!validateInputs(name, email, password)) return

        val userId = userRepository.registerUser(name, email, password)

        if (userId > 0) {
            Toast.makeText(this, "Account created successfully!", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Email already exists", Toast.LENGTH_SHORT).show()
        }
    }

    private fun validateInputs(name: String, email: String, password: String): Boolean {
        if (name.isEmpty()) {
            binding.nameInput.error = "Name is required"
            return false
        }

        if (email.isEmpty()) {
            binding.emailInput.error = "Email is required"
            return false
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.emailInput.error = "Invalid email format"
            return false
        }

        if (password.isEmpty()) {
            binding.passwordInput.error = "Password is required"
            return false
        }

        if (password.length < 6) {
            binding.passwordInput.error = "Password must be at least 6 characters"
            return false
        }

        return true
    }
}