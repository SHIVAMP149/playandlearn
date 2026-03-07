package com.playandlearn.kids

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.playandlearn.kids.databinding.ActivityProgressBinding

class ProgressActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProgressBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProgressBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        loadProgress()
        loadScores()
    }

    private fun loadProgress() {
        FirebaseHelper.getInstance().getProgress { progress ->
            if (progress != null) {
                binding.tvAlphabetStatus.text = if (progress.alphabetsCompleted) "✅ Completed!" else "⏳ Not started"
                binding.tvNumbersStatus.text = if (progress.numbersCompleted) "✅ Completed!" else "⏳ Not started"
                binding.tvColorsStatus.text = if (progress.colorsCompleted) "✅ Completed!" else "⏳ Not started"
                binding.tvAnimalsStatus.text = if (progress.animalsCompleted) "✅ Completed!" else "⏳ Not started"
            } else {
                Toast.makeText(this, "Could not load progress", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadScores() {
        FirebaseHelper.getInstance().getQuizScores { scores ->
            if (scores != null) {
                binding.tvAlphabetScore.text = "Alphabet Quiz: ${scores.alphabetQuiz} / 10"
                binding.tvNumbersScore.text = "Numbers Quiz: ${scores.numbersQuiz} / 10"
                binding.tvAnimalsScore.text = "Animals Quiz: ${scores.animalsQuiz} / 10"
                binding.tvColorsScore.text = "Colors Quiz: ${scores.colorsQuiz} / 10"
            }
        }
    }
}
