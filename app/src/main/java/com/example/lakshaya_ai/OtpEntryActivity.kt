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
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.firestore.FirebaseFirestore

class OtpEntryActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore // Firestore instance
    private lateinit var verificationId: String
    private lateinit var otpEditText: EditText
    private lateinit var verifyOtpButton: Button
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_otp_entry)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance() // Initialize Firestore

        verificationId = intent.getStringExtra("verificationId") ?: ""
        if (verificationId.isEmpty()) {
            Toast.makeText(this, "Could not get verification ID", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        otpEditText = findViewById(R.id.otpEditText)
        verifyOtpButton = findViewById(R.id.verifyOtpButton)
        progressBar = findViewById(R.id.otpProgressBar)

        verifyOtpButton.setOnClickListener {
            val otp = otpEditText.text.toString().trim()
            if (otp.isNotEmpty() && otp.length == 6) {
                progressBar.visibility = View.VISIBLE
                verifyOtpButton.isEnabled = false
                val credential = PhoneAuthProvider.getCredential(verificationId, otp)
                signInWithPhoneAuthCredential(credential)
            } else {
                Toast.makeText(this, "Please enter a valid 6-digit OTP", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun signInWithPhoneAuthCredential(credential: PhoneAuthCredential) {
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Log.d("PhoneAuth", "signInWithCredential:success")
                    val user = task.result?.user

                    // After successful login, store user info in Firestore
                    user?.let {
                        val uid = it.uid
                        val phoneNumber = it.phoneNumber

                        val userData = hashMapOf(
                            "uid" to uid,
                            "phoneNumber" to phoneNumber,
                            "createdAt" to System.currentTimeMillis()
                        )

                        // Use the UID as the document ID for easy access
                        db.collection("logged_in").document(uid)
                            .set(userData)
                            .addOnSuccessListener {
                                Log.d("Firestore", "Initial user data saved.")
                                Toast.makeText(this, "Authentication successful!", Toast.LENGTH_SHORT).show()

                                // Navigate to the next screen to collect more details
                                val intent = Intent(this, UserDetailsActivity::class.java)
                                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                startActivity(intent)
                                finish()
                            }
                            .addOnFailureListener { e ->
                                progressBar.visibility = View.GONE
                                verifyOtpButton.isEnabled = true
                                Log.w("Firestore", "Error writing document", e)
                                Toast.makeText(this, "Failed to save user data.", Toast.LENGTH_SHORT).show()
                            }
                    }

                } else {
                    progressBar.visibility = View.GONE
                    verifyOtpButton.isEnabled = true
                    // Sign in failed
                    Log.w("PhoneAuth", "signInWithCredential:failure", task.exception)
                    if (task.exception is FirebaseAuthInvalidCredentialsException) {
                        Toast.makeText(this, "Invalid code entered.", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "Authentication failed.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
    }
}

