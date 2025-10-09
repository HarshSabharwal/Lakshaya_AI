package com.example.lakshaya_ai

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class UserDetailsActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_details)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val nameEditText = findViewById<EditText>(R.id.nameEditText)
        val ageEditText = findViewById<EditText>(R.id.ageEditText)
        val standardRadioGroup = findViewById<RadioGroup>(R.id.standardRadioGroup)
        val submitDetailsButton = findViewById<Button>(R.id.submitDetailsButton)

        // --- Animation Logic ---
        val title = findViewById<TextView>(R.id.titleTextView)
        val card = findViewById<CardView>(R.id.detailsCardView)

        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade)
        val slideIn = AnimationUtils.loadAnimation(this, R.anim.slide)

        title.startAnimation(fadeIn)
        card.startAnimation(slideIn)
        // --- End Animation Logic ---

        submitDetailsButton.setOnClickListener {
            val name = nameEditText.text.toString().trim()
            val ageString = ageEditText.text.toString().trim()
            val selectedStandardId = standardRadioGroup.checkedRadioButtonId

            if (name.isEmpty() || ageString.isEmpty() || selectedStandardId == -1) {
                Toast.makeText(this, "Please fill all details.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val age = ageString.toInt()
            val standard = when (selectedStandardId) {
                R.id.radio_10 -> "10th"
                R.id.radio_12 -> "12th"
                R.id.radio_college -> "College"
                else -> ""
            }

            saveUserDetailsAndRedirect(name, age, standard)
        }
    }

    private fun saveUserDetailsAndRedirect(name: String, age: Int, standard: String) {
        val userId = auth.currentUser?.uid

        if (userId == null) {
            Toast.makeText(this, "Error: User not logged in.", Toast.LENGTH_SHORT).show()
            // Optional: Redirect to login
            return
        }

        val userDocRef = db.collection("logged_in").document(userId)

        val userDetails = hashMapOf(
            "name" to name,
            "age" to age,
            "studyingStandard" to standard,
            "isQuizGiven" to false // Ensure this is set for new users
        )

        userDocRef.update(userDetails as Map<String, Any>)
            .addOnSuccessListener {
                Log.d("Firestore", "User details updated for $userId")

                // Redirect based on standard
                val intent = when (standard) {
                    "10th" -> Intent(this, QuizTenthActivity::class.java)
                    "12th" -> Intent(this, QuizTwelfthActivity::class.java)
                    "College" -> Intent(this, QuizCollegeActivity::class.java)
                    else -> null
                }
                if (intent != null) {
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this, "An error occurred.", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                Log.w("Firestore", "Error updating user details", e)
                Toast.makeText(this, "Failed to save details: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}

