package com.playandlearn.kids

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.playandlearn.kids.databinding.ActivityHomeBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val user = FirebaseAuth.getInstance().currentUser
        val name = user?.email?.substringBefore("@") ?: "Friend"

        val greeting = getDailyGreeting()
        binding.tvWelcome.text = "$greeting"
        binding.tvUserName.text = "Hello, $name! 👋"

        loadTotalStars()
        loadDailyStatus()
        playEntranceAnimations()

        binding.cardAlphabets.setOnClickListener {
            val bounce = AnimationUtils.loadAnimation(this, R.anim.bounce)
            it.startAnimation(bounce)
            Handler(Looper.getMainLooper()).postDelayed({
                startActivity(Intent(this, AlphabetActivity::class.java))
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
            }, 200)
        }
        binding.cardNumbers.setOnClickListener {
            val bounce = AnimationUtils.loadAnimation(this, R.anim.bounce)
            it.startAnimation(bounce)
            Handler(Looper.getMainLooper()).postDelayed({
                startActivity(Intent(this, NumbersActivity::class.java))
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
            }, 200)
        }
        binding.cardColors.setOnClickListener {
            val bounce = AnimationUtils.loadAnimation(this, R.anim.bounce)
            it.startAnimation(bounce)
            Handler(Looper.getMainLooper()).postDelayed({
                startActivity(Intent(this, ColorsActivity::class.java))
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
            }, 200)
        }
        binding.cardAnimals.setOnClickListener {
            val bounce = AnimationUtils.loadAnimation(this, R.anim.bounce)
            it.startAnimation(bounce)
            Handler(Looper.getMainLooper()).postDelayed({
                startActivity(Intent(this, AnimalsActivity::class.java))
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
            }, 200)
        }
        binding.cardShapes.setOnClickListener {
            val bounce = AnimationUtils.loadAnimation(this, R.anim.bounce)
            it.startAnimation(bounce)
            Handler(Looper.getMainLooper()).postDelayed({
                startActivity(Intent(this, ShapesActivity::class.java))
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
            }, 200)
        }
        binding.cardMath.setOnClickListener {
            val bounce = AnimationUtils.loadAnimation(this, R.anim.bounce)
            it.startAnimation(bounce)
            Handler(Looper.getMainLooper()).postDelayed({
                startActivity(Intent(this, MathGameActivity::class.java))
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
            }, 200)
        }
        binding.cardDailyChallenge.setOnClickListener {
            val bounce = AnimationUtils.loadAnimation(this, R.anim.bounce)
            it.startAnimation(bounce)
            Handler(Looper.getMainLooper()).postDelayed({
                startActivity(Intent(this, DailyChallengeActivity::class.java))
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
            }, 200)
        }
        binding.btnQuiz.setOnClickListener {
            startActivity(Intent(this, QuizActivity::class.java))
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }
        binding.btnProgress.setOnClickListener {
            startActivity(Intent(this, ProgressActivity::class.java))
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }
        binding.btnLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            Toast.makeText(this, "See you next time! 👋", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        loadTotalStars()
        loadDailyStatus()
    }

    private fun getDailyGreeting(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when {
            hour < 12 -> getString(R.string.greeting_morning)
            hour < 17 -> getString(R.string.greeting_afternoon)
            else -> getString(R.string.greeting_evening)
        }
    }

    private fun loadTotalStars() {
        FirebaseHelper.getInstance().getProgress { progress ->
            if (progress != null) {
                binding.tvTotalStars.text = "⭐ ${progress.totalStars}"
            }
        }
    }

    private fun loadDailyStatus() {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        FirebaseHelper.getInstance().getDailyChallengeStatus { completed, lastDate ->
            if (completed && lastDate == today) {
                binding.tvDailyStatus.text = getString(R.string.daily_completed)
            } else {
                binding.tvDailyStatus.text = getString(R.string.daily_not_completed)
            }
        }
    }

    private fun playEntranceAnimations() {
        val slideDown = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        val slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up)

        binding.tvWelcome.startAnimation(slideDown)
        binding.tvUserName.startAnimation(fadeIn)

        val cards = listOf(
            binding.cardAlphabets, binding.cardNumbers,
            binding.cardColors, binding.cardAnimals,
            binding.cardShapes, binding.cardMath,
            binding.cardDailyChallenge
        )
        cards.forEachIndexed { index, card ->
            Handler(Looper.getMainLooper()).postDelayed({
                val scaleUp = AnimationUtils.loadAnimation(this, R.anim.scale_up)
                card.startAnimation(scaleUp)
            }, (index * 120 + 200).toLong())
        }

        Handler(Looper.getMainLooper()).postDelayed({
            binding.btnQuiz.startAnimation(slideUp)
            binding.btnProgress.startAnimation(slideUp)
        }, 1100)
    }

    @Deprecated("Use OnBackPressedCallback instead")
    override fun onBackPressed() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.exit_title))
            .setMessage(getString(R.string.exit_message))
            .setPositiveButton(getString(R.string.exit_yes)) { _, _ ->
                super.onBackPressed()
            }
            .setNegativeButton(getString(R.string.exit_no), null)
            .setCancelable(false)
            .show()
    }
}
