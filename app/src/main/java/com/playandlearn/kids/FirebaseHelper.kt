package com.playandlearn.kids

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.playandlearn.kids.models.QuizScore
import com.playandlearn.kids.models.UserProgress

class FirebaseHelper private constructor() {

    private val database = FirebaseDatabase.getInstance()
    private val auth = FirebaseAuth.getInstance()

    companion object {
        @Volatile
        private var instance: FirebaseHelper? = null

        fun getInstance(): FirebaseHelper {
            return instance ?: synchronized(this) {
                instance ?: FirebaseHelper().also { instance = it }
            }
        }
    }

    private fun getCurrentUserId(): String? = auth.currentUser?.uid

    fun saveUserInfo(name: String, email: String, age: Int = 0) {
        val userId = getCurrentUserId() ?: return
        val userRef = database.getReference("users/$userId")
        val userMap = mapOf(
            "name" to name,
            "email" to email,
            "age" to age
        )
        userRef.setValue(userMap)
    }

    fun saveQuizScore(category: String, score: Int) {
        val userId = getCurrentUserId() ?: return
        val scoreRef = database.getReference("quiz_scores/$userId/$category")
        scoreRef.setValue(score)
    }

    fun saveProgress(category: String, completed: Boolean) {
        val userId = getCurrentUserId() ?: return
        val progressRef = database.getReference("progress/$userId/${category}Completed")
        progressRef.setValue(completed)
    }

    fun saveTotalStars(stars: Int) {
        val userId = getCurrentUserId() ?: return
        val starsRef = database.getReference("progress/$userId/totalStars")
        starsRef.setValue(stars)
    }

    fun addStars(starsToAdd: Int) {
        val userId = getCurrentUserId() ?: return
        val starsRef = database.getReference("progress/$userId/totalStars")
        starsRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val currentStars = snapshot.getValue(Int::class.java) ?: 0
                starsRef.setValue(currentStars + starsToAdd)
            }

            override fun onCancelled(error: DatabaseError) {
                // Silently handle error
            }
        })
    }

    fun saveDailyChallengeCompleted(date: String) {
        val userId = getCurrentUserId() ?: return
        val dailyRef = database.getReference("progress/$userId")
        dailyRef.child("dailyChallengeCompleted").setValue(true)
        dailyRef.child("lastDailyChallengeDate").setValue(date)
    }

    fun getDailyChallengeStatus(callback: (Boolean, String) -> Unit) {
        val userId = getCurrentUserId() ?: run { callback(false, ""); return }
        val dailyRef = database.getReference("progress/$userId")
        dailyRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val completed = snapshot.child("dailyChallengeCompleted").getValue(Boolean::class.java) ?: false
                val date = snapshot.child("lastDailyChallengeDate").getValue(String::class.java) ?: ""
                callback(completed, date)
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, "")
            }
        })
    }

    fun getQuizScores(callback: (QuizScore?) -> Unit) {
        val userId = getCurrentUserId() ?: run { callback(null); return }
        val scoresRef = database.getReference("quiz_scores/$userId")
        scoresRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val alphabetQuiz = snapshot.child("alphabetQuiz").getValue(Int::class.java) ?: 0
                val numbersQuiz = snapshot.child("numbersQuiz").getValue(Int::class.java) ?: 0
                val animalsQuiz = snapshot.child("animalsQuiz").getValue(Int::class.java) ?: 0
                val colorsQuiz = snapshot.child("colorsQuiz").getValue(Int::class.java) ?: 0
                val mathQuiz = snapshot.child("mathQuiz").getValue(Int::class.java) ?: 0
                val dailyChallenge = snapshot.child("dailyChallenge").getValue(Int::class.java) ?: 0
                callback(QuizScore(alphabetQuiz, numbersQuiz, animalsQuiz, colorsQuiz, mathQuiz, dailyChallenge))
            }

            override fun onCancelled(error: DatabaseError) {
                callback(null)
            }
        })
    }

    fun getProgress(callback: (UserProgress?) -> Unit) {
        val userId = getCurrentUserId() ?: run { callback(null); return }
        val progressRef = database.getReference("progress/$userId")
        progressRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val alphabets = snapshot.child("alphabetsCompleted").getValue(Boolean::class.java) ?: false
                val numbers = snapshot.child("numbersCompleted").getValue(Boolean::class.java) ?: false
                val animals = snapshot.child("animalsCompleted").getValue(Boolean::class.java) ?: false
                val colors = snapshot.child("colorsCompleted").getValue(Boolean::class.java) ?: false
                val shapes = snapshot.child("shapesCompleted").getValue(Boolean::class.java) ?: false
                val math = snapshot.child("mathCompleted").getValue(Boolean::class.java) ?: false
                val totalStars = snapshot.child("totalStars").getValue(Int::class.java) ?: 0
                val dailyCompleted = snapshot.child("dailyChallengeCompleted").getValue(Boolean::class.java) ?: false
                val lastDailyDate = snapshot.child("lastDailyChallengeDate").getValue(String::class.java) ?: ""
                callback(UserProgress(alphabets, numbers, animals, colors, shapes, math, totalStars, dailyCompleted, lastDailyDate))
            }

            override fun onCancelled(error: DatabaseError) {
                callback(null)
            }
        })
    }
}
