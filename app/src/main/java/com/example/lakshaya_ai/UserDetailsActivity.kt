package com.example.lakshaya_ai

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObject

data class User(
    val name: String = "",
    val age: String = "",
    val standard: String = "",
    val isQuizGiven_10th: Boolean = false,
    val isQuizGiven_12th: Boolean = false,
    val isQuizGiven_College: Boolean = false
)

class UserDetailsActivity : AppCompatActivity() {

    private lateinit var nameEditText: EditText
    private lateinit var ageEditText: EditText
    private lateinit var standardRadioGroup: RadioGroup
    private lateinit var submitButton: Button

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_details)

        nameEditText = findViewById(R.id.nameEditText)
        ageEditText = findViewById(R.id.ageEditText)
        standardRadioGroup = findViewById(R.id.standardRadioGroup)
        submitButton = findViewById(R.id.submitButton)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        submitButton.setOnClickListener {
            saveUserDetailsAndRedirect()
        }
    }

    private fun saveUserDetailsAndRedirect() {
        val name = nameEditText.text.toString().trim()
        val age = ageEditText.text.toString().trim()
        val selectedRadioButtonId = standardRadioGroup.checkedRadioButtonId

        if (name.isEmpty() || age.isEmpty() || selectedRadioButtonId == -1) {
            Toast.makeText(this, "Please fill all details", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedRadioButton = findViewById<RadioButton>(selectedRadioButtonId)
        val standard = selectedRadioButton.text.toString()

        val userId = auth.currentUser?.uid ?: return

        val userDetails = mapOf(
            "name" to name,
            "age" to age,
            "standard" to standard
        )

        db.collection("logged_in").document(userId)
            .update(userDetails)
            .addOnSuccessListener {
                Toast.makeText(this, "Details saved!", Toast.LENGTH_SHORT).show()

                // REDIRECTION LOGIC
                when (standard) {
                    "10th" -> navigateBasedOnQuizStatus(userId, "isQuizGiven_10th", QuizTenthActivity::class.java, TenthActivity::class.java)
                    "12th" -> navigateBasedOnQuizStatus(userId, "isQuizGiven_12th", QuizTwelfthActivity::class.java, TwelfthActivity::class.java)
                    "College" -> navigateBasedOnQuizStatus(userId, "isQuizGiven_College", QuizCollegeActivity::class.java, CollegeActivity::class.java)
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error saving details: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun <T: AppCompatActivity, U: AppCompatActivity> navigateBasedOnQuizStatus(userId: String, quizFlag: String, quizActivity: Class<T>, mainActivity: Class<U>) {
        db.collection("logged_in").document(userId).get()
            .addOnSuccessListener { document ->
                val user = document.toObject<User>()
                val isQuizGiven = when(quizFlag) {
                    "isQuizGiven_10th" -> user?.isQuizGiven_10th
                    "isQuizGiven_12th" -> user?.isQuizGiven_12th
                    "isQuizGiven_College" -> user?.isQuizGiven_College
                    else -> false
                }

                if (isQuizGiven == true) {
                    startActivity(Intent(this, mainActivity))
                } else {
                    startActivity(Intent(this, quizActivity))
                }
                finish()
            }
            .addOnFailureListener {
                // If we can't read the status, send them to the quiz just in case
                startActivity(Intent(this, quizActivity))
                finish()
            }
    }
}

