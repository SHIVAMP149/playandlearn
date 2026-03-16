package com.playandlearn.kids

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.playandlearn.kids.databinding.ActivityShapesBinding
import com.playandlearn.kids.models.LearningItem
import java.util.Locale

class ShapesActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var binding: ActivityShapesBinding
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

    private val shapeItems = listOf(
        LearningItem(1, "⭕", "Circle", "Circle", category = "shapes"),
        LearningItem(2, "⬜", "Square", "Square", category = "shapes"),
        LearningItem(3, "🔺", "Triangle", "Triangle", category = "shapes"),
        LearningItem(4, "⬟", "Pentagon", "Pentagon", category = "shapes"),
        LearningItem(5, "⭐", "Star", "Star", category = "shapes"),
        LearningItem(6, "💎", "Diamond", "Diamond", category = "shapes"),
        LearningItem(7, "🔷", "Rhombus", "Rhombus", category = "shapes"),
        LearningItem(8, "🟡", "Oval", "Oval", category = "shapes"),
        LearningItem(9, "⬡", "Hexagon", "Hexagon", category = "shapes"),
        LearningItem(10, "❤️", "Heart", "Heart", category = "shapes"),
        LearningItem(11, "🔶", "Parallelogram", "Parallelogram", category = "shapes"),
        LearningItem(12, "🌙", "Crescent", "Crescent", category = "shapes")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShapesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tts = TextToSpeech(this, this)

        val slideDown = AnimationUtils.loadAnimation(this, R.anim.slide_up)
        binding.tvHeader.startAnimation(slideDown)

        binding.tvItemCount.text = getString(R.string.showing_items, shapeItems.size)

        binding.btnBack.setOnClickListener {
            finish()
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }
        binding.btnBack.contentDescription = getString(R.string.cd_back_button)

        binding.cardItem.setOnClickListener {
            val bounceAnim = AnimationUtils.loadAnimation(this, R.anim.bounce)
            binding.cardItem.startAnimation(bounceAnim)
            speak(shapeItems[currentIndex].description)
            Handler(Looper.getMainLooper()).postDelayed({
                showNext()
            }, 1000)
        }
        binding.cardItem.contentDescription = getString(R.string.cd_flashcard)

        binding.btnNext.setOnClickListener { showNext() }
        binding.btnNext.contentDescription = getString(R.string.cd_next_button)
        binding.btnPrevious.setOnClickListener { showPrevious() }
        binding.btnPrevious.contentDescription = getString(R.string.cd_previous_button)

        showItem(currentIndex, animate = false)

        FirebaseHelper.getInstance().saveProgress("shapes", true)
    }

    private fun showItem(index: Int, animate: Boolean = true) {
        val item = shapeItems[index]
        binding.tvEmoji.text = item.emoji
        binding.tvItemName.text = item.name
        binding.tvCounter.text = getString(R.string.progress_counter, index + 1, shapeItems.size)
        binding.progressBar.progress = ((index + 1) * 100) / shapeItems.size
        binding.tvEncouragement.text = encouragements[index % encouragements.size]

        binding.btnPrevious.isEnabled = index > 0
        binding.btnPrevious.alpha = if (index > 0) 1f else 0.4f

        if (index == shapeItems.size - 1) {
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
        if (currentIndex < shapeItems.size - 1) {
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
            FirebaseHelper.getInstance().addStars(1)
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
