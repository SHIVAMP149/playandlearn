package com.playandlearn.kids

import android.animation.ObjectAnimator
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.playandlearn.kids.databinding.ActivityDailyChallengeBinding
import com.playandlearn.kids.models.QuizQuestion
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class DailyChallengeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDailyChallengeBinding
    private var currentQuestionIndex = 0
    private var score = 0
    private var answered = false
    private val totalQuestions = 5

    private val dailyQuestions = mutableListOf<QuizQuestion>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDailyChallengeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        checkDailyStatus()

        binding.btnBack.setOnClickListener {
            showExitConfirmation()
        }
        binding.btnBack.contentDescription = getString(R.string.cd_back_button)
    }

    private fun checkDailyStatus() {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        FirebaseHelper.getInstance().getDailyChallengeStatus { completed, lastDate ->
            if (completed && lastDate == today) {
                Toast.makeText(this, getString(R.string.daily_completed), Toast.LENGTH_LONG).show()
                finish()
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
            } else {
                generateDailyQuestions()
                showQuestion()
            }
        }
    }

    private fun generateDailyQuestions() {
        dailyQuestions.clear()
        val allPossibleQuestions = mutableListOf<QuizQuestion>()

        // Mix of different question types for the daily challenge
        allPossibleQuestions.addAll(listOf(
            QuizQuestion("What shape has 3 sides?", listOf("Circle", "Triangle", "Square", "Star"), 1, "shapes", "🔺"),
            QuizQuestion("What animal lives in water?", listOf("Dog", "Cat", "Fish", "Bird"), 2, "animals", "🐟"),
            QuizQuestion("What color is a fire truck?", listOf("Blue", "Green", "Red", "Yellow"), 2, "colors", "🚒"),
            QuizQuestion("What letter does 'Dog' start with?", listOf("B", "C", "D", "E"), 2, "alphabet", "🐶"),
            QuizQuestion("What is 3 + 2?", listOf("4", "5", "6", "7"), 1, "math", "➕"),
            QuizQuestion("What shape is a ball?", listOf("Square", "Triangle", "Circle", "Star"), 2, "shapes", "⚽"),
            QuizQuestion("How many fingers on one hand?", listOf("3", "4", "5", "6"), 2, "numbers", "✋"),
            QuizQuestion("What animal says 'Moo'?", listOf("Dog", "Cow", "Cat", "Bird"), 1, "animals", "🐄"),
            QuizQuestion("What color are bananas?", listOf("Red", "Blue", "Yellow", "Green"), 2, "colors", "🍌"),
            QuizQuestion("What is 5 - 2?", listOf("2", "3", "4", "1"), 1, "math", "➖"),
            QuizQuestion("Which shape has 4 equal sides?", listOf("Triangle", "Circle", "Square", "Oval"), 2, "shapes", "⬜"),
            QuizQuestion("What animal has a trunk?", listOf("Giraffe", "Elephant", "Lion", "Monkey"), 1, "animals", "🐘")
        ))

        // Also add some math questions
        repeat(3) {
            val num1 = Random.nextInt(1, 8)
            val num2 = Random.nextInt(1, 5)
            val sum = num1 + num2
            val wrongOptions = mutableSetOf<Int>()
            while (wrongOptions.size < 3) {
                val wrong = Random.nextInt(2, 15)
                if (wrong != sum) wrongOptions.add(wrong)
            }
            val allOptions = (wrongOptions + sum).shuffled()
            val correctIndex = allOptions.indexOf(sum)
            allPossibleQuestions.add(
                QuizQuestion(
                    "What is $num1 + $num2?",
                    allOptions.map { it.toString() },
                    correctIndex,
                    "math",
                    "🔢"
                )
            )
        }

        // Recalculate correct answer index after shuffling
        val selected = allPossibleQuestions.shuffled().take(totalQuestions)
        dailyQuestions.addAll(selected)
    }

    private fun showQuestion() {
        answered = false
        val question = dailyQuestions[currentQuestionIndex]

        binding.tvQuestionNumber.text = getString(R.string.daily_question_count, currentQuestionIndex + 1, totalQuestions)
        binding.tvScore.text = "⭐ Score: $score"
        binding.tvQuestion.text = question.question
        binding.tvEmoji.text = question.emoji

        val bounceAnim = AnimationUtils.loadAnimation(this, R.anim.bounce)
        binding.tvEmoji.startAnimation(bounceAnim)

        val slideIn = AnimationUtils.loadAnimation(this, R.anim.slide_in_right)
        binding.tvQuestion.startAnimation(slideIn)

        val targetProgress = ((currentQuestionIndex.toFloat() / totalQuestions) * 100).toInt()
        ObjectAnimator.ofInt(binding.progressBar, "progress", binding.progressBar.progress, targetProgress).apply {
            duration = 500
            start()
        }

        val optionButtons = listOf(binding.btnOption1, binding.btnOption2, binding.btnOption3, binding.btnOption4)
        optionButtons.forEachIndexed { index, button ->
            button.text = question.options[index]
            button.setBackgroundColor(Color.parseColor("#00BCD4"))
            button.setTextColor(Color.WHITE)
            button.isEnabled = true
            button.alpha = 0f
            button.animate().alpha(1f).setStartDelay((index * 100 + 200).toLong()).setDuration(300).start()
            button.setOnClickListener { checkAnswer(index, question.correctAnswerIndex) }
        }
    }

    private fun checkAnswer(selectedIndex: Int, correctIndex: Int) {
        if (answered) return
        answered = true

        val optionButtons = listOf(binding.btnOption1, binding.btnOption2, binding.btnOption3, binding.btnOption4)
        optionButtons.forEach { it.isEnabled = false }

        if (selectedIndex == correctIndex) {
            score++
            optionButtons[selectedIndex].setBackgroundColor(Color.parseColor("#4CAF50"))
            val pulseAnim = AnimationUtils.loadAnimation(this, R.anim.pulse)
            optionButtons[selectedIndex].startAnimation(pulseAnim)
            binding.tvFeedback.text = "✅ Correct! Great job!"
            binding.tvFeedback.setTextColor(Color.parseColor("#4CAF50"))
            binding.tvScore.text = "⭐ Score: $score"
            val scaleUp = AnimationUtils.loadAnimation(this, R.anim.scale_up)
            binding.tvScore.startAnimation(scaleUp)
        } else {
            optionButtons[selectedIndex].setBackgroundColor(Color.parseColor("#F44336"))
            optionButtons[correctIndex].setBackgroundColor(Color.parseColor("#4CAF50"))
            val shakeAnim = AnimationUtils.loadAnimation(this, R.anim.shake)
            optionButtons[selectedIndex].startAnimation(shakeAnim)
            binding.tvFeedback.text = "❌ Not quite! The answer is: ${dailyQuestions[currentQuestionIndex].options[correctIndex]}"
            binding.tvFeedback.setTextColor(Color.parseColor("#F44336"))
        }

        Handler(Looper.getMainLooper()).postDelayed({
            currentQuestionIndex++
            if (currentQuestionIndex < totalQuestions) {
                binding.tvFeedback.text = ""
                showQuestion()
            } else {
                completeDailyChallenge()
            }
        }, 1500)
    }

    private fun completeDailyChallenge() {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        FirebaseHelper.getInstance().saveDailyChallengeCompleted(today)
        FirebaseHelper.getInstance().saveQuizScore("dailyChallenge", score)
        FirebaseHelper.getInstance().addStars(3)

        Toast.makeText(this, getString(R.string.daily_reward), Toast.LENGTH_LONG).show()

        val intent = android.content.Intent(this, ResultActivity::class.java)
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
