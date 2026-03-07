package com.playandlearn.kids

import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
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

        binding.tvPercentage.text = "0%"
        binding.tvScore.text = "0 / $total"

        val stars = when {
            percentage >= 90 -> "⭐⭐⭐⭐⭐"
            percentage >= 70 -> "⭐⭐⭐⭐"
            percentage >= 50 -> "⭐⭐⭐"
            percentage >= 30 -> "⭐⭐"
            else -> "⭐"
        }

        val message = when {
            percentage >= 90 -> getString(R.string.msg_perfect)
            percentage >= 70 -> getString(R.string.msg_great)
            percentage >= 50 -> getString(R.string.msg_good)
            else -> getString(R.string.msg_keep_trying)
        }

        playEntranceAnimations(score, total, percentage, stars, message)

        FirebaseHelper.getInstance().saveQuizScore("mixedQuiz", score)

        binding.btnTryAgain.setOnClickListener {
            startActivity(Intent(this, QuizActivity::class.java))
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
            finish()
        }
        binding.btnGoHome.setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
            finish()
        }
    }

    private fun playEntranceAnimations(score: Int, total: Int, percentage: Int, stars: String, message: String) {
        val zoomIn = AnimationUtils.loadAnimation(this, R.anim.zoom_in)
        binding.tvTitle.startAnimation(zoomIn)

        Handler(Looper.getMainLooper()).postDelayed({
            val rotateStar = AnimationUtils.loadAnimation(this, R.anim.rotate_star)
            binding.tvStars.text = stars
            binding.tvStars.startAnimation(rotateStar)
        }, 300)

        Handler(Looper.getMainLooper()).postDelayed({
            val scoreAnimator = ValueAnimator.ofInt(0, score)
            scoreAnimator.duration = 1000
            scoreAnimator.addUpdateListener { animator ->
                val current = animator.animatedValue as Int
                binding.tvScore.text = "$current / $total"
            }
            scoreAnimator.start()

            val percentAnimator = ValueAnimator.ofInt(0, percentage)
            percentAnimator.duration = 1000
            percentAnimator.addUpdateListener { animator ->
                val current = animator.animatedValue as Int
                binding.tvPercentage.text = "$current%"
            }
            percentAnimator.start()
        }, 500)

        Handler(Looper.getMainLooper()).postDelayed({
            binding.tvMessage.text = message
            val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
            binding.tvMessage.startAnimation(fadeIn)
        }, 800)

        Handler(Looper.getMainLooper()).postDelayed({
            val slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up)
            binding.btnTryAgain.startAnimation(slideUp)
            binding.btnGoHome.startAnimation(slideUp)
        }, 1000)

        if (percentage >= 70) {
            Handler(Looper.getMainLooper()).postDelayed({
                binding.confettiView.start()
                binding.tvCelebration.text = "🎉🎊⭐🏆🎉"
                val scaleUp = AnimationUtils.loadAnimation(this, R.anim.scale_up)
                binding.tvCelebration.startAnimation(scaleUp)
                binding.tvCelebration.visibility = android.view.View.VISIBLE
            }, 600)
        }
    }

    override fun onDestroy() {
        binding.confettiView.stop()
        super.onDestroy()
    }

    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
