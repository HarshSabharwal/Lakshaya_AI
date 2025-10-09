package com.example.lakshaya_ai

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.firestore.FirebaseFirestore

class OtpEntryActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private var verificationId: String? = null

    private lateinit var otpEditText: EditText
    private lateinit var verifyOtpButton: Button
    private lateinit var progressBar: ProgressBar // Corrected ID reference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_otp_entry)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        otpEditText = findViewById(R.id.otpEditText)
        verifyOtpButton = findViewById(R.id.verifyOtpButton)
        progressBar = findViewById(R.id.progressBar) // Corrected ID reference

        verificationId = intent.getStringExtra("verificationId")

        verifyOtpButton.setOnClickListener {
            val otp = otpEditText.text.toString().trim()
            if (otp.isNotEmpty() && verificationId != null) {
                progressBar.visibility = View.VISIBLE
                val credential = PhoneAuthProvider.getCredential(verificationId!!, otp)
                signInWithPhoneAuthCredential(credential)
            } else {
                Toast.makeText(this, "Please enter the OTP.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun signInWithPhoneAuthCredential(credential: PhoneAuthCredential) {
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                progressBar.visibility = View.GONE
                if (task.isSuccessful) {
                    // Sign in success, update UI with the signed-in user's information
                    val user = auth.currentUser
                    Toast.makeText(this, "Authentication successful.", Toast.LENGTH_SHORT).show()

                    // Save initial user data to Firestore
                    saveUserToFirestore()
                } else {
                    // Sign in failed, display a message and update the UI
                    Toast.makeText(this, "Authentication failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun saveUserToFirestore() {
        val userId = auth.currentUser?.uid
        val phoneNumber = auth.currentUser?.phoneNumber

        if (userId != null) {
            val userMap = hashMapOf(
                "uid" to userId,
                "phoneNumber" to phoneNumber
            )

            db.collection("logged_in").document(userId)
                .set(userMap)
                .addOnSuccessListener {
                    Log.d("Firestore", "User added with ID: $userId")
                    // Navigate to the next activity
                    val intent = Intent(this, UserDetailsActivity::class.java)
                    startActivity(intent)
                    finish()
                }
                .addOnFailureListener { e ->
                    Log.w("Firestore", "Error adding document", e)
                    Toast.makeText(this, "Failed to save user data.", Toast.LENGTH_SHORT).show()
                }
        }
    }
}

