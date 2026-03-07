package com.playandlearn.kids

import android.animation.ObjectAnimator
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.playandlearn.kids.databinding.ActivityQuizBinding
import com.playandlearn.kids.models.QuizQuestion

class QuizActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQuizBinding
    private var currentQuestionIndex = 0
    private var score = 0
    private var streak = 0
    private var answered = false

    private val allQuestions = listOf(
        QuizQuestion("What animal says 'Woof'?", listOf("Cat", "Dog", "Bird", "Fish"), 1, "animals", "🐶"),
        QuizQuestion("What color is the sky?", listOf("Red", "Green", "Blue", "Yellow"), 2, "colors", "🔵"),
        QuizQuestion("What comes after number 4?", listOf("3", "6", "5", "7"), 2, "numbers", "5️⃣"),
        QuizQuestion("Which letter comes first in the alphabet?", listOf("B", "C", "A", "D"), 2, "alphabet", "🔤"),
        QuizQuestion("What animal has a long neck?", listOf("Dog", "Cat", "Giraffe", "Fish"), 2, "animals", "🦒"),
        QuizQuestion("What color is a banana?", listOf("Red", "Yellow", "Blue", "Green"), 1, "colors", "🟡"),
        QuizQuestion("How many legs does a dog have?", listOf("2", "6", "8", "4"), 3, "numbers", "4️⃣"),
        QuizQuestion("Which letter does 'Apple' start with?", listOf("B", "C", "A", "D"), 2, "alphabet", "🍎"),
        QuizQuestion("What animal is called the King of the jungle?", listOf("Tiger", "Bear", "Lion", "Elephant"), 2, "animals", "🦁"),
        QuizQuestion("What color is grass?", listOf("Blue", "Red", "Yellow", "Green"), 3, "colors", "🟢"),
        QuizQuestion("What comes after 9?", listOf("8", "11", "10", "12"), 2, "numbers", "🔟"),
        QuizQuestion("Which letter does 'Ball' start with?", listOf("A", "B", "C", "D"), 1, "alphabet", "🏀"),
        QuizQuestion("Which animal has black and white stripes?", listOf("Lion", "Tiger", "Zebra", "Bear"), 2, "animals", "🦓"),
        QuizQuestion("What color is the sun?", listOf("Blue", "Yellow", "Green", "Red"), 1, "colors", "🟡"),
        QuizQuestion("What is 2 + 3?", listOf("4", "6", "5", "7"), 2, "numbers", "5️⃣")
    ).shuffled().take(10)

    private val optionButtons get() = listOf(
        binding.btnOption1, binding.btnOption2, binding.btnOption3, binding.btnOption4
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuizBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener {
            finish()
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }

        showQuestion()
    }

    private fun showQuestion() {
        answered = false
        val question = allQuestions[currentQuestionIndex]

        binding.tvQuestionNumber.text = "Question ${currentQuestionIndex + 1} / ${allQuestions.size}"
        binding.tvScore.text = "⭐ Score: $score"
        binding.tvQuestion.text = question.question
        binding.tvEmoji.text = question.emoji

        val bounceAnim = AnimationUtils.loadAnimation(this, R.anim.bounce)
        binding.tvEmoji.startAnimation(bounceAnim)

        val slideIn = AnimationUtils.loadAnimation(this, R.anim.slide_in_right)
        binding.tvQuestion.startAnimation(slideIn)

        val targetProgress = ((currentQuestionIndex.toFloat() / allQuestions.size) * 100).toInt()
        ObjectAnimator.ofInt(binding.progressBar, "progress", binding.progressBar.progress, targetProgress).apply {
            duration = 500
            start()
        }

        optionButtons.forEachIndexed { index, button ->
            button.text = question.options[index]
            button.setBackgroundColor(Color.parseColor("#6C63FF"))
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

        optionButtons.forEach { it.isEnabled = false }

        if (selectedIndex == correctIndex) {
            score++
            streak++
            optionButtons[selectedIndex].setBackgroundColor(Color.parseColor("#4CAF50"))
            val pulseAnim = AnimationUtils.loadAnimation(this, R.anim.pulse)
            optionButtons[selectedIndex].startAnimation(pulseAnim)
            binding.tvFeedback.text = "✅ Correct! Great job!"
            binding.tvFeedback.setTextColor(Color.parseColor("#4CAF50"))
            if (streak >= 2) {
                binding.tvStreak.text = getString(R.string.streak_label, streak)
                binding.tvStreak.visibility = android.view.View.VISIBLE
                val scaleUp = AnimationUtils.loadAnimation(this, R.anim.scale_up)
                binding.tvStreak.startAnimation(scaleUp)
            }
            val scaleUp = AnimationUtils.loadAnimation(this, R.anim.scale_up)
            binding.tvScore.startAnimation(scaleUp)
            binding.tvScore.text = "⭐ Score: $score"
        } else {
            streak = 0
            binding.tvStreak.visibility = android.view.View.GONE
            optionButtons[selectedIndex].setBackgroundColor(Color.parseColor("#F44336"))
            optionButtons[correctIndex].setBackgroundColor(Color.parseColor("#4CAF50"))
            val shakeAnim = AnimationUtils.loadAnimation(this, R.anim.shake)
            optionButtons[selectedIndex].startAnimation(shakeAnim)
            binding.tvFeedback.text = "❌ Not quite! The answer is: ${allQuestions[currentQuestionIndex].options[correctIndex]}"
            binding.tvFeedback.setTextColor(Color.parseColor("#F44336"))
        }

        Handler(Looper.getMainLooper()).postDelayed({
            currentQuestionIndex++
            if (currentQuestionIndex < allQuestions.size) {
                binding.tvFeedback.text = ""
                showQuestion()
            } else {
                goToResult()
            }
        }, 1500)
    }

    private fun goToResult() {
        val intent = Intent(this, ResultActivity::class.java)
        intent.putExtra("SCORE", score)
        intent.putExtra("TOTAL", allQuestions.size)
        startActivity(intent)
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        finish()
    }

    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
