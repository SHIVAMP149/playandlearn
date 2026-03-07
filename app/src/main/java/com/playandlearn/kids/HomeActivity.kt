package com.playandlearn.kids

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.playandlearn.kids.databinding.ActivityHomeBinding

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val user = FirebaseAuth.getInstance().currentUser
        val name = user?.email?.substringBefore("@") ?: "Friend"
        binding.tvWelcome.text = "Hello, $name! 👋"

        binding.cardAlphabets.setOnClickListener {
            startActivity(Intent(this, AlphabetActivity::class.java))
        }
        binding.cardNumbers.setOnClickListener {
            startActivity(Intent(this, NumbersActivity::class.java))
        }
        binding.cardColors.setOnClickListener {
            startActivity(Intent(this, ColorsActivity::class.java))
        }
        binding.cardAnimals.setOnClickListener {
            startActivity(Intent(this, AnimalsActivity::class.java))
        }
        binding.btnQuiz.setOnClickListener {
            startActivity(Intent(this, QuizActivity::class.java))
        }
        binding.btnProgress.setOnClickListener {
            startActivity(Intent(this, ProgressActivity::class.java))
        }
        binding.btnLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            Toast.makeText(this, "See you next time! 👋", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
