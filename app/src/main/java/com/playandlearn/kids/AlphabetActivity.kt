package com.playandlearn.kids

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.playandlearn.kids.databinding.ActivityAlphabetBinding
import com.playandlearn.kids.models.LearningItem
import java.util.Locale

class AlphabetActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var binding: ActivityAlphabetBinding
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

    private val alphabetItems = listOf(
        LearningItem(1, "🍎", "A - Apple", "Apple", category = "alphabet"),
        LearningItem(2, "🏀", "B - Ball", "Ball", category = "alphabet"),
        LearningItem(3, "🐱", "C - Cat", "Cat", category = "alphabet"),
        LearningItem(4, "🐶", "D - Dog", "Dog", category = "alphabet"),
        LearningItem(5, "🐘", "E - Elephant", "Elephant", category = "alphabet"),
        LearningItem(6, "🐸", "F - Frog", "Frog", category = "alphabet"),
        LearningItem(7, "🍇", "G - Grape", "Grape", category = "alphabet"),
        LearningItem(8, "🏠", "H - House", "House", category = "alphabet"),
        LearningItem(9, "🍦", "I - Ice Cream", "Ice Cream", category = "alphabet"),
        LearningItem(10, "🤹", "J - Juggler", "Juggler", category = "alphabet"),
        LearningItem(11, "🪁", "K - Kite", "Kite", category = "alphabet"),
        LearningItem(12, "🦁", "L - Lion", "Lion", category = "alphabet"),
        LearningItem(13, "🌙", "M - Moon", "Moon", category = "alphabet"),
        LearningItem(14, "🥜", "N - Nut", "Nut", category = "alphabet"),
        LearningItem(15, "🦉", "O - Owl", "Owl", category = "alphabet"),
        LearningItem(16, "🐧", "P - Penguin", "Penguin", category = "alphabet"),
        LearningItem(17, "👑", "Q - Queen", "Queen", category = "alphabet"),
        LearningItem(18, "🌈", "R - Rainbow", "Rainbow", category = "alphabet"),
        LearningItem(19, "☀️", "S - Sun", "Sun", category = "alphabet"),
        LearningItem(20, "🐯", "T - Tiger", "Tiger", category = "alphabet"),
        LearningItem(21, "☂️", "U - Umbrella", "Umbrella", category = "alphabet"),
        LearningItem(22, "🎻", "V - Violin", "Violin", category = "alphabet"),
        LearningItem(23, "🌊", "W - Wave", "Wave", category = "alphabet"),
        LearningItem(24, "🎸", "X - Xylophone", "Xylophone", category = "alphabet"),
        LearningItem(25, "🧶", "Y - Yarn", "Yarn", category = "alphabet"),
        LearningItem(26, "🦓", "Z - Zebra", "Zebra", category = "alphabet")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAlphabetBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tts = TextToSpeech(this, this)

        val slideDown = AnimationUtils.loadAnimation(this, R.anim.slide_up)
        binding.tvHeader.startAnimation(slideDown)

        binding.tvItemCount.text = getString(R.string.showing_items, alphabetItems.size)

        binding.btnBack.setOnClickListener {
            finish()
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }

        binding.cardItem.setOnClickListener {
            val bounceAnim = AnimationUtils.loadAnimation(this, R.anim.bounce)
            binding.cardItem.startAnimation(bounceAnim)
            speak(alphabetItems[currentIndex].description)
            Handler(Looper.getMainLooper()).postDelayed({
                showNext()
            }, 1000)
        }

        binding.btnNext.setOnClickListener { showNext() }
        binding.btnPrevious.setOnClickListener { showPrevious() }

        showItem(currentIndex, animate = false)

        FirebaseHelper.getInstance().saveProgress("alphabets", true)
    }

    private fun showItem(index: Int, animate: Boolean = true) {
        val item = alphabetItems[index]
        binding.tvEmoji.text = item.emoji
        binding.tvItemName.text = item.name
        binding.tvCounter.text = getString(R.string.progress_counter, index + 1, alphabetItems.size)
        binding.progressBar.progress = ((index + 1) * 100) / alphabetItems.size
        binding.tvEncouragement.text = encouragements[index % encouragements.size]

        binding.btnPrevious.isEnabled = index > 0
        binding.btnPrevious.alpha = if (index > 0) 1f else 0.4f

        if (index == alphabetItems.size - 1) {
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
        if (currentIndex < alphabetItems.size - 1) {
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
