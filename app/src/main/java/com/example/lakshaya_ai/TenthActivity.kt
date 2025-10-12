package com.example.lakshaya_ai

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.airbnb.lottie.LottieAnimationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class TenthActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tenth)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        // UI elements
        val resultTextView = findViewById<TextView>(R.id.resultText)
        val lottieAnimationView = findViewById<LottieAnimationView>(R.id.resultAnimationView)
        val resultCard = findViewById<CardView>(R.id.resultCard)
        val continueButton = findViewById<Button>(R.id.continueButton)
        val titleTextView = findViewById<TextView>(R.id.titleTextView)

        // Start initial animations
        titleTextView.startAnimation(AnimationUtils.loadAnimation(this, R.anim.fade))
        resultCard.startAnimation(AnimationUtils.loadAnimation(this, R.anim.slide))

        // Get the bundle from the intent
        val bundle = intent.extras
        if (bundle == null) {
            resultTextView.text = "Error: No input data provided."
            return
        }

        // **FIX:** Convert camelCase keys from the form to snake_case keys for the ML model
        val payload = bundle.keySet().associate { key ->
            val newKey = when (key) {
                "mathsMarks" -> "Maths_Marks"
                "physicsMarks" -> "Physics_Marks"
                "chemistryMarks" -> "Chemistry_Marks"
                "biologyMarks" -> "Biology_Marks"
                "historyMarks" -> "History_Marks"
                "civicsMarks" -> "Civics_Marks"
                "economicsMarks" -> "Economics_Marks"
                "geographyMarks" -> "Geography_Marks"
                "englishMarks" -> "English_Marks"
                "computerScienceMarks" -> "Computer_Science_Marks"
                "mathsLikeliness" -> "Maths_Likeliness"
                "physicsLikeliness" -> "Physics_Likeliness"
                "chemistryLikeliness" -> "Chemistry_Likeliness"
                "biologyLikeliness" -> "Biology_Likeliness"
                "historyLikeliness" -> "History_Likeliness"
                "civicsLikeliness" -> "Civics_Likeliness"
                "economicsLikeliness" -> "Economics_Likeliness"
                "geographyLikeliness" -> "Geography_Likeliness"
                "englishLikeliness" -> "English_Likeliness"
                "computerScienceLikeliness" -> "Computer_Science_Likeliness"
                else -> key // Fallback, should not be used
            }
            newKey to bundle.getInt(key, 0)
        }


        resultTextView.text = "Analyzing your profile..."
        lottieAnimationView.setAnimation(R.raw.result_animation)
        lottieAnimationView.playAnimation()

        Network.api.predict(payload).enqueue(object : Callback<PredictionResponse> {
            override fun onResponse(call: Call<PredictionResponse>, response: Response<PredictionResponse>) {
                if (response.isSuccessful) {
                    val res = response.body()!!
                    val conf = String.format("%.1f", res.confidence * 100)
                    val top3 = res.top3.joinToString("\n") {
                        "- ${it.stream}: ${String.format("%.1f", it.prob * 100)}%"
                    }
                    resultTextView.text = "🎓 Recommended Stream: ${res.recommended_stream}\nConfidence: $conf%\n\nTop 3 Alternatives:\n$top3"

                    // Show the continue button after results are loaded
                    continueButton.visibility = View.VISIBLE
                    continueButton.startAnimation(AnimationUtils.loadAnimation(this@TenthActivity, R.anim.fade))
                } else {
                    resultTextView.text = "Server Error: ${response.code()}"
                }
            }

            override fun onFailure(call: Call<PredictionResponse>, t: Throwable) {
                resultTextView.text = "Network Error: ${t.message}"
            }
        })

        // Set up the continue button to navigate to the AnalysisActivity
        continueButton.setOnClickListener {
            val userId = auth.currentUser?.uid
            if (userId != null) {
                db.collection("logged_in").document(userId).get().addOnSuccessListener { document ->
                    val userName = document.getString("name")
                    val intent = Intent(this, AnalysisActivity::class.java)
                    intent.putExtra("LAST_INPUT", bundle)
                    intent.putExtra("USER_NAME", userName)
                    startActivity(intent)
                    finish()
                }
            }
        }
    }
}

