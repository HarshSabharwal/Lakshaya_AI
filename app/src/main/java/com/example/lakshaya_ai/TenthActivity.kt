package com.example.lakshaya_ai

import android.os.Bundle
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
        val btn = findViewById<Button>(R.id.predictBtn)
        val result = findViewById<TextView>(R.id.resultText)

        btn.setOnClickListener {
            result.text = "Predicting..."

            val payload = mapOf(
                "Maths_Marks" to 85, "Physics_Marks" to 82, "Chemistry_Marks" to 80, "Biology_Marks" to 65,
                "History_Marks" to 60, "Civics_Marks" to 68, "Economics_Marks" to 75, "Geography_Marks" to 66,
                "English_Marks" to 70, "Computer_Science_Marks" to 88,

                "Maths_Likeliness" to 5, "Physics_Likeliness" to 4, "Chemistry_Likeliness" to 4, "Biology_Likeliness" to 3,
                "History_Likeliness" to 3, "Civics_Likeliness" to 4, "Economics_Likeliness" to 4, "Geography_Likeliness" to 3,
                "English_Likeliness" to 4, "Computer_Science_Likeliness" to 5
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
                        result.text = "🎓 Stream: ${res.recommended_stream}\nConfidence: $conf%\n\nTop 3:\n$top3"
                    } else {
                        result.text = "Server Error: ${response.code()}"
                    }
                }

                override fun onFailure(call: Call<PredictionResponse>, t: Throwable) {
                    result.text = "Network Error: ${t.message}"
                }
            })
        }
    }
}
