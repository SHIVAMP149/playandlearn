package com.playandlearn.kids

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.playandlearn.kids.databinding.ActivityNumbersBinding
import com.playandlearn.kids.models.LearningItem
import java.util.Locale

class NumbersActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var binding: ActivityNumbersBinding
    private lateinit var tts: TextToSpeech
    private var currentIndex = 0

    private val encouragements by lazy {
        listOf(
            getString(R.string.encourage_great),
            getString(R.string.encourage_awesome),
            getString(R.string.encourage_amazing),
            getString(R.string.encourage_fantastic),
            getString(R.string.encourage_wonderful)
        )
    }

    private val numberItems = listOf(
        LearningItem(1, "1️⃣", "1 - One", "One", category = "numbers"),
        LearningItem(2, "2️⃣", "2 - Two", "Two", category = "numbers"),
        LearningItem(3, "3️⃣", "3 - Three", "Three", category = "numbers"),
        LearningItem(4, "4️⃣", "4 - Four", "Four", category = "numbers"),
        LearningItem(5, "5️⃣", "5 - Five", "Five", category = "numbers"),
        LearningItem(6, "6️⃣", "6 - Six", "Six", category = "numbers"),
        LearningItem(7, "7️⃣", "7 - Seven", "Seven", category = "numbers"),
        LearningItem(8, "8️⃣", "8 - Eight", "Eight", category = "numbers"),
        LearningItem(9, "9️⃣", "9 - Nine", "Nine", category = "numbers"),
        LearningItem(10, "🔟", "10 - Ten", "Ten", category = "numbers"),
        LearningItem(11, "1️⃣1️⃣", "11 - Eleven", "Eleven", category = "numbers"),
        LearningItem(12, "1️⃣2️⃣", "12 - Twelve", "Twelve", category = "numbers"),
        LearningItem(13, "1️⃣3️⃣", "13 - Thirteen", "Thirteen", category = "numbers"),
        LearningItem(14, "1️⃣4️⃣", "14 - Fourteen", "Fourteen", category = "numbers"),
        LearningItem(15, "1️⃣5️⃣", "15 - Fifteen", "Fifteen", category = "numbers"),
        LearningItem(16, "1️⃣6️⃣", "16 - Sixteen", "Sixteen", category = "numbers"),
        LearningItem(17, "1️⃣7️⃣", "17 - Seventeen", "Seventeen", category = "numbers"),
        LearningItem(18, "1️⃣8️⃣", "18 - Eighteen", "Eighteen", category = "numbers"),
        LearningItem(19, "1️⃣9️⃣", "19 - Nineteen", "Nineteen", category = "numbers"),
        LearningItem(20, "2️⃣0️⃣", "20 - Twenty", "Twenty", category = "numbers")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNumbersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tts = TextToSpeech(this, this)

        val slideDown = AnimationUtils.loadAnimation(this, R.anim.slide_up)
        binding.tvHeader.startAnimation(slideDown)

        binding.tvItemCount.text = getString(R.string.showing_items, numberItems.size)

        binding.btnBack.setOnClickListener {
            finish()
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }

        binding.cardItem.setOnClickListener {
            val bounceAnim = AnimationUtils.loadAnimation(this, R.anim.bounce)
            binding.cardItem.startAnimation(bounceAnim)
            speak(numberItems[currentIndex].description)
            Handler(Looper.getMainLooper()).postDelayed({
                showNext()
            }, 1000)
        }

        binding.btnNext.setOnClickListener { showNext() }
        binding.btnPrevious.setOnClickListener { showPrevious() }

        showItem(currentIndex, animate = false)

        FirebaseHelper.getInstance().saveProgress("numbers", true)
    }

    private fun showItem(index: Int, animate: Boolean = true) {
        val item = numberItems[index]
        binding.tvEmoji.text = item.emoji
        binding.tvItemName.text = item.name
        binding.tvCounter.text = getString(R.string.progress_counter, index + 1, numberItems.size)
        binding.progressBar.progress = ((index + 1) * 100) / numberItems.size
        binding.tvEncouragement.text = encouragements[index % encouragements.size]

        binding.btnPrevious.isEnabled = index > 0
        binding.btnPrevious.alpha = if (index > 0) 1f else 0.4f

        if (index == numberItems.size - 1) {
            binding.btnNext.text = getString(R.string.btn_finish)
        } else {
            binding.btnNext.text = getString(R.string.btn_next)
        }

        if (animate) {
            val scaleUp = AnimationUtils.loadAnimation(this, R.anim.scale_up)
            binding.cardItem.startAnimation(scaleUp)
        }
    }

    private fun showNext() {
        if (currentIndex < numberItems.size - 1) {
            currentIndex++
            val slideOut = AnimationUtils.loadAnimation(this, R.anim.card_slide_out_left)
            binding.cardItem.startAnimation(slideOut)
            Handler(Looper.getMainLooper()).postDelayed({
                showItem(currentIndex)
            }, 200)
        } else {
            Toast.makeText(this, getString(R.string.all_done), Toast.LENGTH_LONG).show()
            val celebrate = AnimationUtils.loadAnimation(this, R.anim.celebrate_bounce)
            binding.cardItem.startAnimation(celebrate)
        }
    }

    private fun showPrevious() {
        if (currentIndex > 0) {
            currentIndex--
            val slideOut = AnimationUtils.loadAnimation(this, R.anim.card_slide_out_right)
            binding.cardItem.startAnimation(slideOut)
            Handler(Looper.getMainLooper()).postDelayed({
                showItem(currentIndex)
            }, 200)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale.US
        } else {
            Toast.makeText(this, "TTS initialization failed", Toast.LENGTH_SHORT).show()
        }
    }

    private fun speak(text: String) {
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    override fun onDestroy() {
        tts.stop()
        tts.shutdown()
        super.onDestroy()
    }
}
