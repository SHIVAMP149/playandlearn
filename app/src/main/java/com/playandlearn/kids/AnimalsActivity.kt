package com.playandlearn.kids

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.animation.AnimationUtils
import android.view.animation.LayoutAnimationController
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.playandlearn.kids.adapters.LearningItemAdapter
import com.playandlearn.kids.databinding.ActivityAnimalsBinding
import com.playandlearn.kids.models.LearningItem
import java.util.Locale

class AnimalsActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var binding: ActivityAnimalsBinding
    private lateinit var tts: TextToSpeech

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

        val adapter = LearningItemAdapter(animalItems) { item ->
            speak(item.description)
        }
        binding.recyclerView.layoutManager = GridLayoutManager(this, 2)
        binding.recyclerView.adapter = adapter

        val animation = AnimationUtils.loadAnimation(this, R.anim.scale_up)
        val controller = LayoutAnimationController(animation, 0.15f)
        binding.recyclerView.layoutAnimation = controller

        FirebaseHelper.getInstance().saveProgress("animals", true)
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
