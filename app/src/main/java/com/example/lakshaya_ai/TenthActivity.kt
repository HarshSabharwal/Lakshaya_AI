package com.example.lakshaya_ai

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class TenthActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tenth)

        val resultText = findViewById<TextView>(R.id.resultText)
        val resultCardView = findViewById<CardView>(R.id.resultCardView)
        val continueButton = findViewById<Button>(R.id.continueButton)
        val headerTextView = findViewById<TextView>(R.id.headerTextView)

        // Start initial animations
        headerTextView.visibility = View.VISIBLE
        val headerAnim = AnimationUtils.loadAnimation(this, R.anim.fade)
        headerTextView.startAnimation(headerAnim)

        resultText.text = "Predicting..."

        val bundle = intent.extras
        if (bundle == null) {
            resultText.text = "Error: No input data provided."
            return
        }

        val payload = mapOf(
            "Maths_Marks" to bundle.getInt("mathsMarks"),
            "Physics_Marks" to bundle.getInt("physicsMarks"),
            "Chemistry_Marks" to bundle.getInt("chemistryMarks"),
            "Biology_Marks" to bundle.getInt("biologyMarks"),
            "History_Marks" to bundle.getInt("historyMarks"),
            "Civics_Marks" to bundle.getInt("civicsMarks"),
            "Economics_Marks" to bundle.getInt("economicsMarks"),
            "Geography_Marks" to bundle.getInt("geographyMarks"),
            "English_Marks" to bundle.getInt("englishMarks"),
            "Computer_Science_Marks" to bundle.getInt("computerScienceMarks"),
            "Maths_Likeliness" to bundle.getInt("mathsLikeliness"),
            "Physics_Likeliness" to bundle.getInt("physicsLikeliness"),
            "Chemistry_Likeliness" to bundle.getInt("chemistryLikeliness"),
            "Biology_Likeliness" to bundle.getInt("biologyLikeliness"),
            "History_Likeliness" to bundle.getInt("historyLikeliness"),
            "Civics_Likeliness" to bundle.getInt("civicsLikeliness"),
            "Economics_Likeliness" to bundle.getInt("economicsLikeliness"),
            "Geography_Likeliness" to bundle.getInt("geographyLikeliness"),
            "English_Likeliness" to bundle.getInt("englishLikeliness"),
            "Computer_Science_Likeliness" to bundle.getInt("computerScienceLikeliness")
        )

        // Delay card animation for a better effect
        Handler(Looper.getMainLooper()).postDelayed({
            resultCardView.visibility = View.VISIBLE
            val cardAnim = AnimationUtils.loadAnimation(this, R.anim.slide)
            resultCardView.startAnimation(cardAnim)
        }, 500) // 0.5-second delay


        Network.api.predict(payload).enqueue(object : Callback<PredictionResponse> {
            override fun onResponse(
                call: Call<PredictionResponse>,
                response: Response<PredictionResponse>
            ) {
                if (response.isSuccessful) {
                    val res = response.body()!!
                    val conf = String.format("%.1f", res.confidence * 100)
                    val top3 = res.top3.joinToString("\n") {
                        "- ${it.stream}: ${String.format("%.1f", it.prob * 100)}%"
                    }
                    resultText.text = "🎓 Recommended Stream:\n${res.recommended_stream}\n\nConfidence: $conf%\n\nTop 3 Choices:\n$top3"
                    headerTextView.text = "Here Is Your Path!"
                } else {
                    resultText.text = "Server Error: ${response.code()}"
                    headerTextView.text = "An Error Occurred"
                }
                revealContinueButton()
            }

            override fun onFailure(call: Call<PredictionResponse>, t: Throwable) {
                resultText.text = "Network Error: ${t.message}"
                headerTextView.text = "An Error Occurred"
                revealContinueButton()
            }
        })

        continueButton.setOnClickListener {
            val intent = Intent(this, AnalysisActivity::class.java)
            intent.putExtras(bundle)
            startActivity(intent)
        }
    }

    private fun revealContinueButton() {
        // Delay and animate the continue button after the response
        Handler(Looper.getMainLooper()).postDelayed({
            val continueButton = findViewById<Button>(R.id.continueButton)
            continueButton.visibility = View.VISIBLE
            val buttonAnim = AnimationUtils.loadAnimation(this, R.anim.fade)
            continueButton.startAnimation(buttonAnim)
        }, 800) // 0.8-second delay
    }
}

