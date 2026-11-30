package com.example.legalmind

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.view.View
import android.widget.ProgressBar
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.lifecycle.lifecycleScope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.launch

class Signup : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private val database = FirebaseDatabase.getInstance().reference
    private lateinit var credentialManager: CredentialManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_signup)

        credentialManager = CredentialManager.create(this)
        auth = FirebaseAuth.getInstance()

        // Handle Window Insets
        val mainView = findViewById<android.view.View>(R.id.main)
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                insets
            }
        }

        // Views
        val etName = findViewById<TextInputEditText>(R.id.etName)
        val etEmail = findViewById<TextInputEditText>(R.id.etEmail)
        val etPhone = findViewById<TextInputEditText>(R.id.etPhone)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val roleGroup = findViewById<RadioGroup>(R.id.roleGroup)
        val btnSignup = findViewById<MaterialButton>(R.id.btnSignup)
        val btnGoogleSignup = findViewById<MaterialButton>(R.id.btnGoogleSignup)
        val btnGoToLogin = findViewById<MaterialButton>(R.id.btnGoToLogin)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)

        btnGoogleSignup.setOnClickListener {
            val selectedRoleId = roleGroup.checkedRadioButtonId
            if (selectedRoleId == -1) {
                Toast.makeText(this, "Please select a membership type first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val role = when (selectedRoleId) {
                R.id.rbLawyer -> "Lawyer"
                R.id.rbClient -> "Client"
                R.id.rbJudge -> "Judge"
                else -> "Client"
            }
            signUpWithGoogle(role)
        }

        btnSignup.setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val selectedRoleId = roleGroup.checkedRadioButtonId

            // Validation
            if (name.isEmpty()) {
                etName.error = "Name is required"
                return@setOnClickListener
            }
            if (email.isEmpty()) {
                etEmail.error = "Email is required"
                return@setOnClickListener
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.error = "Invalid email format"
                return@setOnClickListener
            }
            if (phone.isEmpty()) {
                etPhone.error = "Phone number is required"
                return@setOnClickListener
            }
            if (password.length < 6) {
                etPassword.error = "Password must be at least 6 characters"
                return@setOnClickListener
            }
            if (selectedRoleId == -1) {
                Toast.makeText(this, "Please select a role", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val role = when (selectedRoleId) {
                R.id.rbLawyer -> "Lawyer"
                R.id.rbClient -> "Client"
                R.id.rbJudge->"Judge"
                else -> "Unknown"
            }

            progressBar.visibility = View.VISIBLE
            btnSignup.isEnabled = false

            // Firebase Signup
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val userId = auth.currentUser?.uid ?: return@addOnCompleteListener
                        val userMap = hashMapOf(
                            "name" to name,
                            "email" to email,
                            "phone" to phone,
                            "role" to role
                        )

                        database.child("users").child(userId).setValue(userMap)
                            .addOnSuccessListener {
                                progressBar.visibility = View.GONE
                                Toast.makeText(this, "Welcome to LegalMind", Toast.LENGTH_SHORT).show()
                                navigateToDashboard(role)
                            }
                            .addOnFailureListener {
                                progressBar.visibility = View.GONE
                                btnSignup.isEnabled = true
                                Toast.makeText(this, "Database Error: ${it.message}", Toast.LENGTH_SHORT).show()
                            }
                    } else {
                        progressBar.visibility = View.GONE
                        btnSignup.isEnabled = true
                        Toast.makeText(this, "Signup Failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                    }
                }
        }

        btnGoToLogin.setOnClickListener {
            finish() // Goes back to Signin activity
        }
    }

    private fun signUpWithGoogle(role: String) {
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)
        progressBar.visibility = View.VISIBLE

        val googleIdOption: GetGoogleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(getString(R.string.default_web_client_id))
            .setAutoSelectEnabled(true)
            .build()

        val request: GetCredentialRequest = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        lifecycleScope.launch {
            try {
                val result = credentialManager.getCredential(
                    context = this@Signup,
                    request = request
                )
                val credential = result.credential
                if (credential is GoogleIdTokenCredential) {
                    val firebaseCredential = GoogleAuthProvider.getCredential(credential.idToken, null)
                    auth.signInWithCredential(firebaseCredential)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                handleGoogleUser(role)
                            } else {
                                progressBar.visibility = View.GONE
                                Toast.makeText(this@Signup, "Firebase auth failed", Toast.LENGTH_SHORT).show()
                            }
                        }
                }
            } catch (e: Exception) {
                progressBar.visibility = View.GONE
                Log.e("Signup", "Error: ${e.message}")
                Toast.makeText(this@Signup, "Google Sign Up failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun handleGoogleUser(role: String) {
        val user = auth.currentUser ?: return
        val userId = user.uid
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)

        database.child("users").child(userId).get().addOnSuccessListener { snapshot ->
            if (!snapshot.exists()) {
                val userMap = hashMapOf(
                    "name" to (user.displayName ?: ""),
                    "email" to (user.email ?: ""),
                    "role" to role
                )
                database.child("users").child(userId).setValue(userMap)
                    .addOnSuccessListener {
                        progressBar.visibility = View.GONE
                        navigateToDashboard(role)
                    }
            } else {
                progressBar.visibility = View.GONE
                val existingRole = snapshot.child("role").value.toString()
                navigateToDashboard(existingRole)
            }
        }
    }

    private fun navigateToDashboard(role: String) {
        val intent = when (role) {
            "Lawyer" -> Intent(this, LawyerDashboard::class.java)
            "Client" -> Intent(this, ClientDashboard::class.java)
            "Judge" -> Intent(this, JudgeDashboard::class.java)
            else -> Intent(this, ClientDashboard::class.java)
        }
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}