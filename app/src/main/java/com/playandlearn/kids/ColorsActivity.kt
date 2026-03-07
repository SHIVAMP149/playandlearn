package com.playandlearn.kids

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.playandlearn.kids.databinding.ActivityColorsBinding
import com.playandlearn.kids.models.LearningItem
import java.util.Locale

class ColorsActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var binding: ActivityColorsBinding
    private lateinit var tts: TextToSpeech
    private var currentIndex = 0

    companion object {
        private const val RED_LUMINANCE_WEIGHT = 0.299
        private const val GREEN_LUMINANCE_WEIGHT = 0.587
        private const val BLUE_LUMINANCE_WEIGHT = 0.114
        private const val BRIGHTNESS_THRESHOLD = 150
    }

    private val encouragements by lazy {
        listOf(
            getString(R.string.encourage_great),
            getString(R.string.encourage_awesome),
            getString(R.string.encourage_amazing),
            getString(R.string.encourage_fantastic),
            getString(R.string.encourage_wonderful)
        )
    }

    private val colorItems = listOf(
        LearningItem(1, "🔴", "Red", "Red", Color.parseColor("#FF5252"), "colors"),
        LearningItem(2, "🟠", "Orange", "Orange", Color.parseColor("#FF6D00"), "colors"),
        LearningItem(3, "🟡", "Yellow", "Yellow", Color.parseColor("#FFD600"), "colors"),
        LearningItem(4, "🟢", "Green", "Green", Color.parseColor("#00C853"), "colors"),
        LearningItem(5, "🔵", "Blue", "Blue", Color.parseColor("#2979FF"), "colors"),
        LearningItem(6, "🟣", "Purple", "Purple", Color.parseColor("#AA00FF"), "colors"),
        LearningItem(7, "🩷", "Pink", "Pink", Color.parseColor("#FF4081"), "colors"),
        LearningItem(8, "🟤", "Brown", "Brown", Color.parseColor("#795548"), "colors"),
        LearningItem(9, "⚫", "Black", "Black", Color.parseColor("#212121"), "colors"),
        LearningItem(10, "⚪", "White", "White", Color.parseColor("#E0E0E0"), "colors"),
        LearningItem(11, "🩵", "Sky Blue", "Sky Blue", Color.parseColor("#00B0FF"), "colors"),
        LearningItem(12, "🟩", "Lime", "Lime Green", Color.parseColor("#76FF03"), "colors")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityColorsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tts = TextToSpeech(this, this)

        val slideDown = AnimationUtils.loadAnimation(this, R.anim.slide_up)
        binding.tvHeader.startAnimation(slideDown)

        binding.tvItemCount.text = getString(R.string.showing_items, colorItems.size)

        binding.btnBack.setOnClickListener {
            finish()
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }

        binding.cardItem.setOnClickListener {
            val bounceAnim = AnimationUtils.loadAnimation(this, R.anim.bounce)
            binding.cardItem.startAnimation(bounceAnim)
            speak(colorItems[currentIndex].description)
            Handler(Looper.getMainLooper()).postDelayed({
                showNext()
            }, 1000)
        }

        binding.btnNext.setOnClickListener { showNext() }
        binding.btnPrevious.setOnClickListener { showPrevious() }

        showItem(currentIndex, animate = false)

        FirebaseHelper.getInstance().saveProgress("colors", true)
    }

    private fun showItem(index: Int, animate: Boolean = true) {
        val item = colorItems[index]
        binding.tvEmoji.text = item.emoji
        binding.tvItemName.text = item.name
        binding.tvCounter.text = getString(R.string.progress_counter, index + 1, colorItems.size)
        binding.progressBar.progress = ((index + 1) * 100) / colorItems.size
        binding.tvEncouragement.text = encouragements[index % encouragements.size]

        if (item.backgroundColor != 0) {
            binding.cardItem.setCardBackgroundColor(item.backgroundColor)
            val brightness = Color.red(item.backgroundColor) * RED_LUMINANCE_WEIGHT +
                    Color.green(item.backgroundColor) * GREEN_LUMINANCE_WEIGHT +
                    Color.blue(item.backgroundColor) * BLUE_LUMINANCE_WEIGHT
            val textColor = if (brightness > BRIGHTNESS_THRESHOLD) Color.parseColor("#212121") else Color.WHITE
            binding.tvItemName.setTextColor(textColor)
            binding.tvEncouragement.setTextColor(textColor)
        }

        binding.btnPrevious.isEnabled = index > 0
        binding.btnPrevious.alpha = if (index > 0) 1f else 0.4f

        if (index == colorItems.size - 1) {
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
        if (currentIndex < colorItems.size - 1) {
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
