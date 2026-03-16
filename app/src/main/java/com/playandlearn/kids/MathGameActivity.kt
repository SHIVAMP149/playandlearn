package com.playandlearn.kids

import android.animation.ObjectAnimator
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.playandlearn.kids.databinding.ActivityMathGameBinding
import kotlin.random.Random

class MathGameActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMathGameBinding
    private var currentQuestion = 0
    private var score = 0
    private var streak = 0
    private var answered = false
    private val totalQuestions = 10

    private data class MathQuestion(
        val num1: Int,
        val num2: Int,
        val operator: String,
        val correctAnswer: Int,
        val options: List<Int>
    )

    private val questions = mutableListOf<MathQuestion>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMathGameBinding.inflate(layoutInflater)
        setContentView(binding.root)

        generateQuestions()

        binding.btnBack.setOnClickListener {
            showExitConfirmation()
        }
        binding.btnBack.contentDescription = getString(R.string.cd_back_button)

        showQuestion()
    }

    private fun generateQuestions() {
        questions.clear()
        repeat(totalQuestions) {
            val isAddition = Random.nextBoolean()
            if (isAddition) {
                val num1 = Random.nextInt(1, 11)
                val num2 = Random.nextInt(1, 11)
                val correctAnswer = num1 + num2
                val options = generateOptions(correctAnswer, 2, 20)
                questions.add(MathQuestion(num1, num2, "+", correctAnswer, options))
            } else {
                val num2 = Random.nextInt(1, 10)
                val num1 = Random.nextInt(num2, num2 + 10)
                val correctAnswer = num1 - num2
                val options = generateOptions(correctAnswer, 0, 18)
                questions.add(MathQuestion(num1, num2, "-", correctAnswer, options))
            }
        }
    }

    private fun generateOptions(correct: Int, min: Int, max: Int): List<Int> {
        val options = mutableSetOf(correct)
        while (options.size < 4) {
            val wrong = Random.nextInt(min, max + 1)
            if (wrong != correct) {
                options.add(wrong)
            }
        }
        return options.shuffled()
    }

    private fun showQuestion() {
        answered = false
        val question = questions[currentQuestion]

        binding.tvQuestionNumber.text = getString(R.string.daily_question_count, currentQuestion + 1, totalQuestions)
        binding.tvScore.text = "⭐ Score: $score"
        binding.tvEmoji.text = if (question.operator == "+") "➕" else "➖"
        binding.tvQuestion.text = getString(R.string.math_question_format, question.num1, question.operator, question.num2)

        val bounceAnim = AnimationUtils.loadAnimation(this, R.anim.bounce)
        binding.tvEmoji.startAnimation(bounceAnim)

        val slideIn = AnimationUtils.loadAnimation(this, R.anim.slide_in_right)
        binding.tvQuestion.startAnimation(slideIn)

        val targetProgress = ((currentQuestion.toFloat() / totalQuestions) * 100).toInt()
        ObjectAnimator.ofInt(binding.progressBar, "progress", binding.progressBar.progress, targetProgress).apply {
            duration = 500
            start()
        }

        val optionButtons = listOf(binding.btnOption1, binding.btnOption2, binding.btnOption3, binding.btnOption4)
        optionButtons.forEachIndexed { index, button ->
            button.text = question.options[index].toString()
            button.setBackgroundColor(Color.parseColor("#FF9F1C"))
            button.setTextColor(Color.WHITE)
            button.isEnabled = true
            button.alpha = 0f
            button.animate().alpha(1f).setStartDelay((index * 100 + 200).toLong()).setDuration(300).start()
            button.setOnClickListener { checkAnswer(question.options[index], question.correctAnswer) }
        }
    }

    private fun checkAnswer(selected: Int, correct: Int) {
        if (answered) return
        answered = true

        val optionButtons = listOf(binding.btnOption1, binding.btnOption2, binding.btnOption3, binding.btnOption4)
        optionButtons.forEach { it.isEnabled = false }

        val selectedButton = optionButtons.first { it.text.toString() == selected.toString() }
        val correctButton = optionButtons.first { it.text.toString() == correct.toString() }

        if (selected == correct) {
            score++
            streak++
            selectedButton.setBackgroundColor(Color.parseColor("#4CAF50"))
            val pulseAnim = AnimationUtils.loadAnimation(this, R.anim.pulse)
            selectedButton.startAnimation(pulseAnim)
            binding.tvFeedback.text = "✅ Correct! Great job!"
            binding.tvFeedback.setTextColor(Color.parseColor("#4CAF50"))
            if (streak >= 2) {
                binding.tvStreak.text = getString(R.string.math_streak, streak)
                binding.tvStreak.visibility = android.view.View.VISIBLE
                val streakAnim = AnimationUtils.loadAnimation(this, R.anim.scale_up)
                binding.tvStreak.startAnimation(streakAnim)
            }
            val scoreAnim = AnimationUtils.loadAnimation(this, R.anim.scale_up)
            binding.tvScore.startAnimation(scoreAnim)
            binding.tvScore.text = "⭐ Score: $score"
        } else {
            streak = 0
            binding.tvStreak.visibility = android.view.View.GONE
            selectedButton.setBackgroundColor(Color.parseColor("#F44336"))
            correctButton.setBackgroundColor(Color.parseColor("#4CAF50"))
            val shakeAnim = AnimationUtils.loadAnimation(this, R.anim.shake)
            selectedButton.startAnimation(shakeAnim)
            binding.tvFeedback.text = "❌ Not quite! The answer is: $correct"
            binding.tvFeedback.setTextColor(Color.parseColor("#F44336"))
        }

        Handler(Looper.getMainLooper()).postDelayed({
            currentQuestion++
            if (currentQuestion < totalQuestions) {
                binding.tvFeedback.text = ""
                showQuestion()
            } else {
                goToResult()
            }
        }, 1500)
    }

    private fun goToResult() {
        FirebaseHelper.getInstance().saveQuizScore("mathQuiz", score)
        FirebaseHelper.getInstance().saveProgress("math", true)
        if (score >= 7) {
            FirebaseHelper.getInstance().addStars(2)
        } else {
            FirebaseHelper.getInstance().addStars(1)
        }

        val intent = Intent(this, ResultActivity::class.java)
        intent.putExtra("SCORE", score)
        intent.putExtra("TOTAL", totalQuestions)
        startActivity(intent)
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        finish()
    }

    private fun showExitConfirmation() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.quiz_exit_title))
            .setMessage(getString(R.string.quiz_exit_message))
            .setPositiveButton(getString(R.string.quiz_exit_yes)) { _, _ ->
                finish()
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
            }
            .setNegativeButton(getString(R.string.quiz_exit_no), null)
            .setCancelable(false)
            .show()
    }

    @Deprecated("Use OnBackPressedCallback instead")
    override fun onBackPressed() {
        showExitConfirmation()
    }
}
