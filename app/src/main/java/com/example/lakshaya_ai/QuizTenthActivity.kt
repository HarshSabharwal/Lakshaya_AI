package com.example.lakshaya_ai

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class QuizTenthActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz_tenth)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val getPredictionButton = findViewById<Button>(R.id.getPredictionButton)

        getPredictionButton.setOnClickListener {
            val bundle = Bundle()
            var allFieldsValid = true

            // Helper function to process each field and update the bundle
            fun processMarksField(editTextId: Int, key: String) {
                val inputString = findViewById<EditText>(editTextId).text.toString()
                val marks = inputString.toIntOrNull()

                if (marks == null || marks !in 0..100) {
                    allFieldsValid = false
                } else {
                    bundle.putInt(key, marks)
                }
            }

            fun processLikelinessField(seekBarId: Int, key: String) {
                val likeliness = findViewById<SeekBar>(seekBarId).progress + 1
                bundle.putInt(key, likeliness)
            }

            // Process all fields
            processMarksField(R.id.mathsMarks, "mathsMarks")
            processLikelinessField(R.id.mathsLikeliness, "mathsLikeliness")
            processMarksField(R.id.physicsMarks, "physicsMarks")
            processLikelinessField(R.id.physicsLikeliness, "physicsLikeliness")
            processMarksField(R.id.chemistryMarks, "chemistryMarks")
            processLikelinessField(R.id.chemistryLikeliness, "chemistryLikeliness")
            processMarksField(R.id.biologyMarks, "biologyMarks")
            processLikelinessField(R.id.biologyLikeliness, "biologyLikeliness")
            processMarksField(R.id.historyMarks, "historyMarks")
            processLikelinessField(R.id.historyLikeliness, "historyLikeliness")
            processMarksField(R.id.civicsMarks, "civicsMarks")
            processLikelinessField(R.id.civicsLikeliness, "civicsLikeliness")
            processMarksField(R.id.economicsMarks, "economicsMarks")
            processLikelinessField(R.id.economicsLikeliness, "economicsLikeliness")
            processMarksField(R.id.geographyMarks, "geographyMarks")
            processLikelinessField(R.id.geographyLikeliness, "geographyLikeliness")
            processMarksField(R.id.englishMarks, "englishMarks")
            processLikelinessField(R.id.englishLikeliness, "englishLikeliness")
            processMarksField(R.id.computerScienceMarks, "computerScienceMarks")
            processLikelinessField(R.id.computerScienceLikeliness, "computerScienceLikeliness")

            if (!allFieldsValid) {
                Toast.makeText(this, "All marks fields are mandatory. Please enter a value from 0 to 100.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val intent = Intent(this, TenthActivity::class.java)
            intent.putExtras(bundle)

            updateQuizStatus(bundle) // Save form data to Firestore
            startActivity(intent)
            finish()
        }
    }

    private fun updateQuizStatus(inputBundle: Bundle) {
        val userId = auth.currentUser?.uid ?: return
        val userDocRef = db.collection("logged_in").document(userId)

        // Convert bundle to a map to store in Firestore
        val inputDataMap = mutableMapOf<String, Any>()
        for (key in inputBundle.keySet()) {
            inputDataMap[key] = inputBundle.getInt(key)
        }

        val dataToSave = mapOf(
            "isQuizGiven" to true,
            "lastInput" to inputDataMap
        )

        userDocRef.update(dataToSave)
            .addOnFailureListener {
                // Log error or handle silently
            }
    }
}

