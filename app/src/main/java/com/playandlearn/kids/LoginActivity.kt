package com.playandlearn.kids

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.playandlearn.kids.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val auth = FirebaseAuth.getInstance()
    private var isLoginMode = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        updateUI()

        binding.btnAction.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields! 📝", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (password.length < 6) {
                Toast.makeText(this, "Password must be at least 6 characters! 🔒", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (isLoginMode) loginUser(email, password)
            else signupUser(email, password)
        }

        binding.tvToggleMode.setOnClickListener {
            isLoginMode = !isLoginMode
            updateUI()
        }
    }

    private fun updateUI() {
        if (isLoginMode) {
            binding.tvTitle.text = "Welcome Back! 👋"
            binding.btnAction.text = "Login 🚀"
            binding.tvToggleMode.text = "New here? Sign Up!"
        } else {
            binding.tvTitle.text = "Join the Fun! 🎉"
            binding.btnAction.text = "Sign Up 🌟"
            binding.tvToggleMode.text = "Already have an account? Login!"
        }
    }

    private fun loginUser(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                Toast.makeText(this, "Welcome back! 🎉", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, HomeActivity::class.java))
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Oops! ${e.message} 😕", Toast.LENGTH_SHORT).show()
            }
    }

    private fun signupUser(email: String, password: String) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                val displayName = email.substringBefore("@")
                FirebaseHelper.getInstance().saveUserInfo(displayName, email)
                Toast.makeText(this, "Account created! Let's learn! 🎊", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, HomeActivity::class.java))
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Oops! ${e.message} 😕", Toast.LENGTH_SHORT).show()
            }
    }
}
