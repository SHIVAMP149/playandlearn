package com.playandlearn.kids

import android.graphics.Color
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.animation.AnimationUtils
import android.view.animation.LayoutAnimationController
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.playandlearn.kids.adapters.LearningItemAdapter
import com.playandlearn.kids.databinding.ActivityColorsBinding
import com.playandlearn.kids.models.LearningItem
import java.util.Locale

class ColorsActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var binding: ActivityColorsBinding
    private lateinit var tts: TextToSpeech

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

        val adapter = LearningItemAdapter(colorItems) { item ->
            speak(item.description)
        }
        binding.recyclerView.layoutManager = GridLayoutManager(this, 2)
        binding.recyclerView.adapter = adapter

        val animation = AnimationUtils.loadAnimation(this, R.anim.scale_up)
        val controller = LayoutAnimationController(animation, 0.15f)
        binding.recyclerView.layoutAnimation = controller

        FirebaseHelper.getInstance().saveProgress("colors", true)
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
