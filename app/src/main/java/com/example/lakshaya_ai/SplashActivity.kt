package com.example.lakshaya_ai

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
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
                                // If form is completed, get name and last inputs for the analysis page
                                val name = docSnapshot.getString("name") ?: "User"
                                // Firestore retrieves numbers as Long, so we cast to Map<String, Long>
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
        }, 2000)
    }

    private fun <T : AppCompatActivity> navigateTo(activityClass: Class<T>) {
        val intent = Intent(this, activityClass)
        startActivity(intent)
        finish()
    }
}

