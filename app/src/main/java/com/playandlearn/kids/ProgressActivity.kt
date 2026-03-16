package com.playandlearn.kids

import android.animation.ObjectAnimator
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.playandlearn.kids.databinding.ActivityProgressBinding

class ProgressActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProgressBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProgressBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener {
            finish()
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }

        playEntranceAnimations()
        loadProgress()
        loadScores()
    }

    private fun playEntranceAnimations() {
        val slideInLeft = AnimationUtils.loadAnimation(this, R.anim.slide_in_left)
        val slideInRight = AnimationUtils.loadAnimation(this, R.anim.slide_in_right)

        binding.cardAlphabetProgress.startAnimation(slideInLeft)
        Handler(Looper.getMainLooper()).postDelayed({
            binding.cardNumbersProgress.startAnimation(slideInRight)
        }, 150)
        Handler(Looper.getMainLooper()).postDelayed({
            binding.cardColorsProgress.startAnimation(slideInLeft)
        }, 300)
        Handler(Looper.getMainLooper()).postDelayed({
            binding.cardAnimalsProgress.startAnimation(slideInRight)
        }, 450)
        Handler(Looper.getMainLooper()).postDelayed({
            binding.cardShapesProgress.startAnimation(slideInLeft)
        }, 600)
        Handler(Looper.getMainLooper()).postDelayed({
            binding.cardMathProgress.startAnimation(slideInRight)
        }, 750)
    }

    private fun loadProgress() {
        FirebaseHelper.getInstance().getProgress { progress ->
            if (progress != null) {
                binding.tvAlphabetStatus.text = if (progress.alphabetsCompleted) "✅ Completed!" else "⏳ Not started"
                binding.tvNumbersStatus.text = if (progress.numbersCompleted) "✅ Completed!" else "⏳ Not started"
                binding.tvColorsStatus.text = if (progress.colorsCompleted) "✅ Completed!" else "⏳ Not started"
                binding.tvAnimalsStatus.text = if (progress.animalsCompleted) "✅ Completed!" else "⏳ Not started"
                binding.tvShapesStatus.text = if (progress.shapesCompleted) "✅ Completed!" else "⏳ Not started"
                binding.tvMathStatus.text = if (progress.mathCompleted) "✅ Completed!" else "⏳ Not started"

                animateProgressBar(binding.progressBarAlphabet, if (progress.alphabetsCompleted) 100 else 0)
                animateProgressBar(binding.progressBarNumbers, if (progress.numbersCompleted) 100 else 0)
                animateProgressBar(binding.progressBarColors, if (progress.colorsCompleted) 100 else 0)
                animateProgressBar(binding.progressBarAnimals, if (progress.animalsCompleted) 100 else 0)
                animateProgressBar(binding.progressBarShapes, if (progress.shapesCompleted) 100 else 0)
                animateProgressBar(binding.progressBarMath, if (progress.mathCompleted) 100 else 0)

                binding.tvTotalStars.text = getString(R.string.total_stars, progress.totalStars)
            } else {
                Toast.makeText(this, "Could not load progress", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun animateProgressBar(progressBar: android.widget.ProgressBar, targetValue: Int) {
        ObjectAnimator.ofInt(progressBar, "progress", 0, targetValue).apply {
            duration = 1000
            start()
        }
    }

    private fun loadScores() {
        FirebaseHelper.getInstance().getQuizScores { scores ->
            if (scores != null) {
                binding.tvAlphabetScore.text = "Alphabet Quiz: ${scores.alphabetQuiz} / 10"
                binding.tvNumbersScore.text = "Numbers Quiz: ${scores.numbersQuiz} / 10"
                binding.tvAnimalsScore.text = "Animals Quiz: ${scores.animalsQuiz} / 10"
                binding.tvColorsScore.text = "Colors Quiz: ${scores.colorsQuiz} / 10"
                binding.tvMathScore.text = "Math Game: ${scores.mathQuiz} / 10"
                binding.tvDailyChallengeScore.text = "Daily Challenge: ${scores.dailyChallenge} / 5"
            }
        }
    }

    @Deprecated("Use OnBackPressedCallback instead")
    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
