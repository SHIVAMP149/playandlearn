package com.playandlearn.kids

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.playandlearn.kids.databinding.ActivityAnimalsBinding
import com.playandlearn.kids.models.LearningItem
import java.util.Locale

class AnimalsActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var binding: ActivityAnimalsBinding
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

    private val animalItems = listOf(
        LearningItem(1, "🐶", "Dog", "Dog", category = "animals"),
        LearningItem(2, "🐱", "Cat", "Cat", category = "animals"),
        LearningItem(3, "🐘", "Elephant", "Elephant", category = "animals"),
        LearningItem(4, "🦁", "Lion", "Lion", category = "animals"),
        LearningItem(5, "🐻", "Bear", "Bear", category = "animals"),
        LearningItem(6, "🐸", "Frog", "Frog", category = "animals"),
        LearningItem(7, "🐧", "Penguin", "Penguin", category = "animals"),
        LearningItem(8, "🦋", "Butterfly", "Butterfly", category = "animals"),
        LearningItem(9, "🐬", "Dolphin", "Dolphin", category = "animals"),
        LearningItem(10, "🐴", "Horse", "Horse", category = "animals"),
        LearningItem(11, "🐯", "Tiger", "Tiger", category = "animals"),
        LearningItem(12, "🦊", "Fox", "Fox", category = "animals"),
        LearningItem(13, "🐼", "Panda", "Panda", category = "animals"),
        LearningItem(14, "🦒", "Giraffe", "Giraffe", category = "animals"),
        LearningItem(15, "🦓", "Zebra", "Zebra", category = "animals"),
        LearningItem(16, "🐊", "Crocodile", "Crocodile", category = "animals")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAnimalsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tts = TextToSpeech(this, this)

        val slideDown = AnimationUtils.loadAnimation(this, R.anim.slide_up)
        binding.tvHeader.startAnimation(slideDown)

        binding.tvItemCount.text = getString(R.string.showing_items, animalItems.size)

        binding.btnBack.setOnClickListener {
            finish()
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }

        binding.cardItem.setOnClickListener {
            val bounceAnim = AnimationUtils.loadAnimation(this, R.anim.bounce)
            binding.cardItem.startAnimation(bounceAnim)
            speak(animalItems[currentIndex].description)
            Handler(Looper.getMainLooper()).postDelayed({
                showNext()
            }, 1000)
        }

        binding.btnNext.setOnClickListener { showNext() }
        binding.btnPrevious.setOnClickListener { showPrevious() }

        showItem(currentIndex, animate = false)

        FirebaseHelper.getInstance().saveProgress("animals", true)
    }

    private fun showItem(index: Int, animate: Boolean = true) {
        val item = animalItems[index]
        binding.tvEmoji.text = item.emoji
        binding.tvItemName.text = item.name
        binding.tvCounter.text = getString(R.string.progress_counter, index + 1, animalItems.size)
        binding.progressBar.progress = ((index + 1) * 100) / animalItems.size
        binding.tvEncouragement.text = encouragements[index % encouragements.size]

        binding.btnPrevious.isEnabled = index > 0
        binding.btnPrevious.alpha = if (index > 0) 1f else 0.4f

        if (index == animalItems.size - 1) {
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
        if (currentIndex < animalItems.size - 1) {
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
