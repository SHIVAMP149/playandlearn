package com.playandlearn.kids

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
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

        playEntranceAnimations()
        updateUI()

        binding.btnAction.setOnClickListener {
            val bounceAnim = AnimationUtils.loadAnimation(this, R.anim.bounce)
            binding.btnAction.startAnimation(bounceAnim)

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
            val fadeOut = AnimationUtils.loadAnimation(this, R.anim.fade_out)
            val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
            binding.tvTitle.startAnimation(fadeOut)
            Handler(Looper.getMainLooper()).postDelayed({
                updateUI()
                binding.tvTitle.startAnimation(fadeIn)
            }, 300)
        }
    }

    private fun playEntranceAnimations() {
        val zoomIn = AnimationUtils.loadAnimation(this, R.anim.zoom_in)
        val slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up)
        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)

        binding.tvMascot.startAnimation(zoomIn)

        Handler(Looper.getMainLooper()).postDelayed({
            binding.tvTitle.startAnimation(slideUp)
        }, 200)

        Handler(Looper.getMainLooper()).postDelayed({
            binding.etEmail.startAnimation(slideUp)
        }, 350)

        Handler(Looper.getMainLooper()).postDelayed({
            binding.etPassword.startAnimation(slideUp)
        }, 450)

        Handler(Looper.getMainLooper()).postDelayed({
            binding.btnAction.startAnimation(slideUp)
            binding.tvToggleMode.startAnimation(fadeIn)
        }, 550)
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
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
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
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Oops! ${e.message} 😕", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
