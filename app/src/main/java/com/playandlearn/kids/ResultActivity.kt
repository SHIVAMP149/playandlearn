package com.playandlearn.kids

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.playandlearn.kids.databinding.ActivityResultBinding

class ResultActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResultBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val score = intent.getIntExtra("SCORE", 0)
        val total = intent.getIntExtra("TOTAL", 10)
        val percentage = (score.toFloat() / total * 100).toInt()

        binding.tvScore.text = "$score / $total"
        binding.tvPercentage.text = "$percentage%"

        val stars = when {
            percentage >= 90 -> "⭐⭐⭐⭐⭐"
            percentage >= 70 -> "⭐⭐⭐⭐"
            percentage >= 50 -> "⭐⭐⭐"
            percentage >= 30 -> "⭐⭐"
            else -> "⭐"
        }
        binding.tvStars.text = stars

        val message = when {
            percentage >= 90 -> "Amazing! You're a superstar! 🏆"
            percentage >= 70 -> "Great job! Keep it up! 🎉"
            percentage >= 50 -> "Good effort! Practice more! 💪"
            else -> "Keep trying! You can do it! 🌟"
        }
        binding.tvMessage.text = message

        FirebaseHelper.getInstance().saveQuizScore("mixedQuiz", score)

        binding.btnTryAgain.setOnClickListener {
            startActivity(Intent(this, QuizActivity::class.java))
            finish()
        }
        binding.btnGoHome.setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }
    }
}
