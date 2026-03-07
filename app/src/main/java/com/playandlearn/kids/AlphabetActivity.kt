package com.playandlearn.kids

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.view.animation.AnimationUtils
import android.view.animation.LayoutAnimationController
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.playandlearn.kids.adapters.LearningItemAdapter
import com.playandlearn.kids.databinding.ActivityAlphabetBinding
import com.playandlearn.kids.models.LearningItem
import java.util.Locale

class AlphabetActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var binding: ActivityAlphabetBinding
    private lateinit var tts: TextToSpeech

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

        val adapter = LearningItemAdapter(alphabetItems) { item ->
            speak(item.description)
        }
        binding.recyclerView.layoutManager = GridLayoutManager(this, 2)
        binding.recyclerView.adapter = adapter

        val animation = AnimationUtils.loadAnimation(this, R.anim.scale_up)
        val controller = LayoutAnimationController(animation, 0.15f)
        binding.recyclerView.layoutAnimation = controller

        FirebaseHelper.getInstance().saveProgress("alphabets", true)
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
