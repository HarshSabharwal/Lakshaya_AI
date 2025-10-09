package com.example.lakshaya_ai

import android.content.Intent
import android.os.Bundle
import android.util.Log // Import the Log class
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.EditText
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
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

        // --- Animation Logic ---
        val title = findViewById<TextView>(R.id.titleTextView)
        val card = findViewById<CardView>(R.id.formCardView)

        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade)
        val slideIn = AnimationUtils.loadAnimation(this, R.anim.slide)

        title.startAnimation(fadeIn)
        card.startAnimation(slideIn)
        // --- End Animation Logic ---

        val getPredictionButton = findViewById<Button>(R.id.getPredictionButton)

        getPredictionButton.setOnClickListener {
            val bundle = Bundle()
            var allFieldsValid = true

            fun processMarksField(editTextId: Int, key: String): Int {
                val editText = findViewById<EditText>(editTextId)
                val marksText = editText.text.toString()
                if (marksText.isBlank()) {
                    allFieldsValid = false
                    return -1 // Return -1 for blank fields
                }
                val marks = marksText.toIntOrNull()
                if (marks == null || marks !in 0..100) {
                    allFieldsValid = false
                    return -1 // Return -1 for invalid numbers
                }
                bundle.putInt(key, marks)
                return marks
            }

            fun processLikelinessField(seekBarId: Int, key: String) {
                val likeliness = findViewById<SeekBar>(seekBarId).progress + 1
                bundle.putInt(key, likeliness)
            }

            // Process all fields and check for validity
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
                Toast.makeText(this, "All marks fields must be a number between 0 and 100.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val intent = Intent(this, TenthActivity::class.java)
            intent.putExtras(bundle)

            saveInputAndStatus(bundle)
            startActivity(intent)
            finish()
        }
    }

    private fun saveInputAndStatus(bundle: Bundle) {
        val userId = auth.currentUser?.uid ?: return
        val userDocRef = db.collection("logged_in").document(userId)

        // Convert Bundle to a Map for Firestore
        // Use getInt instead of the deprecated get
        val lastInputMap = bundle.keySet().associateWith { bundle.getInt(it) }

        val dataToSave = mapOf(
            "isQuizGiven" to true,
            "lastInput" to lastInputMap
        )

        userDocRef.update(dataToSave)
            .addOnFailureListener {
                Log.w("Firestore", "Failed to update user quiz status and input.")
            }
    }
}

