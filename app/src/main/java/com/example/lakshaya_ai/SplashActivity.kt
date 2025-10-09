package com.example.lakshaya_ai

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Find the TextView and apply the animation
        val appNameTextView = findViewById<TextView>(R.id.appNameTextView)
        val textAnimation = AnimationUtils.loadAnimation(this, R.anim.splash_animation)
        appNameTextView.startAnimation(textAnimation)

        checkUserStatus()
    }

    private fun checkUserStatus() {
        val auth = FirebaseAuth.getInstance()
        val db = FirebaseFirestore.getInstance()
        val currentUser = auth.currentUser

        Handler(Looper.getMainLooper()).postDelayed({
            if (currentUser == null) {
                navigateTo(PhoneEntryActivity::class.java)
            } else {
                val userId = currentUser.uid
                db.collection("logged_in").document(userId).get()
                    .addOnSuccessListener { docSnapshot ->
                        if (docSnapshot != null && docSnapshot.exists()) {
                            val standard = docSnapshot.getString("studyingStandard")
                            val isQuizGiven = docSnapshot.getBoolean("isQuizGiven") ?: false

                            if (isQuizGiven) {
                                val name = docSnapshot.getString("name") ?: "User"
                                val lastInput = docSnapshot.get("lastInput") as? Map<String, Long>
                                val bundle = Bundle()
                                lastInput?.forEach { (key, value) ->
                                    bundle.putInt(key, value.toInt())
                                }
                                val intent = Intent(this, AnalysisActivity::class.java).apply {
                                    putExtra("USER_NAME", name)
                                    putExtras(bundle)
                                }
                                startActivity(intent)
                                finish()
                            } else {
                                when (standard) {
                                    "10th" -> navigateTo(QuizTenthActivity::class.java)
                                    "12th" -> navigateTo(QuizTwelfthActivity::class.java)
                                    "College" -> navigateTo(QuizCollegeActivity::class.java)
                                    else -> navigateTo(UserDetailsActivity::class.java)
                                }
                            }
                        } else {
                            navigateTo(UserDetailsActivity::class.java)
                        }
                    }
                    .addOnFailureListener {
                        navigateTo(PhoneEntryActivity::class.java)
                    }
            }
        }, 3000) // Increased delay to 3 seconds to let animations play
    }

    private fun <T : AppCompatActivity> navigateTo(activityClass: Class<T>) {
        val intent = Intent(this, activityClass)
        startActivity(intent)
        finish()
    }
}

