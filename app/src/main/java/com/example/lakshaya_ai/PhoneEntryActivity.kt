package com.example.lakshaya_ai

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import java.util.concurrent.TimeUnit

class PhoneEntryActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var sendOtpButton: Button
    private lateinit var phoneNumberEditText: EditText
    private lateinit var progressBar: ProgressBar
    private var verificationId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // This is fine to keep for the edge-to-edge display
        setContentView(R.layout.activity_phone_entry)

        auth = FirebaseAuth.getInstance()

        sendOtpButton = findViewById(R.id.sendOtpButton)
        phoneNumberEditText = findViewById(R.id.phoneNumberEditText)
        progressBar = findViewById(R.id.progressBar)

        sendOtpButton.setOnClickListener {
            val phoneNumber = phoneNumberEditText.text.toString().trim()
            if (phoneNumber.isNotEmpty() && phoneNumber.length == 10) {
                // Prepend the country code
                val fullPhoneNumber = "+91$phoneNumber"
                sendVerificationCode(fullPhoneNumber)
            } else {
                Toast.makeText(this, "Please enter a valid 10-digit phone number", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun sendVerificationCode(phoneNumber: String) {
        progressBar.visibility = View.VISIBLE
        sendOtpButton.isEnabled = false

        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber) // Phone number to verify
            .setTimeout(60L, TimeUnit.SECONDS) // Timeout and unit
            .setActivity(this) // Activity (for callback binding)
            .setCallbacks(callbacks) // OnVerificationStateChangedCallbacks
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    private val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
            // This callback will be invoked in two situations:
            // 1 - Instant verification. In some cases the phone number can be instantly
            //     verified without needing to send or enter a verification code.
            // 2 - Auto-retrieval. On some devices Google Play services can automatically
            //     detect the incoming verification SMS and perform verification without
            //     user action.
            Log.d("PhoneAuth", "onVerificationCompleted:$credential")
            // You can sign in the user directly here if needed, but for this flow, we'll wait for manual OTP entry.
            progressBar.visibility = View.GONE
            sendOtpButton.isEnabled = true
        }

        override fun onVerificationFailed(e: FirebaseException) {
            // This callback is invoked in an invalid request for verification is made,
            // for instance if the the phone number format is not valid.
            Log.w("PhoneAuth", "onVerificationFailed", e)
            Toast.makeText(applicationContext, "Verification failed: ${e.message}", Toast.LENGTH_LONG).show()
            progressBar.visibility = View.GONE
            sendOtpButton.isEnabled = true
        }

        override fun onCodeSent(
            backendVerificationId: String,
            token: PhoneAuthProvider.ForceResendingToken
        ) {
            // The SMS verification code has been sent to the provided phone number, we
            // now need to ask the user to enter the code and then construct a credential
            // by combining the code with a verification ID.
            Log.d("PhoneAuth", "onCodeSent:$backendVerificationId")

            // Save verification ID and resending token so we can use them later
            verificationId = backendVerificationId

            // Hide progress bar and re-enable button
            progressBar.visibility = View.GONE
            sendOtpButton.isEnabled = true

            // Start the OTP entry activity
            val intent = Intent(this@PhoneEntryActivity, OtpEntryActivity::class.java)
            intent.putExtra("verificationId", verificationId)
            startActivity(intent)
        }
    }
}

