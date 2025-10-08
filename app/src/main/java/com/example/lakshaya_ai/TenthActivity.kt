package com.example.lakshaya_ai

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import android.widget.Button
import android.widget.TextView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class TenthActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tenth)
        val resultTextView = findViewById<TextView>(R.id.resultText)
        val analysisButton = findViewById<Button>(R.id.analysisButton)

        // Get the bundle of user inputs
        val userInputBundle = intent.extras

        if (userInputBundle == null) {
            resultTextView.text = "Error: No input data received."
            return
        }

        // Construct the payload from the bundle
        val payload = mapOf(
            "Maths_Marks" to userInputBundle.getInt("mathsMarks"),
            "Physics_Marks" to userInputBundle.getInt("physicsMarks"),
            "Chemistry_Marks" to userInputBundle.getInt("chemistryMarks"),
            "Biology_Marks" to userInputBundle.getInt("biologyMarks"),
            "History_Marks" to userInputBundle.getInt("historyMarks"),
            "Civics_Marks" to userInputBundle.getInt("civicsMarks"),
            "Economics_Marks" to userInputBundle.getInt("economicsMarks"),
            "Geography_Marks" to userInputBundle.getInt("geographyMarks"),
            "English_Marks" to userInputBundle.getInt("englishMarks"),
            "Computer_Science_Marks" to userInputBundle.getInt("computerScienceMarks"),

            "Maths_Likeliness" to userInputBundle.getInt("mathsLikeliness"),
            "Physics_Likeliness" to userInputBundle.getInt("physicsLikeliness"),
            "Chemistry_Likeliness" to userInputBundle.getInt("chemistryLikeliness"),
            "Biology_Likeliness" to userInputBundle.getInt("biologyLikeliness"),
            "History_Likeliness" to userInputBundle.getInt("historyLikeliness"),
            "Civics_Likeliness" to userInputBundle.getInt("civicsLikeliness"),
            "Economics_Likeliness" to userInputBundle.getInt("economicsLikeliness"),
            "Geography_Likeliness" to userInputBundle.getInt("geographyLikeliness"),
            "English_Likeliness" to userInputBundle.getInt("englishLikeliness"),
            "Computer_Science_Likeliness" to userInputBundle.getInt("computerScienceLikeliness")
        )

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
                    resultTextView.text = "🎓 Stream: ${res.recommended_stream}\nConfidence: $conf%\n\nTop 3:\n$top3"
                    // Make the analysis button visible after showing the result
                    analysisButton.visibility = View.VISIBLE
                } else {
                    resultTextView.text = "Server Error: ${response.code()}"
                }
            }

            override fun onFailure(call: Call<PredictionResponse>, t: Throwable) {
                resultTextView.text = "Network Error: ${t.message}"
            }
        })

        analysisButton.setOnClickListener {
            val intent = Intent(this@TenthActivity, AnalysisActivity::class.java)
            // Pass the user's original input data to the analysis screen
            intent.putExtras(userInputBundle)
            startActivity(intent)
        }
    }
}

