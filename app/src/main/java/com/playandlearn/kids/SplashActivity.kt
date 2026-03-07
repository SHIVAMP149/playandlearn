package com.playandlearn.kids

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.playandlearn.kids.databinding.ActivitySplashBinding

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val zoomIn = AnimationUtils.loadAnimation(this, R.anim.zoom_in)
        val fadeInSlideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up)
        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)

        binding.tvEmoji.startAnimation(zoomIn)

        Handler(Looper.getMainLooper()).postDelayed({
            binding.tvAppName.startAnimation(fadeInSlideUp)
            binding.tvAppName.visibility = android.view.View.VISIBLE
        }, 400)

        Handler(Looper.getMainLooper()).postDelayed({
            binding.tvTagline.startAnimation(fadeIn)
            binding.tvTagline.visibility = android.view.View.VISIBLE
        }, 700)

        Handler(Looper.getMainLooper()).postDelayed({
            binding.tvSubtitle.startAnimation(fadeIn)
            binding.tvSubtitle.visibility = android.view.View.VISIBLE
        }, 1000)

        Handler(Looper.getMainLooper()).postDelayed({
            val nextActivity = if (auth.currentUser != null) {
                HomeActivity::class.java
            } else {
                LoginActivity::class.java
            }
            startActivity(Intent(this, nextActivity))
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
            finish()
        }, 2800)
    }
}
